package com.example.monetization

import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Immutable state representation of user monetization, ad-free status,
 * and AI usage quotas.
 */
data class MonetizationState(
    val isPermanentPremium: Boolean = false,
    val adsDisabledUntil: Long = 0L,
    val aiAccessUntil: Long = 0L,
    val aiAdsCompleted: Int = 0,
    val aiAdsRequired: Int = MonetizationConfig.AI_REWARDED_ADS_REQUIRED,
    val aiRequestsUsedToday: Int = 0,
    val aiDailyLimit: Int = MonetizationConfig.AI_DAILY_USAGE_LIMIT,
    val lastAiUsageDate: String = ""
) {
    /**
     * User has active ad-free experience if permanent premium was purchased
     * or the 24-hour rewarded ad pass has not expired yet.
     */
    val isAdFree: Boolean
        get() = isPermanentPremium || System.currentTimeMillis() < adsDisabledUntil

    /**
     * True if the 24-hour AI access reward is currently active.
     */
    val isAiAccessActive: Boolean
        get() = System.currentTimeMillis() < aiAccessUntil

    /**
     * Remaining milliseconds for 24-hour ad-free pass (0 if expired or not active).
     */
    val remainingAdFreeMillis: Long
        get() {
            val diff = adsDisabledUntil - System.currentTimeMillis()
            return if (diff > 0) diff else 0L
        }

    /**
     * Remaining milliseconds for 24-hour AI access (0 if expired or not active).
     */
    val remainingAiAccessMillis: Long
        get() {
            val diff = aiAccessUntil - System.currentTimeMillis()
            return if (diff > 0) diff else 0L
        }

    /**
     * Remaining AI requests for today within the daily cost protection limit.
     */
    val remainingAiRequestsToday: Int
        get() {
            val remaining = aiDailyLimit - aiRequestsUsedToday
            return if (remaining > 0) remaining else 0
        }

    /**
     * User can execute an AI generation request if access is active and daily quota remains.
     */
    val canUseAi: Boolean
        get() = isAiAccessActive && remainingAiRequestsToday > 0

    /**
     * Human-readable formatted time string (e.g. "23h 45m" or "45m").
     */
    /**
     * The time left, in the digits the app writes its numbers in.
     *
     * The default locale here is Arabic, and formatting with it printed the
     * number as ٢٣h ٥٩m: Arabic digits with Latin letters. Arabic reads the
     * units as words.
     */
    fun formatRemainingTime(millis: Long, arabic: Boolean = false): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        if (arabic) {
            val h = com.example.ui.i18n.Digits.ar(hours.toInt())
            val m = com.example.ui.i18n.Digits.ar(minutes.toInt())
            return when {
                hours > 0 && minutes > 0 -> "$h ساعة $m دقيقة"
                hours > 0 -> "$h ساعة"
                else -> "$m دقيقة"
            }
        }
        if (millis <= 0) return "0m"
        return when {
            hours > 0 -> String.format(Locale.US, "%dh %02dm", hours, minutes)
            else -> String.format(Locale.US, "%dm", minutes)
        }
    }
}
