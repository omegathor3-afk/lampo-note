/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import com.lampo.note.ui.AppStrings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.data.model.FocusMode
import com.lampo.note.focus.FocusTimerManager
import com.lampo.note.focus.TimerState
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

@Composable
fun FocusRibbonBar(
    audioEngine: CosmicAudioEngine,
    onExpandFocusSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timerState by FocusTimerManager.timerState.collectAsState()
    val focusMode by FocusTimerManager.focusMode.collectAsState()
    val secondsRemaining by FocusTimerManager.secondsRemaining.collectAsState()
    val wordsAdded by FocusTimerManager.wordsAdded.collectAsState()
    val selectedTrack by FocusTimerManager.selectedTrack.collectAsState()
    val appTheme = LocalAppTheme.current
    val currentLang = LocalAppLanguage.current

    AnimatedVisibility(
        visible = timerState != TimerState.IDLE,
        enter = fadeIn() + slideInVertically(),
        exit = fadeOut() + slideOutVertically(),
        modifier = modifier
    ) {
        val modeColor = when (focusMode) {
            FocusMode.WORK -> Color(0xFFFF5252)
            FocusMode.SHORT_BREAK -> Color(0xFF00E676)
            FocusMode.LONG_BREAK -> Color(0xFF00B0FF)
        }

        val mins = secondsRemaining / 60
        val secs = secondsRemaining % 60
        val formatted = "%02d:%02d".format(mins, secs)

        Surface(
            onClick = onExpandFocusSheet,
            shape = RoundedCornerShape(14.dp),
            color = appTheme.surfaceColor.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, modeColor.copy(alpha = 0.6f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .testTag("focus_ribbon_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Icon + Mode + Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(modeColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (focusMode) {
                                FocusMode.WORK -> Icons.Default.LocalFireDepartment
                                FocusMode.SHORT_BREAK -> Icons.Default.SelfImprovement
                                FocusMode.LONG_BREAK -> Icons.Default.Bedtime
                            },
                            contentDescription = null,
                            tint = modeColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = formatted,
                        color = appTheme.textPrimaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false
                    )

                    if (focusMode == FocusMode.WORK && wordsAdded > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+$wordsAdded",
                            color = modeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right: Soundscape + Play/Pause
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .widthIn(max = 135.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(appTheme.cardColor)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = ListIconHelper.getIcon(selectedTrack.icon),
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedTrack.title,
                            color = appTheme.textMutedColor,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (timerState == TimerState.RUNNING) {
                                FocusTimerManager.pauseSession(audioEngine)
                            } else {
                                FocusTimerManager.resumeSession(audioEngine)
                            }
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = AppStrings.cdToggleTimer(),
                            tint = modeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
