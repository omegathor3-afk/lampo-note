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

    fun isAdFree(context: Context, adFreeFromMonetization: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        adFreeFromMonetization || Rewards.remaining(Rewards.read(context).adFreeUntil, now) > 0L

    fun isAiOpen(context: Context, aiFromMonetization: Boolean, now: Long = System.currentTimeMillis()): Boolean =
        aiFromMonetization || Rewards.remaining(Rewards.read(context).aiUntil, now) > 0L
}
