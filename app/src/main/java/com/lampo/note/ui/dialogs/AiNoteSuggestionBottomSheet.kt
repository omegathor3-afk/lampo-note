/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ai.AiSuggestionMode
import com.lampo.note.ai.GeminiWritingAssistant
import com.lampo.note.monetization.MonetizationManager
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.BioluminescentCyan
import com.lampo.note.ui.theme.CosmicCardBorder
import com.lampo.note.ui.theme.CosmicCardSurface
import com.lampo.note.ui.theme.DeepAbyssDark
import com.lampo.note.ui.theme.NebulaViolet
import com.lampo.note.ui.theme.OceanTeal
import com.lampo.note.ui.theme.OceanTrenchSurface
import com.lampo.note.ui.theme.SolarGold
import com.lampo.note.ui.theme.StarWhite
import com.lampo.note.ui.theme.StardustMuted
import kotlinx.coroutines.launch

/**
 * Bottom sheet component that triggers an AI text suggestion generator
 * using Gemini to help finish or expand upon the current note content.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiNoteSuggestionBottomSheet(
    assistant: GeminiWritingAssistant,
    currentNoteTitle: String,
    currentNoteContent: String,
    onAppendText: (String) -> Unit,
    onReplaceText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLang = LocalAppLanguage.current
    val monetizationState by MonetizationManager.state.collectAsState()

    var selectedMode by remember { mutableStateOf(AiSuggestionMode.EXPAND_CONTENT) }
    var selectedTone by remember { mutableStateOf("Cosmic & Poetic") }
    var customInstruction by remember { mutableStateOf("") }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedSuggestion by remember { mutableStateOf("") }
    var lastCopied by remember { mutableStateOf(false) }

    val tones = listOf(
        "Cosmic & Poetic",
        "Deep & Reflective",
        "Clear & Concise",
        "Creative Story"
    )

    fun runGeneration() {
        // Without a model in the build this sheet produces the app's own canned ideas,
        // so it must not ask for ads or a daily allowance in exchange for them.
        if (com.lampo.note.ai.AiAvailability.hasModel) {
            val state = MonetizationManager.state.value
            if (!state.isAiAccessActive) {
                Toast.makeText(context, "AI pass expired. Watch 2 ads to unlock for 24 hours.", Toast.LENGTH_LONG).show()
                return
            }
            if (!MonetizationManager.consumeAiUsage()) {
                Toast.makeText(context, AppStrings.dailyAiLimitReached(currentLang), Toast.LENGTH_LONG).show()
                return
            }
        }
        scope.launch {
            isGenerating = true
            lastCopied = false
            val result = assistant.generateNoteSuggestion(
                mode = selectedMode,
                tone = selectedTone,
                currentTitle = currentNoteTitle,
                currentContent = currentNoteContent,
                customInstruction = if (selectedMode == AiSuggestionMode.CUSTOM_PROMPT) customInstruction else null
            )
            generatedSuggestion = result
            isGenerating = false
        }
    }

    val noteWords = remember(currentNoteContent) {
        if (currentNoteContent.isBlank()) 0 else currentNoteContent.trim().split(Regex("\\s+")).size
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = OceanTrenchSurface,
        scrimColor = Color.Black.copy(alpha = 0.75f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(StardustMuted.copy(alpha = 0.4f))
            )
        },
        modifier = Modifier.testTag("ai_suggestion_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
                // Sheet content lives in its own window, so the resource-id
                // mapping from MainActivity does not reach it; opt in again here
                // or uiautomator cannot see the chips or the generate button.
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        NebulaViolet.copy(alpha = 0.45f),
                                        BioluminescentCyan.copy(alpha = 0.35f)
                                    )
                                )
                            )
                            .border(1.dp, BioluminescentCyan.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = if (com.lampo.note.ai.AiAvailability.hasModel) AppStrings.cdGeminiAi() else (AppStrings.writingIdeas()),
                            tint = BioluminescentCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (com.lampo.note.ai.AiAvailability.hasModel) AppStrings.aiSheetTitle(currentLang) else AppStrings.writingIdeasFromApp(),
                            color = StarWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${AppStrings.aiSheetSubtitle(currentLang)} • ${monetizationState.remainingAiRequestsToday} / ${monetizationState.aiDailyLimit} uses left today",
                            color = StardustMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("btn_close_ai_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.cdClose(),
                        tint = StardustMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Current Note Overview Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CosmicCardSurface)
                    .border(1.dp, CosmicCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentNoteTitle.isNotBlank()) currentNoteTitle else AppStrings.untitledNote(),
                            color = StarWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        val snippet = if (currentNoteContent.isNotBlank()) {
                            currentNoteContent.replace("\n", " ").take(65) + if (currentNoteContent.length > 65) "..." else ""
                        } else {
                            AppStrings.noContentStarter()
                        }
                        Text(
                            text = snippet,
                            color = StardustMuted,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(OceanTeal.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$noteWords words",
                            color = OceanTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Mode Selector: Finish vs Expand vs Ideas vs Custom
            Text(
                text = if (!com.lampo.note.ai.AiAvailability.hasModel) (AppStrings.aiSuggestPrompt()) else AppStrings.aiGeminiPrompt(),
                color = StarWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Finish Note Chip
                val isFinish = selectedMode == AiSuggestionMode.FINISH_NOTE
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isFinish) BioluminescentCyan.copy(alpha = 0.22f) else CosmicCardSurface)
                        .border(
                            width = 1.dp,
                            color = if (isFinish) BioluminescentCyan else CosmicCardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedMode = AiSuggestionMode.FINISH_NOTE }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("chip_mode_finish"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = if (isFinish) BioluminescentCyan else StardustMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.aiActionFinish(currentLang),
                            color = if (isFinish) StarWhite else StardustMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isFinish) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                // Expand Content Chip
                val isExpand = selectedMode == AiSuggestionMode.EXPAND_CONTENT
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isExpand) NebulaViolet.copy(alpha = 0.35f) else CosmicCardSurface)
                        .border(
                            width = 1.dp,
                            color = if (isExpand) NebulaViolet else CosmicCardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedMode = AiSuggestionMode.EXPAND_CONTENT }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("chip_mode_expand"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = null,
                            tint = if (isExpand) NebulaViolet else StardustMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.aiActionExpand(currentLang),
                            color = if (isExpand) StarWhite else StardustMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isExpand) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                // Creative Ideas Chip
                val isIdeas = selectedMode == AiSuggestionMode.KEY_IDEAS
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isIdeas) SolarGold.copy(alpha = 0.22f) else CosmicCardSurface)
                        .border(
                            width = 1.dp,
                            color = if (isIdeas) SolarGold else CosmicCardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedMode = AiSuggestionMode.KEY_IDEAS }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("chip_mode_ideas"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = if (isIdeas) SolarGold else StardustMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.aiActionIdeas(currentLang),
                            color = if (isIdeas) StarWhite else StardustMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isIdeas) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                // Custom Prompt Chip
                val isCustom = selectedMode == AiSuggestionMode.CUSTOM_PROMPT
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCustom) OceanTeal.copy(alpha = 0.22f) else CosmicCardSurface)
                        .border(
                            width = 1.dp,
                            color = if (isCustom) OceanTeal else CosmicCardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedMode = AiSuggestionMode.CUSTOM_PROMPT }
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("chip_mode_custom"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = if (isCustom) OceanTeal else StardustMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.aiActionCustom(currentLang),
                            color = if (isCustom) StarWhite else StardustMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isCustom) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Custom instruction field if custom mode selected
            AnimatedVisibility(visible = selectedMode == AiSuggestionMode.CUSTOM_PROMPT) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    OutlinedTextField(
                        value = customInstruction,
                        onValueChange = { customInstruction = it },
                        placeholder = {
                            Text(
                                text = AppStrings.aiCustomPlaceholder(currentLang),
                                color = StardustMuted.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        },
                        textStyle = TextStyle(color = StarWhite, fontSize = 13.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanTeal,
                            unfocusedBorderColor = CosmicCardBorder,
                            focusedContainerColor = CosmicCardSurface,
                            unfocusedContainerColor = CosmicCardSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("input_custom_ai_prompt")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tone Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.aiToneLabel(currentLang),
                    color = StardustMuted,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(tones) { tone ->
                    val isSelected = selectedTone == tone
                    val displayTone = when (tone) {
                        "Cosmic & Poetic" -> AppStrings.styleCosmicPoetic()
                        "Deep & Reflective" -> AppStrings.styleDeepReflective()
                        "Clear & Concise" -> AppStrings.styleClearConcise()
                        "Creative Story" -> AppStrings.styleCreativeStory()
                        else -> tone
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) NebulaViolet.copy(alpha = 0.35f) else CosmicCardSurface)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) BioluminescentCyan else CosmicCardBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTone = tone }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = displayTone,
                            color = if (isSelected) StarWhite else StardustMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Trigger AI Generation Button
            Button(
                onClick = { runGeneration() },
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BioluminescentCyan,
                    contentColor = DeepAbyssDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_ai_generate")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = DeepAbyssDark,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (com.lampo.note.ai.AiAvailability.hasModel) AppStrings.aiGenerating(currentLang) else AppStrings.aiPreparingIdeas(),
                        color = DeepAbyssDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (com.lampo.note.ai.AiAvailability.hasModel) AppStrings.aiGenerateBtn(currentLang) else AppStrings.aiSuggestIdeas(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Generated Result Card
            if (generatedSuggestion.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                val suggestionWords = remember(generatedSuggestion) {
                    generatedSuggestion.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CosmicCardSurface)
                        .border(1.dp, NebulaViolet.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                        .padding(16.dp)
                        .testTag("card_ai_suggestion_result")
                ) {
                    Column {
                        // Result Card Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = NebulaViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (selectedMode) {
                                        AiSuggestionMode.FINISH_NOTE -> AppStrings.aiActionFinish(currentLang)
                                        AiSuggestionMode.EXPAND_CONTENT -> AppStrings.aiActionExpand(currentLang)
                                        AiSuggestionMode.KEY_IDEAS -> AppStrings.aiActionIdeas(currentLang)
                                        AiSuggestionMode.CUSTOM_PROMPT -> AppStrings.aiActionCustom(currentLang)
                                    },
                                    color = NebulaViolet,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "• $suggestionWords words",
                                    color = StardustMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Copy Button
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clipLabel = if (com.lampo.note.ai.AiAvailability.hasModel) "Gemini Suggestion" else "Writing ideas"
                                        val clip = ClipData.newPlainText(clipLabel, generatedSuggestion)
                                        clipboard.setPrimaryClip(clip)
                                        lastCopied = true
                                        Toast.makeText(context, AppStrings.aiCopiedToast(currentLang), Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(28.dp).testTag("btn_ai_copy")
                                ) {
                                    Icon(
                                        imageVector = if (lastCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = AppStrings.cdCopySuggestion(),
                                        tint = if (lastCopied) OceanTeal else StardustMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Regenerate Button
                                IconButton(
                                    onClick = { runGeneration() },
                                    enabled = !isGenerating,
                                    modifier = Modifier.size(28.dp).testTag("btn_ai_regenerate")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = AppStrings.cdRegenerateSuggestion(),
                                        tint = StardustMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Suggestion Text
                        Text(
                            text = generatedSuggestion,
                            color = StarWhite,
                            fontSize = 13.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Action Buttons: Append or Replace
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onReplaceText(generatedSuggestion)
                                    Toast.makeText(context, "Note content updated", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, StardustMuted.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .testTag("btn_ai_replace")
                            ) {
                                Text(
                                    text = AppStrings.aiReplaceBtn(currentLang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    onAppendText(generatedSuggestion)
                                    Toast.makeText(context, AppStrings.appendedSuccess(currentLang), Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NebulaViolet,
                                    contentColor = StarWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("btn_ai_append")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PostAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.aiAppendBtn(currentLang),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
