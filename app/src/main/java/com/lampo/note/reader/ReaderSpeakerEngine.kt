/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.reader

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.core.app.NotificationCompat
import com.lampo.note.MainActivity
import com.lampo.note.R
import com.lampo.note.audio.CosmicPlaybackService
import com.lampo.note.audio.ReaderNotificationReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Advanced Read Aloud / Voice Reader Engine.
 * Provides natural, human-like narration with multi-language support (first-class Arabic),
 * reading styles, chapter-aware story transitions, poetry rhythm, dialogue pacing,
 * pronunciation substitutions, voice previewing, and offline fallback.
 */
class ReaderSpeakerEngine(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("lampo_reader_speaker_prefs", Context.MODE_PRIVATE)
    val cacheManager = AudioCacheManager(context)

    private val localProvider = AndroidTtsVoiceProvider(context, cacheManager)
    private val cloudProvider = CloudTtsVoiceProvider(localProvider)

    private val scope = CoroutineScope(Dispatchers.Main)
    private var playbackJob: Job? = null
    private var previewJob: Job? = null

    // State flows
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _currentSegmentIndex = MutableStateFlow(0)
    val currentSegmentIndex: StateFlow<Int> = _currentSegmentIndex.asStateFlow()

    // Backwards-compatible aliases
    val currentParagraphIndex: StateFlow<Int> = _currentSegmentIndex

    private val _totalSegments = MutableStateFlow(0)
    val totalSegments: StateFlow<Int> = _totalSegments.asStateFlow()
    val totalParagraphs: StateFlow<Int> = _totalSegments

    private val _currentChapterTitle = MutableStateFlow("Chapter 1")
    val currentChapterTitle: StateFlow<String> = _currentChapterTitle.asStateFlow()

    private val _currentChapterIndex = MutableStateFlow(0)
    val currentChapterIndex: StateFlow<Int> = _currentChapterIndex.asStateFlow()

    private val _totalChapters = MutableStateFlow(1)
    val totalChapters: StateFlow<Int> = _totalChapters.asStateFlow()

    private val _speechRate = MutableStateFlow(prefs.getFloat("pref_speech_rate", 1.0f))
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _readingStyle = MutableStateFlow(ReadingStyle.fromId(prefs.getString("pref_reading_style", "natural") ?: "natural"))
    val readingStyle: StateFlow<ReadingStyle> = _readingStyle.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceItem>>(emptyList())
    val availableVoices: StateFlow<List<VoiceItem>> = _availableVoices.asStateFlow()

    private val _selectedVoice = MutableStateFlow<VoiceItem?>(null)
    val selectedVoice: StateFlow<VoiceItem?> = _selectedVoice.asStateFlow()

    private val _readEntireStory = MutableStateFlow(prefs.getBoolean("pref_read_entire_story", true))
    val readEntireStory: StateFlow<Boolean> = _readEntireStory.asStateFlow()

    private val _enableSmartReading = MutableStateFlow(prefs.getBoolean("pref_smart_reading", true))
    val enableSmartReading: StateFlow<Boolean> = _enableSmartReading.asStateFlow()

    private val _enableMultiSpeakerPitch = MutableStateFlow(prefs.getBoolean("pref_multi_speaker_pitch", true))
    val enableMultiSpeakerPitch: StateFlow<Boolean> = _enableMultiSpeakerPitch.asStateFlow()

    private val _cloudVoiceEnabled = MutableStateFlow(prefs.getBoolean("pref_cloud_voice_enabled", false))
    val cloudVoiceEnabled: StateFlow<Boolean> = _cloudVoiceEnabled.asStateFlow()

    private val _pronunciationRules = MutableStateFlow<List<PronunciationRule>>(emptyList())
    val pronunciationRules: StateFlow<List<PronunciationRule>> = _pronunciationRules.asStateFlow()

    private val _previewingVoiceId = MutableStateFlow<String?>(null)
    val previewingVoiceId: StateFlow<String?> = _previewingVoiceId.asStateFlow()

    private val _currentNoteId = MutableStateFlow(0L)
    val currentNoteId: StateFlow<Long> = _currentNoteId.asStateFlow()

    private val _currentNoteTitle = MutableStateFlow("")
    val currentNoteTitle: StateFlow<String> = _currentNoteTitle.asStateFlow()

    private var currentNoteIdVal: Long = 0L
    private var currentNoteTitleVal: String = ""
    private var segments: List<SpeechSegment> = emptyList()

    companion object {
        @SuppressLint("StaticFieldLeak")
        @Volatile
        var activeInstance: ReaderSpeakerEngine? = null
            private set

        const val CHANNEL_ID = "lampo_reader_voice_channel"
        const val CHANNEL_NAME = "LAMPO Note Voice Speaker"
        const val NOTIFICATION_ID = 2002

        const val ACTION_READER_PLAY_PAUSE = "com.lampo.note.reader.ACTION_READER_PLAY_PAUSE"
        const val ACTION_READER_NEXT = "com.lampo.note.reader.ACTION_READER_NEXT"
        const val ACTION_READER_PREVIOUS = "com.lampo.note.reader.ACTION_READER_PREVIOUS"
        const val ACTION_READER_STOP = "com.lampo.note.reader.ACTION_READER_STOP"
    }

    init {
        activeInstance = this
        createNotificationChannel(context)

        // Initialize voice provider and discover available voices
        val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
        activeProvider.initialize { ready ->
            if (ready) {
                refreshVoices()
            }
        }
    }

    private fun refreshVoices() {
        val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
        val list = activeProvider.getAvailableVoices()
        _availableVoices.value = list

        val savedVoiceId = prefs.getString("pref_selected_voice_id", null)
        val matchedVoice = list.find { it.id == savedVoiceId } ?: list.firstOrNull()
        _selectedVoice.value = matchedVoice
    }

    /**
     * Start reading a book/note from a specific segment or beginning.
     */
    fun startReading(
        noteTitle: String,
        paragraphs: List<String>,
        startIndex: Int = 0,
        noteId: Long = 0L
    ) {
        currentNoteIdVal = noteId
        currentNoteTitleVal = noteTitle
        _currentNoteId.value = noteId
        _currentNoteTitle.value = noteTitle

        val combinedContent = paragraphs.joinToString("\n\n")
        val isArabic = SmartTextPreparer.isArabicText("$noteTitle\n$combinedContent")

        // Auto-select language-matching voice if current voice does not match language
        val currentVoice = _selectedVoice.value
        if (currentVoice == null || (isArabic && currentVoice.language != SupportedLanguage.ARABIC)) {
            val bestVoice = _availableVoices.value.firstOrNull { it.language == (if (isArabic) SupportedLanguage.ARABIC else SupportedLanguage.ENGLISH) }
            if (bestVoice != null) {
                _selectedVoice.value = bestVoice
            }
        }

        // Recommend reading style if default
        if (_readingStyle.value == ReadingStyle.NATURAL) {
            val recommended = SmartTextPreparer.recommendReadingStyle(noteTitle, combinedContent)
            _readingStyle.value = recommended
        }

        // Prepare speech segments
        segments = SmartTextPreparer.prepareSegments(
            title = noteTitle,
            content = combinedContent,
            style = _readingStyle.value,
            pronunciationRules = _pronunciationRules.value,
            enableSmartReading = _enableSmartReading.value
        )

        _totalSegments.value = segments.size
        _totalChapters.value = (segments.map { it.chapterIndex }.distinct().size).coerceAtLeast(1)

        val safeStart = startIndex.coerceIn(0, (segments.size - 1).coerceAtLeast(0))
        _currentSegmentIndex.value = safeStart

        CosmicPlaybackService.startService(context)
        playSegment(safeStart)
    }

    private fun playSegment(index: Int) {
        if (index !in segments.indices) {
            stop()
            return
        }

        val segment = segments[index]
        _currentSegmentIndex.value = index
        _currentChapterTitle.value = segment.chapterTitle
        _currentChapterIndex.value = segment.chapterIndex

        val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider

        // Multi-speaker pitch differentiation for dialogue
        val pitchOffset = if (_enableMultiSpeakerPitch.value && segment.speakerName != null) {
            val speakerHash = segment.speakerName.hashCode()
            if (speakerHash % 2 == 0) 1.08f else 0.92f
        } else {
            1.0f
        }

        _isSpeaking.value = true
        _isPaused.value = false
        updateNotification()

        activeProvider.synthesizeAndSpeak(
            text = segment.spokenText,
            voice = _selectedVoice.value,
            style = _readingStyle.value,
            baseSpeechRate = _speechRate.value,
            pitchOffset = pitchOffset,
            utteranceId = "segment_${currentNoteIdVal}_$index",
            onStart = {
                scope.launch {
                    _isSpeaking.value = true
                    _isPaused.value = false
                    updateNotification()
                }
            },
            onDone = {
                scope.launch {
                    handleSegmentFinished(index)
                }
            },
            onError = { _ ->
                scope.launch {
                    handleSegmentFinished(index)
                }
            }
        )
    }

    private suspend fun handleSegmentFinished(finishedIndex: Int) {
        if (!_isSpeaking.value) return

        val currentSeg = segments.getOrNull(finishedIndex)
        val pauseMs = currentSeg?.pauseAfterMs ?: _readingStyle.value.paragraphPauseMs

        val nextIndex = finishedIndex + 1
        if (nextIndex < segments.size) {
            val nextSeg = segments[nextIndex]

            // Chapter transition logic
            val isNextChapter = nextSeg.chapterIndex != currentSeg?.chapterIndex
            if (isNextChapter && !_readEntireStory.value) {
                // User chose to read single chapter only
                stop()
                return
            }

            // Natural pause between segments
            val extraChapterPause = if (isNextChapter) 1000L else 0L
            delay(pauseMs + extraChapterPause)

            if (_isSpeaking.value) {
                _currentSegmentIndex.value = nextIndex
                playSegment(nextIndex)
            }
        } else {
            stop()
        }
    }

    fun togglePlayPause() {
        if (_isSpeaking.value) {
            pause()
        } else if (_isPaused.value) {
            resume()
        } else if (segments.isNotEmpty()) {
            playSegment(_currentSegmentIndex.value)
        }
    }

    fun pause() {
        if (_isSpeaking.value) {
            playbackJob?.cancel()
            val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
            activeProvider.stop()
            _isSpeaking.value = false
            _isPaused.value = true
            updateNotification()
        }
    }

    fun resume() {
        if (_isPaused.value) {
            playSegment(_currentSegmentIndex.value)
        }
    }

    fun stop() {
        playbackJob?.cancel()
        previewJob?.cancel()
        _previewingVoiceId.value = null
        val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
        activeProvider.stop()
        _isSpeaking.value = false
        _isPaused.value = false
        dismissNotification()
    }

    fun nextSegment() {
        val next = _currentSegmentIndex.value + 1
        if (next < segments.size) {
            playSegment(next)
        } else {
            stop()
        }
    }

    fun previousSegment() {
        val prev = (_currentSegmentIndex.value - 1).coerceAtLeast(0)
        playSegment(prev)
    }

    fun jumpToSegment(index: Int) {
        if (index in segments.indices) {
            playSegment(index)
        }
    }

    // Backwards-compatible navigation aliases
    fun nextParagraph() = nextSegment()
    fun previousParagraph() = previousSegment()
    fun jumpToParagraph(index: Int) = jumpToSegment(index)

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate
        prefs.edit().putFloat("pref_speech_rate", rate).apply()
        if (_isSpeaking.value) {
            // Re-trigger current segment with new rate
            playSegment(_currentSegmentIndex.value)
        }
    }

    fun setReadingStyle(style: ReadingStyle) {
        _readingStyle.value = style
        prefs.edit().putString("pref_reading_style", style.id).apply()
        if (_isSpeaking.value) {
            playSegment(_currentSegmentIndex.value)
        }
    }

    fun selectVoice(voice: VoiceItem) {
        _selectedVoice.value = voice
        prefs.edit().putString("pref_selected_voice_id", voice.id).apply()
        if (_isSpeaking.value) {
            playSegment(_currentSegmentIndex.value)
        }
    }

    fun setReadEntireStory(enabled: Boolean) {
        _readEntireStory.value = enabled
        prefs.edit().putBoolean("pref_read_entire_story", enabled).apply()
    }

    fun setSmartReading(enabled: Boolean) {
        _enableSmartReading.value = enabled
        prefs.edit().putBoolean("pref_smart_reading", enabled).apply()
    }

    fun setMultiSpeakerPitch(enabled: Boolean) {
        _enableMultiSpeakerPitch.value = enabled
        prefs.edit().putBoolean("pref_multi_speaker_pitch", enabled).apply()
    }

    fun setCloudVoiceEnabled(enabled: Boolean) {
        _cloudVoiceEnabled.value = enabled
        prefs.edit().putBoolean("pref_cloud_voice_enabled", enabled).apply()
        refreshVoices()
    }

    fun loadPronunciationRules(rules: List<PronunciationRule>) {
        _pronunciationRules.value = rules
    }

    fun addPronunciationRule(word: String, pronounceAs: String, langCode: String = "any") {
        if (word.isBlank() || pronounceAs.isBlank()) return
        val current = _pronunciationRules.value.toMutableList()
        current.removeAll { it.word.equals(word, ignoreCase = true) }
        current.add(PronunciationRule(word = word.trim(), pronounceAs = pronounceAs.trim(), languageCode = langCode))
        _pronunciationRules.value = current
    }

    fun removePronunciationRule(rule: PronunciationRule) {
        _pronunciationRules.value = _pronunciationRules.value.filterNot { it.word.equals(rule.word, ignoreCase = true) }
    }

    /**
     * Preview a voice with a sample sentence in its native language.
     */
    fun previewVoice(voice: VoiceItem) {
        stop()
        _previewingVoiceId.value = voice.id

        val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
        activeProvider.synthesizeAndSpeak(
            text = voice.sampleText,
            voice = voice,
            style = ReadingStyle.NATURAL,
            baseSpeechRate = 1.0f,
            pitchOffset = 1.0f,
            utteranceId = "preview_${voice.id}",
            onStart = {},
            onDone = {
                scope.launch {
                    _previewingVoiceId.value = null
                }
            },
            onError = {
                scope.launch {
                    _previewingVoiceId.value = null
                }
            }
        )
    }

    fun stopPreview() {
        if (_previewingVoiceId.value != null) {
            val activeProvider = if (_cloudVoiceEnabled.value) cloudProvider else localProvider
            activeProvider.stop()
            _previewingVoiceId.value = null
        }
    }

    fun clearAudioCache(): Boolean {
        return cacheManager.clearCache()
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                com.lampo.note.ui.AppStrings.playbackChannelName(),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = com.lampo.note.ui.AppStrings.playbackChannelDesc()
                setShowBadge(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun updateNotification() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val isSpk = _isSpeaking.value
        val isPsd = _isPaused.value

        if (!isSpk && !isPsd) {
            manager.cancel(NOTIFICATION_ID)
            return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevIntent = Intent(context, ReaderNotificationReceiver::class.java).apply {
            action = ACTION_READER_PREVIOUS
        }
        val prevPending = PendingIntent.getBroadcast(
            context,
            11,
            prevIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIntent = Intent(context, ReaderNotificationReceiver::class.java).apply {
            action = ACTION_READER_PLAY_PAUSE
        }
        val playPausePending = PendingIntent.getBroadcast(
            context,
            12,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextIntent = Intent(context, ReaderNotificationReceiver::class.java).apply {
            action = ACTION_READER_NEXT
        }
        val nextPending = PendingIntent.getBroadcast(
            context,
            13,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, ReaderNotificationReceiver::class.java).apply {
            action = ACTION_READER_STOP
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            14,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val currentSeg = segments.getOrNull(_currentSegmentIndex.value)
        val snippet = currentSeg?.spokenText?.take(70) ?: "Narrating book..."
        val chapterInfo = if (_currentChapterTitle.value.isNotBlank()) "${_currentChapterTitle.value} • " else ""

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (currentNoteTitleVal.isBlank()) com.lampo.note.ui.AppStrings.readerMode() else currentNoteTitleVal)
            .setContentText("$chapterInfo¶ ${_currentSegmentIndex.value + 1}/${_totalSegments.value}: $snippet")
            .setSubText("${_readingStyle.value.displayName} • ${_selectedVoice.value?.displayName ?: "Voice"}")
            .setContentIntent(openPendingIntent)
            .setOngoing(isSpk)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, com.lampo.note.ui.AppStrings.actionPrevious(), prevPending)
            .addAction(
                if (isSpk) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isSpk) com.lampo.note.ui.AppStrings.actionPause() else com.lampo.note.ui.AppStrings.actionPlay(),
                playPausePending
            )
            .addAction(android.R.drawable.ic_media_next, com.lampo.note.ui.AppStrings.actionNext(), nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, com.lampo.note.ui.AppStrings.actionStop(), stopPending)
            .build()

        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: Exception) {
        }
    }

    fun dismissNotification() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(NOTIFICATION_ID)
        val isMusicPlaying = com.lampo.note.audio.CosmicAudioEngine.activeInstance?.isPlaying?.value == true
        if (!isMusicPlaying) {
            CosmicPlaybackService.stopService(context)
        }
    }

    fun release() {
        stop()
        localProvider.release()
        cloudProvider.release()
        if (activeInstance == this) {
            activeInstance = null
        }
    }
}
