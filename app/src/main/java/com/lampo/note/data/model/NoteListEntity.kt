/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "note_lists")
data class NoteListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "Star",
    val colorHex: String = "#00F2FE",
    val createdAt: Long = System.currentTimeMillis()
)
