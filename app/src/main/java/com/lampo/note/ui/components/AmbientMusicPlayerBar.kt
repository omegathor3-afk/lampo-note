/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import com.lampo.note.audio.displayTitle
import com.lampo.note.audio.displaySubtitle
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.audio.AmbientTrack
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.audio.MusicCategory
import com.lampo.note.audio.MusicLibraryStore
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.strings
import com.lampo.note.ui.theme.LocalAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbientMusicPlayerBar(
    audioEngine: CosmicAudioEngine,
    modifier: Modifier = Modifier
) {
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val isPlaying by audioEngine.isPlaying.collectAsState()
    val currentTrack by audioEngine.currentTrack.collectAsState()
    val volume by audioEngine.volume.collectAsState()
    val boostEnabled by audioEngine.boostEnabled.collectAsState()

    var showTrackSheet by remember { mutableStateOf(false) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var addTrackFor by remember { mutableStateOf<AmbientTrack?>(null) }
    var showInlineVolume by remember { mutableStateOf(false) }
    val favorites by audioEngine.favorites.collectAsState()
    val userPlaylists by MusicLibraryStore.playlistsFlow.collectAsState()
    var selectedCategoryFilter by remember { mutableStateOf<MusicCategory?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_eq")
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2Height by infiniteTransition.animateFloat(
        initialValue = 18f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3Height by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    // Nothing playing: one small control, not a band across the screen saying so.
    // The full bar comes back the moment something actually plays.
    if (!isPlaying) {
        Surface(
            onClick = { showTrackSheet = true },
            shape = CircleShape,
            color = appTheme.cardColor,
            border = BorderStroke(1.dp, appTheme.cardBorderColor),
            modifier = modifier.testTag("ambient_music_compact")
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = currentLang.strings().cdAmbientMusicStatus(),
                tint = appTheme.primaryColor,
                modifier = Modifier
                    .padding(9.dp)
                    .size(22.dp)
            )
        }
    }

    if (isPlaying) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        appTheme.surfaceColor.copy(alpha = 0.96f),
                        appTheme.cardColor.copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        if (isPlaying) appTheme.primaryColor.copy(alpha = 0.75f) else appTheme.primaryColor.copy(alpha = 0.35f),
                        if (isPlaying) appTheme.accentColor.copy(alpha = 0.75f) else appTheme.accentColor.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("ambient_music_player_bar")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Track Info & Equalizer Icon (clickable to open full library sheet)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showNowPlaying = true }
                        .padding(vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPlaying) appTheme.primaryColor.copy(alpha = 0.22f)
                                else appTheme.cardColor
                            )
                            .border(
                                width = 1.2.dp,
                                color = if (isPlaying) appTheme.primaryColor else appTheme.cardBorderColor,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPlaying) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(bar1Height.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(appTheme.primaryColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(bar2Height.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(appTheme.accentColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(bar3Height.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(appTheme.secondaryColor)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = getTrackIcon(currentTrack),
                                contentDescription = currentLang.strings().cdAmbientMusicStatus(),
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(9.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = currentTrack.title,
                            color = appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "\u00b7",
                            color = appTheme.textMutedColor.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPlaying) AppStrings.playingNow(currentLang) else AppStrings.tapToPlay(currentLang),
                            color = if (isPlaying) appTheme.primaryColor.copy(alpha = 0.9f) else appTheme.textMutedColor,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick Play / Volume / Next Controls
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showInlineVolume = !showInlineVolume },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_toggle_ambient_volume")
                    ) {
                        Icon(
                            imageVector = when {
                                volume <= 0.01f -> Icons.AutoMirrored.Filled.VolumeMute
                                volume < 0.5f -> Icons.AutoMirrored.Filled.VolumeDown
                                else -> Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = currentLang.strings().cdVolume(),
                            tint = if (showInlineVolume) appTheme.primaryColor else appTheme.textMutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val tracks = AmbientTrack.values()
                            val nextIndex = (tracks.indexOf(currentTrack) + 1) % tracks.size
                            audioEngine.setTrack(tracks[nextIndex])
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_next_ambient_track")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = currentLang.strings().cdNextTrack(),
                            tint = appTheme.textMutedColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPlaying) appTheme.primaryColor
                                else appTheme.cardColor
                            )
                            .border(
                                1.dp,
                                if (isPlaying) appTheme.primaryColor else appTheme.primaryColor.copy(alpha = 0.6f),
                                CircleShape
                            )
                            .clickable { audioEngine.togglePlayPause() }
                            .testTag("btn_toggle_play_ambient"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) currentLang.strings().actionPause() else currentLang.strings().actionPlay(),
                            tint = if (isPlaying) (if (appTheme.isLight) Color.White else appTheme.backgroundColor) else appTheme.textPrimaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Integrated Inline Volume Slider Row directly inside main interface bar
            AnimatedVisibility(
                visible = showInlineVolume,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 4.dp, end = 4.dp)
                        .testTag("row_inline_volume_controls"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (volume > 0.05f) {
                                audioEngine.setVolume(0f)
                            } else {
                                audioEngine.setVolume(0.6f)
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_inline_mute_unmute")
                    ) {
                        Icon(
                            imageVector = if (volume <= 0.01f) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = currentLang.strings().cdVolume(),
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Slider(
                        value = volume,
                        onValueChange = { audioEngine.setVolume(it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = appTheme.primaryColor,
                            activeTrackColor = appTheme.primaryColor,
                            inactiveTrackColor = appTheme.cardBorderColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slider_inline_ambient_volume")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = currentLang.strings().volumePercent((volume * 100).toInt()),
                        color = appTheme.textPrimaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (boostEnabled) appTheme.accentColor.copy(alpha = 0.25f) else appTheme.cardColor)
                            .border(1.dp, if (boostEnabled) appTheme.accentColor else appTheme.cardBorderColor, RoundedCornerShape(8.dp))
                            .clickable { audioEngine.toggleBoost() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("btn_inline_speaker_boost")
                    ) {
                        Text(
                            text = if (boostEnabled) "+6dB" else "Boost",
                            color = if (boostEnabled) appTheme.accentColor else appTheme.textMutedColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    }

    // Expanded Music Library Sheet with Categories & Icons
    if (showTrackSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTrackSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = appTheme.surfaceColor,
            scrimColor = Color.Black.copy(alpha = 0.72f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 36.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.ambientSoundscapes(currentLang),
                            color = appTheme.textPrimaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.ambientDesc(currentLang),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    IconButton(
                        onClick = { audioEngine.togglePlayPause() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) appTheme.primaryColor else appTheme.cardColor)
                            .border(1.dp, appTheme.primaryColor, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = AppStrings.cdPlayPause(),
                            tint = if (isPlaying) (if (appTheme.isLight) Color.White else appTheme.backgroundColor) else appTheme.textPrimaryColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Music Categories Horizontal Filter
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // All Category
                    item {
                        val isSelected = selectedCategoryFilter == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) appTheme.primaryColor.copy(alpha = 0.25f)
                                    else appTheme.cardColor
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCategoryFilter = null }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = AppStrings.allPlaylists(count = "${AmbientTrack.values().size}"),
                                color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Categorized items
                    items(MusicCategory.values()) { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        val catTitle = cat.titleFor(currentLang)
                        val trackCount = AmbientTrack.values().count { it.category == cat }
                        val catIcon = getCategoryIcon(cat)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) appTheme.secondaryColor.copy(alpha = 0.35f)
                                    else appTheme.cardColor
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) appTheme.secondaryColor else appTheme.cardBorderColor,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCategoryFilter = cat }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = catTitle,
                                tint = if (isSelected) appTheme.accentColor else appTheme.textMutedColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$catTitle ($trackCount)",
                                color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Track list (filtered or all)
                val visibleTracks = AmbientTrack.values().filter { track ->
                    selectedCategoryFilter == null || track.category == selectedCategoryFilter
                }

                visibleTracks.forEach { track ->
                    val isSelected = track == currentTrack
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) appTheme.cardColor else Color.Transparent
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) appTheme.primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                audioEngine.setTrack(track)
                                if (!isPlaying) {
                                    audioEngine.play()
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val iconVector = getTrackIcon(track)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) appTheme.primaryColor.copy(alpha = 0.2f)
                                    else appTheme.cardColor
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = track.displayTitle(),
                                tint = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = track.displayTitle(),
                                    color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${track.category.titleFor(currentLang)}",
                                    color = appTheme.textMutedColor.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(
                                text = track.displaySubtitle(),
                                color = appTheme.textMutedColor.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }

                        IconButton(
                            onClick = { audioEngine.toggleFavorite(track) },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("btn_library_favorite_${track.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = if (favorites.contains(track.name)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = currentLang.strings().likedTracks(),
                                tint = if (favorites.contains(track.name)) Color(0xFFFF6B8A) else appTheme.textMutedColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        IconButton(
                            onClick = { addTrackFor = track },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("btn_library_add_playlist_${track.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = currentLang.strings().addToPlaylist(),
                                tint = appTheme.textMutedColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        if (isSelected && isPlaying) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = AppStrings.cdActiveTrack(),
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Speaker Boost Feature (+6dB)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(appTheme.cardColor)
                        .border(1.dp, if (boostEnabled) appTheme.accentColor.copy(alpha = 0.7f) else appTheme.cardBorderColor, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = AppStrings.cdSpeakerBoost(),
                                tint = if (boostEnabled) appTheme.accentColor else appTheme.textMutedColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = AppStrings.speakerBoost(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = AppStrings.speakerBoostDesc(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Switch(
                            checked = boostEnabled,
                            onCheckedChange = { audioEngine.toggleBoost() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                checkedTrackColor = appTheme.accentColor,
                                uncheckedThumbColor = appTheme.textMutedColor,
                                uncheckedTrackColor = appTheme.cardBorderColor
                            ),
                            modifier = Modifier.testTag("switch_speaker_boost")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Volume slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = AppStrings.cdVolume(),
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.volumePercent(currentLang, (volume * 100).toInt()),
                        color = appTheme.textPrimaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Slider(
                    value = volume,
                    onValueChange = { audioEngine.setVolume(it) },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = appTheme.primaryColor,
                        activeTrackColor = appTheme.primaryColor,
                        inactiveTrackColor = appTheme.cardBorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slider_ambient_volume")
                )
            }
        }
    }

    if (showNowPlaying) {
        NowPlayingSheet(
            audioEngine = audioEngine,
            onOpenLibrary = {
                showNowPlaying = false
                showTrackSheet = true
            },
            onDismiss = { showNowPlaying = false }
        )
    }

    addTrackFor?.let { track ->
        AddToPlaylistDialog(
            track = track,
            userPlaylists = userPlaylists,
            onPick = { playlistId ->
                MusicLibraryStore.setPlaylists(
                    userPlaylists.map { playlist ->
                        if (playlist.id == playlistId && !playlist.trackNames.contains(track.name)) {
                            playlist.copy(trackNames = playlist.trackNames + track.name)
                        } else {
                            playlist
                        }
                    }
                )
                addTrackFor = null
            },
            onDismiss = { addTrackFor = null }
        )
    }
}

fun getCategoryIcon(category: MusicCategory): ImageVector {
    return when (category) {
        MusicCategory.SPACE -> Icons.Default.RocketLaunch
        MusicCategory.DEEP_OCEAN -> Icons.Default.Waves
        MusicCategory.LOFI_CHILL -> Icons.Default.MusicNote
        MusicCategory.MEDITATION_FOCUS -> Icons.Default.SelfImprovement
        MusicCategory.CELESTIAL_NIGHT -> Icons.Default.Nightlight
        MusicCategory.COSMIC_NATURE -> Icons.Default.WaterDrop
    }
}

fun getTrackIcon(track: AmbientTrack): ImageVector {
    return when (track.icon) {
        "RocketLaunch" -> Icons.Default.RocketLaunch
        "SatelliteAlt" -> Icons.Default.SatelliteAlt
        "Star" -> Icons.Default.Star
        "AutoAwesome" -> Icons.Default.AutoAwesome
        "Waves" -> Icons.Default.Waves
        "WaterDrop" -> Icons.Default.WaterDrop
        "Diamond" -> Icons.Default.Diamond
        "Nightlight" -> Icons.Default.Nightlight
        "MusicNote" -> Icons.Default.MusicNote
        "LocalCafe" -> Icons.Default.LocalCafe
        "Bedtime" -> Icons.Default.Bedtime
        "SelfImprovement" -> Icons.Default.SelfImprovement
        "Spa" -> Icons.Default.Spa
        "Psychology" -> Icons.Default.Psychology
        "Air" -> Icons.Default.Air
        else -> Icons.Default.MusicNote
    }
}
