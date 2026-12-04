package com.example.monetization

import com.example.BuildConfig

/**
 * Centralized Google AdMob identifiers.
 *
 * Debug builds get Google's official test ids; release builds get the live ids for
 * account ca-app-pub-9364958832360252. Both are injected per build type in
 * app/build.gradle.kts, and the APPLICATION_ID in the play manifest comes from the
 * same place, so the app id and the unit ids always belong to the same account.
 */
object AdMobConstants {
    const val TEST_APP_ID: String = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/5224354917"

    const val REAL_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val REAL_BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REAL_REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    val ADMOB_APP_ID: String
        get() = BuildConfig.ADMOB_APP_ID

    val BANNER_AD_UNIT_ID: String
        get() = BuildConfig.BANNER_AD_UNIT_ID

    val REWARDED_AD_UNIT_ID: String
        get() = BuildConfig.REWARDED_AD_UNIT_ID

    /** In-memory only: set by a launch extra from dev tooling, never persisted. */
    @Volatile
    var testAds: Boolean = false

    val rewardedUnitId: String
        get() = if (testAds) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID
}
