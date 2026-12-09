package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The typing ledger as plain Kotlin: no Android runtime, no Robolectric.
 *
 * Each test is one way a writer's change can arrive at the editor.
 */
class TypingLedgerTest {

    private fun type(text: String, counters: TypingLedger.Counters = TypingLedger.Counters()) =
        TypingLedger.record("", text, counters)

    @Test
    fun `one typed letter counts once`() {
        val c = type("ك")
        assertEquals(TypingLedger.Kind.TYPED, c.kind)
        assertEquals(1, c.counters.typed)
        assertEquals(1, c.counters.handTyped)
        assertFalse(c.counters.pasteSeen)
    }

    @Test
    fun `a word the keyboard is still building is typing`() {
        val c = TypingLedger.record(
            "انا بكتب", "انا بكتب كل", TypingLedger.Counters(),
            composing = true, clipboard = "انا بكتب كل", pasteAction = false
        )
        assertEquals(TypingLedger.Kind.TYPED, c.kind)
        assertEquals(3, c.counters.typed)
    }

    @Test
    fun `a long paste is a paste even with an empty clipboard`() {
        val c = type("هذا نص طويل جاء من مكان آخر تماما")
        assertEquals(TypingLedger.Kind.PASTED, c.kind)
        assertTrue(c.counters.pasteSeen)
        assertEquals(0, c.counters.handTyped)
    }

    @Test
    fun `a five letter paste is caught by the clipboard`() {
        val c = TypingLedger.record(
            "اول", "اول كتاب", TypingLedger.Counters(),
            clipboard = "كتاب"
        )
        assertEquals(TypingLedger.Kind.PASTED, c.kind)
        assertTrue(c.counters.pasteSeen)
    }

    @Test
    fun `typing a short word that only sits inside the clipboard is not a paste`() {
        val c = TypingLedger.record(
            "اول", "اول كتاب", TypingLedger.Counters(),
            clipboard = "كتاب طويل عن الحكايه"
        )
        assertEquals(TypingLedger.Kind.TYPED, c.kind)
    }

    @Test
    fun `the paste command is a paste even when the clipboard cannot be read`() {
        val c = TypingLedger.record(
            "اول", "اول كتاب", TypingLedger.Counters(),
            clipboard = null, pasteAction = true
        )
        assertEquals(TypingLedger.Kind.PASTED, c.kind)
    }

    @Test
    fun `erasing never adds and never goes below zero`() {
        var c = type("كلمه").counters
        c = TypingLedger.record("كلمه", "كل", c).counters
        assertEquals(2, c.handTyped)
        c = TypingLedger.record("كل", "ك", c).counters
        assertEquals(1, c.handTyped)
    }

    @Test
    fun `deleting and typing the same text again pays nothing twice`() {
        var c = type("كلمه طويله جدا").counters
        val first = c.handTyped
        c = TypingLedger.record("كلمه طويله جدا", "", c).counters
        assertEquals(0, c.handTyped)
        c = TypingLedger.record("", "كلمه طويله جدا", c).counters
        assertEquals(first, c.handTyped)
    }

    @Test
    fun `select all and replace with typed text keeps the erased count`() {
        val before = type("نص قديم").counters
        val c = TypingLedger.record("نص قديم", "ج", before)
        assertEquals(TypingLedger.Kind.TYPED, c.kind)
        assertEquals(1, c.inserted)
        assertEquals(7, c.removed)
        assertEquals(1, c.counters.handTyped)
    }

    @Test
    fun `an unchanged value moves nothing`() {
        val c = TypingLedger.record("نص", "نص", TypingLedger.Counters(typed = 4))
        assertEquals(TypingLedger.Kind.NONE, c.kind)
        assertEquals(4, c.counters.typed)
    }

    @Test
    fun `arabic right to left text and emoji are counted as they arrive`() {
        val c = TypingLedger.record("مرحبا", "مرحبا 😀", TypingLedger.Counters())
        assertEquals(TypingLedger.Kind.TYPED, c.kind)
        assertEquals(3, c.inserted)
    }

    @Test
    fun `the span rebuilds the new text from the old one`() {
        val old = "انا اكتب كل يوم"
        val new = "انا احب اكتب كل يوم"
        val sp = TypingLedger.span(old, new)
        var p = 0
        while (p < minOf(old.length, new.length) && old[p] == new[p]) p++
        assertEquals(new, old.substring(0, p) + sp.inserted + old.substring(p + sp.removed))
    }
}
