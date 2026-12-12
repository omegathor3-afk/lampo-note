package com.example.monetization

/**
 * Central configuration for LAMPO monetization, ad units, and quotas.
 * All limits and parameters are configurable from this centralized system.
 */
object MonetizationConfig {

    // AI Access & Cost Protection Configuration
    const val AI_DAILY_USAGE_LIMIT: Int = 20
    const val AI_ACCESS_DURATION_HOURS: Long = 24L
    const val AI_REWARDED_ADS_REQUIRED: Int = 2

    // 24-Hour Ad Removal Configuration
    const val ADS_REMOVE_DURATION_HOURS: Long = 24L

    // Google AdMob Ad Unit IDs (sourced from AdMobConstants)
    const val BANNER_AD_UNIT_ID: String = AdMobConstants.BANNER_AD_UNIT_ID
    const val REWARDED_AD_UNIT_ID: String = AdMobConstants.REWARDED_AD_UNIT_ID

    // The unit actually requested: the production one in a release build, a
    // sample unit in debug, so no test request ever reaches the real account.
    val bannerAdUnitId: String
        get() = AdMobConstants.bannerUnitId

    val rewardedAdUnitId: String
        get() = AdMobConstants.rewardedUnitId

    // In-App Purchase Product Details (Google Play Billing SKU)
    const val SKU_PERMANENT_REMOVE_ADS = "remove_ads_permanently"
    const val PERMANENT_PREMIUM_PRICE = "$2.99"
}
