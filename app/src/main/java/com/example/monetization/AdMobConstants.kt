package com.example.monetization

/** Production identifiers only. No intent extra or runtime override can change them. */
object AdMobConstants {
    const val ADMOB_APP_ID = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-9364958832360252/3002402897"
    const val REAL_APP_ID = ADMOB_APP_ID
    const val REAL_BANNER_AD_UNIT_ID = BANNER_AD_UNIT_ID
    const val REAL_REWARDED_AD_UNIT_ID = REWARDED_AD_UNIT_ID
    /**
     * What the app asks for at runtime.
     *
     * A debug build must never ask for a production unit: every test request from
     * an emulator or a dev phone is counted against the account as invalid
     * traffic, and enough of it gets the whole account limited or disabled, which
     * takes the real app's ads down with it. Google's own sample units are used
     * instead, and they serve test creatives by design.
     */
    val bannerUnitId: String
        get() = if (com.example.BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else BANNER_AD_UNIT_ID

    val rewardedUnitId: String
        get() = if (com.example.BuildConfig.DEBUG) TEST_REWARDED_AD_UNIT_ID else REWARDED_AD_UNIT_ID

    /** Google's sample units, published for exactly this purpose. */
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
}
