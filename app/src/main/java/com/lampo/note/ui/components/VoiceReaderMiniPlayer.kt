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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.reader.ReaderSpeakerEngine
import com.lampo.note.ui.theme.LocalAppTheme

/**
 * Compact persistent mini player shown when user leaves Reader Mode while voice reading is active.
 * Allows 1-tap return to the reading note, quick play/pause, and stopping.
 */
@Composable
fun VoiceReaderMiniPlayer(
    readerSpeaker: ReaderSpeakerEngine,
    onOpenReader: (noteId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTheme = LocalAppTheme.current

    val isSpeaking by readerSpeaker.isSpeaking.collectAsState()
    val isPaused by readerSpeaker.isPaused.collectAsState()
    val noteId by readerSpeaker.currentNoteId.collectAsState()
    val noteTitle by readerSpeaker.currentNoteTitle.collectAsState()
    val chapterTitle by readerSpeaker.currentChapterTitle.collectAsState()
    val voice by readerSpeaker.selectedVoice.collectAsState()
    val style by readerSpeaker.readingStyle.collectAsState()

    val isVisible = isSpeaking || isPaused

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = currentTheme.cardColor.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, currentTheme.primaryColor.copy(alpha = 0.6f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (noteId > 0L) {
                        onOpenReader(noteId)
                    }
                }
                .testTag("voice_reader_mini_player")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Icon
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (noteId > 0L) onOpenReader(noteId)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = currentTheme.primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Info: Title & Voice Subtitle
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    val displayHeading = buildString {
                        if (noteTitle.isNotBlank()) append(noteTitle) else append("Book Page")
                        if (chapterTitle.isNotBlank()) append(" — $chapterTitle")
                    }

                    Text(
                        text = displayHeading,
                        color = currentTheme.textPrimaryColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val voiceLabel = buildString {
                        if (voice != null) {
                            append("${voice?.language?.flag ?: ""} ${voice?.displayName?.take(18) ?: ""}")
                            append(" · ")
                        }
                        append(style.displayName)
                    }

                    Text(
                        text = voiceLabel,
                        color = currentTheme.textMutedColor,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Play / Pause Button
                IconButton(
                    onClick = { readerSpeaker.togglePlayPause() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isSpeaking) "Pause" else "Play",
                        tint = currentTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Close / Stop Button
                IconButton(
                    onClick = { readerSpeaker.stop() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cdStopReading(),
                        tint = currentTheme.textMutedColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
