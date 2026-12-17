/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import android.widget.Toast
import com.lampo.note.ui.strings
import com.lampo.note.ui.LocalAppLanguage
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.reader.PronunciationRule
import com.lampo.note.reader.ReaderSpeakerEngine
import com.lampo.note.reader.ReadingStyle
import com.lampo.note.reader.SupportedLanguage
import com.lampo.note.reader.VoiceGender
import com.lampo.note.reader.VoiceItem
import com.lampo.note.ui.theme.LocalAppTheme

enum class VoiceSheetTab(val title: String) {
    VOICES("Voices"),
    STYLES("Reading Style"),
    SPEED_OPTIONS("Pacing & Options"),
    PRONUNCIATION("Pronunciation")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceSettingsSheet(
    readerSpeaker: ReaderSpeakerEngine,
    initialTab: VoiceSheetTab = VoiceSheetTab.VOICES,
    onSavePronunciations: (List<PronunciationRule>) -> Unit = {},
    onDismiss: () -> Unit
) {
    val currentTheme = LocalAppTheme.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var currentTab by remember { mutableStateOf(initialTab) }

    // Observed engine states
    val availableVoices by readerSpeaker.availableVoices.collectAsState()
    val selectedVoice by readerSpeaker.selectedVoice.collectAsState()
    val currentStyle by readerSpeaker.readingStyle.collectAsState()
    val speechRate by readerSpeaker.speechRate.collectAsState()
    val readEntireStory by readerSpeaker.readEntireStory.collectAsState()
    val smartReading by readerSpeaker.enableSmartReading.collectAsState()
    val multiSpeakerPitch by readerSpeaker.enableMultiSpeakerPitch.collectAsState()
    val cloudVoiceEnabled by readerSpeaker.cloudVoiceEnabled.collectAsState()
    val pronunciationRules by readerSpeaker.pronunciationRules.collectAsState()
    val previewingVoiceId by readerSpeaker.previewingVoiceId.collectAsState()

    // Language filter for voices list
    var selectedLanguageFilter by remember {
        mutableStateOf(selectedVoice?.language ?: SupportedLanguage.ARABIC)
    }

    // Pronunciation dialog
    var showAddPronunciationDialog by remember { mutableStateOf(false) }
    var newWordInput by remember { mutableStateOf("") }
    var newPronounceInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = {
            readerSpeaker.stopPreview()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = currentTheme.cardColor,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = currentTheme.primaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LocalAppLanguage.current.strings().voiceReaderStudio(),
                        color = currentTheme.textPrimaryColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = {
                        readerSpeaker.stopPreview()
                        onDismiss()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = LocalAppLanguage.current.strings().cdClose(),
                        tint = currentTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VoiceSheetTab.entries) { tab ->
                    val isSelected = currentTab == tab
                    Surface(
                        onClick = { currentTab = tab },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) currentTheme.primaryColor else currentTheme.surfaceColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = tab.title,
                            color = if (isSelected) {
                                if (currentTheme.isLight) Color.White else currentTheme.backgroundColor
                            } else currentTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab Content
            when (currentTab) {
                VoiceSheetTab.VOICES -> {
                    VoiceSelectionContent(
                        availableVoices = availableVoices,
                        selectedVoice = selectedVoice,
                        selectedLanguage = selectedLanguageFilter,
                        previewingVoiceId = previewingVoiceId,
                        onSelectLanguage = { selectedLanguageFilter = it },
                        onSelectVoice = { readerSpeaker.selectVoice(it) },
                        onPreviewVoice = { readerSpeaker.previewVoice(it) },
                        onStopPreview = { readerSpeaker.stopPreview() }
                    )
                }
                VoiceSheetTab.STYLES -> {
                    ReadingStylesContent(
                        currentStyle = currentStyle,
                        onSelectStyle = { readerSpeaker.setReadingStyle(it) }
                    )
                }
                VoiceSheetTab.SPEED_OPTIONS -> {
                    SpeedAndOptionsContent(
                        speechRate = speechRate,
                        readEntireStory = readEntireStory,
                        smartReading = smartReading,
                        multiSpeakerPitch = multiSpeakerPitch,
                        cloudVoiceEnabled = cloudVoiceEnabled,
                        cacheSize = readerSpeaker.cacheManager.getFormattedCacheSize(),
                        onSetRate = { readerSpeaker.setSpeechRate(it) },
                        onSetReadEntire = { readerSpeaker.setReadEntireStory(it) },
                        onSetSmartReading = { readerSpeaker.setSmartReading(it) },
                        onSetMultiSpeaker = { readerSpeaker.setMultiSpeakerPitch(it) },
                        onSetCloudVoice = { readerSpeaker.setCloudVoiceEnabled(it) },
                        onClearCache = {
                            val ok = readerSpeaker.clearAudioCache()
                            Toast.makeText(context, if (ok) "Voice cache cleared" else "Failed to clear cache", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                VoiceSheetTab.PRONUNCIATION -> {
                    PronunciationContent(
                        rules = pronunciationRules,
                        onAddRuleClick = { showAddPronunciationDialog = true },
                        onRemoveRule = { rule ->
                            readerSpeaker.removePronunciationRule(rule)
                            onSavePronunciations(readerSpeaker.pronunciationRules.value)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Add Pronunciation Substitution Dialog
    if (showAddPronunciationDialog) {
        AlertDialog(
            onDismissRequest = { showAddPronunciationDialog = false },
            title = {
                Text(
                    text = LocalAppLanguage.current.strings().addCustomPronunciation(),
                    color = currentTheme.textPrimaryColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = LocalAppLanguage.current.strings().phoneticHint(),
                        color = currentTheme.textMutedColor,
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = newWordInput,
                        onValueChange = { newWordInput = it },
                        label = { Text(LocalAppLanguage.current.strings().wordInTextLabel()) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPronounceInput,
                        onValueChange = { newPronounceInput = it },
                        label = { Text(LocalAppLanguage.current.strings().pronounceAsExampleLabel()) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newWordInput.isNotBlank() && newPronounceInput.isNotBlank()) {
                            readerSpeaker.addPronunciationRule(newWordInput.trim(), newPronounceInput.trim())
                            onSavePronunciations(readerSpeaker.pronunciationRules.value)
                            newWordInput = ""
                            newPronounceInput = ""
                            showAddPronunciationDialog = false
                            Toast.makeText(context, "Pronunciation saved", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryColor)
                ) {
                    Text(LocalAppLanguage.current.strings().save(), color = if (currentTheme.isLight) Color.White else currentTheme.backgroundColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPronunciationDialog = false }) {
                    Text(LocalAppLanguage.current.strings().cancel(), color = currentTheme.textMutedColor)
                }
            }
        )
    }
}

@Composable
private fun VoiceSelectionContent(
    availableVoices: List<VoiceItem>,
    selectedVoice: VoiceItem?,
    selectedLanguage: SupportedLanguage,
    previewingVoiceId: String?,
    onSelectLanguage: (SupportedLanguage) -> Unit,
    onSelectVoice: (VoiceItem) -> Unit,
    onPreviewVoice: (VoiceItem) -> Unit,
    onStopPreview: () -> Unit
) {
    val currentTheme = LocalAppTheme.current

    Column(modifier = Modifier.fillMaxWidth()) {
        // Language Selector Chips (Arabic first)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Prioritize Arabic, then English, then remaining
            val orderedLanguages = listOf(SupportedLanguage.ARABIC, SupportedLanguage.ENGLISH) +
                    SupportedLanguage.entries.filter { it != SupportedLanguage.ARABIC && it != SupportedLanguage.ENGLISH }

            items(orderedLanguages) { lang ->
                val isLangSelected = selectedLanguage == lang
                Surface(
                    onClick = { onSelectLanguage(lang) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isLangSelected) currentTheme.primaryColor.copy(alpha = 0.2f) else currentTheme.surfaceColor,
                    border = BorderStroke(
                        1.dp,
                        if (isLangSelected) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = lang.flag, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = lang.displayName,
                            color = if (isLangSelected) currentTheme.primaryColor else currentTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = if (isLangSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Filter voices for selected language
        val filteredVoices = availableVoices.filter { it.language == selectedLanguage }

        if (filteredVoices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = LocalAppLanguage.current.strings().noVoiceInstalled(selectedLanguage.displayName),
                        color = currentTheme.textMutedColor,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = LocalAppLanguage.current.strings().defaultEngineNote(),
                        color = currentTheme.textMutedColor.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredVoices) { voice ->
                    val isSelected = selectedVoice?.id == voice.id
                    val isPreviewing = previewingVoiceId == voice.id

                    Surface(
                        onClick = { onSelectVoice(voice) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) currentTheme.primaryColor.copy(alpha = 0.15f) else currentTheme.surfaceColor,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_item_${voice.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = voice.displayName,
                                        color = currentTheme.textPrimaryColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    // Badge for offline / AI cloud
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (voice.isCloudVoice) currentTheme.accentColor.copy(alpha = 0.2f) else currentTheme.cardBorderColor.copy(alpha = 0.3f)
                                    ) {
                                        Text(
                                            text = if (voice.isCloudVoice) "AI Cloud" else "Offline",
                                            color = if (voice.isCloudVoice) currentTheme.accentColor else currentTheme.textMutedColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = voice.subDescription,
                                    color = currentTheme.textMutedColor,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Preview Button
                            IconButton(
                                onClick = {
                                    if (isPreviewing) onStopPreview() else onPreviewVoice(voice)
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isPreviewing) currentTheme.primaryColor else currentTheme.surfaceColor)
                            ) {
                                Icon(
                                    imageVector = if (isPreviewing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = LocalAppLanguage.current.strings().cdPreviewVoice(),
                                    tint = if (isPreviewing) {
                                        if (currentTheme.isLight) Color.White else currentTheme.backgroundColor
                                    } else currentTheme.primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingStylesContent(
    currentStyle: ReadingStyle,
    onSelectStyle: (ReadingStyle) -> Unit
) {
    val currentTheme = LocalAppTheme.current

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 340.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ReadingStyle.entries) { style ->
            val isSelected = currentStyle == style
            val icon = getStyleIcon(style)

            Surface(
                onClick = { onSelectStyle(style) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) currentTheme.primaryColor.copy(alpha = 0.16f) else currentTheme.surfaceColor,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("style_item_${style.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) currentTheme.primaryColor else currentTheme.surfaceColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) (if (currentTheme.isLight) Color.White else currentTheme.backgroundColor) else currentTheme.primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.displayName,
                            color = currentTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = style.description,
                            color = currentTheme.textMutedColor,
                            fontSize = 11.sp
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = LocalAppLanguage.current.strings().cdSelected(),
                            tint = currentTheme.primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun getStyleIcon(style: ReadingStyle): ImageVector {
    return when (style) {
        ReadingStyle.NATURAL -> Icons.Default.RecordVoiceOver
        ReadingStyle.STORYTELLING -> Icons.Default.AutoStories
        ReadingStyle.CALM -> Icons.Default.Spa
        ReadingStyle.DRAMATIC -> Icons.Default.TheaterComedy
        ReadingStyle.POETRY -> Icons.Default.Favorite
        ReadingStyle.BROADCAST -> Icons.Default.Campaign
        ReadingStyle.CONVERSATION -> Icons.Default.Forum
        ReadingStyle.FAST -> Icons.Default.Speed
        ReadingStyle.STUDY -> Icons.AutoMirrored.Filled.MenuBook
    }
}

@Composable
private fun SpeedAndOptionsContent(
    speechRate: Float,
    readEntireStory: Boolean,
    smartReading: Boolean,
    multiSpeakerPitch: Boolean,
    cloudVoiceEnabled: Boolean,
    cacheSize: String,
    onSetRate: (Float) -> Unit,
    onSetReadEntire: (Boolean) -> Unit,
    onSetSmartReading: (Boolean) -> Unit,
    onSetMultiSpeaker: (Boolean) -> Unit,
    onSetCloudVoice: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val currentTheme = LocalAppTheme.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Speed presets
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LocalAppLanguage.current.strings().narrationSpeed(),
                    color = currentTheme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${"%.2f".format(speechRate)}x",
                    color = currentTheme.primaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { preset ->
                    val isSelected = kotlin.math.abs(speechRate - preset) < 0.05f
                    Surface(
                        onClick = { onSetRate(preset) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) currentTheme.primaryColor else currentTheme.surfaceColor,
                        border = BorderStroke(1.dp, if (isSelected) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${preset}x",
                            color = if (isSelected) (if (currentTheme.isLight) Color.White else currentTheme.backgroundColor) else currentTheme.textPrimaryColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 6.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = speechRate,
                onValueChange = { onSetRate(it) },
                valueRange = 0.5f..2.0f,
                colors = SliderDefaults.colors(
                    thumbColor = currentTheme.primaryColor,
                    activeTrackColor = currentTheme.primaryColor,
                    inactiveTrackColor = currentTheme.cardBorderColor.copy(alpha = 0.3f)
                )
            )
        }

        // Mode switches
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = currentTheme.surfaceColor,
            border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Read Entire Story vs Chapter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LocalAppLanguage.current.strings().readEntireStory(),
                            color = currentTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (readEntireStory) "Continues seamlessly from chapter to chapter" else "Stops at the end of the current chapter",
                            color = currentTheme.textMutedColor,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = readEntireStory,
                        onCheckedChange = onSetReadEntire,
                        colors = SwitchDefaults.colors(checkedThumbColor = currentTheme.primaryColor)
                    )
                }

                // Smart Reading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LocalAppLanguage.current.strings().smartReading(),
                            color = currentTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().smartReadingDesc(),
                            color = currentTheme.textMutedColor,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = smartReading,
                        onCheckedChange = onSetSmartReading,
                        colors = SwitchDefaults.colors(checkedThumbColor = currentTheme.primaryColor)
                    )
                }

                // Multi-Speaker Pitch Differentiation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LocalAppLanguage.current.strings().multiSpeakerPitch(),
                            color = currentTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().multiSpeakerPitchDesc(),
                            color = currentTheme.textMutedColor,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = multiSpeakerPitch,
                        onCheckedChange = onSetMultiSpeaker,
                        colors = SwitchDefaults.colors(checkedThumbColor = currentTheme.primaryColor)
                    )
                }
            }
        }

        // Privacy & Cloud Voice
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = currentTheme.surfaceColor,
            border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (cloudVoiceEnabled) Icons.Default.Cloud else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (cloudVoiceEnabled) currentTheme.accentColor else currentTheme.textMutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = LocalAppLanguage.current.strings().aiCloudVoices(),
                                color = currentTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (cloudVoiceEnabled) "Text may be synthesized using secure cloud voices" else "Offline Voice: Your text stays 100% on this device",
                                color = currentTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = cloudVoiceEnabled,
                        onCheckedChange = onSetCloudVoice,
                        colors = SwitchDefaults.colors(checkedThumbColor = currentTheme.accentColor)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Cache size & clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = LocalAppLanguage.current.strings().audioCacheLabel(cacheSize.toString()),
                        color = currentTheme.textMutedColor,
                        fontSize = 11.sp
                    )

                    TextButton(onClick = onClearCache) {
                        Text(
                            text = LocalAppLanguage.current.strings().clearCache(),
                            color = currentTheme.accentColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PronunciationContent(
    rules: List<PronunciationRule>,
    onAddRuleClick: () -> Unit,
    onRemoveRule: (PronunciationRule) -> Unit
) {
    val currentTheme = LocalAppTheme.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = LocalAppLanguage.current.strings().customPronRules(),
                    color = currentTheme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = LocalAppLanguage.current.strings().customPronRulesDesc(),
                    color = currentTheme.textMutedColor,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = onAddRuleClick,
                colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (currentTheme.isLight) Color.White else currentTheme.backgroundColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = LocalAppLanguage.current.strings().addRule(),
                    color = if (currentTheme.isLight) Color.White else currentTheme.backgroundColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (rules.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = LocalAppLanguage.current.strings().noRulesYet(),
                    color = currentTheme.textMutedColor,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(rules) { rule ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = currentTheme.surfaceColor,
                        border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = rule.word,
                                    color = currentTheme.textPrimaryColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "→",
                                    color = currentTheme.primaryColor,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rule.pronounceAs,
                                    color = currentTheme.primaryColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            IconButton(
                                onClick = { onRemoveRule(rule) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = LocalAppLanguage.current.strings().cdRemoveRule(),
                                    tint = currentTheme.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
