/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ai.GeminiWritingAssistant
import com.lampo.note.ai.OfflinePrompts
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.BioluminescentCyan
import com.lampo.note.ui.theme.CosmicCardBorder
import com.lampo.note.ui.theme.CosmicCardSurface
import com.lampo.note.ui.theme.NebulaViolet
import com.lampo.note.ui.theme.OceanTeal
import com.lampo.note.ui.theme.OceanTrenchSurface
import com.lampo.note.ui.theme.SolarGold
import com.lampo.note.ui.theme.StarWhite
import com.lampo.note.ui.theme.StardustMuted
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CosmicMuseSheet(
    assistant: GeminiWritingAssistant,
    currentNoteTitle: String,
    currentNoteContent: String,
    onInsertText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLang = LocalAppLanguage.current

    val categories = listOf(
        "All",
        "Cosmic & Sci-Fi Stories",
        "Deep Ocean Reflections",
        "Creative Ideas & Inventions",
        "Midnight Journal & Peace",
        "Philosophy & Wonder",
        "Work, Flow & Clarity"
    )

    var selectedCategory by remember { mutableStateOf("All") }
    var currentPrompt by remember {
        mutableStateOf(OfflinePrompts.getRandomPrompt(null))
    }

    var isGeneratingAI by remember { mutableStateOf(false) }
    var aiSuggestionResult by remember { mutableStateOf("") }
    var lastAppendedSentence by remember { mutableStateOf("") }
    var showAppendedFeedback by remember { mutableStateOf(false) }

    fun fetchNextAISuggestion() {
        scope.launch {
            isGeneratingAI = true
            val result = assistant.continueWriting(currentNoteTitle, currentNoteContent)
            aiSuggestionResult = result
            isGeneratingAI = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = OceanTrenchSurface,
        scrimColor = Color.Black.copy(alpha = 0.70f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NebulaViolet.copy(alpha = 0.28f))
                        .border(1.dp, NebulaViolet.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = AppStrings.cdCosmicMuse(),
                        tint = BioluminescentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = AppStrings.museTitle(currentLang),
                        color = StarWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.museSubtitle(currentLang),
                        color = StardustMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Categories horizontal filter
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val displayCat = when (cat) {
                        "All" -> AppStrings.allNotes()
                        "Cosmic & Sci-Fi Stories" -> AppStrings.styleCosmicScifi()
                        "Deep Ocean Reflections" -> AppStrings.styleDeepOcean()
                        "Creative Ideas & Inventions" -> AppStrings.styleCreativeIdeas()
                        "Midnight Journal & Peace" -> AppStrings.styleMidnightPeace()
                        "Philosophy & Wonder" -> AppStrings.stylePhilosophy()
                        "Work, Flow & Clarity" -> AppStrings.styleFocusFlow()
                        else -> cat
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) NebulaViolet.copy(alpha = 0.35f)
                                else CosmicCardSurface
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) BioluminescentCyan else CosmicCardBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedCategory = cat
                                currentPrompt = OfflinePrompts.getRandomPrompt(if (cat == "All") null else cat)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = displayCat,
                            color = if (isSelected) StarWhite else StardustMuted,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Featured Prompt Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CosmicCardSurface)
                    .border(1.dp, CosmicCardBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentPrompt.title,
                            color = BioluminescentCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppStrings.cdNewSuggestion(),
                            tint = StardustMuted,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable {
                                    currentPrompt = OfflinePrompts.getRandomPrompt(
                                        if (selectedCategory == "All") null else selectedCategory
                                    )
                                }
                                .testTag("btn_refresh_prompt")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentPrompt.promptText,
                        color = StarWhite,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Starter Sentence box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(OceanTrenchSurface)
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = AppStrings.cdQuote(),
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentPrompt.starterSentence,
                                color = SolarGold,
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Inspiring Vocabulary Words
                    if (currentPrompt.inspiringVocabulary.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TextFields,
                                contentDescription = null,
                                tint = BioluminescentCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.inspiringWordsTitle(currentLang),
                                color = BioluminescentCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            currentPrompt.inspiringVocabulary.forEach { word ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(OceanTrenchSurface.copy(alpha = 0.8f))
                                        .border(0.8.dp, BioluminescentCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            onInsertText(" $word ")
                                            Toast.makeText(context, "+ $word", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = BioluminescentCyan,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = word,
                                            color = StarWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                onInsertText("\n\n${currentPrompt.starterSentence} ")
                                lastAppendedSentence = currentPrompt.starterSentence
                                showAppendedFeedback = true
                                currentPrompt = OfflinePrompts.getRandomPrompt(
                                    if (selectedCategory == "All") null else selectedCategory
                                )
                                Toast.makeText(context, AppStrings.appendedSuccess(currentLang), Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BioluminescentCyan,
                                contentColor = OceanTrenchSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_insert_starter")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.appendToNote(currentLang), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // AI Co-writer / Continuation feature with abundant word paragraphs
            Text(
                text = AppStrings.inspireFromWriting(currentLang),
                color = StarWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        fetchNextAISuggestion()
                    },
                    enabled = !isGeneratingAI,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicCardSurface,
                        contentColor = NebulaViolet
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NebulaViolet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .testTag("btn_continue_writing")
                ) {
                    if (isGeneratingAI) {
                        CircularProgressIndicator(
                            color = NebulaViolet,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(AppStrings.inspireNextLine(currentLang), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showAppendedFeedback) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OceanTeal.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = OceanTeal, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.appendedSuccess(currentLang),
                        color = StarWhite,
                        fontSize = 12.sp
                    )
                }
            }

            if (aiSuggestionResult.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicCardSurface)
                        .border(1.dp, NebulaViolet, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.cosmicInspiration(currentLang),
                                color = NebulaViolet,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = AppStrings.cdSuggestAnother(),
                                tint = StardustMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { fetchNextAISuggestion() }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = aiSuggestionResult,
                            color = StarWhite,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { fetchNextAISuggestion() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaViolet),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(AppStrings.nextSuggestion(currentLang), fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    onInsertText("\n\n$aiSuggestionResult")
                                    lastAppendedSentence = aiSuggestionResult
                                    showAppendedFeedback = true
                                    Toast.makeText(context, AppStrings.appendedSuccess(currentLang), Toast.LENGTH_SHORT).show()
                                    fetchNextAISuggestion()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NebulaViolet,
                                    contentColor = StarWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(AppStrings.appendToNote(currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
