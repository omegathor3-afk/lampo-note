package com.example.monetization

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
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.LocalAppTheme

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
                    if (isArabic) "هذه الميزة متاحة مجانًا في النسخة المدعومة بالإعلانات. نسخة الداعمين بدون إعلانات قادمة لاحقًا."
                    else "This is free in the ad-supported build. A supporter edition with no ads is planned.",
                    color = appTheme.textPrimaryColor, fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss, modifier = Modifier.testTag("premium_ok")) {
                    Text(if (isArabic) "حسنًا" else "OK")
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
                if (isArabic) "افتح: $title" else "Unlock: $title",
                fontWeight = FontWeight.Bold, color = appTheme.textPrimaryColor, fontSize = 16.sp
            )
        },
        text = {
            Column {
                Text(
                    if (isArabic) "شاهد إعلانًا قصيرًا لفتح هذه الميزة مجانًا لمدة ${PremiumGate.UNLOCK_HOURS} ساعة. الإعلان اختياري، ولن يتأثر شيء من كتابتك."
                    else "Watch one short ad to unlock this free for ${PremiumGate.UNLOCK_HOURS} hours. The ad is optional and your writing is never blocked.",
                    color = appTheme.textPrimaryColor, fontSize = 13.sp
                )
                val status = message
                    ?: when (adStatus) {
                        RewardedAdLoadStatus.LOADING -> if (isArabic) "جارٍ تحميل الإعلان..." else "Loading the ad..."
                        RewardedAdLoadStatus.FAILED -> if (isArabic) "تعذّر تحميل الإعلان الآن. جرّب مرة أخرى." else "Could not load an ad right now. Try again."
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
                        message = if (isArabic) "تعذّر عرض الإعلان." else "Could not show the ad."
                        return@TextButton
                    }
                    if (!MonetizationManager.isRewardedAdReady) {
                        MonetizationManager.loadRewardedAd()
                        message = if (isArabic) "الإعلان غير جاهز بعد. جرّب بعد لحظات." else "The ad is not ready yet. Try again in a moment."
                        return@TextButton
                    }
                    MonetizationManager.showRewardedAd(
                        activity = act,
                        onRewardEarned = {
                            PremiumGate.grant(context, feature)
                            Toast.makeText(
                                context,
                                if (isArabic) "تم الفتح لمدة ${PremiumGate.UNLOCK_HOURS} ساعة" else "Unlocked for ${PremiumGate.UNLOCK_HOURS} hours",
                                Toast.LENGTH_LONG
                            ).show()
                            onUnlocked()
                        },
                        onDismissedWithoutReward = {
                            message = if (isArabic) "لم يكتمل الإعلان، لذلك لم يُفتح شيء." else "The ad did not finish, so nothing was unlocked."
                        },
                        onAdFailedToShow = { message = it }
                    )
                }
            ) { Text(if (isArabic) "شاهد إعلانًا" else "Watch an ad") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("premium_no_thanks")) {
                Text(if (isArabic) "لا شكرًا" else "No thanks")
            }
        }
    )
}
