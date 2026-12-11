package com.example.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class CountsTest {

    @Test
    fun `notes follow the arabic number rule`() {
        assertEquals("مفيش ملاحظات", Counts.notes(0))
        assertEquals("ملاحظة واحدة", Counts.notes(1))
        assertEquals("ملاحظتين", Counts.notes(2))
        assertEquals("3 ملاحظات", Counts.notes(3))
        assertEquals("10 ملاحظات", Counts.notes(10))
        assertEquals("11 ملاحظة", Counts.notes(11))
    }

    @Test
    fun `streak days follow the arabic number rule`() {
        assertEquals("مفيش أيام", Counts.streakDays(0))
        assertEquals("يوم واحد", Counts.streakDays(1))
        assertEquals("يومين", Counts.streakDays(2))
        assertEquals("3 أيام متتالية", Counts.streakDays(3))
        assertEquals("10 أيام متتالية", Counts.streakDays(10))
        assertEquals("11 يومًا متتاليًا", Counts.streakDays(11))
    }
}
