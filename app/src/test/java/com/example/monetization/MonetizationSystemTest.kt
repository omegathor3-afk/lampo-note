package com.example.monetization

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MonetizationSystemTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        MonetizationManager.init(context)
        MonetizationManager.debugResetAll()
    }

    @Test
    fun `depth rewards opening and writing without loss after gaps`() {
        context.getSharedPreferences("ocean_depth", Context.MODE_PRIVATE).edit().clear().commit()
        val store = com.example.encourage.OceanDepthStore
        store.visit(context, "2026-12-06")
        assertEquals(0, store.metres.value)
        store.visit(context, "2026-12-06")
        assertEquals(0, store.metres.value)
        store.visit(context, "2026-12-09")
        assertEquals(1, store.metres.value)
        store.recordWriting(context, "2026-12-09")
        assertEquals(2, store.metres.value)
        store.recordWriting(context, "2026-12-09")
        assertEquals(2, store.metres.value)
        store.visit(context, "2026-12-20")
        assertEquals(3, store.metres.value)
        store.recordWriting(context, "2026-12-20")
        assertEquals(4, store.metres.value)
        assertEquals(0, store.zone(0))
        assertEquals(1, store.zone(1))
        assertEquals(5, store.zone(365))
    }

    @Test
    fun `an untouched install loses all four seed notes`() {
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.db.AppDatabase::class.java)
            .allowMainThreadQueries().build()
        val sql = db.openHelper.writableDatabase
        val dao = db.noteDao()
        kotlinx.coroutines.runBlocking {
            val originals = com.example.data.db.LegacySeedCleanup.originals
            originals.map { it.first }.distinct().forEach { title ->
                val seed = originals.first { it.first == title }
                dao.insertNote(com.example.data.model.NoteEntity(title = seed.first, content = seed.second))
            }
            sql.execSQL("DELETE FROM app_settings WHERE `key` = 'legacy_seed_cleanup_v1'")
            com.example.data.db.LegacySeedCleanup.run(sql)
            assertEquals(0, dao.getAllNotesSync().size)
            val report = dao.getSetting("legacy_seed_cleanup_v1")!!.value
            assertTrue(report.contains("removed=4"))
            assertTrue(report.contains("mechanism=untouched-install"))
        }
        db.close()
    }

    @Test
    fun `a copied demo note keeps the whole notebook`() {
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.db.AppDatabase::class.java)
            .allowMainThreadQueries().build()
        val sql = db.openHelper.writableDatabase
        val dao = db.noteDao()
        kotlinx.coroutines.runBlocking {
            val originals = com.example.data.db.LegacySeedCleanup.originals
            originals.map { it.first }.distinct().forEach { title ->
                val seed = originals.first { it.first == title }
                dao.insertNote(com.example.data.model.NoteEntity(title = seed.first, content = seed.second))
            }
            dao.insertNote(
                com.example.data.model.NoteEntity(
                    title = "Video Demo",
                    content = "The robot waves, then dances 3 times"
                )
            )
            sql.execSQL("DELETE FROM app_settings WHERE `key` = 'legacy_seed_cleanup_v1'")
            com.example.data.db.LegacySeedCleanup.run(sql)
            assertEquals(5, dao.getAllNotesSync().size)
            val report = dao.getSetting("legacy_seed_cleanup_v1")!!.value
            assertTrue(report.contains("removed=0"))
            assertTrue(report.contains("mechanism=user-content-present"))
        }
        db.close()
    }

    @Test
    fun `an annotated seed row keeps the whole notebook`() {
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.db.AppDatabase::class.java)
            .allowMainThreadQueries().build()
        val sql = db.openHelper.writableDatabase
        val dao = db.noteDao()
        kotlinx.coroutines.runBlocking {
            val originals = com.example.data.db.LegacySeedCleanup.originals
            var first = 0L
            originals.map { it.first }.distinct().forEach { title ->
                val seed = originals.first { it.first == title }
                val id = dao.insertNote(com.example.data.model.NoteEntity(title = seed.first, content = seed.second))
                if (first == 0L) first = id
            }
            dao.insertHighlight(com.example.data.model.HighlightEntity(noteId = first, textSnippet = "star", annotationText = "mine"))
            sql.execSQL("DELETE FROM app_settings WHERE `key` = 'legacy_seed_cleanup_v1'")
            com.example.data.db.LegacySeedCleanup.run(sql)
            assertEquals(4, dao.getAllNotesSync().size)
            assertTrue(dao.getSetting("legacy_seed_cleanup_v1")!!.value.contains("mechanism=user-content-present"))
        }
        db.close()
    }

    @Test
    fun `only a recorded seed row is removed, and only while its text is unchanged`() {
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.db.AppDatabase::class.java)
            .allowMainThreadQueries().build()
        val sql = db.openHelper.writableDatabase
        val dao = db.noteDao()
        kotlinx.coroutines.runBlocking {
            dao.insertNote(com.example.data.model.NoteEntity(id = 1L, title = "Video Demo", content = "The robot waves, then dances 3 times"))
            dao.insertNote(com.example.data.model.NoteEntity(id = 2L, title = "Video Demo", content = "The robot waves, then dances 3 times, and I kept it"))
            dao.insertSetting(com.example.data.model.AppSettingEntity(key = "seed_note_ids", value = "1|Video Demo\n2|Video Demo"))
            sql.execSQL("DELETE FROM app_settings WHERE `key` = 'legacy_seed_cleanup_v1'")
            com.example.data.db.LegacySeedCleanup.run(sql)
            val remaining = dao.getAllNotesSync()
            assertEquals(1, remaining.size)
            assertEquals(2L, remaining.first().id)
            val report = dao.getSetting("legacy_seed_cleanup_v1")!!.value
            assertTrue(report.contains("removed=1"))
            assertTrue(report.contains("kept=1"))
            assertTrue(report.contains("mechanism=provenance"))
        }
        db.close()
    }

    @Test
    fun `starter pack stays free and each paid sticker has independent permanent ownership`() {
        val access = com.example.book.StickerAccess
        context.getSharedPreferences("sticker_rewards", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(access.isUnlocked(context, "cute_teddy"))
        assertFalse(access.isUnlocked(context, "fem_rose_bloom"))
        assertFalse(access.isUnlocked(context, "fem_tulip"))
        access.grant(context, "fem_rose_bloom")
        assertTrue(access.isUnlocked(context.applicationContext, "fem_rose_bloom"))
        assertFalse(access.isUnlocked(context, "fem_tulip"))
    }

    @Test
    fun `sticker position scale and rotation survive serialization`() {
        val sticker = com.example.book.BookSticker(stickerId = "cute_teddy", xPercent = 0.23f,
            yPercent = 0.72f, scale = 1.8f, rotation = 43f)
        val restored = com.example.book.BookSticker.parseList(com.example.book.BookSticker.serializeList(listOf(sticker))).single()
        assertEquals(sticker, restored)
    }

    @Test
    fun `test A - normal free user state has ads enabled and AI inactive`() {
        val state = MonetizationManager.state.value
        assertFalse("Ad-free must be false for default free user", state.isAdFree)
        assertFalse("Permanent premium must be false initially", state.isPermanentPremium)
        assertFalse("AI access must be false initially", state.isAiAccessActive)
        assertFalse("User cannot use AI before unlocking", state.canUseAi)
        assertEquals(0, state.aiAdsCompleted)
        assertEquals(MonetizationConfig.AI_REWARDED_ADS_REQUIRED, state.aiAdsRequired)
        assertEquals(MonetizationConfig.AI_DAILY_USAGE_LIMIT, state.aiDailyLimit)
    }

    @Test
    fun `test D - remove ads for 24 hours only granted on completion and restored on reopen`() {
        // Initially ads are not disabled
        assertFalse(MonetizationManager.state.value.isAdFree)

        // User finishes watching 1 rewarded ad
        MonetizationManager.rewardAdsDisabled24Hours()

        val stateAfterAd = MonetizationManager.state.value
        assertTrue("Ads must be disabled after earning reward", stateAfterAd.isAdFree)
        assertTrue("Remaining time must be greater than 0", stateAfterAd.remainingAdFreeMillis > 0)
        assertTrue(
            "Expiration must be around 24 hours from now",
            stateAfterAd.adsDisabledUntil > System.currentTimeMillis() + TimeUnit.HOURS.toMillis(23)
        )

        // Simulate app kill & reopen by re-initializing from SharedPreferences
        MonetizationManager.init(context)
        val stateAfterReopen = MonetizationManager.state.value
        assertTrue("Ads must remain disabled after app reopen until expiration", stateAfterReopen.isAdFree)
    }

    @Test
    fun `test E - AI access two rewarded ads unlock flow with intermediate progress tracking`() {
        assertEquals(0, MonetizationManager.state.value.aiAdsCompleted)
        assertFalse(MonetizationManager.state.value.isAiAccessActive)

        var unlockedCalled = false
        var stepCompletedIndex = 0

        // Step 1: User watches Ad #1
        MonetizationManager.recordAiRewardedAdStep(
            onAiFullyUnlocked = { unlockedCalled = true },
            onStepCompleted = { completed, _ -> stepCompletedIndex = completed }
        )

        assertEquals("First ad completed must update completed count to 1", 1, stepCompletedIndex)
        assertEquals(1, MonetizationManager.state.value.aiAdsCompleted)
        assertFalse("AI must NOT be unlocked after only 1 ad", MonetizationManager.state.value.isAiAccessActive)
        assertFalse("Unlock callback must not have fired yet", unlockedCalled)

        // Verify intermediate progress is saved across restart
        MonetizationManager.restoreAndRefreshState()
        assertEquals("Progress of 1 ad must be retained after refresh", 1, MonetizationManager.state.value.aiAdsCompleted)

        // Step 2: User watches Ad #2
        MonetizationManager.recordAiRewardedAdStep(
            onAiFullyUnlocked = { unlockedCalled = true },
            onStepCompleted = { completed, _ -> stepCompletedIndex = completed }
        )

        assertTrue("Unlock callback must be invoked after 2nd ad", unlockedCalled)
        assertTrue("AI access must be active now", MonetizationManager.state.value.isAiAccessActive)
        assertTrue("User can now use AI", MonetizationManager.state.value.canUseAi)
        assertTrue("AI access until must be in the future", MonetizationManager.state.value.aiAccessUntil > System.currentTimeMillis())

        // Verify state is restored on app restart
        MonetizationManager.init(context)
        assertTrue("AI access must remain active across app restart until expiration", MonetizationManager.state.value.isAiAccessActive)
    }

    @Test
    fun `test AI cost protection - daily usage allowance capped and decremented`() {
        // Unlock AI first
        MonetizationManager.recordAiRewardedAdStep({}, { _, _ -> })
        MonetizationManager.recordAiRewardedAdStep({}, { _, _ -> })
        assertTrue(MonetizationManager.state.value.isAiAccessActive)

        val dailyLimit = MonetizationConfig.AI_DAILY_USAGE_LIMIT
        assertEquals(dailyLimit, MonetizationManager.state.value.remainingAiRequestsToday)

        // Consume all daily requests
        for (i in 1..dailyLimit) {
            val consumed = MonetizationManager.consumeAiUsage()
            assertTrue("Request $i must be successfully consumed", consumed)
            assertEquals(dailyLimit - i, MonetizationManager.state.value.remainingAiRequestsToday)
        }

        assertEquals(0, MonetizationManager.state.value.remainingAiRequestsToday)
        assertFalse("canUseAi must be false once daily limit is exhausted", MonetizationManager.state.value.canUseAi)

        // Attempting another request must be rejected to protect developer API costs
        val extraRequest = MonetizationManager.consumeAiUsage()
        assertFalse("Request beyond daily limit must be rejected", extraRequest)
    }

    @Test
    fun `test G - permanent premium purchase never unlocks locally without Play Billing`() {
        assertFalse(MonetizationManager.state.value.isPermanentPremium)
        assertFalse(MonetizationManager.state.value.isAdFree)

        var unavailableMessage: String? = null
        MonetizationManager.purchasePermanentAdRemoval(
            activity = null,
            onUnavailable = { unavailableMessage = it }
        )

        assertEquals("Purchases are only available in the Google Play version.", unavailableMessage)
        assertFalse("Permanent premium must NOT unlock without verified Play purchase", MonetizationManager.state.value.isPermanentPremium)
        assertFalse("isAdFree must remain false", MonetizationManager.state.value.isAdFree)

        // Restart app
        MonetizationManager.init(context)
        assertFalse("Permanent premium must remain false across restart", MonetizationManager.state.value.isPermanentPremium)
        assertFalse("isAdFree must remain false across restart", MonetizationManager.state.value.isAdFree)
    }

    @Test
    fun `test H - expired temporary access automatically returns to normal free state`() {
        // Set an expired timestamp for ad-free pass (10 seconds in the past)
        val pastTimestamp = System.currentTimeMillis() - 10000L
        val prefs = context.getSharedPreferences("lampo_monetization_prefs", Context.MODE_PRIVATE)
        prefs.edit().putLong("key_ads_disabled_until", pastTimestamp).apply()

        MonetizationManager.restoreAndRefreshState()

        assertFalse("Expired 24h pass must result in isAdFree = false", MonetizationManager.state.value.isAdFree)
        assertEquals(0L, MonetizationManager.state.value.remainingAdFreeMillis)
    }

    @Test
    fun `only live AdMob identifiers are available`() {
        assertEquals("ca-app-pub-9364958832360252~7356580871", AdMobConstants.ADMOB_APP_ID)
        assertEquals("ca-app-pub-9364958832360252/8174179383", AdMobConstants.BANNER_AD_UNIT_ID)
        assertEquals("ca-app-pub-9364958832360252/3002402897", AdMobConstants.REWARDED_AD_UNIT_ID)
        assertEquals(AdMobConstants.BANNER_AD_UNIT_ID, MonetizationConfig.bannerAdUnitId)
        assertEquals(AdMobConstants.REWARDED_AD_UNIT_ID, MonetizationConfig.rewardedAdUnitId)

        assertEquals(AdMobConstants.BANNER_AD_UNIT_ID, AdMobConstants.bannerUnitId)
        assertEquals(AdMobConstants.REWARDED_AD_UNIT_ID, AdMobConstants.rewardedUnitId)

        // Independent systems check: AI access does not modify ad-free status
        MonetizationManager.recordAiRewardedAdStep({}, { _, _ -> })
        MonetizationManager.recordAiRewardedAdStep({}, { _, _ -> })
        assertTrue(MonetizationManager.state.value.isAiAccessActive)
        assertFalse("Ad-free must remain independent of AI access status", MonetizationManager.state.value.isAdFree)
    }
}
