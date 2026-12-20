package com.lampo.note.encourage

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SparkRuleTest {

    private val today = "2026-12-20"

    @Test fun nineWordsIsNotEnough() {
        assertFalse(SparkRule.shouldUnlock(9, "", today))
    }

    @Test fun tenWordsUnlocks() {
        assertTrue(SparkRule.shouldUnlock(10, "", today))
    }

    @Test fun moreThanTenStillUnlocks() {
        assertTrue(SparkRule.shouldUnlock(61, "", today))
    }

    @Test fun oncePerDayOnly() {
        assertFalse(SparkRule.shouldUnlock(50, today, today))
    }

    @Test fun newDayUnlocksAgain() {
        assertTrue(SparkRule.shouldUnlock(12, "2026-12-19", today))
    }
}
