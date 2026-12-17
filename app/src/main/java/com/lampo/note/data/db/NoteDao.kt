/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lampo.note.data.model.HighlightEntity
import com.lampo.note.data.model.NoteEntity
import com.lampo.note.data.model.NoteListEntity
import com.lampo.note.data.model.TagEntity
import com.lampo.note.data.model.FocusSessionEntity
import com.lampo.note.data.model.AppSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE listId = :listId ORDER BY updatedAt DESC")
    fun getNotesByList(listId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tagsJson LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Query("UPDATE notes SET tagsJson = :tagsJson, updatedAt = :updatedAt WHERE id = :noteId")
    suspend fun updateNoteTags(noteId: Long, tagsJson: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET listId = :listId, updatedAt = :updatedAt WHERE id = :noteId")
    suspend fun updateNoteFolder(noteId: Long, listId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeNoteById(id: Long): Flow<NoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("UPDATE notes SET listId = :targetListId WHERE listId = :sourceListId")
    suspend fun reassignNotesList(sourceListId: Long, targetListId: Long)

    // Lists / Folders
    @Query("SELECT * FROM note_lists ORDER BY createdAt ASC")
    fun getAllLists(): Flow<List<NoteListEntity>>

    @Query("SELECT * FROM note_lists WHERE id = :id LIMIT 1")
    suspend fun getListById(id: Long): NoteListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: NoteListEntity): Long

    @Update
    suspend fun updateList(list: NoteListEntity)

    @Delete
    suspend fun deleteList(list: NoteListEntity)

    @Query("DELETE FROM note_lists WHERE id = :id")
    suspend fun deleteListById(id: Long)

    // Tags
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE id = :id LIMIT 1")
    suspend fun getTagById(id: Long): TagEntity?

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity): Long

    @Update
    suspend fun updateTag(tag: TagEntity)

    @Delete
    suspend fun deleteTag(tag: TagEntity)

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteTagById(id: Long)

    @Query("SELECT * FROM tags")
    suspend fun getAllTagsSync(): List<TagEntity>

    // Highlights & Annotations
    @Query("SELECT * FROM highlights WHERE noteId = :noteId ORDER BY createdAt DESC")
    fun getHighlightsForNote(noteId: Long): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity): Long

    @Delete
    suspend fun deleteHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: Long)

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun getNoteCount(): Int

    @Query("SELECT COUNT(*) FROM note_lists")
    suspend fun getListCount(): Int

    @Query("SELECT * FROM notes")
    suspend fun getAllNotesSync(): List<NoteEntity>

    @Query("SELECT * FROM note_lists")
    suspend fun getAllListsSync(): List<NoteListEntity>

    @Query("SELECT * FROM highlights")
    suspend fun getAllHighlightsSync(): List<HighlightEntity>

    // Focus Sessions (Pomodoro)
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun getAllFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE noteId = :noteId ORDER BY completedAt DESC")
    fun getFocusSessionsForNote(noteId: Long): Flow<List<FocusSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Query("SELECT SUM(durationMinutes) FROM focus_sessions WHERE mode = 'WORK'")
    fun getTotalFocusMinutes(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE mode = 'WORK'")
    fun getCompletedSessionsCount(): Flow<Int>

    @Query("SELECT * FROM focus_sessions")
    suspend fun getAllFocusSessionsSync(): List<FocusSessionEntity>

    // Persistent App Settings & Selected Vibe
    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): AppSettingEntity?

    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    fun observeSetting(key: String): Flow<AppSettingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSettingEntity)
}
