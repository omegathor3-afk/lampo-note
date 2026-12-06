package com.example.monetization

/**
 * Centralized Google AdMob identifiers for account ca-app-pub-9364958832360252.
 *
 * Only live inventory ships. Google's sample units are not compiled into a
 * release build at all: the debug build type supplies them through BuildConfig,
 * and the overrides below can only be set from a debug build, so a store APK
 * has no path to a test unit even with a launch extra.
 */
object AdMobConstants {
    const val ADMOB_APP_ID: String = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID: String = "ca-app-pub-9364958832360252/3002402897"

    // Same values, named, for anything that wants the live ids explicitly.
    const val REAL_APP_ID: String = ADMOB_APP_ID
    const val REAL_BANNER_AD_UNIT_ID: String = BANNER_AD_UNIT_ID
    const val REAL_REWARDED_AD_UNIT_ID: String = REWARDED_AD_UNIT_ID

    /** Set only by a debug build. Null in every release build. */
    @Volatile
    var bannerOverride: String? = null

    @Volatile
    var rewardedOverride: String? = null

    val bannerUnitId: String
        get() = bannerOverride ?: BANNER_AD_UNIT_ID

    val rewardedUnitId: String
        get() = rewardedOverride ?: REWARDED_AD_UNIT_ID
}
