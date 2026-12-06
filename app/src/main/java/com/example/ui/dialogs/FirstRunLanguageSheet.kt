package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppLanguage
import com.example.ui.theme.LocalAppTheme

/**
 * The very first screen: which language this app speaks.
 *
 * It comes before the tutorial, because a guide in a language the reader did not
 * choose is useless. Every language is written in its own script, so the choice
 * can be made without reading a word of English, and Arabic is first because
 * that is the language this app is for.
 */
@Composable
fun FirstRunLanguageSheet(onChosen: (AppLanguage) -> Unit) {
    val theme = LocalAppTheme.current
    val languages = listOf(
        AppLanguage.ARABIC,
        AppLanguage.ENGLISH,
        AppLanguage.GERMAN,
        AppLanguage.SPANISH,
        AppLanguage.FRENCH,
        AppLanguage.JAPANESE
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundColor)
            .testTag("first_run_language")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "اختر لغتك",
                color = theme.textPrimaryColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose your language",
                color = theme.textMutedColor,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            languages.forEach { lang ->
                Surface(
                    onClick = { onChosen(lang) },
                    shape = RoundedCornerShape(16.dp),
                    color = theme.cardColor,
                    border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("first_run_lang_${lang.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(theme.primaryColor.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = lang.flag, fontSize = 19.sp)
                        }
                        Spacer(modifier = Modifier.size(14.dp))
                        Text(
                            text = lang.nativeName,
                            color = theme.textPrimaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lang.nativeName != lang.displayName) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = lang.displayName,
                                color = theme.textMutedColor,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "يمكنك تغيير اللغة في أي وقت من الإعدادات",
                color = theme.textMutedColor,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "You can change this any time in settings",
                color = theme.textMutedColor,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
