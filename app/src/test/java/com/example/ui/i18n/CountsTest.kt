package com.example.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

class CountsTest {

    @Test
    fun `the word after a note count follows the arabic number rule`() {
        assertEquals("ملاحظة", Counts.notes(0))
        assertEquals("ملاحظة واحدة", Counts.notes(1))
        assertEquals("ملاحظتان", Counts.notes(2))
        assertEquals("ملاحظات", Counts.notes(3))
        assertEquals("ملاحظات", Counts.notes(10))
        assertEquals("ملاحظة", Counts.notes(11))
    }

    @Test
    fun `the word after a streak count follows the arabic number rule`() {
        assertEquals("يوم", Counts.streakDays(0))
        assertEquals("يوم واحد", Counts.streakDays(1))
        assertEquals("يومان", Counts.streakDays(2))
        assertEquals("أيام متتالية", Counts.streakDays(3))
        assertEquals("أيام متتالية", Counts.streakDays(10))
        assertEquals("يوم متتالي", Counts.streakDays(11))
    }

    @Test
    fun `the word after today's notes follows the same rule`() {
        assertEquals("نوتة النهاردة", Counts.notesToday(0))
        assertEquals("نوتة النهاردة", Counts.notesToday(1))
        assertEquals("نوتتين النهاردة", Counts.notesToday(2))
        assertEquals("نوتات النهاردة", Counts.notesToday(3))
        assertEquals("نوتات النهاردة", Counts.notesToday(10))
        assertEquals("نوتة النهاردة", Counts.notesToday(11))
    }

    @Test
    fun `numbers are written in arabic digits`() {
        assertEquals("0", Digits.of(0, com.example.ui.AppLanguage.ARABIC).let { it })
        assertEquals("\u0660", Digits.ar(0))
        assertEquals("\u0663", Digits.ar(3))
        assertEquals("\u0661\u0661", Digits.ar(11))
    }
}
