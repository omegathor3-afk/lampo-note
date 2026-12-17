/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.AppStrings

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.lampo.note.data.model.NoteListEntity
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.components.ListIconHelper
import com.lampo.note.ui.theme.BioluminescentCyan
import com.lampo.note.ui.theme.CosmicCardBorder
import com.lampo.note.ui.theme.CosmicCardSurface
import com.lampo.note.ui.theme.OceanTrenchSurface
import com.lampo.note.ui.theme.StarWhite
import com.lampo.note.ui.theme.StardustMuted

@Composable
fun CreateListDialog(
    initialList: NoteListEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, iconName: String, colorHex: String) -> Unit
) {
    val currentLang = LocalAppLanguage.current
    var name by remember { mutableStateOf(initialList?.name ?: "") }
    var selectedIcon by remember { mutableStateOf(initialList?.iconName ?: "AutoStories") }
    var selectedColor by remember { mutableStateOf(initialList?.colorHex ?: "#00F2FE") }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OceanTrenchSurface,
        title = {
            Text(
                text = if (initialList == null) {
                    AppStrings.createOrganisedList()
                } else {
                    AppStrings.editListTitle()
                },
                color = StarWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = AppStrings.listNameLabel(),
                    color = StardustMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (errorMessage.isNotEmpty()) errorMessage = ""
                    },
                    placeholder = {
                        Text(
                            text = AppStrings.listNameExample(),
                            color = StardustMuted
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = StarWhite,
                        unfocusedTextColor = StarWhite,
                        focusedBorderColor = BioluminescentCyan,
                        unfocusedBorderColor = CosmicCardBorder,
                        focusedContainerColor = CosmicCardSurface,
                        unfocusedContainerColor = CosmicCardSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_list_name")
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = AppStrings.chooseIcon(),
                    color = StarWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Icon Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.height(100.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ListIconHelper.availableIcons) { item ->
                        val isSelected = item.key == selectedIcon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) BioluminescentCyan.copy(alpha = 0.2f)
                                    else CosmicCardSurface
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) BioluminescentCyan else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedIcon = item.key }
                                .testTag("icon_choice_${item.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (isSelected) BioluminescentCyan else StardustMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = AppStrings.accentColor(),
                    color = StarWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ListIconHelper.availableColors.forEach { hex ->
                        val isSelected = hex == selectedColor
                        val color = ListIconHelper.parseColor(hex)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 0.dp,
                                    color = if (isSelected) StarWhite else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                                .testTag("color_choice_$hex")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        errorMessage = AppStrings.listNameRequired()
                    } else {
                        onSave(name.trim(), selectedIcon, selectedColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BioluminescentCyan,
                    contentColor = OceanTrenchSurface
                ),
                modifier = Modifier.testTag("btn_save_list")
            ) {
                Text(
                    text = AppStrings.saveList(),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = StardustMuted)
            ) {
                Text(AppStrings.cancel())
            }
        }
    )
}
