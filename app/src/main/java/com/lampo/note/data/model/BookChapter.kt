/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Represents a distinct chapter inside a Story writing item.
 * Supports full chapter lifecycle: numbering, custom titles, completion status,
 * and clean JSON serialization.
 */
data class BookChapter(
    val id: String = UUID.randomUUID().toString(),
    val number: Int = 1,
    val title: String = "Chapter $number",
    val content: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val wordCount: Int
        get() = content.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("id", id)
        obj.put("number", number)
        obj.put("title", title)
        obj.put("content", content)
        obj.put("isCompleted", isCompleted)
        obj.put("createdAt", createdAt)
        obj.put("updatedAt", updatedAt)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): BookChapter {
            return BookChapter(
                id = obj.optString("id", UUID.randomUUID().toString()),
                number = obj.optInt("number", 1),
                title = obj.optString("title", "Chapter 1"),
                content = obj.optString("content", ""),
                isCompleted = obj.optBoolean("isCompleted", false),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        }

        fun parseList(jsonStr: String?): List<BookChapter> {
            if (jsonStr.isNullOrBlank() || jsonStr.trim() == "[]") return emptyList()
            val list = mutableListOf<BookChapter>()
            try {
                val array = JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    list.add(fromJson(item))
                }
            } catch (_: Exception) {
                // Return whatever was successfully parsed
            }
            return list.sortedBy { it.number }
        }

        fun serializeList(chapters: List<BookChapter>): String {
            val array = JSONArray()
            chapters.sortedBy { it.number }.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        /**
         * Creates an initial default chapter for a newly created Story with chapters.
         */
        fun createInitialChapter(firstChapterTitle: String = "The Beginning"): List<BookChapter> {
            return listOf(
                BookChapter(
                    number = 1,
                    title = firstChapterTitle,
                    content = "",
                    isCompleted = false
                )
            )
        }
    }
}
