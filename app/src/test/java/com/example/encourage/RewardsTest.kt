package com.example.encourage

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RewardsTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val t0 = 1_800_000_000_000L

    @Before
    fun clean() {
        context.getSharedPreferences(Rewards.PREFS, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun `an achievement is earned once even if the notes go away and come back`() {
        val first = Rewards.evaluate(context, Rewards.Counts(notes = 1), now = t0)
        assertTrue("the first note should earn", first.contains(Achievement.FIRST_NOTE))

        Rewards.evaluate(context, Rewards.Counts(notes = 0), now = t0 + 1000)
        val again = Rewards.evaluate(context, Rewards.Counts(notes = 1), now = t0 + 2000)
        assertTrue("re-earning must not happen", again.isEmpty())
        assertTrue(Achievement.FIRST_NOTE.id in Rewards.read(context).earned)
    }

    @Test
    fun `the thirty note milestone opens a day with no ads and nothing more`() {
        val fresh = Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0)
        assertTrue(fresh.contains(Achievement.THIRTY_NOTES))
        val state = Rewards.read(context)
        assertEquals("the window is exactly one day", t0 + Rewards.DAY_MILLIS, state.adFreeUntil)
        assertEquals(Rewards.DAY_MILLIS, Rewards.remaining(state.adFreeUntil, t0))
        assertEquals("nothing else opened", 0L, state.aiUntil)
    }

    @Test
    fun `the two timed prizes never merge into one long window`() {
        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0)
        val until = Rewards.read(context).adFreeUntil
        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0 + 3_600_000L)
        assertEquals(until, Rewards.read(context).adFreeUntil)
        assertEquals(
            "the window is one day, not two",
            t0 + Rewards.DAY_MILLIS,
            Rewards.read(context).adFreeUntil
        )
    }

    @Test
    fun `the closing notice names the prize and the exact way back`() {
        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0)
        assertNull("nothing has closed yet", Rewards.closingNotice(Rewards.read(context), arabic = true))

        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0 + Rewards.DAY_MILLIS + 1)
        val state = Rewards.read(context)
        val notice = Rewards.closingNotice(state, arabic = true)
        assertTrue("a notice should exist", notice != null)
        assertTrue("it must name the prize", notice!!.contains(Reward.AD_FREE.arabic))
        assertTrue("it must name the way back", notice.contains(Reward.AD_FREE.reopen(true)))

        val english = Rewards.closingNotice(state, arabic = false)
        assertTrue(english != null && english.contains(Reward.AD_FREE.name(false)))

        Rewards.acknowledgeClosed(context)
        assertNull("the notice is shown once", Rewards.closingNotice(Rewards.read(context), arabic = true))
    }

    @Test
    fun `cosmetic milestones leave both windows shut`() {
        val fresh = Rewards.evaluate(
            context,
            Rewards.Counts(notes = 5, stickers = 1, focusSessions = 1),
            now = t0
        )
        assertTrue(fresh.contains(Achievement.FIRST_STICKER))
        assertTrue(fresh.contains(Achievement.FIRST_FOCUS))
        val state = Rewards.read(context)
        assertEquals(0L, state.adFreeUntil)
        assertEquals(0L, state.aiUntil)
    }

    @Test
    fun `seven days of writing opens the assistant for a day`() {
        val fresh = Rewards.evaluate(context, Rewards.Counts(daysWritten = 7), now = t0)
        assertTrue(fresh.contains(Achievement.SEVEN_DAYS))
        val state = Rewards.read(context)
        assertEquals(t0 + Rewards.DAY_MILLIS, state.aiUntil)
        assertEquals("the assistant must not open the ads window", 0L, state.adFreeUntil)
    }

    @Test
    fun `asking again with the same counts awards nothing`() {
        Rewards.evaluate(context, Rewards.Counts(notes = 30, stickers = 2, focusSessions = 3, daysWritten = 9), now = t0)
        val again = Rewards.evaluate(context, Rewards.Counts(notes = 30, stickers = 2, focusSessions = 3, daysWritten = 9), now = t0 + 60_000L)
        assertTrue(again.isEmpty())
    }
}
