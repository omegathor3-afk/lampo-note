/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

/**
 * Opt-in Rewarded Ad unlock dialog for AI features.
 * Clearly explains the 2-ad requirement, daily quota cost protection,
 * handles ad load failures with a friendly message + retry,
 * and allows users to decline gracefully without disturbing their writing.
 */
@Composable
fun AiUnlockDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val monetizationState by MonetizationManager.state.collectAsState()
    val rewardedAdStatus by MonetizationManager.rewardedAdStatus.collectAsState()
    val rewardedAdError by MonetizationManager.rewardedAdError.collectAsState()
    var localAdMessage by remember { mutableStateOf<String?>(null) }
    val activity = LocalAppActivity.current ?: context.findActivity()

    LaunchedEffect(Unit) {
        if (!MonetizationManager.isRewardedAdReady &&
            rewardedAdStatus != RewardedAdLoadStatus.LOADING
        ) {
            MonetizationManager.loadRewardedAd()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.cardColor,
        titleContentColor = appTheme.textPrimaryColor,
        textContentColor = appTheme.textPrimaryColor,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(appTheme.accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = appTheme.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = AppStrings.unlockAiFor24h(currentLang),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = appTheme.textPrimaryColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cdClose(),
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = AppStrings.aiAccessExplanation(currentLang, monetizationState.aiDailyLimit),
                    fontSize = 12.5.sp,
                    color = appTheme.textMutedColor,
                    lineHeight = 17.sp
                )

                // Cost protection badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = appTheme.backgroundColor.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, appTheme.primaryColor.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = AppStrings.aiDailyLimitInfo(currentLang, monetizationState.aiDailyLimit),
                            fontSize = 11.sp,
                            color = appTheme.textPrimaryColor.copy(alpha = 0.8f)
                        )
                    }
                }

                // 2-Ad Progress Step Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..monetizationState.aiAdsRequired).forEach { stepIndex ->
                        val isDone = monetizationState.aiAdsCompleted >= stepIndex
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDone) appTheme.accentColor.copy(alpha = 0.15f) else appTheme.backgroundColor.copy(alpha = 0.4f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isDone) appTheme.accentColor else appTheme.textMutedColor.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.Check else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isDone) appTheme.accentColor else appTheme.textMutedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = AppStrings.adStep(currentLang, stepIndex, isDone),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDone) appTheme.accentColor else appTheme.textMutedColor
                                )
                            }
                        }
                    }
                }

                Text(
                    text = AppStrings.aiAdProgress(currentLang, monetizationState.aiAdsCompleted, monetizationState.aiAdsRequired),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = appTheme.textPrimaryColor
                )

                // Friendly loading / failure + Retry status
                when {
                    rewardedAdStatus == RewardedAdLoadStatus.LOADING -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = appTheme.accentColor
                            )
                            Text(
                                text = AppStrings.loadingRewarded(currentLang),
                                fontSize = 11.5.sp,
                                color = appTheme.textMutedColor
                            )
                        }
                    }
                    rewardedAdStatus == RewardedAdLoadStatus.FAILED || localAdMessage != null -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.backgroundColor.copy(alpha = 0.65f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = localAdMessage
                                        ?: rewardedAdError
                                        ?: "Rewarded ad couldn't load right now. Please check your connection and retry.",
                                    fontSize = 11.5.sp,
                                    color = appTheme.textPrimaryColor.copy(alpha = 0.9f),
                                    lineHeight = 15.sp
                                )
                                OutlinedButton(
                                    onClick = {
                                        localAdMessage = null
                                        MonetizationManager.loadRewardedAd(
                                            onReady = { localAdMessage = null },
                                            onError = { err -> localAdMessage = err }
                                        )
                                    },
                                    modifier = Modifier.testTag("btn_retry_ai_rewarded_ad"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.retry(currentLang),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = appTheme.accentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val nextStep = monetizationState.aiAdsCompleted + 1
            Button(
                onClick = {
                    if (activity == null) {
                        localAdMessage = AppStrings.adNoContext(currentLang)
                        return@Button
                    }
                    localAdMessage = null
                    MonetizationManager.showRewardedAd(
                        activity = activity,
                        onRewardEarned = {
                            MonetizationManager.recordAiRewardedAdStep(
                                onAiFullyUnlocked = {
                                    Toast.makeText(context, AppStrings.aiUnlockedToast(currentLang), Toast.LENGTH_LONG).show()
                                    onUnlocked()
                                },
                                onStepCompleted = { completed, required ->
                                    Toast.makeText(context, "$completed of $required ads completed! Watch 1 more to unlock AI.", Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        onDismissedWithoutReward = {
                            localAdMessage = AppStrings.adNotFinished(currentLang)
                        },
                        onAdFailedToShow = { msg ->
                            localAdMessage = msg
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("btn_confirm_watch_ai_ad")
            ) {
                Text(
                    text = AppStrings.watchAiAdBtn(currentLang, nextStep, monetizationState.aiAdsRequired),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_dismiss_ai_unlock_dialog")
            ) {
                Text(
                    text = AppStrings.maybeLater(currentLang),
                    fontSize = 12.sp,
                    color = appTheme.textMutedColor
                )
            }
        }
    )
}
