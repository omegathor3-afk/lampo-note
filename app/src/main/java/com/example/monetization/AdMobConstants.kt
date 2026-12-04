package com.example.monetization

/**
 * Centralized Google AdMob identifiers for account ca-app-pub-9364958832360252.
 *
 * Shipped builds request live inventory so ads can earn. The launch extra
 * `lampo_test_ads` flips [testAds] so the screenshot harness and manual checks
 * request Google's official test units instead of touching live inventory.
 */
object AdMobConstants {
    const val ADMOB_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    // Same three values, named, for anything that wants the live ids explicitly.
    const val REAL_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val REAL_BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REAL_REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    const val TEST_APP_ID: String = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID: String = "ca-app-pub-3940256099942544/5224354917"

    /** In-memory only: set by a launch extra from dev tooling, never persisted. */
    @Volatile
    var testAds: Boolean = false

    val bannerUnitId: String
        get() = if (testAds) TEST_BANNER_AD_UNIT_ID else BANNER_AD_UNIT_ID

    val rewardedUnitId: String
        get() = if (testAds) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID
}
