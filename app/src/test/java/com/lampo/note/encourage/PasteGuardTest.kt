package com.lampo.note.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * اختبار حقيقي لقاعدة اللصق: الحارس بيقرا النص القديم والجديد،
 * فأي دفعة أكبر من ١٢ حرف بتتعامل لصق ومابتتحسبش كتابة.
 */
class PasteGuardTest {

    @Test
    fun typingSmallChunksCountsWords() {
        PasteGuard.openNote(101L)
        var text = ""
        for (chunk in listOf("ab ", "cd ", "ef ", "gh ")) {
            assertFalse("كتابة عادية مش لصق", PasteGuard.onTextChanged(text, text + chunk))
            text += chunk
        }
        assertEquals("٤ كلمات من ٤ دفعات صغيرة", 4, PasteGuard.wordsForNote(101L))
    }

    @Test
    fun oneWordNeedsTwoLetters() {
        PasteGuard.openNote(102L)
        var text = ""
        for (chunk in listOf("a ", "b ", "c ", "de ")) {
            PasteGuard.onTextChanged(text, text + chunk)
            text += chunk
        }
        assertEquals("حرف واحد مش كلمة، «de» كلمة", 1, PasteGuard.wordsForNote(102L))
    }

    @Test
    fun bigPasteIsRejectedAndCountsNothing() {
        PasteGuard.openNote(103L)
        val before = PasteGuard.wordsForNote(103L)
        val block = "x".repeat(1000)
        assertTrue("دفعة ١٠٠٠ حرف = لصق", PasteGuard.onTextChanged("", block))
        assertEquals("اللصق مايزوّدش ولا كلمة", before, PasteGuard.wordsForNote(103L))
    }

    @Test
    fun pasteOfSixtyCharsIsRejected() {
        PasteGuard.openNote(104L)
        val before = PasteGuard.wordsForNote(104L)
        assertTrue(PasteGuard.onTextChanged("", "كلمة ".repeat(12)))
        assertEquals(before, PasteGuard.wordsForNote(104L))
    }

    @Test
    fun twelveCharsIsStillTyping() {
        PasteGuard.openNote(105L)
        assertFalse("١٢ حرف عادي", PasteGuard.onTextChanged("", "abcdefghijkl"))
        assertEquals(1, PasteGuard.wordsForNote(105L))
    }
}
