package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WisdomBankTest {

    private val kit = WisdomBank.latest

    @Test(timeout = 60_000)
    fun `permutation covers every index exactly once`() {
        val spaces = longArrayOf(1L, 2L, 7L, 1_000L, kit.capacity)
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
        val a = (0 until 40).map { WisdomPermutation.permute(11L, it.toLong(), kit.capacity) }
        val b = (0 until 40).map { WisdomPermutation.permute(12L, it.toLong(), kit.capacity) }
        assertNotEquals(a, b)
    }

    @Test
    fun `capacity is the number the kit produces`() {
        println("WISDOM-CAPACITY ${kit.capacity}")
        assertEquals(
            "the kit changed: update this number and the plan with it",
            2288L,
            kit.capacity
        )
    }

    @Test
    fun `every line in the bank is distinct, non-empty and short enough`() {
        val arabic = HashSet<String>()
        val english = HashSet<String>()
        for (id in 0 until kit.capacity) {
            val ar = kit.line(id, arabic = true)
            val en = kit.line(id, arabic = false)
            assertTrue("blank arabic at $id", ar.isNotBlank())
            assertTrue("blank english at $id", en.isNotBlank())
            assertTrue("too long at $id: ${ar.length}", ar.length <= 140)
            assertTrue("too long at $id: ${en.length}", en.length <= 160)
            assertFalse("arabic placeholder left at $id: $ar", ar.contains("{"))
            assertFalse("english placeholder left at $id: $en", en.contains("{"))
            assertTrue("duplicate arabic line at $id: $ar", arabic.add(ar))
            assertTrue("duplicate english line at $id: $en", english.add(en))
        }
        assertEquals(kit.capacity, arabic.size.toLong())
        assertEquals(kit.capacity, english.size.toLong())
    }

    @Test
    fun `generated lines never collide with the curated core`() {
        val curatedAr = kit.curated.map { it.ar }.toSet()
        val curatedEn = kit.curated.map { it.en }.toSet()
        for (id in kit.curated.size until kit.capacity) {
            assertFalse(kit.line(id, true) in curatedAr)
            assertFalse(kit.line(id, false) in curatedEn)
        }
    }

    @Test
    fun `no frame reuses a slot list or repeats a word inside itself`() {
        for (frame in kit.frames) {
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

    /**
     * The duplicate check cannot see repetition of shape. Someone reading one
     * line a day meets the same opener every other day long before any sentence
     * repeats, so the balance is a test and not a habit: no single first word may
     * carry more than 20% of the core in either language, and the "write about"
     * frame may not carry more than 10%. Batch 3 left 44% of the core opening
     * with the same word; this is the guard against that coming back.
     */
    @Test
    fun `no single opener carries the core`() {
        val core = WisdomBank.latest.curated
        val limit = 0.20
        val arCounts = core.groupingBy { it.ar.trim().split(' ').first() }.eachCount()
        val enCounts = core.groupingBy { it.en.trim().split(' ').first().lowercase() }.eachCount()
        val arTop = arCounts.maxByOrNull { it.value }!!
        val enTop = enCounts.maxByOrNull { it.value }!!
        val arShare = arTop.value.toDouble() / core.size
        val enShare = enTop.value.toDouble() / core.size
        println("WISDOM-OPENER-SHARE ar ${arTop.key} ${arTop.value} of ${core.size} at %.1f%%".format(arShare * 100))
        println("WISDOM-OPENER-SHARE en ${enTop.key} ${enTop.value} of ${core.size} at %.1f%%".format(enShare * 100))
        assertTrue("the Arabic opener ${arTop.key} carries %.1f%% of the core".format(arShare * 100), arShare <= limit)
        assertTrue("the English opener ${enTop.key} carries %.1f%% of the core".format(enShare * 100), enShare <= limit)

        val arPair = core.count { it.ar.trim().startsWith("اكتب عن ") }
        val enPair = core.count { it.en.trim().startsWith("Write about ") }
        println("WISDOM-OPENER-PAIR اكتب عن $arPair Write about $enPair")
        assertTrue("the write-about frame carries $arPair lines", arPair.toDouble() / core.size <= 0.10)
        assertTrue("the write-about frame carries $enPair lines", enPair.toDouble() / core.size <= 0.10)
    }
}
