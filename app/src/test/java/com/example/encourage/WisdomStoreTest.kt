package com.example.encourage

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WisdomStoreTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `the same day returns the same line`() {
        val first = WisdomStore.lineFor(context, "2026-12-06")
        val again = WisdomStore.lineFor(context, "2026-12-06")
        assertEquals(first, again)
    }

    @Test
    fun `a new day returns a new line`() {
        val first = WisdomStore.lineFor(context, "2026-12-06")
        val next = WisdomStore.lineFor(context, "2026-12-07")
        assertNotEquals(first, next)
    }

    @Test
    fun `sixty days never repeat and the history keeps thirty`() {
        val ids = LinkedHashSet<Long>()
        for (day in 1..60) {
            WisdomStore.lineFor(context, "day-$day")
            WisdomStore.history(context).lastOrNull()?.let { ids.add(it) }
        }
        assertEquals("a line repeated inside sixty days", 60, ids.size)
        assertTrue(WisdomStore.history(context).size <= WisdomStore.HISTORY_DAYS)
    }

    @Test
    fun `the counter survives a restart`() {
        WisdomStore.lineFor(context, "2026-12-06")
        val before = WisdomStore.history(context).size
        // A restart is a fresh read of the same preferences, which is all the store keeps.
        val counter = context.getSharedPreferences(WisdomStore.PREFS, Context.MODE_PRIVATE)
            .getLong("counter", -1L)
        assertTrue("the counter was not persisted", counter > 0)
        WisdomStore.lineFor(context, "2026-12-07")
        assertTrue(WisdomStore.history(context).size > before)
    }

    @Test
    fun `the day boundary is the phone's local date`() {
        val cairo = TimeZone.getTimeZone("Africa/Cairo")
        val utc = TimeZone.getTimeZone("UTC")
        // 22:30 UTC on Dec 6 is 00:30 on Dec 7 in Cairo.
        val instant = 1_796_596_200_000L
        assertEquals("2026-12-07", WisdomStore.today(instant, cairo))
        assertEquals("2026-12-06", WisdomStore.today(instant, utc))
    }
}
