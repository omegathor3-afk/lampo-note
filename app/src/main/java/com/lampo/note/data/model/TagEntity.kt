/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String = "#00F2FE",
    val iconName: String = "Tag",
    val createdAt: Long = System.currentTimeMillis()
)

object TagHelper {
    val defaultColors = listOf(
        "#00F2FE", // Cyan
        "#9D4EDD", // Violet
        "#FFD166", // Solar Gold
        "#FF5E7E", // Coral Rose
        "#4CC9F0", // Sky Blue
        "#06D6A0", // Emerald Zen
        "#F72585", // Neon Magenta
        "#7209B7"  // Deep Nebula
    )

    fun parseTags(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            val list = mutableListOf<String>()
            for (i in 0 until array.length()) {
                val tag = array.optString(i)?.trim()
                if (!tag.isNullOrBlank() && !list.contains(tag)) {
                    list.add(tag)
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun serializeTags(tags: List<String>): String {
        val array = JSONArray()
        tags.distinct().map { it.trim() }.filter { it.isNotBlank() }.forEach { array.put(it) }
        return array.toString()
    }

    fun sanitizeTagName(raw: String): String {
        return raw.trim().removePrefix("#").trim()
    }
}
