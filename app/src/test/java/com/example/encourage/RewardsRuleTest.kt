package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reward rules as plain Kotlin: no Android runtime, no Robolectric, so this
 * file proves the rules even on a machine where the Robolectric jars cannot be
 * fetched.
 */
class RewardsRuleTest {

    private val t0 = 1_800_000_000_000L
    private val empty = Rewards.State(emptySet(), emptySet(), 0L, 0L, "")

    @Test
    fun `the first note earns once and stays earned after the notes are deleted`() {
        val first = Rewards.decide(empty, Rewards.Counts(notes = 1), t0)
        assertEquals(listOf(Achievement.FIRST_NOTE), first.fresh)

        val emptied = Rewards.decide(first.state, Rewards.Counts(notes = 0), t0 + 1000)
        assertTrue(emptied.fresh.isEmpty())
        val again = Rewards.decide(emptied.state, Rewards.Counts(notes = 1), t0 + 2000)
        assertTrue("re-earning must not happen", again.fresh.isEmpty())
        assertTrue(Achievement.FIRST_NOTE.id in again.state.earned)
    }

    @Test
    fun `the thirty note milestone opens exactly one day of no ads`() {
        val out = Rewards.decide(empty, Rewards.Counts(notes = 30), t0)
        assertTrue(out.fresh.contains(Achievement.THIRTY_NOTES))
        assertEquals(t0 + Rewards.DAY_MILLIS, out.state.adFreeUntil)
        assertEquals(0L, out.state.aiUntil)
    }

    @Test
    fun `a second look at the same milestone does not stretch the window`() {
        val first = Rewards.decide(empty, Rewards.Counts(notes = 30), t0)
        val later = Rewards.decide(first.state, Rewards.Counts(notes = 30), t0 + 3_600_000L)
        assertEquals(first.state.adFreeUntil, later.state.adFreeUntil)
        assertEquals(t0 + Rewards.DAY_MILLIS, later.state.adFreeUntil)
    }

    @Test
    fun `cosmetic milestones never open a timed window`() {
        val out = Rewards.decide(
            empty,
            Rewards.Counts(notes = 5, stickers = 1, focusSessions = 1),
            t0
        )
        assertTrue(out.fresh.contains(Achievement.FIRST_STICKER))
        assertTrue(out.fresh.contains(Achievement.FIRST_FOCUS))
        assertEquals(0L, out.state.adFreeUntil)
        assertEquals(0L, out.state.aiUntil)
    }

    @Test
    fun `seven days opens the assistant and not the ads window`() {
        val out = Rewards.decide(empty, Rewards.Counts(daysWritten = 7), t0)
        assertTrue(out.fresh.contains(Achievement.SEVEN_DAYS))
        assertEquals(t0 + Rewards.DAY_MILLIS, out.state.aiUntil)
        assertEquals(0L, out.state.adFreeUntil)
    }

    @Test
    fun `the closing notice names the prize and the exact way back`() {
        val open = Rewards.decide(empty, Rewards.Counts(notes = 30), t0)
        assertNull(Rewards.closingNotice(open.state, arabic = true))

        val closed = Rewards.decide(open.state, Rewards.Counts(notes = 30), t0 + Rewards.DAY_MILLIS + 1)
        val notice = Rewards.closingNotice(closed.state, arabic = true)
        assertTrue("a notice should exist", notice != null)
        assertTrue(notice!!.contains(Reward.AD_FREE.arabic))
        assertTrue(notice.contains(Reward.AD_FREE.reopen(true)))

        val english = Rewards.closingNotice(closed.state, arabic = false)
        assertTrue(english != null && english.contains(Reward.AD_FREE.name(false)))

        val acknowledged = closed.state.copy(closedPending = "")
        assertNull(Rewards.closingNotice(acknowledged, arabic = true))
    }

    @Test
    fun `the gate rule follows the ledger and the ad pass`() {
        assertFalse(
            com.example.monetization.AdFreeGate.decideAdFree(false, adFreeUntil = 0L, now = t0)
        )
        assertTrue(
            com.example.monetization.AdFreeGate.decideAdFree(false, adFreeUntil = t0 + 1000L, now = t0)
        )
        assertTrue(
            com.example.monetization.AdFreeGate.decideAdFree(true, adFreeUntil = 0L, now = t0)
        )
        assertFalse(
            com.example.monetization.AdFreeGate.decideAdFree(false, adFreeUntil = t0, now = t0)
        )
    }
}
