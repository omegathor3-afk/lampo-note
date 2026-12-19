/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.repository

import com.lampo.note.data.db.NoteDao
import com.lampo.note.data.model.HighlightEntity
import com.lampo.note.data.model.NoteEntity
import com.lampo.note.data.model.NoteListEntity
import com.lampo.note.data.model.TagEntity
import com.lampo.note.data.model.FocusSessionEntity
import com.lampo.note.data.model.AppSettingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    val allLists: Flow<List<NoteListEntity>> = noteDao.getAllLists()
    val allTags: Flow<List<TagEntity>> = noteDao.getAllTags()
    val allFocusSessions: Flow<List<FocusSessionEntity>> = noteDao.getAllFocusSessions()
    val totalFocusMinutes: Flow<Int?> = noteDao.getTotalFocusMinutes()
    val completedSessionsCount: Flow<Int> = noteDao.getCompletedSessionsCount()

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)

    suspend fun updateNoteTags(noteId: Long, tagsJson: String) = withContext(Dispatchers.IO) {
        noteDao.updateNoteTags(noteId, tagsJson)
    }

    suspend fun updateNoteFolder(noteId: Long, listId: Long) = withContext(Dispatchers.IO) {
        noteDao.updateNoteFolder(noteId, listId)
    }

    suspend fun saveSetting(key: String, value: String) = withContext(Dispatchers.IO) {
        noteDao.insertSetting(AppSettingEntity(key = key, value = value))
    }

    suspend fun getSetting(key: String): String? = withContext(Dispatchers.IO) {
        noteDao.getSetting(key)?.value
    }

    fun getFocusSessionsForNote(noteId: Long): Flow<List<FocusSessionEntity>> =
        noteDao.getFocusSessionsForNote(noteId)

    suspend fun recordFocusSession(session: FocusSessionEntity): Long = withContext(Dispatchers.IO) {
        noteDao.insertFocusSession(session)
    }

    fun getNotesByList(listId: Long): Flow<List<NoteEntity>> = noteDao.getNotesByList(listId)

    fun observeNoteById(id: Long): Flow<NoteEntity?> = noteDao.observeNoteById(id)

    suspend fun getNoteById(id: Long): NoteEntity? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)
    }

    suspend fun insertOrUpdateNote(note: NoteEntity): Long = withContext(Dispatchers.IO) {
        if (note.id == 0L) {
            noteDao.insertNote(note)
        } else {
            noteDao.updateNote(note)
            note.id
        }
    }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteNoteById(noteId)
    }

    suspend fun insertOrUpdateList(list: NoteListEntity): Long = withContext(Dispatchers.IO) {
        if (list.id == 0L) {
            noteDao.insertList(list)
        } else {
            noteDao.updateList(list)
            list.id
        }
    }

    suspend fun deleteList(list: NoteListEntity) = withContext(Dispatchers.IO) {
        noteDao.deleteList(list)
    }

    suspend fun deleteListAndReassignNotes(listIdToDelete: Long, targetListId: Long) = withContext(Dispatchers.IO) {
        noteDao.reassignNotesList(listIdToDelete, targetListId)
        noteDao.deleteListById(listIdToDelete)
    }

    // Tag Operations
    suspend fun insertOrUpdateTag(tag: TagEntity): Long = withContext(Dispatchers.IO) {
        val cleanName = tag.name.trim().removePrefix("#").trim()
        if (cleanName.isBlank()) return@withContext 0L

        if (tag.id == 0L) {
            val existing = noteDao.getTagByName(cleanName)
            if (existing != null) {
                existing.id
            } else {
                noteDao.insertTag(tag.copy(name = cleanName))
            }
        } else {
            noteDao.updateTag(tag.copy(name = cleanName))
            tag.id
        }
    }

    suspend fun deleteTag(tagId: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteTagById(tagId)
    }

    suspend fun getTagByName(name: String): TagEntity? = withContext(Dispatchers.IO) {
        noteDao.getTagByName(name.trim().removePrefix("#").trim())
    }

    fun getHighlightsForNote(noteId: Long): Flow<List<HighlightEntity>> =
        noteDao.getHighlightsForNote(noteId)

    suspend fun addHighlight(highlight: HighlightEntity): Long = withContext(Dispatchers.IO) {
        noteDao.insertHighlight(highlight)
    }

    suspend fun deleteHighlight(id: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteHighlightById(id)
    }

    suspend fun createWriting(
        type: com.lampo.note.data.model.WritingType,
        hasChapters: Boolean = false,
        title: String = "",
        initialListId: Long = 1L
    ): Long = withContext(Dispatchers.IO) {
        val initialChaptersJson = if (hasChapters) {
            com.lampo.note.data.model.BookChapter.serializeList(
                com.lampo.note.data.model.BookChapter.createInitialChapter()
            )
        } else {
            "[]"
        }
        val initialMetadata = com.lampo.note.data.model.WritingMetadata().toJson().toString()
        val defaultTitle = when {
            title.isNotBlank() -> title
            type == com.lampo.note.data.model.WritingType.STORY && hasChapters -> "Untitled Book"
            else -> com.lampo.note.ui.AppStrings.untitledFor(
                name = type.getLocalizedDisplayName(com.lampo.note.ui.LocaleManager.currentLanguage.value)
            )
        }

        val note = NoteEntity(
            title = defaultTitle,
            content = "",
            listId = initialListId,
            pageThemeId = type.defaultPageThemeId,
            writingType = type.id,
            hasChapters = hasChapters,
            chaptersJson = initialChaptersJson,
            writingMetadataJson = initialMetadata
        )
        noteDao.insertNote(note)
    }

    // Export helpers
    fun exportNoteAsMarkdown(note: NoteEntity, listName: String = "General"): String {
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(note.updatedAt))
        return buildString {
            appendLine("# ${if (note.title.isBlank()) "Untitled Note" else note.title}")
            appendLine()
            appendLine("*List: $listName | Mood: ${note.mood} | Last updated: $dateStr*")
            appendLine()
            appendLine("---")
            appendLine()
            appendLine(note.content)
        }
    }

    suspend fun exportAllAsBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val notes = noteDao.getAllNotesSync()
        val lists = noteDao.getAllListsSync()
        val tags = noteDao.getAllTagsSync()
        val highlights = noteDao.getAllHighlightsSync()

        val listsArray = JSONArray()
        for (l in lists) {
            val obj = JSONObject()
            obj.put("id", l.id)
            obj.put("name", l.name)
            obj.put("iconName", l.iconName)
            obj.put("colorHex", l.colorHex)
            listsArray.put(obj)
        }
        root.put("lists", listsArray)

        val tagsArray = JSONArray()
        for (t in tags) {
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("name", t.name)
            obj.put("colorHex", t.colorHex)
            obj.put("iconName", t.iconName)
            tagsArray.put(obj)
        }
        root.put("tags", tagsArray)

        val notesArray = JSONArray()
        for (n in notes) {
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("title", n.title)
            obj.put("content", n.content)
            obj.put("listId", n.listId)
            obj.put("isLocked", n.isLocked)
            obj.put("createdAt", n.createdAt)
            obj.put("updatedAt", n.updatedAt)
            obj.put("readingProgress", n.readingProgress.toDouble())
            obj.put("mood", n.mood)
            obj.put("pageThemeId", n.pageThemeId)
            obj.put("stickersJson", n.stickersJson)
            obj.put("pageAppearanceJson", n.pageAppearanceJson)
            obj.put("writingType", n.writingType)
            obj.put("hasChapters", n.hasChapters)
            obj.put("chaptersJson", n.chaptersJson)
            obj.put("writingMetadataJson", n.writingMetadataJson)
            obj.put("tagsJson", n.tagsJson)
            notesArray.put(obj)
        }
        root.put("notes", notesArray)

        val highlightsArray = JSONArray()
        for (h in highlights) {
            val obj = JSONObject()
            obj.put("id", h.id)
            obj.put("noteId", h.noteId)
            obj.put("textSnippet", h.textSnippet)
            obj.put("annotationText", h.annotationText)
            obj.put("colorHex", h.colorHex)
            obj.put("startIndex", h.startIndex)
            obj.put("endIndex", h.endIndex)
            highlightsArray.put(obj)
        }
        root.put("highlights", highlightsArray)

        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            val listsArray = root.optJSONArray("lists")
            if (listsArray != null) {
                for (i in 0 until listsArray.length()) {
                    val obj = listsArray.getJSONObject(i)
                    noteDao.insertList(
                        NoteListEntity(
                            id = obj.optLong("id", 0L),
                            name = obj.getString("name"),
                            iconName = obj.optString("iconName", "Star"),
                            colorHex = obj.optString("colorHex", "#00F2FE")
                        )
                    )
                }
            }

            val tagsArray = root.optJSONArray("tags")
            if (tagsArray != null) {
                for (i in 0 until tagsArray.length()) {
                    val obj = tagsArray.getJSONObject(i)
                    noteDao.insertTag(
                        TagEntity(
                            id = obj.optLong("id", 0L),
                            name = obj.getString("name"),
                            colorHex = obj.optString("colorHex", "#00F2FE"),
                            iconName = obj.optString("iconName", "Tag")
                        )
                    )
                }
            }

            val notesArray = root.optJSONArray("notes")
            if (notesArray != null) {
                for (i in 0 until notesArray.length()) {
                    val obj = notesArray.getJSONObject(i)
                    noteDao.insertNote(
                        NoteEntity(
                            id = obj.optLong("id", 0L),
                            title = obj.optString("title", ""),
                            content = obj.optString("content", ""),
                            listId = obj.optLong("listId", 1L),
                            isLocked = obj.optBoolean("isLocked", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                            readingProgress = obj.optDouble("readingProgress", 0.0).toFloat(),
                            mood = obj.optString("mood", "Deep Calm"),
                            pageThemeId = obj.optString("pageThemeId", "classic"),
                            stickersJson = obj.optString("stickersJson", "[]"),
                            pageAppearanceJson = obj.optString("pageAppearanceJson", "{}"),
                            writingType = obj.optString("writingType", "NOTE"),
                            hasChapters = obj.optBoolean("hasChapters", false),
                            chaptersJson = obj.optString("chaptersJson", "[]"),
                            writingMetadataJson = obj.optString("writingMetadataJson", "{}"),
                            tagsJson = obj.optString("tagsJson", "[]")
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
