/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.focus

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.lampo.note.audio.AmbientTrack
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.data.model.FocusMode
import com.lampo.note.data.model.FocusSessionEntity
import com.lampo.note.data.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerState {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

object FocusTimerManager {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var tickerJob: Job? = null

    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _focusMode = MutableStateFlow(FocusMode.WORK)
    val focusMode: StateFlow<FocusMode> = _focusMode.asStateFlow()

    private val _totalSeconds = MutableStateFlow(25 * 60)
    val totalSeconds: StateFlow<Int> = _totalSeconds.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(25 * 60)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private val _wordsAdded = MutableStateFlow(0)
    val wordsAdded: StateFlow<Int> = _wordsAdded.asStateFlow()

    private val _completedWorkCycles = MutableStateFlow(0)
    val completedWorkCycles: StateFlow<Int> = _completedWorkCycles.asStateFlow()

    private val _selectedTrack = MutableStateFlow(AmbientTrack.THETA_DRONE)
    val selectedTrack: StateFlow<AmbientTrack> = _selectedTrack.asStateFlow()

    private val _autoPlaySoundscape = MutableStateFlow(true)
    val autoPlaySoundscape: StateFlow<Boolean> = _autoPlaySoundscape.asStateFlow()

    private val _autoPauseOnBreak = MutableStateFlow(true)
    val autoPauseOnBreak: StateFlow<Boolean> = _autoPauseOnBreak.asStateFlow()

    var activeNoteId: Long? = null
        private set
    var activeNoteTitle: String = ""
        private set
    private var startWordCount: Int = 0

    private var activeRepository: NoteRepository? = null
    private var activeAudioEngine: CosmicAudioEngine? = null
    private var appContext: Context? = null

    fun setContext(context: Context) {
        appContext = context.applicationContext
    }

    fun setRepository(repo: NoteRepository) {
        activeRepository = repo
    }

    fun setAudioEngine(engine: CosmicAudioEngine) {
        activeAudioEngine = engine
        _selectedTrack.value = engine.currentTrack.value
    }

    fun startSession(
        mode: FocusMode = _focusMode.value,
        minutes: Int = mode.defaultMinutes,
        noteId: Long? = activeNoteId,
        noteTitle: String = activeNoteTitle,
        initialWords: Int = startWordCount,
        audioEngine: CosmicAudioEngine? = activeAudioEngine,
        repository: NoteRepository? = activeRepository,
        context: Context? = appContext
    ) {
        tickerJob?.cancel()

        _focusMode.value = mode
        val sec = (minutes * 60).coerceAtLeast(10)
        _totalSeconds.value = sec
        _secondsRemaining.value = sec
        _timerState.value = TimerState.RUNNING

        activeNoteId = noteId
        activeNoteTitle = noteTitle
        startWordCount = initialWords
        _wordsAdded.value = 0

        if (repository != null) activeRepository = repository
        if (audioEngine != null) activeAudioEngine = audioEngine
        if (context != null) appContext = context.applicationContext

        // Start ambient soundscape if enabled
        if (_autoPlaySoundscape.value && audioEngine != null) {
            if (mode == FocusMode.WORK) {
                audioEngine.setTrack(_selectedTrack.value)
                audioEngine.play()
            } else if (_autoPauseOnBreak.value) {
                audioEngine.pause()
            }
        }

        startTicker()
    }

    fun resumeSession(audioEngine: CosmicAudioEngine? = activeAudioEngine) {
        if (_timerState.value == TimerState.PAUSED) {
            _timerState.value = TimerState.RUNNING
            if (_autoPlaySoundscape.value && _focusMode.value == FocusMode.WORK) {
                audioEngine?.setTrack(_selectedTrack.value)
                audioEngine?.play()
            }
            startTicker()
        }
    }

    fun pauseSession(audioEngine: CosmicAudioEngine? = activeAudioEngine) {
        if (_timerState.value == TimerState.RUNNING) {
            _timerState.value = TimerState.PAUSED
            tickerJob?.cancel()
            if (_autoPlaySoundscape.value) {
                audioEngine?.pause()
            }
        }
    }

    fun stopSession(audioEngine: CosmicAudioEngine? = activeAudioEngine) {
        tickerJob?.cancel()
        _timerState.value = TimerState.IDLE
        _secondsRemaining.value = _totalSeconds.value
        _wordsAdded.value = 0
        if (_autoPlaySoundscape.value) {
            audioEngine?.pause()
        }
    }

    fun resetTimer() {
        tickerJob?.cancel()
        _timerState.value = TimerState.IDLE
        _secondsRemaining.value = _totalSeconds.value
        _wordsAdded.value = 0
    }

    fun addMinutes(mins: Int) {
        val extraSec = mins * 60
        _totalSeconds.value += extraSec
        _secondsRemaining.value += extraSec
    }

    fun updateWordCount(currentWords: Int) {
        if (_timerState.value == TimerState.RUNNING || _timerState.value == TimerState.PAUSED) {
            _wordsAdded.value = (currentWords - startWordCount).coerceAtLeast(0)
        }
    }

    fun setTrack(track: AmbientTrack, audioEngine: CosmicAudioEngine? = activeAudioEngine) {
        _selectedTrack.value = track
        if ((_timerState.value == TimerState.RUNNING && _focusMode.value == FocusMode.WORK) ||
            audioEngine?.isPlaying?.value == true) {
            audioEngine?.setTrack(track)
            audioEngine?.play()
        }
    }

    fun setAutoPlay(enabled: Boolean) {
        _autoPlaySoundscape.value = enabled
    }

    fun setAutoPauseOnBreak(enabled: Boolean) {
        _autoPauseOnBreak.value = enabled
    }

    fun skipMode(
        audioEngine: CosmicAudioEngine? = activeAudioEngine,
        repository: NoteRepository? = activeRepository,
        context: Context? = appContext
    ) {
        tickerJob?.cancel()
        when (_focusMode.value) {
            FocusMode.WORK -> {
                val nextCycles = (_completedWorkCycles.value + 1)
                _completedWorkCycles.value = nextCycles
                val nextMode = if (nextCycles % 4 == 0) FocusMode.LONG_BREAK else FocusMode.SHORT_BREAK
                startSession(
                    mode = nextMode,
                    minutes = nextMode.defaultMinutes,
                    audioEngine = audioEngine,
                    repository = repository,
                    context = context
                )
            }
            FocusMode.SHORT_BREAK, FocusMode.LONG_BREAK -> {
                startSession(
                    mode = FocusMode.WORK,
                    minutes = FocusMode.WORK.defaultMinutes,
                    audioEngine = audioEngine,
                    repository = repository,
                    context = context
                )
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive && _secondsRemaining.value > 0) {
                delay(1000L)
                if (_timerState.value == TimerState.RUNNING) {
                    _secondsRemaining.value = (_secondsRemaining.value - 1).coerceAtLeast(0)
                    if (_secondsRemaining.value == 0) {
                        onSessionCompleted()
                        break
                    }
                }
            }
        }
    }

    private fun onSessionCompleted() {
        _timerState.value = TimerState.FINISHED

        // Play Zen bell completion chime
        activeAudioEngine?.playFocusChime()

        // Vibrate feedback
        triggerVibration()

        // Record to Room Database if it was a WORK session
        if (_focusMode.value == FocusMode.WORK) {
            val sessionMinutes = (_totalSeconds.value / 60).coerceAtLeast(1)
            val sessionRecord = FocusSessionEntity(
                noteId = activeNoteId ?: 0L,
                noteTitle = activeNoteTitle.ifBlank { "Journal Writing" },
                durationMinutes = sessionMinutes,
                mode = "WORK",
                soundscapeTrack = _selectedTrack.value.title,
                wordsWritten = _wordsAdded.value,
                completedAt = System.currentTimeMillis()
            )

            scope.launch(Dispatchers.IO) {
                try {
                    activeRepository?.recordFocusSession(sessionRecord)
                } catch (e: Exception) {
                    // Ignored
                }
            }

            val nextCycles = _completedWorkCycles.value + 1
            _completedWorkCycles.value = nextCycles
        }
    }

    private fun triggerVibration() {
        try {
            val ctx = appContext ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 150, 80, 150, 80, 300), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 150, 80, 150, 80, 300), -1)
            }
        } catch (e: Exception) {
            // Ignore vibration errors
        }
    }

    fun getFormattedTime(): String {
        val totalSec = _secondsRemaining.value
        val m = totalSec / 60
        val s = totalSec % 60
        return "%02d:%02d".format(m, s)
    }

    fun getProgress(): Float {
        val total = _totalSeconds.value.toFloat()
        if (total <= 0f) return 0f
        return (1f - (_secondsRemaining.value.toFloat() / total)).coerceIn(0f, 1f)
    }
}
