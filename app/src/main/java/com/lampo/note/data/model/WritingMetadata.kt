/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import org.json.JSONArray
import org.json.JSONObject

/**
 * Encapsulates writing type-specific configuration and structured data.
 * Serialized as JSON into `writingMetadataJson` column.
 */
data class WritingMetadata(
    // Poetry metadata
    val poetrySubtitle: String = "",
    val poetryAlignment: String = "Center", // Left, Center, Right
    val lineSpacingMultiplier: Float = 1.3f,
    val stanzaSpacingMultiplier: Float = 2.0f,

    // Conversation metadata
    val conversationSpeakers: List<String> = listOf("Speaker 1", "Speaker 2"),

    // Script metadata
    val scriptCurrentScene: String = "INT. MAIN HALL - NIGHT",

    // Planning metadata
    val planningGoal: String = "",
    val planningTasks: List<PlanningTaskItem> = emptyList(),

    // Ideas metadata
    val ideaCategory: String = "Creative",
    val ideaTags: List<String> = emptyList(),

    // Diary metadata
    val diaryDateStr: String = "",
    val diaryTimeStr: String = "",
    val diaryMood: String = "Deep Calm"
) {
    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("poetrySubtitle", poetrySubtitle)
        obj.put("poetryAlignment", poetryAlignment)
        obj.put("lineSpacingMultiplier", lineSpacingMultiplier.toDouble())
        obj.put("stanzaSpacingMultiplier", stanzaSpacingMultiplier.toDouble())

        val speakersArr = JSONArray()
        conversationSpeakers.forEach { speakersArr.put(it) }
        obj.put("conversationSpeakers", speakersArr)

        obj.put("scriptCurrentScene", scriptCurrentScene)
        obj.put("planningGoal", planningGoal)

        val tasksArr = JSONArray()
        planningTasks.forEach { tasksArr.put(it.toJson()) }
        obj.put("planningTasks", tasksArr)

        obj.put("ideaCategory", ideaCategory)
        val tagsArr = JSONArray()
        ideaTags.forEach { tagsArr.put(it) }
        obj.put("ideaTags", tagsArr)

        obj.put("diaryDateStr", diaryDateStr)
        obj.put("diaryTimeStr", diaryTimeStr)
        obj.put("diaryMood", diaryMood)

        return obj
    }

    companion object {
        fun fromJson(jsonStr: String?): WritingMetadata {
            if (jsonStr.isNullOrBlank() || jsonStr.trim() == "{}") return WritingMetadata()
            return try {
                val obj = JSONObject(jsonStr)

                val speakersList = mutableListOf<String>()
                obj.optJSONArray("conversationSpeakers")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        speakersList.add(arr.optString(i))
                    }
                }

                val tasksList = mutableListOf<PlanningTaskItem>()
                obj.optJSONArray("planningTasks")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let { tObj ->
                            tasksList.add(PlanningTaskItem.fromJson(tObj))
                        }
                    }
                }

                val tagsList = mutableListOf<String>()
                obj.optJSONArray("ideaTags")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        tagsList.add(arr.optString(i))
                    }
                }

                WritingMetadata(
                    poetrySubtitle = obj.optString("poetrySubtitle", ""),
                    poetryAlignment = obj.optString("poetryAlignment", "Center"),
                    lineSpacingMultiplier = obj.optDouble("lineSpacingMultiplier", 1.3).toFloat(),
                    stanzaSpacingMultiplier = obj.optDouble("stanzaSpacingMultiplier", 2.0).toFloat(),
                    conversationSpeakers = if (speakersList.isEmpty()) listOf("Speaker 1", "Speaker 2") else speakersList,
                    scriptCurrentScene = obj.optString("scriptCurrentScene", "INT. MAIN HALL - NIGHT"),
                    planningGoal = obj.optString("planningGoal", ""),
                    planningTasks = tasksList,
                    ideaCategory = obj.optString("ideaCategory", "Creative"),
                    ideaTags = tagsList,
                    diaryDateStr = obj.optString("diaryDateStr", ""),
                    diaryTimeStr = obj.optString("diaryTimeStr", ""),
                    diaryMood = obj.optString("diaryMood", "Deep Calm")
                )
            } catch (_: Exception) {
                WritingMetadata()
            }
        }
    }
}

/**
 * Represents a discrete task item for Planning mode.
 */
data class PlanningTaskItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val isDone: Boolean = false,
    val priority: String = "Normal", // High, Normal, Low
    val dueDateNote: String = ""
) {
    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("id", id)
        obj.put("title", title)
        obj.put("isDone", isDone)
        obj.put("priority", priority)
        obj.put("dueDateNote", dueDateNote)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): PlanningTaskItem {
            return PlanningTaskItem(
                id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                title = obj.optString("title", ""),
                isDone = obj.optBoolean("isDone", false),
                priority = obj.optString("priority", "Normal"),
                dueDateNote = obj.optString("dueDateNote", "")
            )
        }
    }
}
