package com.example.monetization

import android.content.Context
import com.example.encourage.Rewards

/**
 * The one place that answers "is this open right now".
 *
 * Two things can open the same door: a pass bought with a rewarded ad, which
 * MonetizationManager keeps, and a pass granted by an achievement, which the
 * reward ledger keeps. Both flavors ask this object, so the play build and the
 * foss build can never disagree about whether a door is open.
 */
object AdFreeGate {

    /** The rule on its own, so it can be tested without an Android runtime. */
    fun decideAdFree(adFreeFromMonetization: Boolean, adFreeUntil: Long, now: Long): Boolean =
        adFreeFromMonetization || adFreeUntil > now

    fun decideAi(aiFromMonetization: Boolean, aiUntil: Long, now: Long): Boolean =
        aiFromMonetization || aiUntil > now

    fun isAdFree(context: Context, adFreeFromMonetization: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        decideAdFree(adFreeFromMonetization, Rewards.read(context).adFreeUntil, now)

    fun isAiOpen(context: Context, aiFromMonetization: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        decideAi(aiFromMonetization, Rewards.read(context).aiUntil, now)
}
