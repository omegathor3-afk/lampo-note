/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class RewardedAdLoadStatus { IDLE, LOADING, READY, FAILED }

/**
 * FOSS build: no ads, no purchases, no tracking. The app behaves as the fully
 * unlocked, ad free version.
 */
object MonetizationManager {
    private val _state = MutableStateFlow(
        MonetizationState(isPermanentPremium = true, aiAccessUntil = Long.MAX_VALUE, aiDailyLimit = Int.MAX_VALUE)
    )
    val state: StateFlow<MonetizationState> = _state.asStateFlow()

    val rewardedAdStatus: StateFlow<RewardedAdLoadStatus> = MutableStateFlow(RewardedAdLoadStatus.IDLE).asStateFlow()
    val rewardedAdError: StateFlow<String?> = MutableStateFlow<String?>(null).asStateFlow()
    val isRewardedAdReady: Boolean get() = false

    fun init(context: Context) {}
    fun requestConsentAndInitialize(activity: Activity) {}
    fun showPrivacyOptionsForm(activity: Activity) {}
    fun restoreAndRefreshState() {}
    fun loadRewardedAd(onReady: (() -> Unit)? = null, onError: ((String) -> Unit)? = null) { onReady?.invoke() }
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onAdFailedToShow: (String) -> Unit
    ) { onRewardEarned() }
    fun rewardAdsDisabled24Hours() {}
    fun recordAiRewardedAdStep(
        onAiFullyUnlocked: () -> Unit,
        onStepCompleted: (completed: Int, required: Int) -> Unit
    ) { onAiFullyUnlocked() }
    fun consumeAiUsage(): Boolean = true
    fun purchasePermanentAdRemoval(
        activity: Activity? = null,
        onFlowLaunched: (() -> Unit)? = null,
        onUnavailable: ((String) -> Unit)? = null
    ) { onUnavailable?.invoke("This build is free and has no ads.") }
    fun restorePurchases(onResult: (restored: Boolean, message: String) -> Unit) {
        onResult(true, "This build is free and has no ads.")
    }
    fun debugResetAll() {}
}
