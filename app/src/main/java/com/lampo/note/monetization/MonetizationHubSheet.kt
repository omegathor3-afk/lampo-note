/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonetizationHubSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val monetizationState by MonetizationManager.state.collectAsState()
    val rewardedAdStatus by MonetizationManager.rewardedAdStatus.collectAsState()
    val rewardedAdError by MonetizationManager.rewardedAdError.collectAsState()
    val billingState by BillingManager.billingState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var adStatusMessage by remember { mutableStateOf<String?>(null) }
    var purchaseStatusMessage by remember { mutableStateOf<String?>(null) }

    val activity = LocalAppActivity.current ?: context.findActivity()

    LaunchedEffect(Unit) {
        if (!monetizationState.isAdFree &&
            !MonetizationManager.isRewardedAdReady &&
            rewardedAdStatus != RewardedAdLoadStatus.LOADING
        ) {
            MonetizationManager.loadRewardedAd()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.cardColor,
        contentColor = appTheme.textPrimaryColor,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(appTheme.textMutedColor.copy(alpha = 0.3f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(appTheme.primaryColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.monetizationTitle(currentLang),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = appTheme.textPrimaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.hubTitle(currentLang),
                            fontSize = 11.sp,
                            color = appTheme.textMutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_monetization_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cdClose(),
                        tint = appTheme.textMutedColor
                    )
                }
            }

            // Philosophy Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = appTheme.backgroundColor.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = appTheme.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = AppStrings.monetizationSubtitle(currentLang),
                        fontSize = 12.sp,
                        color = appTheme.textPrimaryColor.copy(alpha = 0.85f),
                        lineHeight = 16.sp
                    )
                }
            }

            // CURRENT STATUS SUMMARY CARDS
            Text(
                text = AppStrings.activePassesHeader(currentLang),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = appTheme.accentColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Ad-Free Status Box
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (monetizationState.isAdFree) appTheme.primaryColor.copy(alpha = 0.12f) else appTheme.backgroundColor.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (monetizationState.isAdFree) appTheme.primaryColor.copy(alpha = 0.4f) else appTheme.textMutedColor.copy(alpha = 0.2f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (monetizationState.isAdFree) Icons.Default.CheckCircle else Icons.Default.Block,
                                contentDescription = null,
                                tint = if (monetizationState.isAdFree) appTheme.primaryColor else appTheme.textMutedColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = AppStrings.adFreeStatus(currentLang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = appTheme.textPrimaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = when {
                                monetizationState.isPermanentPremium -> AppStrings.permanentAdFreeActive(currentLang)
                                monetizationState.isAdFree -> AppStrings.timeLeft(currentLang, monetizationState.formatRemainingTime(monetizationState.remainingAdFreeMillis))
                                else -> AppStrings.standardFree(currentLang)
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (monetizationState.isAdFree) appTheme.primaryColor else appTheme.textMutedColor
                        )
                    }
                }

                // AI Access Status Box
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (monetizationState.isAiAccessActive) appTheme.accentColor.copy(alpha = 0.12f) else appTheme.backgroundColor.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (monetizationState.isAiAccessActive) appTheme.accentColor.copy(alpha = 0.4f) else appTheme.textMutedColor.copy(alpha = 0.2f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (monetizationState.isAiAccessActive) appTheme.accentColor else appTheme.textMutedColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = AppStrings.aiCoWriter(currentLang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = appTheme.textPrimaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (monetizationState.isAiAccessActive) {
                                AppStrings.aiLeftToday(currentLang, monetizationState.remainingAiRequestsToday, monetizationState.aiDailyLimit)
                            } else {
                                AppStrings.inactive(currentLang)
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (monetizationState.isAiAccessActive) appTheme.accentColor else appTheme.textMutedColor
                        )
                        if (monetizationState.isAiAccessActive) {
                            Text(
                                text = AppStrings.timeLeft(currentLang, monetizationState.formatRemainingTime(monetizationState.remainingAiAccessMillis)),
                                fontSize = 10.sp,
                                color = appTheme.textMutedColor
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = appTheme.primaryColor.copy(alpha = 0.15f))

            // SECTION 1: REMOVE ADS (Omit 24h offer if permanent premium purchased)
            if (!monetizationState.isPermanentPremium) {
                Text(
                    text = AppStrings.removeAdsHeader(currentLang),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = appTheme.textPrimaryColor
                )

                // Option 1A: 24-Hour Ad Removal via Rewarded Ad
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appTheme.backgroundColor.copy(alpha = 0.6f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = AppStrings.watchOneAd24h(currentLang),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = appTheme.textPrimaryColor
                            )
                        }

                        Text(
                            text = AppStrings.watchOneAdDesc(currentLang),
                            fontSize = 11.5.sp,
                            color = appTheme.textMutedColor,
                            lineHeight = 16.sp
                        )

                        Button(
                            onClick = {
                                if (activity == null) {
                                    adStatusMessage = AppStrings.adNoContext(currentLang)
                                    return@Button
                                }
                                adStatusMessage = null
                                MonetizationManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = {
                                        MonetizationManager.rewardAdsDisabled24Hours()
                                        Toast.makeText(context, AppStrings.adsDisabledToast(currentLang), Toast.LENGTH_LONG).show()
                                    },
                                    onDismissedWithoutReward = {
                                        adStatusMessage = AppStrings.adDismissedEarly(currentLang)
                                    },
                                    onAdFailedToShow = { msg ->
                                        adStatusMessage = msg
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_watch_ad_remove_ads_24h"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appTheme.primaryColor
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (monetizationState.isAdFree) "Extend 24-Hour Pass" else AppStrings.watchAdBtn(currentLang),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (rewardedAdStatus == RewardedAdLoadStatus.FAILED || adStatusMessage != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = adStatusMessage ?: rewardedAdError ?: AppStrings.rewardedFailed(currentLang),
                                    fontSize = 11.sp,
                                    color = appTheme.textMutedColor,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        adStatusMessage = null
                                        MonetizationManager.loadRewardedAd(
                                            onReady = { adStatusMessage = null },
                                            onError = { err -> adStatusMessage = err }
                                        )
                                    },
                                    modifier = Modifier.testTag("btn_retry_rewarded_ad_24h")
                                ) {
                                    Text(
                                        text = AppStrings.retry(currentLang),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = appTheme.primaryColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Option 1B: Permanent Ad Removal (Google Play Billing Only)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appTheme.backgroundColor.copy(alpha = 0.6f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = null,
                                tint = appTheme.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = AppStrings.buyPermanentHeader(currentLang),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = appTheme.textPrimaryColor
                            )
                        }

                        Text(
                            text = AppStrings.buyPermanentDesc(currentLang),
                            fontSize = 11.5.sp,
                            color = appTheme.textMutedColor,
                            lineHeight = 16.sp
                        )

                        val isPlayBillingAvailable = billingState is BillingState.Available && activity != null
                        val isPurchasing = billingState is BillingState.Purchasing
                        val disabledContentColor = appTheme.textMutedColor.copy(alpha = 0.55f)
                        val disabledBorderColor = appTheme.textMutedColor.copy(alpha = 0.28f)

                        if (isPlayBillingAvailable) {
                        OutlinedButton(
                            onClick = {
                                purchaseStatusMessage = null
                                MonetizationManager.purchasePermanentAdRemoval(
                                    activity = activity,
                                    onFlowLaunched = {
                                        purchaseStatusMessage = AppStrings.billingPurchasing(currentLang)
                                    },
                                    onUnavailable = { message ->
                                        purchaseStatusMessage = message
                                    }
                                )
                            },
                            enabled = isPlayBillingAvailable && !isPurchasing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_buy_permanent_premium"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = appTheme.accentColor,
                                disabledContentColor = disabledContentColor,
                                disabledContainerColor = appTheme.surfaceColor.copy(alpha = 0.35f)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isPlayBillingAvailable) appTheme.accentColor else disabledBorderColor
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isPlayBillingAvailable) appTheme.accentColor else disabledContentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.buyPermanentBtn(currentLang, MonetizationConfig.PERMANENT_PREMIUM_PRICE),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPlayBillingAvailable) appTheme.accentColor else disabledContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        } else {
                            // Direct-APK build: Google Play Billing cannot work here.
                            // Show a static, non-interactive label instead of a dead button.
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.surfaceColor.copy(alpha = 0.35f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, disabledBorderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_buy_permanent_premium")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = disabledContentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.buyPermanentBtn(currentLang, MonetizationConfig.PERMANENT_PREMIUM_PRICE),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = disabledContentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val activeBillingMsg = when {
                            isPurchasing -> AppStrings.billingPurchasing(currentLang)
                            !isPlayBillingAvailable -> AppStrings.playVersionOnly(currentLang)
                            purchaseStatusMessage != null -> purchaseStatusMessage
                            billingState is BillingState.Error -> (billingState as BillingState.Error).message.takeIf { it.isNotBlank() }
                            else -> null
                        }
                        if (activeBillingMsg != null) {
                            Text(
                                text = activeBillingMsg,
                                fontSize = 11.sp,
                                color = appTheme.textMutedColor,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            } else {
                // Already permanent premium badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = appTheme.primaryColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.primaryColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = AppStrings.permanentAdFreeActive(currentLang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = appTheme.textPrimaryColor
                            )
                            Text(
                                text = AppStrings.bannersDisabledForever(currentLang),
                                fontSize = 11.sp,
                                color = appTheme.textMutedColor
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = appTheme.primaryColor.copy(alpha = 0.15f))

            // SECTION 2: AI CO-WRITER ACCESS (2 Rewarded Ads for 24h)
            Text(
                text = AppStrings.aiAccessHeader(currentLang),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = appTheme.textPrimaryColor
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appTheme.backgroundColor.copy(alpha = 0.6f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppStrings.aiAccessExplanation(currentLang, monetizationState.aiDailyLimit),
                        fontSize = 11.5.sp,
                        color = appTheme.textMutedColor,
                        lineHeight = 16.sp
                    )

                    // 2-Ad Progress Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.aiAdProgress(currentLang, monetizationState.aiAdsCompleted, monetizationState.aiAdsRequired),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = appTheme.textPrimaryColor,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Visual step badges
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..monetizationState.aiAdsRequired).forEach { stepIndex ->
                                val isCompleted = monetizationState.aiAdsCompleted >= stepIndex
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isCompleted) appTheme.accentColor else appTheme.cardColor,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isCompleted) appTheme.accentColor else appTheme.textMutedColor.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = if (isCompleted) Color.Black else appTheme.textMutedColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = AppStrings.adStep(currentLang, stepIndex, false),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCompleted) Color.Black else appTheme.textMutedColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Watch Ad Button
                    val nextAdIndex = monetizationState.aiAdsCompleted + 1
                    Button(
                        onClick = {
                            if (activity == null) {
                                adStatusMessage = AppStrings.adNoContext(currentLang)
                                return@Button
                            }
                            adStatusMessage = null
                            MonetizationManager.showRewardedAd(
                                activity = activity,
                                onRewardEarned = {
                                    MonetizationManager.recordAiRewardedAdStep(
                                        onAiFullyUnlocked = {
                                            Toast.makeText(context, AppStrings.aiUnlockedToast(currentLang), Toast.LENGTH_LONG).show()
                                        },
                                        onStepCompleted = { completed, required ->
                                            Toast.makeText(context, "$completed of $required ads completed! Watch 1 more to unlock AI.", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                onDismissedWithoutReward = {
                                    adStatusMessage = "Ad dismissed early. Complete the video to earn reward."
                                },
                                onAdFailedToShow = { msg ->
                                    adStatusMessage = msg
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_watch_ai_rewarded_ad"),
                        colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (monetizationState.isAiAccessActive) {
                                "Extend AI Access (${AppStrings.watchAiAdBtn(currentLang, nextAdIndex, monetizationState.aiAdsRequired)})"
                            } else {
                                AppStrings.watchAiAdBtn(currentLang, nextAdIndex, monetizationState.aiAdsRequired)
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    if (rewardedAdStatus == RewardedAdLoadStatus.LOADING) {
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
                                text = "Loading rewarded video ad...",
                                fontSize = 11.sp,
                                color = appTheme.textMutedColor
                            )
                        }
                    } else if (rewardedAdStatus == RewardedAdLoadStatus.FAILED || adStatusMessage != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = adStatusMessage ?: rewardedAdError ?: "Rewarded ad couldn't load right now.",
                                fontSize = 11.sp,
                                color = appTheme.textMutedColor,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = {
                                    adStatusMessage = null
                                    MonetizationManager.loadRewardedAd(
                                        onReady = { adStatusMessage = null },
                                        onError = { err -> adStatusMessage = err }
                                    )
                                },
                                modifier = Modifier.testTag("btn_retry_rewarded_ad_ai")
                            ) {
                                Text(
                                    text = AppStrings.retry(currentLang),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = appTheme.accentColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Restore Purchases & System Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        purchaseStatusMessage = null
                        MonetizationManager.restorePurchases { _, message ->
                            purchaseStatusMessage = message
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("btn_restore_purchases")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = AppStrings.restorePurchases(),
                        fontSize = 11.5.sp,
                        color = appTheme.textMutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Google AdMob",
                    fontSize = 10.sp,
                    color = appTheme.textMutedColor.copy(alpha = 0.5f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
