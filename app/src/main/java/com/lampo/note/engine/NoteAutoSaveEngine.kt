/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.engine

import com.lampo.note.data.model.NoteEntity
import com.lampo.note.data.repository.NoteRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class AutoSaveStatus {
    IDLE,
    PENDING,
    SAVING,
    SAVED,
    ERROR
}

data class NoteDraftSnapshot(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val listId: Long = 1L,
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val mood: String = "Deep Calm",
    val pageThemeId: String = "classic",
    val stickersJson: String = "[]",
    val pageAppearanceJson: String = "{}",
    val writingType: String = "NOTE",
    val hasChapters: Boolean = false,
    val chaptersJson: String = "[]",
    val writingMetadataJson: String = "{}",
    val tagsJson: String = "[]"
) {
    fun hasMeaningfulContent(): Boolean {
        val hasStickers = stickersJson.isNotBlank() && stickersJson != "[]"
        val hasChapterContent = hasChapters && chaptersJson.isNotBlank() && chaptersJson != "[]"
        return title.isNotBlank() || content.isNotBlank() || hasStickers || hasChapterContent
    }

    fun contentFingerprint(): String {
        return buildString {
            append(title).append('|')
            append(content).append('|')
            append(listId).append('|')
            append(isLocked).append('|')
            append(mood).append('|')
            append(pageThemeId).append('|')
            append(stickersJson).append('|')
            append(pageAppearanceJson).append('|')
            append(writingType).append('|')
            append(hasChapters).append('|')
            append(chaptersJson).append('|')
            append(writingMetadataJson).append('|')
            append(tagsJson)
        }
    }

    fun toNoteEntity(resolvedId: Long, updatedAtMs: Long = System.currentTimeMillis()): NoteEntity {
        return NoteEntity(
            id = resolvedId,
            title = title,
            content = content,
            listId = listId,
            isLocked = isLocked,
            createdAt = createdAt,
            updatedAt = updatedAtMs,
            mood = mood,
            pageThemeId = pageThemeId,
            stickersJson = stickersJson,
            pageAppearanceJson = pageAppearanceJson,
            writingType = writingType,
            hasChapters = hasChapters,
            chaptersJson = chaptersJson,
            writingMetadataJson = writingMetadataJson,
            tagsJson = tagsJson
        )
    }
}

/**
 * Reactive, debounced auto-save engine backed by Kotlin Coroutines Flow.debounce()
 * and a persistent SupervisorJob scope so edits are safely persisted to Room SQLite
 * both while typing and when the editor screen is exited or backgrounded.
 */
@OptIn(FlowPreview::class)
class NoteAutoSaveEngine(
    private val repository: NoteRepository,
    initialNoteId: Long = 0L,
    private val debounceDelayMs: Long = 550L,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val onNoteIdAssigned: ((Long) -> Unit)? = null
) {
    private val engineScope = CoroutineScope(SupervisorJob() + dispatcher)
    private val saveMutex = Mutex()
    private val draftFlow = MutableSharedFlow<NoteDraftSnapshot>(extraBufferCapacity = 64)

    @Volatile
    private var resolvedNoteId: Long = initialNoteId

    @Volatile
    private var latestPendingSnapshot: NoteDraftSnapshot? = null

    @Volatile
    private var lastSavedFingerprint: String? = null

    private var debounceCollectorJob: Job? = null

    private val _status = MutableStateFlow(if (initialNoteId > 0L) AutoSaveStatus.SAVED else AutoSaveStatus.IDLE)
    val status: StateFlow<AutoSaveStatus> = _status.asStateFlow()

    private val _lastSavedAt = MutableStateFlow<Long?>(null)
    val lastSavedAt: StateFlow<Long?> = _lastSavedAt.asStateFlow()

    private val _savedCount = MutableStateFlow(0)
    val savedCount: StateFlow<Int> = _savedCount.asStateFlow()

    init {
        startDebouncePipeline()
    }

    private fun startDebouncePipeline() {
        debounceCollectorJob = engineScope.launch {
            draftFlow
                .debounce(debounceDelayMs)
                .collectLatest { snapshot ->
                    persistSnapshotInternal(snapshot, forceWrite = false)
                }
        }
    }

    /**
     * Seeds the initial baseline loaded from Room so opening an existing note
     * does not trigger an unnecessary write until the user edits something.
     */
    fun markBaselineLoaded(snapshot: NoteDraftSnapshot) {
        if (snapshot.id > 0L) {
            resolvedNoteId = snapshot.id
        }
        lastSavedFingerprint = snapshot.contentFingerprint()
        latestPendingSnapshot = null
        _status.value = if (resolvedNoteId > 0L) AutoSaveStatus.SAVED else AutoSaveStatus.IDLE
    }

    fun getResolvedNoteId(): Long = resolvedNoteId

    /**
     * Schedules a debounced Room database update while the user is typing.
     */
    fun scheduleAutoSave(snapshot: NoteDraftSnapshot) {
        if (snapshot.id > 0L && resolvedNoteId == 0L) {
            resolvedNoteId = snapshot.id
        }
        if (!snapshot.hasMeaningfulContent()) {
            return
        }
        val fingerprint = snapshot.contentFingerprint()
        if (fingerprint == lastSavedFingerprint && latestPendingSnapshot == null) {
            return
        }
        latestPendingSnapshot = snapshot
        _status.value = AutoSaveStatus.PENDING
        draftFlow.tryEmit(snapshot)
    }

    /**
     * Immediately flushes the given snapshot (or any pending debounced snapshot)
     * to the Room database without waiting for the debounce timer.
     */
    fun flushImmediately(snapshot: NoteDraftSnapshot? = null) {
        val target = snapshot ?: latestPendingSnapshot ?: return
        if (target.id > 0L && resolvedNoteId == 0L) {
            resolvedNoteId = target.id
        }
        if (!target.hasMeaningfulContent()) {
            return
        }
        latestPendingSnapshot = target
        engineScope.launch {
            persistSnapshotInternal(target, forceWrite = false)
        }
    }

    /**
     * Suspending immediate save that callers (such as "Listen in Reader Mode") can await
     * to guarantee the note ID is generated and persisted in Room before navigating.
     */
    suspend fun saveNowAndAwaitId(snapshot: NoteDraftSnapshot): Long {
        if (snapshot.id > 0L && resolvedNoteId == 0L) {
            resolvedNoteId = snapshot.id
        }
        latestPendingSnapshot = snapshot
        persistSnapshotInternal(snapshot, forceWrite = true)
        return resolvedNoteId
    }

    private suspend fun persistSnapshotInternal(snapshot: NoteDraftSnapshot, forceWrite: Boolean) {
        saveMutex.withLock {
            val activeSnapshot = latestPendingSnapshot ?: snapshot
            if (!activeSnapshot.hasMeaningfulContent()) {
                return@withLock
            }
            val fingerprint = activeSnapshot.contentFingerprint()
            if (!forceWrite && fingerprint == lastSavedFingerprint && resolvedNoteId > 0L) {
                latestPendingSnapshot = null
                _status.value = AutoSaveStatus.SAVED
                return@withLock
            }

            _status.value = AutoSaveStatus.SAVING
            try {
                val targetId = if (resolvedNoteId > 0L) resolvedNoteId else activeSnapshot.id
                val now = System.currentTimeMillis()
                val entity = activeSnapshot.toNoteEntity(resolvedId = targetId, updatedAtMs = now)
                val savedId = repository.insertOrUpdateNote(entity)
                if (savedId > 0L && savedId != resolvedNoteId) {
                    resolvedNoteId = savedId
                    onNoteIdAssigned?.invoke(savedId)
                }
                lastSavedFingerprint = fingerprint
                if (latestPendingSnapshot?.contentFingerprint() == fingerprint) {
                    latestPendingSnapshot = null
                }
                _lastSavedAt.value = now
                _savedCount.value = _savedCount.value + 1
                _status.value = AutoSaveStatus.SAVED
                WordSuggestionEngine.learnFromText("${activeSnapshot.title} ${activeSnapshot.content}")
            } catch (_: Exception) {
                _status.value = AutoSaveStatus.ERROR
            }
        }
    }
}
