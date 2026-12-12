package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.LocalAppTheme

/**
 * Where the same policy lives outside the app. Stores ask for a public address,
 * and a link that opens the real page is what turns this dialog from a promise
 * into something a reviewer can check.
 */
private const val PRIVACY_POLICY_URL =
    "https://omegalampo.itch.io/lampo-note/devlog/1853817/-privacy-policy-lampo-note"

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor)
            ) {
                Text(AppStrings.close(lang), color = appTheme.backgroundColor)
            }
        },
        title = {
            Text(
                text = AppStrings.privacyPolicyTitle(lang),
                color = appTheme.textPrimaryColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = AppStrings.privacyIntro(lang),
                    fontSize = 13.sp,
                    color = appTheme.textPrimaryColor,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                PolicySection(title = "1. Data Collection", body = AppStrings.privacyDataCollected(lang))
                PolicySection(title = "2. Google AdMob Advertising", body = AppStrings.privacyAdMobSection(lang))
                PolicySection(title = "3. Google Play Billing", body = AppStrings.privacyBillingSection(lang))
                PolicySection(
                    title = if (com.example.ai.AiAvailability.hasModel) "4. Google Gemini AI Co-Writer" else "4. Writing Ideas",
                    body = if (com.example.ai.AiAvailability.hasModel) AppStrings.privacyGeminiAiSection(lang) else if (lang == com.example.ui.AppLanguage.ARABIC) "أفكار الكتابة في هذا الإصدار تُقترح داخل التطبيق نفسه، ولا يُرسَل أي نص إلى أي خدمة خارجية ولا إلى أي نموذج ذكاء اصطناعي." else "Writing ideas in this build are suggested inside the app itself. No note text is sent to any external service or AI model."
                )
                PolicySection(title = "5. Local Storage (Room DB)", body = AppStrings.privacyLocalStorageSection(lang))
                PolicySection(title = "6. Data Retention", body = AppStrings.privacyRetentionSection(lang))
                PolicySection(title = "7. Your Rights (GDPR / CCPA)", body = AppStrings.privacyRightsSection(lang))
                PolicySection(title = "8. Children's Privacy", body = AppStrings.privacyChildrenSection(lang))
                PolicySection(title = "9. Contact & Data Deletion", body = AppStrings.privacyContactSection(lang))

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AppStrings.privacyLastUpdated(lang),
                    fontSize = 11.sp,
                    color = appTheme.textMutedColor
                )
                Spacer(modifier = Modifier.height(10.dp))
                val uriHandler = LocalUriHandler.current
                Text(
                    text = if (lang == com.example.ui.AppLanguage.ARABIC) {
                        "اقرأ السياسة الكاملة على الويب"
                    } else {
                        "Read the full policy on the web"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = appTheme.primaryColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }
                        .testTag("link_privacy_policy")
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = appTheme.cardColor
    )
}

@Composable
fun TermsDialog(
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor)
            ) {
                Text(AppStrings.close(lang), color = appTheme.backgroundColor)
            }
        },
        title = {
            Text(
                text = AppStrings.termsOfServiceTitle(lang),
                color = appTheme.textPrimaryColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                PolicySection(title = "1. Usage License", body = AppStrings.termsUsage(lang))
                PolicySection(title = "2. AI Content Disclaimer", body = AppStrings.termsAiDisclaimer(lang))
                PolicySection(title = "3. One-Time In-App Purchase", body = AppStrings.termsPurchases(lang))
                PolicySection(title = "4. Refund Policy", body = AppStrings.termsRefunds(lang))
                PolicySection(title = "5. Limitation of Liability", body = AppStrings.termsLiability(lang))
                PolicySection(title = "6. Contact", body = AppStrings.termsContact(lang))
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = appTheme.cardColor
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    val appTheme = LocalAppTheme.current
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = appTheme.primaryColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            fontSize = 12.sp,
            color = appTheme.textPrimaryColor.copy(alpha = 0.85f),
            lineHeight = 16.sp
        )
    }
}
