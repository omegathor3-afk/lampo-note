package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reward rules as plain Kotlin: the strict paste rule, the minimums, the
 * duplicate guard and the daily ceiling.
 */
class TypingRulesTest {

    private fun typed(n: Int) = TypingLedger.Counters(typed = n)

    @Test
    fun `fifteen hand typed characters in three words earn a reward`() {
        assertTrue(TypingRules.earnsReward(typed(15), "كتبت كلمه حلوه"))
    }

    @Test
    fun `fourteen characters are not enough`() {
        assertFalse(TypingRules.earnsReward(typed(14), "كتبت كلمه حلوه"))
    }

    @Test
    fun `three short words without the characters are not enough`() {
        assertFalse(TypingRules.earnsReward(typed(9), "انا هو هو"))
    }

    @Test
    fun `one paste cancels the whole note even after a long typed stretch`() {
        val c = TypingLedger.Counters(typed = 400, pasted = 30, pasteSeen = true)
        assertFalse(TypingRules.earnsReward(c, "نص طويل مكتوب بالايد وجزء ملصوق في النص"))
    }

    @Test
    fun `erasing down to ten characters loses the reward`() {
        val c = TypingLedger.Counters(typed = 60, erased = 50)
        assertEquals(10, c.handTyped)
        assertFalse(TypingRules.earnsReward(c, "كلمه واحده بس هنا"))
    }

    @Test
    fun `words are counted the way the pulse card counts them`() {
        assertEquals(0, TypingRules.words("   "))
        assertEquals(3, TypingRules.words(" واحد  اتنين   تلاته "))
    }

    @Test
    fun `normalize drops diacritics punctuation and unifies the letters`() {
        assertEquals("احمد كتب درسه", TypingRules.normalize("أحمد كَتَبَ دَرْسَهُ!"))
        assertEquals("مصطفي", TypingRules.normalize("مصطفى"))
        assertEquals("حكايه", TypingRules.normalize("حكاية"))
    }

    @Test
    fun `the same note again is a duplicate`() {
        val note = "النهارده كتبت عن البحر والصيف"
        assertTrue(TypingRules.isDuplicate(note, listOf(note)))
        assertTrue(TypingRules.isDuplicate("ألنهاردة كتبت عن البحر والصيف!", listOf(note)))
    }

    @Test
    fun `a rewritten note with a few new words is still a duplicate`() {
        val note = "النهارده كتبت عن البحر والصيف والشمس والرمل والهوا والموج"
        val near = "النهارده كتبت عن البحر والصيف والشمس والرمل والهوا والموج جدا"
        assertTrue(TypingRules.similarity(note, near) >= TypingRules.DUPLICATE_SIMILARITY)
        assertTrue(TypingRules.isDuplicate(near, listOf(note)))
    }

    @Test
    fun `the same opening written again is a duplicate`() {
        // The ledger keeps the words a note had when it paid, and a note keeps
        // growing after that, so the stored text is only an opening. Writing
        // that opening again must not pay a second time.
        val stored = "ana baktib el n"
        assertTrue(TypingRules.isDuplicate("ana baktib el na", listOf(stored)))
        assertTrue(TypingRules.isDuplicate("ana baktib el naharda", listOf(stored)))
        assertTrue(TypingRules.isDuplicate("ana baktib el naharda tani", listOf(stored)))
        assertFalse(TypingRules.isDuplicate("gher kalam khales", listOf(stored)))
    }

    @Test
    fun `a different note is not a duplicate`() {
        val a = "النهارده كتبت عن البحر والصيف"
        val b = "جربت اطبخ مكرونه بالبشاميل اول مره وكانت حلوه"
        assertFalse(TypingRules.isDuplicate(b, listOf(a)))
    }

    @Test
    fun `the day stops paying after five notes and two grants`() {
        assertTrue(TypingRules.allowReward(TypingRules.Day(rewardedNotes = 4)))
        assertFalse(TypingRules.allowReward(TypingRules.Day(rewardedNotes = 5)))
        assertTrue(TypingRules.allowGrant(TypingRules.Day(grants = 1)))
        assertFalse(TypingRules.allowGrant(TypingRules.Day(grants = 2)))
    }
}
