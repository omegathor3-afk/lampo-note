/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage

/** Never grants anything before Google's earned-reward callback. */
@Composable
fun StickerRewardDialog(onDismiss: () -> Unit, onEarned: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalAppActivity.current ?: context.findActivity()
    val ar = LocalAppLanguage.current == AppLanguage.ARABIC
    val status by MonetizationManager.rewardedAdStatus.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { MonetizationManager.loadRewardedAd() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ar) "افتح ملصقك واكمل الكتابة" else "Open your sticker and keep writing") },
        text = { Column {
            Text(if (ar) "شاهد إعلانا واحدا لإضافة هذا الملصق." else "Watch one ad to add this sticker.")
            if (message != null || status == RewardedAdLoadStatus.FAILED) {
                Text(message ?: if (ar) "الإعلان لم يحمل. حاول مرة أخرى أو عد للكتابة." else "The ad did not load. Retry or return to writing.")
            }
            if (status == RewardedAdLoadStatus.LOADING) Text(if (ar) "نحمل الإعلان..." else "Loading the ad...")
        } },
        confirmButton = { TextButton(onClick = {
            if (activity == null) {
                message = if (ar) "عد للكتابة ثم حاول مرة أخرى." else "Return to writing, then try again."
            } else if (!MonetizationManager.isRewardedAdReady) {
                message = if (ar) "الإعلان لم يحمل بعد. حاول مرة أخرى." else "The ad is not ready. Please retry."
                MonetizationManager.loadRewardedAd()
            } else {
                MonetizationManager.showRewardedAd(activity,
                    onRewardEarned = onEarned,
                    onDismissedWithoutReward = { message = if (ar) "لم يكتمل الإعلان. حاول مرة أخرى أو اكمل الكتابة." else "The ad was not completed. Retry or keep writing." },
                    onAdFailedToShow = { message = if (ar) "الإعلان لم يحمل. حاول مرة أخرى." else "The ad did not load. Please retry." })
            }
        }) { Text(if (ar) "شاهد الإعلان / حاول مرة أخرى" else "Watch ad / Retry") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (ar) "اكمل الكتابة" else "Keep writing") } }
    )
}
