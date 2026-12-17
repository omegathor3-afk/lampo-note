/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.data.model.WritingType
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

/**
 * Mandatory "What do you want to write?" selection sheet.
 * Always shown before any new writing item is created.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingTypeSelectorSheet(
    onDismiss: () -> Unit,
    onSelectType: (type: WritingType, hasChapters: Boolean) -> Unit
) {
    val appTheme = LocalAppTheme.current
    val currentLang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Sub-flow state for types requiring additional configuration (e.g. Story -> Chapters)
    var selectedTypeForConfig by remember { mutableStateOf<WritingType?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        contentColor = appTheme.textPrimaryColor,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            AnimatedContent(
                targetState = selectedTypeForConfig,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "WritingTypeFlow"
            ) { configuredType ->
                if (configuredType == null) {
                    // STEP 1: CHOOSE WRITING TYPE
                    WritingTypePickerContent(
                        currentLang = currentLang,
                        onSelect = { type ->
                            if (type == WritingType.STORY) {
                                selectedTypeForConfig = type
                            } else {
                                onSelectType(type, false)
                            }
                        },
                        onClose = onDismiss
                    )
                } else if (configuredType == WritingType.STORY) {
                    // STEP 2: CONFIGURE STORY STRUCTURE (Chapters vs No Chapters)
                    StoryStructureConfigContent(
                        currentLang = currentLang,
                        onBack = { selectedTypeForConfig = null },
                        onSelectStructure = { hasChapters ->
                            onSelectType(WritingType.STORY, hasChapters)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WritingTypePickerContent(
    currentLang: AppLanguage,
    onSelect: (WritingType) -> Unit,
    onClose: () -> Unit
) {
    val appTheme = LocalAppTheme.current

    // Group writing types by category
    val categories = remember {
        listOf(
            "Storytelling & Fiction" to listOf(WritingType.STORY, WritingType.POETRY),
            "Dialogue & Spoken" to listOf(WritingType.CONVERSATION, WritingType.SCRIPT, WritingType.BROADCAST),
            "Organization & Structure" to listOf(WritingType.PLANNING, WritingType.IDEAS, WritingType.RESEARCH, WritingType.LIST),
            "Personal & Reflective" to listOf(WritingType.DIARY, WritingType.LETTER),
            "Open & Free" to listOf(WritingType.NOTE, WritingType.FREE_WRITING, WritingType.CUSTOM)
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.whatToWrite(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = appTheme.textPrimaryColor
                )
                Text(
                    text = AppStrings.selectFormatDesc(),
                    fontSize = 12.5.sp,
                    color = appTheme.textMutedColor
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("btn_close_writing_selector")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = AppStrings.close(currentLang),
                    tint = appTheme.textMutedColor
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Categorized List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            categories.forEach { (catTitle, types) ->
                val localizedCat = WritingType.getLocalizedCategory(catTitle, currentLang)
                item(key = catTitle) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = localizedCat.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = appTheme.primaryColor,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            types.forEach { type ->
                                WritingTypeItemRow(
                                    type = type,
                                    currentLang = currentLang,
                                    onClick = { onSelect(type) }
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
private fun WritingTypeItemRow(
    type: WritingType,
    currentLang: AppLanguage,
    onClick: () -> Unit
) {
    val appTheme = LocalAppTheme.current
    val localizedName = type.getLocalizedDisplayName(currentLang)
    val localizedSubtitle = type.getLocalizedSubtitle(currentLang)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = appTheme.backgroundColor.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, appTheme.cardBorderColor.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("writing_type_${type.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(appTheme.primaryColor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getIconForWritingType(type.iconName),
                    contentDescription = localizedName,
                    tint = appTheme.primaryColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = appTheme.textPrimaryColor
                )
                Text(
                    text = localizedSubtitle,
                    fontSize = 12.sp,
                    color = appTheme.textMutedColor,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun StoryStructureConfigContent(
    currentLang: AppLanguage,
    onBack: () -> Unit,
    onSelectStructure: (hasChapters: Boolean) -> Unit
) {
    val appTheme = LocalAppTheme.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        // Top row with Back
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = AppStrings.backToWritingTypes(),
                    tint = appTheme.textPrimaryColor
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = AppStrings.storyStructure(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = appTheme.textPrimaryColor
                )
                Text(
                    text = AppStrings.structurePrompt(),
                    fontSize = 12.sp,
                    color = appTheme.textMutedColor
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Plain prose first and primary: a man opening a note to write three
        // lines should not be walked into a chapter structure. Chapters is a
        // real choice and it stays, below, with its label kept as a description.
        Surface(
            onClick = { onSelectStructure(false) },
            shape = RoundedCornerShape(16.dp),
            color = appTheme.primaryColor.copy(alpha = 0.1f),
            border = BorderStroke(1.5.dp, appTheme.primaryColor.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("story_structure_no_chapters")
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(appTheme.primaryColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = AppStrings.noChapters(),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.noChapters(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = appTheme.textPrimaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.noChaptersDesc(),
                        fontSize = 12.5.sp,
                        color = appTheme.textMutedColor,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            onClick = { onSelectStructure(true) },
            shape = RoundedCornerShape(16.dp),
            color = appTheme.backgroundColor.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, appTheme.cardBorderColor.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("story_structure_chapters")
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(appTheme.surfaceColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = AppStrings.chaptersLabel(),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = AppStrings.chaptersLabel(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = appTheme.textPrimaryColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = appTheme.surfaceColor
                        ) {
                            Text(
                                text = AppStrings.recommendedNovels(),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = appTheme.textMutedColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = AppStrings.chaptersDesc(),
                        fontSize = 12.5.sp,
                        color = appTheme.textMutedColor,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Resolves Material icon for writing type.
 */
private fun getIconForWritingType(iconName: String): ImageVector {
    return when (iconName) {
        "AutoStories" -> Icons.Default.AutoStories
        "Favorite" -> Icons.Default.Favorite
        "Forum" -> Icons.Default.Forum
        "Campaign" -> Icons.Default.Campaign
        "TaskAlt" -> Icons.Default.TaskAlt
        "Lightbulb" -> Icons.Default.Lightbulb
        "Book" -> Icons.Default.Book
        "Theaters" -> Icons.Default.Theaters
        "Mail" -> Icons.Default.Mail
        "School" -> Icons.Default.School
        "Checklist" -> Icons.Default.Checklist
        "Draw" -> Icons.Default.Draw
        "DashboardCustomize" -> Icons.Default.DashboardCustomize
        else -> Icons.Default.EditNote
    }
}
