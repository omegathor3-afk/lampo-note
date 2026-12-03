package com.example.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.`data`.model.AppSettingEntity
import com.example.`data`.model.FocusSessionEntity
import com.example.`data`.model.HighlightEntity
import com.example.`data`.model.NoteEntity
import com.example.`data`.model.NoteListEntity
import com.example.`data`.model.TagEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NoteDao_Impl(
  __db: RoomDatabase,
) : NoteDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNoteEntity: EntityInsertAdapter<NoteEntity>

  private val __insertAdapterOfNoteListEntity: EntityInsertAdapter<NoteListEntity>

  private val __insertAdapterOfTagEntity: EntityInsertAdapter<TagEntity>

  private val __insertAdapterOfHighlightEntity: EntityInsertAdapter<HighlightEntity>

  private val __insertAdapterOfFocusSessionEntity: EntityInsertAdapter<FocusSessionEntity>

  private val __insertAdapterOfAppSettingEntity: EntityInsertAdapter<AppSettingEntity>

  private val __deleteAdapterOfNoteEntity: EntityDeleteOrUpdateAdapter<NoteEntity>

  private val __deleteAdapterOfNoteListEntity: EntityDeleteOrUpdateAdapter<NoteListEntity>

  private val __deleteAdapterOfTagEntity: EntityDeleteOrUpdateAdapter<TagEntity>

  private val __deleteAdapterOfHighlightEntity: EntityDeleteOrUpdateAdapter<HighlightEntity>

  private val __updateAdapterOfNoteEntity: EntityDeleteOrUpdateAdapter<NoteEntity>

  private val __updateAdapterOfNoteListEntity: EntityDeleteOrUpdateAdapter<NoteListEntity>

  private val __updateAdapterOfTagEntity: EntityDeleteOrUpdateAdapter<TagEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfNoteEntity = object : EntityInsertAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `notes` (`id`,`title`,`content`,`listId`,`isLocked`,`createdAt`,`updatedAt`,`readingProgress`,`mood`,`pageThemeId`,`stickersJson`,`pageAppearanceJson`,`writingType`,`hasChapters`,`chaptersJson`,`writingMetadataJson`,`tagsJson`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.content)
        statement.bindLong(4, entity.listId)
        val _tmp: Int = if (entity.isLocked) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.createdAt)
        statement.bindLong(7, entity.updatedAt)
        statement.bindDouble(8, entity.readingProgress.toDouble())
        statement.bindText(9, entity.mood)
        statement.bindText(10, entity.pageThemeId)
        statement.bindText(11, entity.stickersJson)
        statement.bindText(12, entity.pageAppearanceJson)
        statement.bindText(13, entity.writingType)
        val _tmp_1: Int = if (entity.hasChapters) 1 else 0
        statement.bindLong(14, _tmp_1.toLong())
        statement.bindText(15, entity.chaptersJson)
        statement.bindText(16, entity.writingMetadataJson)
        statement.bindText(17, entity.tagsJson)
      }
    }
    this.__insertAdapterOfNoteListEntity = object : EntityInsertAdapter<NoteListEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `note_lists` (`id`,`name`,`iconName`,`colorHex`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteListEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.iconName)
        statement.bindText(4, entity.colorHex)
        statement.bindLong(5, entity.createdAt)
      }
    }
    this.__insertAdapterOfTagEntity = object : EntityInsertAdapter<TagEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `tags` (`id`,`name`,`colorHex`,`iconName`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TagEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.colorHex)
        statement.bindText(4, entity.iconName)
        statement.bindLong(5, entity.createdAt)
      }
    }
    this.__insertAdapterOfHighlightEntity = object : EntityInsertAdapter<HighlightEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `highlights` (`id`,`noteId`,`textSnippet`,`annotationText`,`colorHex`,`startIndex`,`endIndex`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HighlightEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.noteId)
        statement.bindText(3, entity.textSnippet)
        statement.bindText(4, entity.annotationText)
        statement.bindText(5, entity.colorHex)
        statement.bindLong(6, entity.startIndex.toLong())
        statement.bindLong(7, entity.endIndex.toLong())
        statement.bindLong(8, entity.createdAt)
      }
    }
    this.__insertAdapterOfFocusSessionEntity = object : EntityInsertAdapter<FocusSessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `focus_sessions` (`id`,`noteId`,`noteTitle`,`durationMinutes`,`mode`,`soundscapeTrack`,`wordsWritten`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FocusSessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.noteId)
        statement.bindText(3, entity.noteTitle)
        statement.bindLong(4, entity.durationMinutes.toLong())
        statement.bindText(5, entity.mode)
        statement.bindText(6, entity.soundscapeTrack)
        statement.bindLong(7, entity.wordsWritten.toLong())
        statement.bindLong(8, entity.completedAt)
      }
    }
    this.__insertAdapterOfAppSettingEntity = object : EntityInsertAdapter<AppSettingEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `app_settings` (`key`,`value`,`updatedAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AppSettingEntity) {
        statement.bindText(1, entity.key)
        statement.bindText(2, entity.value)
        statement.bindLong(3, entity.updatedAt)
      }
    }
    this.__deleteAdapterOfNoteEntity = object : EntityDeleteOrUpdateAdapter<NoteEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `notes` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfNoteListEntity = object : EntityDeleteOrUpdateAdapter<NoteListEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `note_lists` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteListEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfTagEntity = object : EntityDeleteOrUpdateAdapter<TagEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `tags` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TagEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfHighlightEntity = object : EntityDeleteOrUpdateAdapter<HighlightEntity>()
        {
      protected override fun createQuery(): String = "DELETE FROM `highlights` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: HighlightEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfNoteEntity = object : EntityDeleteOrUpdateAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `notes` SET `id` = ?,`title` = ?,`content` = ?,`listId` = ?,`isLocked` = ?,`createdAt` = ?,`updatedAt` = ?,`readingProgress` = ?,`mood` = ?,`pageThemeId` = ?,`stickersJson` = ?,`pageAppearanceJson` = ?,`writingType` = ?,`hasChapters` = ?,`chaptersJson` = ?,`writingMetadataJson` = ?,`tagsJson` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.content)
        statement.bindLong(4, entity.listId)
        val _tmp: Int = if (entity.isLocked) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.createdAt)
        statement.bindLong(7, entity.updatedAt)
        statement.bindDouble(8, entity.readingProgress.toDouble())
        statement.bindText(9, entity.mood)
        statement.bindText(10, entity.pageThemeId)
        statement.bindText(11, entity.stickersJson)
        statement.bindText(12, entity.pageAppearanceJson)
        statement.bindText(13, entity.writingType)
        val _tmp_1: Int = if (entity.hasChapters) 1 else 0
        statement.bindLong(14, _tmp_1.toLong())
        statement.bindText(15, entity.chaptersJson)
        statement.bindText(16, entity.writingMetadataJson)
        statement.bindText(17, entity.tagsJson)
        statement.bindLong(18, entity.id)
      }
    }
    this.__updateAdapterOfNoteListEntity = object : EntityDeleteOrUpdateAdapter<NoteListEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `note_lists` SET `id` = ?,`name` = ?,`iconName` = ?,`colorHex` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteListEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.iconName)
        statement.bindText(4, entity.colorHex)
        statement.bindLong(5, entity.createdAt)
        statement.bindLong(6, entity.id)
      }
    }
    this.__updateAdapterOfTagEntity = object : EntityDeleteOrUpdateAdapter<TagEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `tags` SET `id` = ?,`name` = ?,`colorHex` = ?,`iconName` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TagEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.colorHex)
        statement.bindText(4, entity.iconName)
        statement.bindLong(5, entity.createdAt)
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun insertNote(note: NoteEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfNoteEntity.insertAndReturnId(_connection, note)
    _result
  }

  public override suspend fun insertList(list: NoteListEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfNoteListEntity.insertAndReturnId(_connection, list)
    _result
  }

  public override suspend fun insertTag(tag: TagEntity): Long = performSuspending(__db, false, true)
      { _connection ->
    val _result: Long = __insertAdapterOfTagEntity.insertAndReturnId(_connection, tag)
    _result
  }

  public override suspend fun insertHighlight(highlight: HighlightEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfHighlightEntity.insertAndReturnId(_connection, highlight)
    _result
  }

  public override suspend fun insertFocusSession(session: FocusSessionEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfFocusSessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override suspend fun insertSetting(setting: AppSettingEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAppSettingEntity.insert(_connection, setting)
  }

  public override suspend fun deleteNote(note: NoteEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __deleteAdapterOfNoteEntity.handle(_connection, note)
  }

  public override suspend fun deleteList(list: NoteListEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfNoteListEntity.handle(_connection, list)
  }

  public override suspend fun deleteTag(tag: TagEntity): Unit = performSuspending(__db, false, true)
      { _connection ->
    __deleteAdapterOfTagEntity.handle(_connection, tag)
  }

  public override suspend fun deleteHighlight(highlight: HighlightEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfHighlightEntity.handle(_connection, highlight)
  }

  public override suspend fun updateNote(note: NoteEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfNoteEntity.handle(_connection, note)
  }

  public override suspend fun updateList(list: NoteListEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfNoteListEntity.handle(_connection, list)
  }

  public override suspend fun updateTag(tag: TagEntity): Unit = performSuspending(__db, false, true)
      { _connection ->
    __updateAdapterOfTagEntity.handle(_connection, tag)
  }

  public override fun getAllNotes(): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getNotesByList(listId: Long): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes WHERE listId = ? ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, listId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun searchNotes(query: String): Flow<List<NoteEntity>> {
    val _sql: String =
        "SELECT * FROM notes WHERE title LIKE '%' || ? || '%' OR content LIKE '%' || ? || '%' OR tagsJson LIKE '%' || ? || '%' ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        _argIndex = 2
        _stmt.bindText(_argIndex, query)
        _argIndex = 3
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNoteById(id: Long): NoteEntity? {
    val _sql: String = "SELECT * FROM notes WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeNoteById(id: Long): Flow<NoteEntity?> {
    val _sql: String = "SELECT * FROM notes WHERE id = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllLists(): Flow<List<NoteListEntity>> {
    val _sql: String = "SELECT * FROM note_lists ORDER BY createdAt ASC"
    return createFlow(__db, false, arrayOf("note_lists")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<NoteListEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteListEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = NoteListEntity(_tmpId,_tmpName,_tmpIconName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getListById(id: Long): NoteListEntity? {
    val _sql: String = "SELECT * FROM note_lists WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: NoteListEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = NoteListEntity(_tmpId,_tmpName,_tmpIconName,_tmpColorHex,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllTags(): Flow<List<TagEntity>> {
    val _sql: String = "SELECT * FROM tags ORDER BY name ASC"
    return createFlow(__db, false, arrayOf("tags")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TagEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TagEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TagEntity(_tmpId,_tmpName,_tmpColorHex,_tmpIconName,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTagById(id: Long): TagEntity? {
    val _sql: String = "SELECT * FROM tags WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: TagEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = TagEntity(_tmpId,_tmpName,_tmpColorHex,_tmpIconName,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTagByName(name: String): TagEntity? {
    val _sql: String = "SELECT * FROM tags WHERE name = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: TagEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = TagEntity(_tmpId,_tmpName,_tmpColorHex,_tmpIconName,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTagsSync(): List<TagEntity> {
    val _sql: String = "SELECT * FROM tags"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TagEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TagEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TagEntity(_tmpId,_tmpName,_tmpColorHex,_tmpIconName,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getHighlightsForNote(noteId: Long): Flow<List<HighlightEntity>> {
    val _sql: String = "SELECT * FROM highlights WHERE noteId = ? ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("highlights")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, noteId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "noteId")
        val _columnIndexOfTextSnippet: Int = getColumnIndexOrThrow(_stmt, "textSnippet")
        val _columnIndexOfAnnotationText: Int = getColumnIndexOrThrow(_stmt, "annotationText")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfStartIndex: Int = getColumnIndexOrThrow(_stmt, "startIndex")
        val _columnIndexOfEndIndex: Int = getColumnIndexOrThrow(_stmt, "endIndex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<HighlightEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HighlightEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_columnIndexOfNoteId)
          val _tmpTextSnippet: String
          _tmpTextSnippet = _stmt.getText(_columnIndexOfTextSnippet)
          val _tmpAnnotationText: String
          _tmpAnnotationText = _stmt.getText(_columnIndexOfAnnotationText)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpStartIndex: Int
          _tmpStartIndex = _stmt.getLong(_columnIndexOfStartIndex).toInt()
          val _tmpEndIndex: Int
          _tmpEndIndex = _stmt.getLong(_columnIndexOfEndIndex).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              HighlightEntity(_tmpId,_tmpNoteId,_tmpTextSnippet,_tmpAnnotationText,_tmpColorHex,_tmpStartIndex,_tmpEndIndex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNoteCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM notes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getListCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM note_lists"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllNotesSync(): List<NoteEntity> {
    val _sql: String = "SELECT * FROM notes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfListId: Int = getColumnIndexOrThrow(_stmt, "listId")
        val _columnIndexOfIsLocked: Int = getColumnIndexOrThrow(_stmt, "isLocked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfReadingProgress: Int = getColumnIndexOrThrow(_stmt, "readingProgress")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfPageThemeId: Int = getColumnIndexOrThrow(_stmt, "pageThemeId")
        val _columnIndexOfStickersJson: Int = getColumnIndexOrThrow(_stmt, "stickersJson")
        val _columnIndexOfPageAppearanceJson: Int = getColumnIndexOrThrow(_stmt,
            "pageAppearanceJson")
        val _columnIndexOfWritingType: Int = getColumnIndexOrThrow(_stmt, "writingType")
        val _columnIndexOfHasChapters: Int = getColumnIndexOrThrow(_stmt, "hasChapters")
        val _columnIndexOfChaptersJson: Int = getColumnIndexOrThrow(_stmt, "chaptersJson")
        val _columnIndexOfWritingMetadataJson: Int = getColumnIndexOrThrow(_stmt,
            "writingMetadataJson")
        val _columnIndexOfTagsJson: Int = getColumnIndexOrThrow(_stmt, "tagsJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpListId: Long
          _tmpListId = _stmt.getLong(_columnIndexOfListId)
          val _tmpIsLocked: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLocked).toInt()
          _tmpIsLocked = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpReadingProgress: Float
          _tmpReadingProgress = _stmt.getDouble(_columnIndexOfReadingProgress).toFloat()
          val _tmpMood: String
          _tmpMood = _stmt.getText(_columnIndexOfMood)
          val _tmpPageThemeId: String
          _tmpPageThemeId = _stmt.getText(_columnIndexOfPageThemeId)
          val _tmpStickersJson: String
          _tmpStickersJson = _stmt.getText(_columnIndexOfStickersJson)
          val _tmpPageAppearanceJson: String
          _tmpPageAppearanceJson = _stmt.getText(_columnIndexOfPageAppearanceJson)
          val _tmpWritingType: String
          _tmpWritingType = _stmt.getText(_columnIndexOfWritingType)
          val _tmpHasChapters: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfHasChapters).toInt()
          _tmpHasChapters = _tmp_1 != 0
          val _tmpChaptersJson: String
          _tmpChaptersJson = _stmt.getText(_columnIndexOfChaptersJson)
          val _tmpWritingMetadataJson: String
          _tmpWritingMetadataJson = _stmt.getText(_columnIndexOfWritingMetadataJson)
          val _tmpTagsJson: String
          _tmpTagsJson = _stmt.getText(_columnIndexOfTagsJson)
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpContent,_tmpListId,_tmpIsLocked,_tmpCreatedAt,_tmpUpdatedAt,_tmpReadingProgress,_tmpMood,_tmpPageThemeId,_tmpStickersJson,_tmpPageAppearanceJson,_tmpWritingType,_tmpHasChapters,_tmpChaptersJson,_tmpWritingMetadataJson,_tmpTagsJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllListsSync(): List<NoteListEntity> {
    val _sql: String = "SELECT * FROM note_lists"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIconName: Int = getColumnIndexOrThrow(_stmt, "iconName")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<NoteListEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteListEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconName: String
          _tmpIconName = _stmt.getText(_columnIndexOfIconName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = NoteListEntity(_tmpId,_tmpName,_tmpIconName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllHighlightsSync(): List<HighlightEntity> {
    val _sql: String = "SELECT * FROM highlights"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "noteId")
        val _columnIndexOfTextSnippet: Int = getColumnIndexOrThrow(_stmt, "textSnippet")
        val _columnIndexOfAnnotationText: Int = getColumnIndexOrThrow(_stmt, "annotationText")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfStartIndex: Int = getColumnIndexOrThrow(_stmt, "startIndex")
        val _columnIndexOfEndIndex: Int = getColumnIndexOrThrow(_stmt, "endIndex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<HighlightEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HighlightEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_columnIndexOfNoteId)
          val _tmpTextSnippet: String
          _tmpTextSnippet = _stmt.getText(_columnIndexOfTextSnippet)
          val _tmpAnnotationText: String
          _tmpAnnotationText = _stmt.getText(_columnIndexOfAnnotationText)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpStartIndex: Int
          _tmpStartIndex = _stmt.getLong(_columnIndexOfStartIndex).toInt()
          val _tmpEndIndex: Int
          _tmpEndIndex = _stmt.getLong(_columnIndexOfEndIndex).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              HighlightEntity(_tmpId,_tmpNoteId,_tmpTextSnippet,_tmpAnnotationText,_tmpColorHex,_tmpStartIndex,_tmpEndIndex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllFocusSessions(): Flow<List<FocusSessionEntity>> {
    val _sql: String = "SELECT * FROM focus_sessions ORDER BY completedAt DESC"
    return createFlow(__db, false, arrayOf("focus_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "noteId")
        val _columnIndexOfNoteTitle: Int = getColumnIndexOrThrow(_stmt, "noteTitle")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfSoundscapeTrack: Int = getColumnIndexOrThrow(_stmt, "soundscapeTrack")
        val _columnIndexOfWordsWritten: Int = getColumnIndexOrThrow(_stmt, "wordsWritten")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<FocusSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FocusSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_columnIndexOfNoteId)
          val _tmpNoteTitle: String
          _tmpNoteTitle = _stmt.getText(_columnIndexOfNoteTitle)
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpSoundscapeTrack: String
          _tmpSoundscapeTrack = _stmt.getText(_columnIndexOfSoundscapeTrack)
          val _tmpWordsWritten: Int
          _tmpWordsWritten = _stmt.getLong(_columnIndexOfWordsWritten).toInt()
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item =
              FocusSessionEntity(_tmpId,_tmpNoteId,_tmpNoteTitle,_tmpDurationMinutes,_tmpMode,_tmpSoundscapeTrack,_tmpWordsWritten,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getFocusSessionsForNote(noteId: Long): Flow<List<FocusSessionEntity>> {
    val _sql: String = "SELECT * FROM focus_sessions WHERE noteId = ? ORDER BY completedAt DESC"
    return createFlow(__db, false, arrayOf("focus_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, noteId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "noteId")
        val _columnIndexOfNoteTitle: Int = getColumnIndexOrThrow(_stmt, "noteTitle")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfSoundscapeTrack: Int = getColumnIndexOrThrow(_stmt, "soundscapeTrack")
        val _columnIndexOfWordsWritten: Int = getColumnIndexOrThrow(_stmt, "wordsWritten")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<FocusSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FocusSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_columnIndexOfNoteId)
          val _tmpNoteTitle: String
          _tmpNoteTitle = _stmt.getText(_columnIndexOfNoteTitle)
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpSoundscapeTrack: String
          _tmpSoundscapeTrack = _stmt.getText(_columnIndexOfSoundscapeTrack)
          val _tmpWordsWritten: Int
          _tmpWordsWritten = _stmt.getLong(_columnIndexOfWordsWritten).toInt()
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item =
              FocusSessionEntity(_tmpId,_tmpNoteId,_tmpNoteTitle,_tmpDurationMinutes,_tmpMode,_tmpSoundscapeTrack,_tmpWordsWritten,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTotalFocusMinutes(): Flow<Int?> {
    val _sql: String = "SELECT SUM(durationMinutes) FROM focus_sessions WHERE mode = 'WORK'"
    return createFlow(__db, false, arrayOf("focus_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int?
        if (_stmt.step()) {
          val _tmp: Int?
          if (_stmt.isNull(0)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(0).toInt()
          }
          _result = _tmp
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getCompletedSessionsCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM focus_sessions WHERE mode = 'WORK'"
    return createFlow(__db, false, arrayOf("focus_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFocusSessionsSync(): List<FocusSessionEntity> {
    val _sql: String = "SELECT * FROM focus_sessions"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNoteId: Int = getColumnIndexOrThrow(_stmt, "noteId")
        val _columnIndexOfNoteTitle: Int = getColumnIndexOrThrow(_stmt, "noteTitle")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfSoundscapeTrack: Int = getColumnIndexOrThrow(_stmt, "soundscapeTrack")
        val _columnIndexOfWordsWritten: Int = getColumnIndexOrThrow(_stmt, "wordsWritten")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<FocusSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FocusSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNoteId: Long
          _tmpNoteId = _stmt.getLong(_columnIndexOfNoteId)
          val _tmpNoteTitle: String
          _tmpNoteTitle = _stmt.getText(_columnIndexOfNoteTitle)
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpMode: String
          _tmpMode = _stmt.getText(_columnIndexOfMode)
          val _tmpSoundscapeTrack: String
          _tmpSoundscapeTrack = _stmt.getText(_columnIndexOfSoundscapeTrack)
          val _tmpWordsWritten: Int
          _tmpWordsWritten = _stmt.getLong(_columnIndexOfWordsWritten).toInt()
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item =
              FocusSessionEntity(_tmpId,_tmpNoteId,_tmpNoteTitle,_tmpDurationMinutes,_tmpMode,_tmpSoundscapeTrack,_tmpWordsWritten,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSetting(key: String): AppSettingEntity? {
    val _sql: String = "SELECT * FROM app_settings WHERE `key` = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        val _columnIndexOfKey: Int = getColumnIndexOrThrow(_stmt, "key")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: AppSettingEntity?
        if (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfKey)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = AppSettingEntity(_tmpKey,_tmpValue,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSetting(key: String): Flow<AppSettingEntity?> {
    val _sql: String = "SELECT * FROM app_settings WHERE `key` = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("app_settings")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        val _columnIndexOfKey: Int = getColumnIndexOrThrow(_stmt, "key")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: AppSettingEntity?
        if (_stmt.step()) {
          val _tmpKey: String
          _tmpKey = _stmt.getText(_columnIndexOfKey)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = AppSettingEntity(_tmpKey,_tmpValue,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateNoteTags(
    noteId: Long,
    tagsJson: String,
    updatedAt: Long,
  ) {
    val _sql: String = "UPDATE notes SET tagsJson = ?, updatedAt = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, tagsJson)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, noteId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateNoteFolder(
    noteId: Long,
    listId: Long,
    updatedAt: Long,
  ) {
    val _sql: String = "UPDATE notes SET listId = ?, updatedAt = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, listId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, noteId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteNoteById(id: Long) {
    val _sql: String = "DELETE FROM notes WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun reassignNotesList(sourceListId: Long, targetListId: Long) {
    val _sql: String = "UPDATE notes SET listId = ? WHERE listId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, targetListId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, sourceListId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteListById(id: Long) {
    val _sql: String = "DELETE FROM note_lists WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTagById(id: Long) {
    val _sql: String = "DELETE FROM tags WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteHighlightById(id: Long) {
    val _sql: String = "DELETE FROM highlights WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
