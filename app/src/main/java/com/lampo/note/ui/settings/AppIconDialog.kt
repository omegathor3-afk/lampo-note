/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme
import com.lampo.note.ui.theme.AppTheme

private data class IconStrings(
    val title: String,
    val rowTitle: String,
    val rowSubtitle: String,
    val default: String,
    val moon: String,
    val wave: String,
    val star: String
)

private fun iconStrings(lang: AppLanguage): IconStrings = when (lang) {
    AppLanguage.ARABIC -> IconStrings(
        "أيقونة التطبيق", "أيقونة التطبيق", "اختر الأيقونة على شاشتك الرئيسية",
        "الأصلية", "مصباح الليل", "المحيط العميق", "نجمة كونية"
    )
    AppLanguage.GERMAN -> IconStrings(
        "App-Symbol", "App-Symbol", "Symbol auf dem Startbildschirm wählen",
        "Original", "Nachtlampe", "Tiefsee", "Kosmosstern"
    )
    AppLanguage.SPANISH -> IconStrings(
        "Icono de la app", "Icono de la app", "Elige el icono de tu pantalla de inicio",
        "Original", "Lámpara nocturna", "Océano profundo", "Estrella cósmica"
    )
    AppLanguage.FRENCH -> IconStrings(
        "Icône de l'application", "Icône de l'application", "Choisissez l'icône de votre écran d'accueil",
        "Original", "Lampe de nuit", "Océan profond", "Étoile cosmique"
    )
    AppLanguage.JAPANESE -> IconStrings(
        "アプリアイコン", "アプリアイコン", "ホーム画面のアイコンを選ぶ",
        "オリジナル", "夜のランプ", "深海", "宇宙の星"
    )
    else -> IconStrings(
        "App icon", "App icon", "Choose the icon on your home screen",
        "Original", "Night lamp", "Deep ocean", "Cosmic star"
    )
}

/** One settings row that opens the icon picker. */
@Composable
fun AppIconSettingsRow(onOpen: () -> Unit) {
    val appTheme = LocalAppTheme.current
    val strings = iconStrings(LocalAppLanguage.current)
    Card(
        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable { onOpen() }
            .testTag("card_settings_app_icon")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = appTheme.accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.rowTitle,
                    color = appTheme.textPrimaryColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = strings.rowSubtitle,
                    color = appTheme.textMutedColor,
                    fontSize = 11.sp
                )
            }
        }
    }
}

/** Picker: the original icon plus three alias icons. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppIconDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val strings = iconStrings(LocalAppLanguage.current)
    val current = AppIconManager.current(context)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.surfaceColor,
        title = {
            Text(
                text = strings.title,
                color = appTheme.textPrimaryColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                // Dialog content lives in its own window; opt in so the tour can
                // address the choices by test tag.
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconChoice(AppIconManager.DEFAULT, strings.default, Icons.Default.Check, current, appTheme, context) { onDismiss() }
                IconChoice(AppIconManager.MOON, strings.moon, Icons.Default.DarkMode, current, appTheme, context) { onDismiss() }
                IconChoice(AppIconManager.WAVE, strings.wave, Icons.Default.Waves, current, appTheme, context) { onDismiss() }
                IconChoice(AppIconManager.STAR, strings.star, Icons.Default.AutoAwesome, current, appTheme, context) { onDismiss() }
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun IconChoice(
    variant: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    current: String,
    appTheme: AppTheme,
    context: android.content.Context,
    onDone: () -> Unit
) {
    val selected = variant == current
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) appTheme.primaryColor.copy(alpha = 0.18f) else appTheme.cardColor
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (selected) appTheme.primaryColor else appTheme.cardBorderColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                AppIconManager.apply(context, variant)
                onDone()
            }
            .testTag("icon_choice_$variant")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = appTheme.accentColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = appTheme.textPrimaryColor,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = appTheme.primaryColor, modifier = Modifier.size(18.dp))
            }
        }
    }
}
