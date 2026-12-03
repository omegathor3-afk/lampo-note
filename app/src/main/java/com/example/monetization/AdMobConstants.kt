package com.example.monetization

/**
 * Centralized Google AdMob identifiers.
 * Currently configured with Google's official TEST IDs for safe development and testing.
 * Replace all three values here (and update APPLICATION_ID in AndroidManifest.xml) before release.
 */
object AdMobConstants {
    const val ADMOB_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    const val TEST_REWARDED_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/5224354917"

    /** In-memory only: set by a launch extra from dev tooling, never persisted. */
    @Volatile
    var testAds: Boolean = false

    val rewardedUnitId: String
        get() = if (testAds) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID
}
