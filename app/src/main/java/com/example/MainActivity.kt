package com.example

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
import com.example.ai.GeminiWritingAssistant
import com.example.audio.CosmicAudioEngine
import com.example.audio.MusicNotificationManager
import com.example.data.db.AppDatabase
import com.example.data.repository.NoteRepository
import com.example.reader.ReaderSpeakerEngine
import com.example.security.SecurityManager
import com.example.ui.LocaleManager
import com.example.ui.ProvideAppLanguage
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.SongScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.SpaceOceanTheme

sealed class AppScreen {
    object Home : AppScreen()
    data class Editor(val noteId: Long, val listId: Long) : AppScreen()
    data class Reader(val noteId: Long) : AppScreen()
    data class Song(val songId: String) : AppScreen()
}

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: CosmicAudioEngine
    private lateinit var readerSpeaker: ReaderSpeakerEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.monetization.AdMobConstants.testAds = intent?.getBooleanExtra("lampo_test_ads", false) == true
        val openSong = intent?.getBooleanExtra("lampo_open_song", false) == true
        val openSongId = intent?.getStringExtra("lampo_song") ?: "quiet-hours"
        current = this
        enableEdgeToEdge()

        LocaleManager.init(applicationContext)
        com.example.ui.theme.ThemeManager.init(applicationContext)
        com.example.monetization.MonetizationManager.init(applicationContext)
        com.example.monetization.MonetizationManager.requestConsentAndInitialize(this)
        com.example.engine.WordSuggestionEngine.init(applicationContext)

        com.example.audio.MusicLibraryStore.init(applicationContext)
        com.example.book.CustomStickerStore.init(applicationContext)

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
            var currentScreen by remember {
                mutableStateOf<AppScreen>(if (openSong) AppScreen.Song(openSongId) else AppScreen.Home)
            }

            ProvideAppLanguage {
                SpaceOceanTheme(highContrast = highContrast) {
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
                        is AppScreen.Song -> {
                            SongScreen(
                                onBack = { currentScreen = AppScreen.Home },
                                song = com.example.ui.screens.Songs.byId(screen.songId)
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

    override fun onResume() {
        super.onResume()
        com.example.monetization.MonetizationManager.restoreAndRefreshState()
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
