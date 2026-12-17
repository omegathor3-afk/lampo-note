/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

/** Production identifiers only. No intent extra or runtime override can change them. */
object AdMobConstants {
    const val ADMOB_APP_ID = "ca-app-pub-9364958832360252~7356580871"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-9364958832360252/8174179383"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-9364958832360252/3002402897"
    const val REAL_APP_ID = ADMOB_APP_ID
    const val REAL_BANNER_AD_UNIT_ID = BANNER_AD_UNIT_ID
    const val REAL_REWARDED_AD_UNIT_ID = REWARDED_AD_UNIT_ID
    val bannerUnitId: String get() = BANNER_AD_UNIT_ID
    val rewardedUnitId: String get() = REWARDED_AD_UNIT_ID
}
