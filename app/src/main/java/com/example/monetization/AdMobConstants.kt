package com.example.monetization

/**
 * Centralized Google AdMob identifiers.
 * Currently configured with Google's official TEST IDs for safe development and testing.
 * Replace all three values here (and update APPLICATION_ID in AndroidManifest.xml) before release.
 */
object AdMobConstants {
    // The three ids below are Google's official test ids. They are what ships
    // until the ids in the AdMob console are confirmed against this account;
    // swapping them is the single change needed to go live, and the app id must
    // be swapped in app/src/play/AndroidManifest.xml at the same time.
    const val ADMOB_APP_ID: String = TEST_APP_ID
    const val BANNER_AD_UNIT_ID: String = TEST_BANNER_AD_UNIT_ID
    const val REWARDED_AD_UNIT_ID: String = TEST_REWARDED_AD_UNIT_ID

    // Real account (ca-app-pub-9364958832360252), kept for the swap.
    const val REAL_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val REAL_BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REAL_REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    const val TEST_APP_ID: String = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/5224354917"

    /** In-memory only: set by a launch extra from dev tooling, never persisted. */
    @Volatile
    var testAds: Boolean = false

    val rewardedUnitId: String
        get() = if (testAds) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID
}
