/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.AppStrings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.data.model.TagEntity
import com.lampo.note.data.model.TagHelper
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.components.ListIconHelper
import com.lampo.note.ui.theme.LocalAppTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagPickerDialog(
    currentTags: List<String>,
    allAvailableTags: List<TagEntity>,
    onUpdateTags: (List<String>) -> Unit,
    onCreateNewTag: (name: String, colorHex: String) -> Unit,
    onDeleteTagFromDb: ((Long) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current

    var selectedTags by remember { mutableStateOf(currentTags.toMutableList()) }
    var newTagName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf(TagHelper.defaultColors.first()) }
    var inputError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.surfaceColor,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(appTheme.primaryColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tag,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.tagPickerTitle(),
                        color = appTheme.textPrimaryColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = AppStrings.tagPickerDesc(),
                    color = appTheme.textMutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Currently assigned tags to this note
                Text(
                    text = AppStrings.assignedToNote(),
                    color = appTheme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (selectedTags.isEmpty()) {
                    Text(
                        text = AppStrings.noTagsAssigned(),
                        color = appTheme.textMutedColor.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        selectedTags.forEach { tagName ->
                            val matchingTag = allAvailableTags.find { it.name.equals(tagName, ignoreCase = true) }
                            val tagColor = matchingTag?.let { ListIconHelper.parseColor(it.colorHex) } ?: appTheme.primaryColor

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tagColor.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, tagColor.copy(alpha = 0.7f)),
                                modifier = Modifier.testTag("selected_tag_$tagName")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(tagColor)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "#$tagName",
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = AppStrings.cdRemoveTag(),
                                        tint = appTheme.textMutedColor,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable {
                                                selectedTags = selectedTags.toMutableList().also { it.remove(tagName) }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Available tags in database
                Text(
                    text = AppStrings.availableTags(),
                    color = appTheme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (allAvailableTags.isEmpty()) {
                    Text(
                        text = AppStrings.noTagsInLibrary(),
                        color = appTheme.textMutedColor,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        allAvailableTags.forEach { tagEntity ->
                            val isSelected = selectedTags.any { it.equals(tagEntity.name, ignoreCase = true) }
                            val tagColor = ListIconHelper.parseColor(tagEntity.colorHex)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) tagColor.copy(alpha = 0.28f) else appTheme.cardColor,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) tagColor else appTheme.cardBorderColor
                                ),
                                modifier = Modifier
                                    .clickable {
                                        val list = selectedTags.toMutableList()
                                        if (isSelected) {
                                            list.removeAll { it.equals(tagEntity.name, ignoreCase = true) }
                                        } else {
                                            list.add(tagEntity.name)
                                        }
                                        selectedTags = list
                                    }
                                    .testTag("library_tag_${tagEntity.name}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(tagColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "#${tagEntity.name}",
                                        color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (onDeleteTagFromDb != null && !isSelected) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = AppStrings.cdDeleteTagFromDatabase(),
                                            tint = appTheme.textMutedColor.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clickable {
                                                    onDeleteTagFromDb(tagEntity.id)
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Create a new tag section
                Text(
                    text = AppStrings.createNewTag(),
                    color = appTheme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = {
                            newTagName = it
                            if (inputError.isNotEmpty()) inputError = ""
                        },
                        placeholder = {
                            Text(
                                text = AppStrings.tagExampleHint(),
                                color = appTheme.textMutedColor,
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = appTheme.textPrimaryColor,
                            unfocusedTextColor = appTheme.textPrimaryColor,
                            focusedBorderColor = appTheme.primaryColor,
                            unfocusedBorderColor = appTheme.cardBorderColor,
                            focusedContainerColor = appTheme.cardColor,
                            unfocusedContainerColor = appTheme.cardColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("input_new_tag_name")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = {
                            val clean = TagHelper.sanitizeTagName(newTagName)
                            if (clean.isBlank()) {
                                inputError = AppStrings.tagNameRequired()
                            } else {
                                onCreateNewTag(clean, selectedColorHex)
                                if (!selectedTags.contains(clean)) {
                                    selectedTags = (selectedTags + clean).toMutableList()
                                }
                                newTagName = ""
                                inputError = ""
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = appTheme.primaryColor,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("btn_create_tag")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = AppStrings.add(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (inputError.isNotEmpty()) {
                    Text(
                        text = inputError,
                        color = Color(0xFFFF6B6B),
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tag color picker
                Text(
                    text = AppStrings.tagAccentColor(),
                    color = appTheme.textMutedColor,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TagHelper.defaultColors.forEach { hex ->
                        val isColorSelected = hex == selectedColorHex
                        val c = ListIconHelper.parseColor(hex)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (isColorSelected) 2.5.dp else 0.dp,
                                    color = if (isColorSelected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                                .testTag("tag_color_choice_$hex")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdateTags(selectedTags.distinct())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("btn_apply_tags")
            ) {
                Text(
                    text = AppStrings.saveApplyTags(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = appTheme.textMutedColor)
            ) {
                Text(AppStrings.cancel())
            }
        }
    )
}
