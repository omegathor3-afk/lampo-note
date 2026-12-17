/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import com.lampo.note.ui.AppStrings

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

/**
 * Opt-in dialog for a premium item. The user chooses: Watch a short ad, or No thanks.
 * The reward is granted only after the ad reports a reward. Nothing core is blocked.
 */
@Composable
fun PremiumUnlockDialog(
    feature: PremiumFeature,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = LocalAppLanguage.current == AppLanguage.ARABIC
    val appTheme = LocalAppTheme.current
    val adStatus by MonetizationManager.rewardedAdStatus.collectAsState()
    val activity = LocalAppActivity.current ?: context.findActivity()
    var message by remember { mutableStateOf<String?>(null) }
    val title = if (isArabic) feature.titleAr else feature.titleEn

    if (!PremiumGate.isAdBuild) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = appTheme.cardColor,
            title = { Text(title, fontWeight = FontWeight.Bold, color = appTheme.textPrimaryColor, fontSize = 16.sp) },
            text = {
                Text(
                    AppStrings.premiumFreeInAdBuild(),
                    color = appTheme.textPrimaryColor, fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss, modifier = Modifier.testTag("premium_ok")) {
                    Text(AppStrings.ok())
                }
            }
        )
        return
    }

    LaunchedEffect(Unit) {
        if (!MonetizationManager.isRewardedAdReady && adStatus != RewardedAdLoadStatus.LOADING) {
            MonetizationManager.loadRewardedAd()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.cardColor,
        title = {
            Text(
                AppStrings.unlockTitle(title = "$title"),
                fontWeight = FontWeight.Bold, color = appTheme.textPrimaryColor, fontSize = 16.sp
            )
        },
        text = {
            Column {
                Text(
                    AppStrings.watchAdToUnlock(hours = "${PremiumGate.UNLOCK_HOURS}"),
                    color = appTheme.textPrimaryColor, fontSize = 13.sp
                )
                val status = message
                    ?: when (adStatus) {
                        RewardedAdLoadStatus.LOADING -> AppStrings.loadingAd()
                        RewardedAdLoadStatus.FAILED -> AppStrings.adLoadFailed()
                        else -> null
                    }
                if (status != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(status, color = appTheme.textPrimaryColor.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.testTag("premium_status"))
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("premium_watch"),
                onClick = {
                    val act = activity
                    if (act == null) {
                        message = AppStrings.adShowFailed()
                        return@TextButton
                    }
                    if (!MonetizationManager.isRewardedAdReady) {
                        MonetizationManager.loadRewardedAd()
                        message = AppStrings.adNotReady()
                        return@TextButton
                    }
                    MonetizationManager.showRewardedAd(
                        activity = act,
                        onRewardEarned = {
                            PremiumGate.grant(context, feature)
                            Toast.makeText(
                                context,
                                AppStrings.unlockedForHours(hours = "${PremiumGate.UNLOCK_HOURS}"),
                                Toast.LENGTH_LONG
                            ).show()
                            onUnlocked()
                        },
                        onDismissedWithoutReward = {
                            message = AppStrings.adNotFinishedNothing()
                        },
                        onAdFailedToShow = { message = it }
                    )
                }
            ) { Text(AppStrings.watchAnAd()) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("premium_no_thanks")) {
                Text(AppStrings.noThanks())
            }
        }
    )
}
