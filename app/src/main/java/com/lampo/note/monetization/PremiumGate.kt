/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.content.Context
import com.lampo.note.BuildConfig
import java.util.concurrent.TimeUnit

/** Premium items that the ad-supported build unlocks for free through an opt-in rewarded ad. */
enum class PremiumFeature(
    val id: String,
    val titleEn: String,
    val titleAr: String
) {
    VIDEO_EXPORT("video_export", "MP4 video export", "تصدير فيديو MP4"),
    PAPER_THEMES("paper_themes", "Premium paper themes", "ثيمات الورق المميزة"),
    STICKER_PACKS("sticker_packs", "Sticker packs", "حزم الملصقات"),
    PLAYLISTS("playlists", "Music playlists", "قوائم الموسيقى")
}

/**
 * Premium gate. Core note taking is never gated.
 * - play (ad-supported) build: each feature unlocks for 24 hours after the user opts in
 *   and finishes a rewarded ad, or permanently for a user who bought ad removal.
 * - foss (no ads) build: premium items stay locked until a supporter edition exists.
 */
object PremiumGate {
    const val UNLOCK_HOURS: Long = 24L
    private const val PREFS = "lampo_premium"

    val isAdBuild: Boolean get() = BuildConfig.FLAVOR == "play"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isUnlocked(context: Context, feature: PremiumFeature): Boolean {
        if (!isAdBuild) return false
        if (MonetizationManager.state.value.isPermanentPremium) return true
        return remainingMillis(context, feature) > 0L
    }

    fun remainingMillis(context: Context, feature: PremiumFeature): Long {
        val diff = prefs(context).getLong("until_" + feature.id, 0L) - System.currentTimeMillis()
        return if (diff > 0L) diff else 0L
    }

    /** Called only from the rewarded-ad reward callback. */
    fun grant(context: Context, feature: PremiumFeature) {
        val until = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(UNLOCK_HOURS)
        prefs(context).edit().putLong("until_" + feature.id, until).apply()
    }
}
