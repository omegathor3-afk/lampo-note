/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FocusMode(val titleEn: String, val titleAr: String, val defaultMinutes: Int) {
    WORK("Focus Sprint", "جلسة تركيز", 25),
    SHORT_BREAK("Short Rest", "استراحة قصيرة", 5),
    LONG_BREAK("Deep Recharge", "استراحة طويلة", 15);

    fun titleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
        com.lampo.note.ui.AppLanguage.ARABIC -> titleAr
        com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
            WORK -> "Fokus-Sprint"
            SHORT_BREAK -> "Kurze Pause"
            LONG_BREAK -> "Große Auszeit"
        }
        com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
            WORK -> "Sprint de enfoque"
            SHORT_BREAK -> "Descanso corto"
            LONG_BREAK -> "Recarga profunda"
        }
        com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
            WORK -> "Sprint de concentration"
            SHORT_BREAK -> "Petite pause"
            LONG_BREAK -> "Recharge profonde"
        }
        com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
            WORK -> "集中スプリント"
            SHORT_BREAK -> "短い休憩"
            LONG_BREAK -> "深い充電"
        }
        else -> titleEn
    }
}

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long = 0,
    val noteTitle: String = "",
    val durationMinutes: Int = 25,
    val mode: String = "WORK",
    val soundscapeTrack: String = "",
    val wordsWritten: Int = 0,
    val completedAt: Long = System.currentTimeMillis()
)
