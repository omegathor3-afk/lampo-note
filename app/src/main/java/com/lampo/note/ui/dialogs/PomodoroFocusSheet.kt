/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.AppStrings
import com.lampo.note.audio.displayTitle
import com.lampo.note.audio.displaySubtitle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.audio.AmbientTrack
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.audio.MusicCategory
import com.lampo.note.data.model.FocusMode
import com.lampo.note.data.repository.NoteRepository
import com.lampo.note.focus.FocusTimerManager
import com.lampo.note.focus.TimerState
import com.lampo.note.ui.components.ListIconHelper
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PomodoroFocusSheet(
    noteId: Long? = null,
    noteTitle: String = "",
    currentWordCount: Int = 0,
    audioEngine: CosmicAudioEngine,
    repository: NoteRepository,
    onDismiss: () -> Unit,
    onOpenAtmosphereSelector: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val timerState by FocusTimerManager.timerState.collectAsState()
    val focusMode by FocusTimerManager.focusMode.collectAsState()
    val secondsRemaining by FocusTimerManager.secondsRemaining.collectAsState()
    val totalSeconds by FocusTimerManager.totalSeconds.collectAsState()
    val wordsAdded by FocusTimerManager.wordsAdded.collectAsState()
    val completedCycles by FocusTimerManager.completedWorkCycles.collectAsState()
    val selectedTrack by FocusTimerManager.selectedTrack.collectAsState()
    val autoPlaySoundscape by FocusTimerManager.autoPlaySoundscape.collectAsState()
    val autoPauseOnBreak by FocusTimerManager.autoPauseOnBreak.collectAsState()

    val isAudioPlaying by audioEngine.isPlaying.collectAsState()
    val currentVolume by audioEngine.volume.collectAsState()

    var showPresetPicker by remember { mutableStateOf(false) }

    // Breathing pulse animation for active timer
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (timerState == TimerState.RUNNING) 1.03f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        tonalElevation = 6.dp,
        modifier = Modifier.testTag("pomodoro_focus_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(appTheme.primaryColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.pomodoroTitle(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.pomodoroSubtitle(),
                            color = appTheme.textMutedColor,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cdClose(),
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Note Context
            if (noteTitle.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = appTheme.cardColor,
                    border = BorderStroke(1.dp, appTheme.cardBorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.focusingOn(),
                            color = appTheme.textMutedColor,
                            fontSize = 11.5.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = noteTitle,
                            color = appTheme.primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Mode Selector Tabs (Focus, Short Break, Long Break)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(appTheme.cardColor)
                    .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FocusMode.values().forEach { mode ->
                    val isSelected = focusMode == mode
                    val modeColor = when (mode) {
                        FocusMode.WORK -> Color(0xFFFF5252)
                        FocusMode.SHORT_BREAK -> Color(0xFF00E676)
                        FocusMode.LONG_BREAK -> Color(0xFF00B0FF)
                    }

                    Surface(
                        onClick = {
                            FocusTimerManager.startSession(
                                mode = mode,
                                minutes = mode.defaultMinutes,
                                noteId = noteId,
                                noteTitle = noteTitle,
                                initialWords = currentWordCount,
                                audioEngine = audioEngine,
                                repository = repository,
                                context = context
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) modeColor.copy(alpha = 0.22f) else Color.Transparent,
                        border = if (isSelected) BorderStroke(1.dp, modeColor) else null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_focus_mode_${mode.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    FocusMode.WORK -> Icons.Default.LocalFireDepartment
                                    FocusMode.SHORT_BREAK -> Icons.Default.SelfImprovement
                                    FocusMode.LONG_BREAK -> Icons.Default.Bedtime
                                },
                                contentDescription = null,
                                tint = if (isSelected) modeColor else appTheme.textMutedColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = mode.titleFor(currentLang),
                                color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pomodoro Cycles indicator (4 cycles before long break)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cycleInRound = (completedCycles % 4)
                Text(
                    text = AppStrings.sprintOf(cycle = "${cycleInRound + 1}"),
                    color = appTheme.textMutedColor,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0 until 4) {
                        val isDone = i < cycleInRound
                        val isCurrent = i == cycleInRound
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> Color(0xFFFF5252)
                                        isCurrent -> Color(0xFFFF5252).copy(alpha = 0.6f)
                                        else -> appTheme.cardBorderColor
                                    }
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Circular Countdown Timer Display
            val progress = remember(secondsRemaining, totalSeconds) {
                if (totalSeconds > 0) (secondsRemaining.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) else 0f
            }
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(durationMillis = 300),
                label = "progress"
            )

            val modeColor = when (focusMode) {
                FocusMode.WORK -> Color(0xFFFF5252)
                FocusMode.SHORT_BREAK -> Color(0xFF00E676)
                FocusMode.LONG_BREAK -> Color(0xFF00B0FF)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(230.dp)
                    .scale(pulseScale)
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    // Track background
                    drawCircle(
                        color = modeColor.copy(alpha = 0.12f),
                        style = Stroke(width = strokeWidth)
                    )
                    // Progress arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                modeColor.copy(alpha = 0.7f),
                                modeColor,
                                modeColor.copy(alpha = 0.9f)
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val totalSec = secondsRemaining
                    val mins = totalSec / 60
                    val secs = totalSec % 60
                    val formatted = "%02d:%02d".format(mins, secs)

                    Text(
                        text = formatted,
                        color = appTheme.textPrimaryColor,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val statusText = when (timerState) {
                        TimerState.IDLE -> AppStrings.readyToStart()
                        TimerState.RUNNING -> AppStrings.flowActive()
                        TimerState.PAUSED -> AppStrings.pausedLabel()
                        TimerState.FINISHED -> AppStrings.sessionCompleted()
                    }

                    Text(
                        text = statusText,
                        color = modeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (focusMode == FocusMode.WORK && wordsAdded > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.wordsWritten(wordsAdded = "$wordsAdded"),
                            color = appTheme.primaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Duration Presets Row (wraps cleanly on narrow screens)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = when (focusMode) {
                    FocusMode.WORK -> listOf(15, 20, 25, 45, 60)
                    FocusMode.SHORT_BREAK -> listOf(3, 5, 10)
                    FocusMode.LONG_BREAK -> listOf(10, 15, 20, 30)
                }

                presets.forEach { min ->
                    val isCurrentDuration = (totalSeconds / 60) == min
                    Surface(
                        onClick = {
                            FocusTimerManager.startSession(
                                mode = focusMode,
                                minutes = min,
                                noteId = noteId,
                                noteTitle = noteTitle,
                                initialWords = currentWordCount,
                                audioEngine = audioEngine,
                                repository = repository,
                                context = context
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isCurrentDuration) modeColor.copy(alpha = 0.2f) else appTheme.cardColor,
                        border = BorderStroke(1.dp, if (isCurrentDuration) modeColor else appTheme.cardBorderColor),
                        modifier = Modifier.testTag("btn_preset_${min}m")
                    ) {
                        Text(
                            text = "${min}m",
                            color = if (isCurrentDuration) modeColor else appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = if (isCurrentDuration) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // "+5m" Extension Button
                Surface(
                    onClick = { FocusTimerManager.addMinutes(5) },
                    shape = RoundedCornerShape(20.dp),
                    color = appTheme.primaryColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("btn_add_5m")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "5m",
                            color = appTheme.primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Control Buttons (Reset / Play-Pause / Skip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset / Stop
                IconButton(
                    onClick = { FocusTimerManager.stopSession(audioEngine) },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(appTheme.cardColor)
                        .border(1.dp, appTheme.cardBorderColor, CircleShape)
                        .testTag("btn_timer_reset")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = AppStrings.cdResetTimer(),
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                // Main Play / Pause Button
                Button(
                    onClick = {
                        when (timerState) {
                            TimerState.RUNNING -> FocusTimerManager.pauseSession(audioEngine)
                            TimerState.PAUSED -> FocusTimerManager.resumeSession(audioEngine)
                            TimerState.IDLE, TimerState.FINISHED -> {
                                FocusTimerManager.startSession(
                                    mode = focusMode,
                                    minutes = (totalSeconds / 60).coerceAtLeast(1),
                                    noteId = noteId,
                                    noteTitle = noteTitle,
                                    initialWords = currentWordCount,
                                    audioEngine = audioEngine,
                                    repository = repository,
                                    context = context
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = modeColor
                    ),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(horizontal = 30.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("btn_timer_play_pause")
                ) {
                    Icon(
                        imageVector = if (timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (timerState) {
                            TimerState.RUNNING -> AppStrings.pauseFlow()
                            TimerState.PAUSED -> AppStrings.resumeLabel()
                            TimerState.IDLE -> AppStrings.startFocus()
                            TimerState.FINISHED -> AppStrings.nextSession()
                        },
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                // Skip to Next Mode
                IconButton(
                    onClick = {
                        FocusTimerManager.skipMode(
                            audioEngine = audioEngine,
                            repository = repository,
                            context = context
                        )
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(appTheme.cardColor)
                        .border(1.dp, appTheme.cardBorderColor, CircleShape)
                        .testTag("btn_timer_skip")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = AppStrings.cdSkipStage(),
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // =========================================================================
            // Ambient Soundscape Integration Card
            // =========================================================================
            Card(
                colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_soundscape_focus_sync")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.ambientSyncTitle(),
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = autoPlaySoundscape,
                            onCheckedChange = { FocusTimerManager.setAutoPlay(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = appTheme.primaryColor
                            ),
                            modifier = Modifier.testTag("switch_autoplay_soundscape")
                        )
                    }

                    Text(
                        text = AppStrings.ambientSyncDesc(),
                        color = appTheme.textMutedColor,
                        fontSize = 11.5.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Current Selected Soundscape Pill
                    Surface(
                        onClick = {
                            if (onOpenAtmosphereSelector != null) {
                                onOpenAtmosphereSelector()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = appTheme.surfaceColor,
                        border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = ListIconHelper.getIcon(selectedTrack.icon),
                                    contentDescription = null,
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedTrack.title,
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = selectedTrack.displaySubtitle(),
                                        color = appTheme.textMutedColor,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = { audioEngine.togglePlayPause() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = AppStrings.cdToggleAudio(),
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Curated Focus Soundscapes Carousel
                    Text(
                        text = AppStrings.curatedSoundscapes(),
                        color = appTheme.textMutedColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val recommendedFocusTracks = listOf(
                        AmbientTrack.THETA_DRONE,
                        AmbientTrack.GAMMA_CONCENTRATION,
                        AmbientTrack.SOLFEGGIO_528,
                        AmbientTrack.ALPHA_CALM_10HZ,
                        AmbientTrack.ZEN_MONASTERY,
                        AmbientTrack.RAINY_WINDOW,
                        AmbientTrack.INTERSTELLAR_DRIFT,
                        AmbientTrack.FOREST_TWILIGHT,
                        AmbientTrack.STARLIGHT_HEARTH
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recommendedFocusTracks) { track ->
                            val isTrackActive = selectedTrack == track
                            Surface(
                                onClick = {
                                    FocusTimerManager.setTrack(track, audioEngine)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isTrackActive) appTheme.primaryColor.copy(alpha = 0.22f) else appTheme.surfaceColor,
                                border = BorderStroke(1.dp, if (isTrackActive) appTheme.primaryColor else appTheme.cardBorderColor),
                                modifier = Modifier.testTag("chip_focus_track_${track.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = ListIconHelper.getIcon(track.icon),
                                        contentDescription = null,
                                        tint = if (isTrackActive) appTheme.primaryColor else appTheme.textMutedColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = track.displayTitle(),
                                        color = if (isTrackActive) appTheme.primaryColor else appTheme.textPrimaryColor,
                                        fontSize = 11.sp,
                                        fontWeight = if (isTrackActive) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Volume Control Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = appTheme.textMutedColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = currentVolume,
                            onValueChange = { audioEngine.setVolume(it) },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(currentVolume * 100).toInt()}%",
                            color = appTheme.textMutedColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
