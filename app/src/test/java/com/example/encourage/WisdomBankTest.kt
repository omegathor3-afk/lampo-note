package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WisdomBankTest {

    @Test
    fun `permutation covers every index exactly once`() {
        val spaces = longArrayOf(1L, 2L, 7L, 1_000L, WisdomBank.capacity)
        for (space in spaces) {
            for (seed in longArrayOf(0L, 1L, -42L, Long.MAX_VALUE)) {
                val seen = HashSet<Long>()
                for (i in 0 until space) {
                    val value = WisdomPermutation.permute(seed, i, space)
                    assertTrue("out of range: $value for space $space", value in 0 until space)
                    assertTrue("repeat $value at $i for space $space seed $seed", seen.add(value))
                }
                assertEquals("space $space seed $seed did not cover the range", space, seen.size.toLong())
            }
        }
    }

    @Test
    fun `two seeds give different orders`() {
        val a = (0 until 40).map { WisdomPermutation.permute(11L, it, WisdomBank.capacity) }
        val b = (0 until 40).map { WisdomPermutation.permute(12L, it, WisdomBank.capacity) }
        assertNotEquals(a, b)
    }

    @Test
    fun `capacity is the number the kit produces`() {
        println("WISDOM-CAPACITY ${WisdomBank.capacity}")
        assertEquals(
            "the kit changed: update this number and the plan with it",
            1702L,
            WisdomBank.capacity
        )
    }

    @Test
    fun `every line in the bank is distinct, non-empty and short enough`() {
        val arabic = HashSet<String>()
        val english = HashSet<String>()
        for (id in 0 until WisdomBank.capacity) {
            val ar = WisdomBank.line(id, arabic = true)
            val en = WisdomBank.line(id, arabic = false)
            assertTrue("blank arabic at $id", ar.isNotBlank())
            assertTrue("blank english at $id", en.isNotBlank())
            assertTrue("too long at $id: ${ar.length}", ar.length <= 140)
            assertTrue("too long at $id: ${en.length}", en.length <= 160)
            assertFalse("arabic placeholder left at $id: $ar", ar.contains("{"))
            assertFalse("english placeholder left at $id: $en", en.contains("{"))
            assertTrue("duplicate arabic line at $id: $ar", arabic.add(ar))
            assertTrue("duplicate english line at $id: $en", english.add(en))
        }
        assertEquals(WisdomBank.capacity, arabic.size.toLong())
        assertEquals(WisdomBank.capacity, english.size.toLong())
    }

    @Test
    fun `generated lines never collide with the curated core`() {
        val curatedAr = WisdomBank.curated.map { it.ar }.toSet()
        val curatedEn = WisdomBank.curated.map { it.en }.toSet()
        for (id in WisdomBank.curated.size until WisdomBank.capacity) {
            assertFalse(WisdomBank.line(id, true) in curatedAr)
            assertFalse(WisdomBank.line(id, false) in curatedEn)
        }
    }

    @Test
    fun `no frame reuses a slot list or repeats a word inside itself`() {
        for (frame in WisdomBank.frames) {
            val lists = frame.slots
            assertEquals("a frame aliases the same slot list", lists.size, lists.toSet().size)
            val words = lists.flatten()
            assertEquals("a frame repeats a word in two slots: ${frame.ar}", words.size, words.toSet().size)
            assertTrue("a frame has an empty slot", lists.all { it.isNotEmpty() })
        }
    }

    @Test
    fun `the bank is arabic and english only`() {
        assertTrue(WisdomStore.supports("ar"))
        assertTrue(WisdomStore.supports("en"))
        assertTrue(WisdomStore.supports("ar-EG"))
        for (code in listOf("de", "es", "fr", "ja")) {
            assertFalse("the card must stay hidden in $code", WisdomStore.supports(code))
        }
    }
}
