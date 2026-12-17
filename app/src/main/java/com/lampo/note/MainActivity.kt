/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.lampo.note.ai.GeminiWritingAssistant
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.audio.MusicNotificationManager
import com.lampo.note.data.db.AppDatabase
import com.lampo.note.data.repository.NoteRepository
import com.lampo.note.reader.ReaderSpeakerEngine
import com.lampo.note.security.SecurityManager
import com.lampo.note.ui.LocaleManager
import com.lampo.note.ui.ProvideAppLanguage
import com.lampo.note.ui.screens.HomeScreen
import com.lampo.note.ui.screens.NoteEditorScreen
import com.lampo.note.ui.screens.ReaderScreen
import com.lampo.note.ui.theme.SpaceOceanTheme
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box

sealed class AppScreen {
    object Home : AppScreen()
    data class Editor(val noteId: Long, val listId: Long) : AppScreen()
    data class Reader(val noteId: Long) : AppScreen()
}

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: CosmicAudioEngine
    private lateinit var readerSpeaker: ReaderSpeakerEngine

    @androidx.compose.ui.ExperimentalComposeUiApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        current = this
        enableEdgeToEdge()

        com.lampo.note.encourage.LampPreferences.init(applicationContext)
        com.lampo.note.encourage.OceanDepthStore.visit(applicationContext)
        LocaleManager.init(applicationContext)
        com.lampo.note.ui.theme.ThemeManager.init(applicationContext)
        com.lampo.note.monetization.MonetizationManager.init(applicationContext)
        com.lampo.note.monetization.MonetizationManager.requestConsentAndInitialize(this)
        com.lampo.note.engine.WordSuggestionEngine.init(applicationContext)

        com.lampo.note.audio.MusicLibraryStore.init(applicationContext)
        com.lampo.note.encourage.GoalStore.init(applicationContext)
        com.lampo.note.book.CustomStickerStore.init(applicationContext)

        val database = AppDatabase.getInstance(applicationContext)
        val repository = NoteRepository(database.noteDao())
        audioEngine = CosmicAudioEngine()
        readerSpeaker = ReaderSpeakerEngine(applicationContext)
        MusicNotificationManager.init(applicationContext, audioEngine)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE_NOTIFICATIONS
                )
            }
        }

        val writingAssistant = GeminiWritingAssistant()
        val securityManager = SecurityManager(applicationContext)

        setContent {
            var highContrast by remember { mutableStateOf(false) }
            var lowPowerMode by remember { mutableStateOf(false) }
            var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }

            ProvideAppLanguage {
                SpaceOceanTheme(highContrast = highContrast) {
                    // Compose testTags are exposed to uiautomator as resource-ids so
                    // automated tours and accessibility tooling can address a widget by
                    // its stable id instead of by a label that changes per language.
                    Box(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
                    when (val screen = currentScreen) {
                        is AppScreen.Home -> {
                            HomeScreen(
                                repository = repository,
                                audioEngine = audioEngine,
                                securityManager = securityManager,
                                highContrast = highContrast,
                                onToggleHighContrast = { highContrast = it },
                                lowPowerMode = lowPowerMode,
                                onToggleLowPowerMode = { lowPowerMode = it },
                                onOpenNote = { noteId, listId ->
                                    currentScreen = AppScreen.Editor(noteId, listId)
                                },
                                onOpenReader = { noteId ->
                                    currentScreen = AppScreen.Reader(noteId)
                                },
                                readerSpeaker = readerSpeaker
                            )
                        }
                        is AppScreen.Editor -> {
                            BackHandler {
                                currentScreen = AppScreen.Home
                            }
                            NoteEditorScreen(
                                noteId = screen.noteId,
                                initialListId = screen.listId,
                                repository = repository,
                                audioEngine = audioEngine,
                                writingAssistant = writingAssistant,
                                securityManager = securityManager,
                                onNavigateToReader = { noteId ->
                                    currentScreen = AppScreen.Reader(noteId)
                                },
                                onBack = {
                                    currentScreen = AppScreen.Home
                                }
                            )
                        }
                        is AppScreen.Reader -> {
                            BackHandler {
                                currentScreen = AppScreen.Home
                            }
                            ReaderScreen(
                                noteId = screen.noteId,
                                repository = repository,
                                audioEngine = audioEngine,
                                readerSpeaker = readerSpeaker,
                                onBack = {
                                    currentScreen = AppScreen.Home
                                }
                            )
                        }
                    }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.lampo.note.encourage.OceanDepthStore.visit(applicationContext)
        com.lampo.note.monetization.MonetizationManager.restoreAndRefreshState()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (current === this) current = null
        if (::audioEngine.isInitialized) {
            audioEngine.release()
        }
        if (::readerSpeaker.isInitialized) {
            readerSpeaker.release()
        }
    }

    companion object {
        /** The live activity, for pickers opened from windows whose context cannot reach it. */
        @Volatile var current: ComponentActivity? = null
        private const val REQUEST_CODE_NOTIFICATIONS = 1001
    }
}
