/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.AppStrings

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.data.model.BookChapter
import com.lampo.note.data.model.WritingType
import com.lampo.note.media.StoryVideoRatio
import com.lampo.note.media.StoryVideoRenderer
import com.lampo.note.media.StoryVideoSpec
import com.lampo.note.media.StoryVideoStyle
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoGeneratorSheet(
    noteTitle: String,
    noteContent: String,
    writingType: WritingType = WritingType.NOTE,
    chapters: List<BookChapter> = emptyList(),
    audioEngine: CosmicAudioEngine? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val isArabic = currentLang == AppLanguage.ARABIC

    var selectedRatio by remember { mutableStateOf(StoryVideoRatio.LANDSCAPE) }
    var selectedStyle by remember { mutableStateOf(StoryVideoStyle.TYPEWRITER) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var withMusic by remember { mutableStateOf(true) }

    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Video length is fixed once per note so the timer, the preview and the export agree.
    val durationSeconds = remember(noteContent, selectedStyle) {
        val words = noteContent.split(Regex("\\s+")).count { it.isNotBlank() }
        (words * 0.5f).coerceIn(8f, 30f)
    }

    val spec = remember(noteTitle, noteContent, writingType, selectedRatio, selectedStyle, isArabic, durationSeconds, withMusic) {
        StoryVideoSpec(
            title = noteTitle,
            content = noteContent,
            typeLabel = writingType.getLocalizedDisplayName(currentLang),
            ratio = selectedRatio,
            style = selectedStyle,
            isArabic = isArabic,
            durationMs = (durationSeconds * 1000).toInt(),
            withMusic = withMusic
        )
    }

    // Playback clock: one source of truth for the timer, the bar and the frame.
    LaunchedEffect(isPlaying, playbackSpeed, durationSeconds) {
        if (!isPlaying) return@LaunchedEffect
        val stepMs = 40L
        while (isPlaying && progress < 1f) {
            delay(stepMs)
            progress = (progress + (stepMs / 1000f * playbackSpeed) / durationSeconds).coerceIn(0f, 1f)
            if (progress >= 1f) isPlaying = false
        }
    }

    // The preview frame is drawn by the same renderer that writes the MP4.
    val previewWidth = 540
    val previewHeight = previewWidth * selectedRatio.height / selectedRatio.width
    var frame by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(spec, progress) {
        val bitmap = Bitmap.createBitmap(previewWidth, previewHeight, Bitmap.Config.ARGB_8888)
        StoryVideoRenderer.drawFrame(android.graphics.Canvas(bitmap), spec, progress, previewWidth, previewHeight)
        frame = bitmap
    }

    var isExporting by remember { mutableStateOf(false) }
    var showExportGate by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var lastExportPath by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        tonalElevation = 8.dp,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                modifier = Modifier.semantics {
                    contentDescription = AppStrings.dragHandle()
                }
            )
        },
        modifier = Modifier
            .testTag("video_generator_sheet")
            .semantics { testTagsAsResourceId = true }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(appTheme.accentColor.copy(alpha = 0.2f))
                            .border(1.dp, appTheme.accentColor.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MovieCreation, null, tint = appTheme.accentColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.videoGenTitle(),
                            color = appTheme.textPrimaryColor, fontSize = 17.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppStrings.videoGenSubtitle(),
                            color = appTheme.textMutedColor, fontSize = 11.5.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, AppStrings.close(), tint = appTheme.textMutedColor, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF030712)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(
                        listOf(appTheme.primaryColor.copy(alpha = 0.7f), appTheme.accentColor.copy(alpha = 0.7f))
                    )
                ),
                modifier = Modifier.fillMaxWidth().testTag("video_player_preview_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .aspectRatio(selectedRatio.width.toFloat() / selectedRatio.height.toFloat())
                            .background(Color(0xFF020617)),
                        contentAlignment = Alignment.Center
                    ) {
                        val current = frame
                        if (current != null) {
                            Image(
                                bitmap = current.asImageBitmap(),
                                contentDescription = AppStrings.videoPreview(),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().testTag("img_video_frame")
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .testTag("slider_video_scrubber")
                                .pointerSeek { fraction ->
                                    progress = fraction
                                    isPlaying = false
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(appTheme.primaryColor)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(6.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.primaryColor)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val totalSec = durationSeconds.toInt()
                            val currentSec = (progress * durationSeconds).toInt().coerceIn(0, totalSec)
                            Text(
                                text = String.format(
                                    Locale.US, "\u200E%02d:%02d / %02d:%02d\u200E",
                                    currentSec / 60, currentSec % 60, totalSec / 60, totalSec % 60
                                ),
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { progress = 0f; isPlaying = true },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Replay, AppStrings.replayLabel(), tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (progress >= 1f) progress = 0f
                                        isPlaying = !isPlaying
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.primaryColor)
                                        .testTag("btn_video_play_pause")
                                ) {
                                    Icon(
                                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        if (isPlaying) (AppStrings.pauseLabel()) else (AppStrings.playLabel()),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    onClick = {
                                        playbackSpeed = when (playbackSpeed) {
                                            0.75f -> 1f
                                            1f -> 1.25f
                                            1.25f -> 1.5f
                                            else -> 0.75f
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.testTag("btn_video_speed")
                                ) {
                                    Text(
                                        "${playbackSpeed}x",
                                        color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = AppStrings.aspectRatioLabel(),
                color = appTheme.textPrimaryColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoryVideoRatio.values().forEach { ratio ->
                    val selected = selectedRatio == ratio
                    Surface(
                        onClick = { selectedRatio = ratio },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) appTheme.primaryColor.copy(alpha = 0.22f) else appTheme.cardColor,
                        border = BorderStroke(1.dp, if (selected) appTheme.primaryColor else appTheme.cardBorderColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isArabic) ratio.labelAr else ratio.labelEn,
                            color = if (selected) appTheme.primaryColor else appTheme.textPrimaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = AppStrings.animationStyleLabel(),
                color = appTheme.textPrimaryColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoryVideoStyle.values().forEach { style ->
                    val selected = selectedStyle == style
                    val label = when (style) {
                        StoryVideoStyle.TYPEWRITER -> AppStrings.styleTypewriter()
                        StoryVideoStyle.CINEMATIC_SCROLL -> AppStrings.styleCinematicScroll()
                        StoryVideoStyle.COSMIC_GLOW -> AppStrings.styleCosmicGlow()
                    }
                    Surface(
                        onClick = { selectedStyle = style; progress = 0f; isPlaying = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) appTheme.accentColor.copy(alpha = 0.22f) else appTheme.cardColor,
                        border = BorderStroke(1.dp, if (selected) appTheme.accentColor else appTheme.cardBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("style_${style.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = if (selected) appTheme.accentColor else appTheme.textPrimaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                onClick = { withMusic = !withMusic },
                shape = RoundedCornerShape(10.dp),
                color = if (withMusic) appTheme.accentColor.copy(alpha = 0.16f) else appTheme.cardColor,
                border = BorderStroke(1.dp, if (withMusic) appTheme.accentColor else appTheme.cardBorderColor),
                modifier = Modifier.fillMaxWidth().testTag("btn_video_music_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (withMusic) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        null,
                        tint = if (withMusic) appTheme.accentColor else appTheme.textMutedColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (withMusic) {
                            AppStrings.ambientMusicIncluded()
                        } else {
                            AppStrings.noMusic()
                        },
                        color = if (withMusic) appTheme.accentColor else appTheme.textPrimaryColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isExporting) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.renderingVideo(),
                                color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(exportProgress * 100).toInt()}%",
                                color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            color = appTheme.primaryColor,
                            trackColor = appTheme.primaryColor.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            lastExportPath?.let { path ->
                Text(
                    text = AppStrings.videoSavedAt(path = "$path"),
                    color = appTheme.textMutedColor, fontSize = 10.5.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }

            if (showExportGate) {
                com.lampo.note.monetization.PremiumUnlockDialog(
                    feature = com.lampo.note.monetization.PremiumFeature.VIDEO_EXPORT,
                    onDismiss = { showExportGate = false },
                    onUnlocked = { showExportGate = false }
                )
            }

            Button(
                onClick = {
                    if (isExporting) return@Button
                    if (!com.lampo.note.monetization.PremiumGate.isUnlocked(context, com.lampo.note.monetization.PremiumFeature.VIDEO_EXPORT)) {
                        showExportGate = true
                        return@Button
                    }
                    isExporting = true
                    exportProgress = 0f
                    lastExportPath = null
                    scope.launch {
                        try {
                            val outFile = StoryVideoRenderer.outputFile(context, noteTitle)
                            withContext(Dispatchers.Default) {
                                StoryVideoRenderer.export(context, spec, outFile) { value ->
                                    exportProgress = value.coerceIn(0f, 1f)
                                    if (!isActive) throw CancellationException("export cancelled")
                                }
                            }
                            exportProgress = 1f
                            isExporting = false
                            lastExportPath = outFile.absolutePath
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", outFile)
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "video/mp4"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, spec.displayTitle)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    share,
                                    AppStrings.shareStoryVideo()
                                )
                            )
                            Toast.makeText(
                                context,
                                AppStrings.videoSavedToMovies(),
                                Toast.LENGTH_LONG
                            ).show()
                        } catch (c: CancellationException) {
                            isExporting = false
                            throw c
                        } catch (t: Throwable) {
                            isExporting = false
                            Toast.makeText(
                                context,
                                (AppStrings.videoExportFailedPrefix()) + (t.message ?: t.javaClass.simpleName),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_export_story_video")
            ) {
                Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = AppStrings.exportShareStoryVideo(),
                    color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun Modifier.pointerSeek(onSeek: (Float) -> Unit): Modifier = this
    .pointerInput(Unit) {
        detectTapGestures { offset ->
            onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
        }
    }
    .pointerInput(Unit) {
        detectHorizontalDragGestures { change, _ ->
            onSeek((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
        }
    }
