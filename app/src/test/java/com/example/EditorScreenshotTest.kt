package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import com.example.ai.GeminiWritingAssistant
import com.example.audio.CosmicAudioEngine
import com.example.data.db.AppDatabase
import com.example.data.repository.NoteRepository
import com.example.security.SecurityManager
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.theme.SpaceOceanTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The page a writer actually meets, rendered from the real editor screen so the
 * paper, the header and the insert row can be looked at without a device.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class EditorScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private var db: AppDatabase? = null

    @After
    fun closeDb() {
        db?.close()
    }

    private fun shoot(lang: AppLanguage, dir: LayoutDirection, name: String) {
        val context = RuntimeEnvironment.getApplication()
        // The app's own string table reads the language the app is set to, not
        // the composition local; without this the chrome renders in English
        // around Arabic content, which is exactly what we are looking for.
        com.example.ui.LocaleManager.setLanguage(lang)
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        composeTestRule.setContent {
            SpaceOceanTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides lang,
                    LocalLayoutDirection provides dir
                ) {
                    NoteEditorScreen(
                        noteId = 0L,
                        repository = NoteRepository(database.noteDao()),
                        audioEngine = CosmicAudioEngine(),
                        writingAssistant = GeminiWritingAssistant(),
                        securityManager = SecurityManager(context),
                        onNavigateToReader = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }

    @Test
    fun editor_arabic() = shoot(AppLanguage.ARABIC, LayoutDirection.Rtl, "editor_ar")
}
