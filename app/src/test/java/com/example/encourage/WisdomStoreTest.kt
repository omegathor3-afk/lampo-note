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
@Config(sdk = [35])
class WisdomStoreTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun grown(): List<WisdomKit> {
        val base = WisdomBank.latest
        val extraLine = WisdomLine(
            "الصفحة اللي مش عاجباك لسه بتعدّ، متشيلهاش.",
            "A page you do not like still counts. Do not delete it."
        )
        val extraFrame = WisdomFrame(
            "سيب لنفسك {0}، وخد {1}.",
            "Leave yourself {0}. Take {1}.",
            listOf(
                listOf(WisdomWord("دقيقة", "a minute"), WisdomWord("سطر", "a line")),
                listOf(WisdomWord("نفس", "a breath"), WisdomWord("راحة", "a rest"))
            )
        )
        return listOf(
            WisdomKit(
                version = base.version + 1,
                curated = base.curated + extraLine,
                openers = base.openers,
                frames = base.frames + extraFrame
            )
        )
    }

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
        val lines = LinkedHashSet<String>()
        for (day in 1..60) lines.add(WisdomStore.lineFor(context, "day-$day"))
        assertEquals("a line repeated inside sixty days", 60, lines.size)
        assertTrue(WisdomStore.historyKeys(context).size <= WisdomStore.HISTORY_DAYS)
    }

    @Test
    fun `growing the bank never repeats a line`() {
        val before = LinkedHashSet<String>()
        for (day in 1..60) before.add(WisdomStore.lineFor(context, "v0-day-$day"))
        val grownKits = grown()
        assertTrue("the grown kit must be bigger", grownKits.last().capacity > WisdomBank.latest.capacity)
        val after = HashSet(before)
        for (day in 1..60) {
            val line = WisdomStore.lineFor(context, "v1-day-$day", kits = grownKits)
            assertTrue("a line repeated across the version boundary: $line", after.add(line))
        }
        assertEquals(120, after.size)
    }

    @Test
    fun `a full shown set rotates the seed instead of repeating`() {
        val prefs = context.getSharedPreferences(WisdomStore.PREFS, Context.MODE_PRIVATE)
        val keys = (1..WisdomStore.ISSUED_LIMIT + 1).joinToString(",") { "0:$it" }
        prefs.edit()
            .putLong("seed", 12_345L)
            .putString("issued", keys)
            .putLong("shown_total", 25_000L)
            .commit()
        WisdomStore.lineFor(context, "cap-day-1")
        assertNotEquals("the seed must rotate when the shown set is full", 12_345L, prefs.getLong("seed", 0L))
        assertTrue("the shown count must be kept", prefs.getLong("shown_total", 0L) > 25_000L)
    }

    @Test
    fun `the counter survives a restart`() {
        WisdomStore.lineFor(context, "2026-12-06")
        val before = WisdomStore.historyKeys(context).size
        // A restart is a fresh read of the same preferences, which is all the store keeps.
        val counter = context.getSharedPreferences(WisdomStore.PREFS, Context.MODE_PRIVATE)
            .getLong("counter", -1L)
        assertTrue("the counter was not persisted", counter > 0)
        WisdomStore.lineFor(context, "2026-12-07")
        assertTrue(WisdomStore.historyKeys(context).size > before)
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

    @Test
    fun `the line of the day is one line, and the language only changes its text`() {
        val english = WisdomStore.lineFor(context, "2026-12-08", arabic = false)
        val arabic = WisdomStore.lineFor(context, "2026-12-08", arabic = true)
        val prefs = context.getSharedPreferences(WisdomStore.PREFS, Context.MODE_PRIVATE)
        val id = prefs.getLong("last_id", -1L)
        assertTrue("the day stores the id of its line, not just the sentence", id >= 0L)
        val kit = WisdomBank.kits.last()
        // Both languages are the two texts of the same line, not two lines that
        // happened to be picked separately for the same date.
        assertEquals(kit.line(id, false), english)
        assertEquals(kit.line(id, true), arabic)
    }

    @Test
    fun `a second language on the same day does not advance the bank`() {
        WisdomStore.lineFor(context, "2026-12-09", arabic = false)
        val prefs = context.getSharedPreferences(WisdomStore.PREFS, Context.MODE_PRIVATE)
        val afterFirst = prefs.getLong("counter", -1L)
        WisdomStore.lineFor(context, "2026-12-09", arabic = true)
        assertEquals(afterFirst, prefs.getLong("counter", -2L))
    }
}
