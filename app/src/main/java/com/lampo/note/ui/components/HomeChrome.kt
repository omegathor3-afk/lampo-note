/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ui.theme.LocalAppTheme

/** One entry in the "more" sheet. testTag keeps the old button ids working. */
data class ChromeAction(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Home header: title, search toggle and a single "more" control.
 * Everything the old icon rows exposed lives in the sheet behind [onOpenMore].
 */
@Composable
fun HomeHeaderRow(
    title: String,
    subtitle: String,
    searchOpen: Boolean,
    onToggleSearch: () -> Unit,
    onOpenMore: () -> Unit,
    onCreate: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = theme.textPrimaryColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // Writing is the main thing this screen is for, so the create action sits
        // in the header where it can never cover a note.
        if (onCreate != null) {
            IconButton(
                onClick = onCreate,
                modifier = Modifier.testTag("btn_new_note_header")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New note",
                    tint = theme.primaryColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        IconButton(
            onClick = onToggleSearch,
            modifier = Modifier.testTag("btn_toggle_search")
        ) {
            Icon(
                imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                contentDescription = if (searchOpen) "Close search" else "Search",
                tint = theme.primaryColor,
                modifier = Modifier.size(21.dp)
            )
        }
        IconButton(
            onClick = onOpenMore,
            modifier = Modifier.testTag("btn_more")
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More",
                tint = theme.textMutedColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/** Compact two-way switcher, sized so 2.0 text scale does not clip it. */
@Composable
fun HomeTabs(
    selectedTab: Int,
    notesLabel: String,
    musicLabel: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardColor)
            .border(1.dp, theme.cardBorderColor, RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        TabPill(
            label = notesLabel,
            selected = selectedTab == 0,
            testTag = "tab_notes_and_lists",
            modifier = Modifier.weight(1f),
            onClick = { onSelect(0) }
        )
        TabPill(
            label = musicLabel,
            selected = selectedTab == 1,
            testTag = "tab_music_playlists",
            modifier = Modifier.weight(1f),
            onClick = { onSelect(1) }
        )
    }
}

@Composable
private fun TabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) theme.primaryColor.copy(alpha = 0.22f) else Color.Transparent)
            .clickable { onClick() }
            .heightIn(min = 34.dp)
            .padding(horizontal = 8.dp, vertical = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) theme.textPrimaryColor else theme.textMutedColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * One control for lists, tags and sorting. It always shows what is active so the
 * three old chip rows do not need to sit on the surface.
 */
@Composable
fun FilterBarButton(
    summary: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardColor)
            .border(
                1.dp,
                if (active) theme.primaryColor else theme.cardBorderColor,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .heightIn(min = 40.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("btn_filter_sort"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = null,
            tint = if (active) theme.primaryColor else theme.textMutedColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = summary,
            color = if (active) theme.textPrimaryColor else theme.textMutedColor,
            fontSize = 12.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = null,
            tint = theme.textMutedColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreSheet(
    title: String,
    actions: List<ChromeAction>,
    onDismiss: () -> Unit
) {
    val theme = LocalAppTheme.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                color = theme.textPrimaryColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            actions.forEach { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            action.onClick()
                            onDismiss()
                        }
                        .heightIn(min = 46.dp)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .testTag(action.testTag),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = theme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = action.label,
                        color = theme.textPrimaryColor,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Filter and sort sheet: lists, tags and sort order in one place, each with a
 * clear selected state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortSheet(
    title: String,
    listsTitle: String,
    tagsTitle: String,
    sortTitle: String,
    allLabel: String,
    allTagsLabel: String,
    addListLabel: String,
    manageFoldersLabel: String,
    lists: List<Pair<Long, String>>,
    selectedListId: Long,
    onSelectList: (Long) -> Unit,
    tags: List<String>,
    selectedTagName: String?,
    onSelectTag: (String?) -> Unit,
    sortLabels: List<String>,
    sortMode: Int,
    onSelectSort: (Int) -> Unit,
    onAddList: () -> Unit,
    onManageFolders: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalAppTheme.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                color = theme.textPrimaryColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(10.dp))

            SheetSectionLabel(listsTitle)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    SheetChip(
                        label = allLabel,
                        selected = selectedListId == -1L,
                        testTag = "chip_list_all",
                        onClick = { onSelectList(-1L) }
                    )
                }
                items(lists) { pair ->
                    SheetChip(
                        label = pair.second,
                        selected = selectedListId == pair.first,
                        testTag = "chip_list_${pair.first}",
                        onClick = { onSelectList(pair.first) }
                    )
                }
                item {
                    SheetChip(
                        label = addListLabel,
                        selected = false,
                        testTag = "btn_add_new_list",
                        onClick = onAddList
                    )
                }
                item {
                    SheetChip(
                        label = manageFoldersLabel,
                        selected = false,
                        testTag = "btn_manage_folders",
                        onClick = onManageFolders
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))
            SheetSectionLabel(tagsTitle)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SheetChip(
                        label = allTagsLabel,
                        selected = selectedTagName == null,
                        testTag = "chip_tag_all",
                        onClick = { onSelectTag(null) }
                    )
                }
                items(tags) { tag ->
                    SheetChip(
                        label = "#$tag",
                        selected = selectedTagName?.equals(tag, ignoreCase = true) == true,
                        testTag = "chip_tag_$tag",
                        onClick = {
                            onSelectTag(if (selectedTagName?.equals(tag, ignoreCase = true) == true) null else tag)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))
            SheetSectionLabel(sortTitle)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(sortLabels) { label ->
                    val idx = sortLabels.indexOf(label)
                    SheetChip(
                        label = label,
                        selected = sortMode == idx,
                        testTag = "chip_sort_$idx",
                        onClick = { onSelectSort(idx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    val theme = LocalAppTheme.current
    Text(
        text = text,
        color = theme.textMutedColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun SheetChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) theme.primaryColor.copy(alpha = 0.22f) else theme.cardColor)
            .border(
                1.dp,
                if (selected) theme.primaryColor else theme.cardBorderColor,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .heightIn(min = 34.dp)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (selected) theme.textPrimaryColor else theme.textMutedColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}
