/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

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
    adUnitId: String = AdMobConstants.bannerUnitId
) {
    BannerAdDisplayManager.BannerAdView(
        modifier = modifier,
        adSize = adSize,
        adUnitId = adUnitId
    )
}
