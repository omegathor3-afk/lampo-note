/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

/**
 * The first-run goal ask: three chips, one tap, and a skip. Not a form, not a
 * settings screen. The lamp asks this once, right after it says hello.
 */
@Composable
fun GoalAskCard(
    onPick: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val lang = LocalAppLanguage.current
    val arabic = lang.code.startsWith("ar")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(theme.cardColor, RoundedCornerShape(18.dp))
            .border(1.dp, theme.cardBorderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("card_goal_ask"),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = if (arabic) "نبدأ بهدف صغير؟" else "Start with a small goal?",
            color = theme.textPrimaryColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (arabic) "كلمة في اليوم. تقدر تزوّده بعدين."
            else "Words a day. You can raise it later.",
            color = theme.textMutedColor,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GoalStore.CHOICES.forEach { choice ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(theme.surfaceColor, RoundedCornerShape(14.dp))
                        .border(1.dp, theme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable { onPick(choice) }
                        .padding(vertical = 12.dp)
                        .testTag("chip_goal_$choice"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = choice.toString(),
                        color = theme.textPrimaryColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (arabic) "كلمة" else "words",
                        color = theme.textMutedColor,
                        fontSize = 10.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (arabic) "لو مش عارف، ٣٠٠ كويسة." else "Not sure? 300 is a good start.",
            color = theme.textMutedColor,
            fontSize = 11.sp,
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (arabic) "سيبها بعدين" else "Later",
            color = theme.primaryColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable { onSkip() }
                .padding(vertical = 4.dp)
                .testTag("btn_goal_skip")
        )
    }
}
