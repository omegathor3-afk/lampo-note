/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val listId: Long = 1L,
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val readingProgress: Float = 0f,
    val mood: String = "Deep Calm",
    val pageThemeId: String = "classic",
    val stickersJson: String = "[]",
    val pageAppearanceJson: String = "{}",
    val writingType: String = "NOTE",
    val hasChapters: Boolean = false,
    val chaptersJson: String = "[]",
    val writingMetadataJson: String = "{}",
    val tagsJson: String = "[]"
)
