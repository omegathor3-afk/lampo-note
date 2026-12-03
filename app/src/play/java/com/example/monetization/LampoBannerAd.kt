package com.example.monetization

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.ads.AdSize

/**
 * Standard, unobtrusive AdMob Banner container for secondary screens (e.g. Home Screen).
 * Powered by BannerAdDisplayManager for complete lifecycle management, error handling,
 * and ad-free privilege checking.
 */
@Composable
fun LampoBannerAd(
    modifier: Modifier = Modifier,
    adSize: AdSize? = null,
    adUnitId: String = AdMobConstants.BANNER_AD_UNIT_ID
) {
    BannerAdDisplayManager.BannerAdView(
        modifier = modifier,
        adSize = adSize,
        adUnitId = adUnitId
    )
}
