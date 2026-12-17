/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class RewardedAdLoadStatus {
    IDLE,
    LOADING,
    READY,
    FAILED
}

/**
 * Central monetization manager handling AdMob banner visibility,
 * opt-in rewarded ads, 24-hour ad-free passes, 2-ad AI access unlocks,
 * daily usage quotas, and Google Play verified permanent ad-free purchases.
 */
object MonetizationManager {

    private const val PREFS_NAME = "lampo_monetization_prefs"
    private const val KEY_ADS_DISABLED_UNTIL = "key_ads_disabled_until"
    private const val KEY_AI_ACCESS_UNTIL = "key_ai_access_until"
    private const val KEY_AI_ADS_COMPLETED = "key_ai_ads_completed"
    private const val KEY_AI_USAGE_TODAY = "key_ai_usage_today"
    private const val KEY_AI_USAGE_DATE = "key_ai_usage_date"

    private lateinit var prefs: SharedPreferences
    private lateinit var appContext: Context

    private val _state = MutableStateFlow(MonetizationState())
    val state: StateFlow<MonetizationState> = _state.asStateFlow()

    private val _rewardedAdStatus = MutableStateFlow(RewardedAdLoadStatus.IDLE)
    val rewardedAdStatus: StateFlow<RewardedAdLoadStatus> = _rewardedAdStatus.asStateFlow()

    private val _rewardedAdError = MutableStateFlow<String?>(null)
    val rewardedAdError: StateFlow<String?> = _rewardedAdError.asStateFlow()

    private var loadedRewardedAd: RewardedAd? = null
    private var isAdLoading = false
    private val mainHandler = Handler(Looper.getMainLooper())

    fun init(context: Context) {
        appContext = context.applicationContext
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Initialize Google Play Billing
        BillingManager.init(appContext)

        // Initialize Google Mobile Ads SDK & Banner Ad Display Manager
        try {
            BannerAdDisplayManager.initialize(appContext)
            MobileAds.initialize(appContext) {
                // Preload initial rewarded ad if not already ad-free
                if (!_state.value.isAdFree) {
                    loadRewardedAd()
                }
            }
        } catch (e: Exception) {
            // Graceful fallback if Mobile Ads fails to initialize
        }

        restoreAndRefreshState()
    }

    /**
     * UMP (User Messaging Platform) GDPR Consent flow.
     * Requests consent information update and displays consent form if required.
     */
    fun requestConsentAndInitialize(activity: Activity) {
        try {
            val params = com.google.android.ump.ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()

            val consentInformation = com.google.android.ump.UserMessagingPlatform.getConsentInformation(activity)
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    com.google.android.ump.UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (consentInformation.canRequestAds() && !_state.value.isAdFree) {
                            loadRewardedAd()
                        }
                    }
                },
                { requestConsentError ->
                    // Fallback to loading ad if consent request fails
                    if (!_state.value.isAdFree) {
                        loadRewardedAd()
                    }
                }
            )
        } catch (e: Exception) {
            if (!_state.value.isAdFree) {
                loadRewardedAd()
            }
        }
    }

    /**
     * Re-opens the privacy options form for GDPR compliance from Settings.
     */
    fun showPrivacyOptionsForm(activity: Activity) {
        try {
            com.google.android.ump.UserMessagingPlatform.showPrivacyOptionsForm(activity) {
                // Privacy choices updated
            }
        } catch (e: Exception) {
            // Ignored
        }
    }

    /**
     * Reads saved timestamps and values, accounts for day rollovers,
     * and updates the StateFlow.
     */
    fun restoreAndRefreshState() {
        if (!::prefs.isInitialized) return

        val isPermanentPremium = ::appContext.isInitialized && BillingManager.isPermanentlyAdFree.value
        val adsDisabledUntil = prefs.getLong(KEY_ADS_DISABLED_UNTIL, 0L)
        val aiAccessUntil = prefs.getLong(KEY_AI_ACCESS_UNTIL, 0L)
        var aiAdsCompleted = prefs.getInt(KEY_AI_ADS_COMPLETED, 0)
        var aiUsageToday = prefs.getInt(KEY_AI_USAGE_TODAY, 0)
        val savedUsageDate = prefs.getString(KEY_AI_USAGE_DATE, "") ?: ""

        val todayStr = getTodayDateString()
        if (savedUsageDate != todayStr) {
            // New calendar day: Reset daily usage count for API cost protection
            aiUsageToday = 0
            prefs.edit()
                .putInt(KEY_AI_USAGE_TODAY, 0)
                .putString(KEY_AI_USAGE_DATE, todayStr)
                .apply()
        }

        // If AI access has expired and ads completed was left in progress for older session
        val now = System.currentTimeMillis()
        if (now >= aiAccessUntil && aiAdsCompleted >= MonetizationConfig.AI_REWARDED_ADS_REQUIRED) {
            aiAdsCompleted = 0
            prefs.edit().putInt(KEY_AI_ADS_COMPLETED, 0).apply()
        }

        _state.value = MonetizationState(
            isPermanentPremium = isPermanentPremium,
            adsDisabledUntil = adsDisabledUntil,
            aiAccessUntil = aiAccessUntil,
            aiAdsCompleted = aiAdsCompleted,
            aiAdsRequired = MonetizationConfig.AI_REWARDED_ADS_REQUIRED,
            aiRequestsUsedToday = aiUsageToday,
            aiDailyLimit = MonetizationConfig.AI_DAILY_USAGE_LIMIT,
            lastAiUsageDate = todayStr
        )
    }

    /**
     * Preloads a Rewarded Ad using AdMobConstants.REWARDED_AD_UNIT_ID.
     */
    fun loadRewardedAd(
        onReady: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ) {
        if (loadedRewardedAd != null) {
            _rewardedAdStatus.value = RewardedAdLoadStatus.READY
            _rewardedAdError.value = null
            onReady?.let { mainHandler.post(it) }
            return
        }
        if (!::appContext.isInitialized) {
            val msg = "Ad service is still initializing. Please try again."
            _rewardedAdStatus.value = RewardedAdLoadStatus.FAILED
            _rewardedAdError.value = msg
            onError?.let { mainHandler.post { it(msg) } }
            return
        }
        if (isAdLoading) return
        isAdLoading = true
        _rewardedAdStatus.value = RewardedAdLoadStatus.LOADING
        _rewardedAdError.value = null

        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                AdMobConstants.rewardedUnitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isAdLoading = false
                        loadedRewardedAd = ad
                        _rewardedAdStatus.value = RewardedAdLoadStatus.READY
                        _rewardedAdError.value = null
                        onReady?.let { mainHandler.post(it) }
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        isAdLoading = false
                        loadedRewardedAd = null
                        val friendlyMsg = "Unable to load rewarded ad right now (${loadAdError.message})."
                        _rewardedAdStatus.value = RewardedAdLoadStatus.FAILED
                        _rewardedAdError.value = friendlyMsg
                        onError?.let { mainHandler.post { it(friendlyMsg) } }
                    }
                }
            )
        } catch (e: Exception) {
            isAdLoading = false
            loadedRewardedAd = null
            val friendlyMsg = "Unable to load rewarded ad right now."
            _rewardedAdStatus.value = RewardedAdLoadStatus.FAILED
            _rewardedAdError.value = friendlyMsg
            onError?.let { mainHandler.post { it(friendlyMsg) } }
        }
    }

    val isRewardedAdReady: Boolean
        get() = loadedRewardedAd != null

    /**
     * Shows a rewarded ad to the user.
     * Rewards are granted strictly inside OnUserEarnedRewardListener.onUserEarnedReward.
     */
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onAdFailedToShow: (String) -> Unit
    ) {
        val currentAd = loadedRewardedAd
        if (currentAd == null) {
            _rewardedAdStatus.value = RewardedAdLoadStatus.FAILED
            _rewardedAdError.value = "Rewarded ad isn't ready yet. Tap Retry to load another ad."
            loadRewardedAd()
            onAdFailedToShow("Rewarded ad isn't ready yet. Tap Retry to load another ad.")
            return
        }

        var rewardGranted = false

        currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadedRewardedAd = null
                _rewardedAdStatus.value = RewardedAdLoadStatus.IDLE
                // Preload next ad immediately for subsequent offers
                loadRewardedAd()

                if (!rewardGranted) {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadedRewardedAd = null
                _rewardedAdStatus.value = RewardedAdLoadStatus.FAILED
                _rewardedAdError.value = "Couldn't display the ad (${adError.message}). Please tap Retry."
                loadRewardedAd()
                onAdFailedToShow("Couldn't display the ad. Please tap Retry.")
            }

            override fun onAdShowedFullScreenContent() {
                // Ad displayed
            }
        }

        currentAd.show(
            activity,
            OnUserEarnedRewardListener { _ ->
                // Grant reward strictly inside onUserEarnedReward
                rewardGranted = true
                onRewardEarned()
            }
        )
    }

    /**
     * Activates 24-hour ad removal upon successful rewarded ad completion.
     */
    fun rewardAdsDisabled24Hours() {
        val expiration = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(MonetizationConfig.ADS_REMOVE_DURATION_HOURS)
        prefs.edit().putLong(KEY_ADS_DISABLED_UNTIL, expiration).apply()
        restoreAndRefreshState()
    }

    /**
     * Records a rewarded ad view toward the 2-ad AI unlock requirement.
     * Persists intermediate progress (e.g. 1/2) so an ad failure on the 2nd ad
     * does not lose the user's first earned ad.
     */
    fun recordAiRewardedAdStep(
        onAiFullyUnlocked: () -> Unit,
        onStepCompleted: (completed: Int, required: Int) -> Unit
    ) {
        val currentCompleted = _state.value.aiAdsCompleted
        val newCompleted = currentCompleted + 1

        if (newCompleted >= MonetizationConfig.AI_REWARDED_ADS_REQUIRED) {
            // Both ads successfully completed: Unlock AI for 24 hours
            val expiration = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(MonetizationConfig.AI_ACCESS_DURATION_HOURS)
            prefs.edit()
                .putLong(KEY_AI_ACCESS_UNTIL, expiration)
                .putInt(KEY_AI_ADS_COMPLETED, 0)
                .apply()
            restoreAndRefreshState()
            onAiFullyUnlocked()
        } else {
            // First ad completed: save 1 of 2 progress
            prefs.edit().putInt(KEY_AI_ADS_COMPLETED, newCompleted).apply()
            restoreAndRefreshState()
            onStepCompleted(newCompleted, MonetizationConfig.AI_REWARDED_ADS_REQUIRED)
        }
    }

    /**
     * Checks whether AI can be used, and consumes 1 request from today's allowance.
     * Returns true if request is permitted and consumed, false if quota reached or access inactive.
     */
    fun consumeAiUsage(): Boolean {
        restoreAndRefreshState()
        val currentState = _state.value
        if (!currentState.isAiAccessActive) {
            return false
        }
        if (currentState.remainingAiRequestsToday <= 0) {
            return false
        }

        val newUsage = currentState.aiRequestsUsedToday + 1
        prefs.edit()
            .putInt(KEY_AI_USAGE_TODAY, newUsage)
            .putString(KEY_AI_USAGE_DATE, getTodayDateString())
            .apply()
        restoreAndRefreshState()
        return true
    }

    /**
     * Launches Google Play In-App Purchase flow for permanent ad removal.
     * NEVER grants permanent premium locally; entitlement is only updated once
     * BillingManager confirms a verified and acknowledged PURCHASED state.
     */
    fun purchasePermanentAdRemoval(
        activity: Activity? = null,
        onFlowLaunched: (() -> Unit)? = null,
        onUnavailable: ((String) -> Unit)? = null
    ) {
        if (activity == null) {
            onUnavailable?.invoke("Purchases are only available in the Google Play version.")
            return
        }
        val launched = BillingManager.launchPurchaseFlow(activity)
        if (launched) {
            onFlowLaunched?.invoke()
        } else {
            onUnavailable?.invoke("Purchases are only available in the Google Play version.")
        }
    }

    /**
     * Restores real verified purchases from Google Play only.
     */
    fun restorePurchases(onResult: (restored: Boolean, message: String) -> Unit) {
        BillingManager.restorePurchases { restored, billingUnavailable ->
            restoreAndRefreshState()
            val message = when {
                billingUnavailable -> "Purchases are only available in the Google Play version."
                restored -> "Purchases restored: Permanent Ad-Free is active."
                else -> "No previous purchases found on Google Play."
            }
            onResult(restored, message)
        }
    }

    /**
     * Resets or debugs temporary rewards (helpful for testing expiration transitions).
     */
    fun debugResetAll() {
        prefs.edit().clear().apply()
        restoreAndRefreshState()
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
