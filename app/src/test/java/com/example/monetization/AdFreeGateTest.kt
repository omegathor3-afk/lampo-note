package com.example.monetization

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.encourage.Rewards
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The gate is shared by both flavors, so this test runs in both: the play build
 * must hide the banner for an achievement pass, and the foss build must compile
 * against the same answer rather than its own copy of the rule.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdFreeGateTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val t0 = 1_800_000_000_000L

    @Before
    fun clean() {
        context.getSharedPreferences(Rewards.PREFS, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun `an achievement pass opens the gate with nothing from monetization`() {
        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0)
        assertTrue(AdFreeGate.isAdFree(context, adFreeFromMonetization = false, now = t0 + 1000L))
    }

    @Test
    fun `a monetization pass opens the gate with nothing from the ledger`() {
        assertTrue(AdFreeGate.isAdFree(context, adFreeFromMonetization = true, now = t0))
        assertTrue(AdFreeGate.isAiOpen(context, aiFromMonetization = true, now = t0))
    }

    @Test
    fun `a closed window leaves the gate shut`() {
        Rewards.evaluate(context, Rewards.Counts(notes = 30), now = t0)
        assertFalse(
            AdFreeGate.isAdFree(context, adFreeFromMonetization = false, now = t0 + Rewards.DAY_MILLIS + 1)
        )
    }

    @Test
    fun `the assistant gate is separate from the ads gate`() {
        Rewards.evaluate(context, Rewards.Counts(daysWritten = 7), now = t0)
        assertTrue(AdFreeGate.isAiOpen(context, aiFromMonetization = false, now = t0 + 1000L))
        assertFalse(AdFreeGate.isAdFree(context, adFreeFromMonetization = false, now = t0 + 1000L))
    }
}
