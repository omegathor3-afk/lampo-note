/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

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
                    title = if (com.lampo.note.ai.AiAvailability.hasModel) "4. Google Gemini AI Co-Writer" else "4. Writing Ideas",
                    body = if (com.lampo.note.ai.AiAvailability.hasModel) AppStrings.privacyGeminiAiSection(lang) else if (lang == com.lampo.note.ui.AppLanguage.ARABIC) "أفكار الكتابة في هذا الإصدار تُقترح داخل التطبيق نفسه، ولا يُرسَل أي نص إلى أي خدمة خارجية ولا إلى أي نموذج ذكاء اصطناعي." else "Writing ideas in this build are suggested inside the app itself. No note text is sent to any external service or AI model."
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
                PolicySection(
                    title = "7. Copyright and Ownership",
                    body = if (lang == com.lampo.note.ui.AppLanguage.ARABIC)
                        "© ٢٠٢٦ أوميجا سونج. كل الحقوق محفوظة. التطبيق وكوده وتصميمه ونصوصه واسمه ملك أوميجا سونج. ممنوع نسخ التطبيق أو تعديله أو إعادة نشره أو استخدامه جوه تطبيق تاني بدون إذن كتابي. تفاصيل الحقوق في ملف LICENSE في مستودع المشروع."
                    else
                        "© 2026 OMEGA Song. All rights reserved. The app, its code, its design, its written content and its name belong to OMEGA Song. Copying, modifying, redistributing or using it inside another app without written permission is prohibited. Full terms: the LICENSE file in the project repository."
                )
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
