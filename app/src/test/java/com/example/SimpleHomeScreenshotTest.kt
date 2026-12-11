package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.screens.LampoSimpleHome
import com.example.ui.theme.SpaceOceanTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.example.encourage.EncourageEngine
import com.example.encourage.EncourageEvent
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The home as the writer meets it, rendered from the real composable so a design
 * change can be looked at without a device.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class SimpleHomeScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private fun shoot(lang: AppLanguage, dir: LayoutDirection, name: String, wroteToday: Boolean = false) {
        composeTestRule.setContent {
            SpaceOceanTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides lang,
                    LocalLayoutDirection provides dir
                ) {
                    LampoSimpleHome(
                        languageCode = lang.code,
                        wroteToday = wroteToday,
                        streakDays = 3,
                        notesCount = 12,
                        handTypedNotes = 4,
                        rewardCounts = com.example.encourage.Rewards.Counts(
                            notes = 4,
                            daysWritten = 2,
                            grantsToday = 0
                        ),
                        onStartWriting = {},
                        onOpenHouse = {}
                    )
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }

    @Before
    fun quietTheButterfly() {
        // The butterfly is an event, not decoration: it arrives when the writer
        // has done something. Marked spoken here so the shot is the resting home.
        EncourageEngine.markSpoken(EncourageEvent.FIRST_NOTE_OF_DAY)
        EncourageEngine.markSpoken(EncourageEvent.STREAK_DAY)
    }

    @Test
    fun home_arabic() = shoot(AppLanguage.ARABIC, LayoutDirection.Rtl, "home_ar")

    @Test
    fun home_arabic_lit() = shoot(AppLanguage.ARABIC, LayoutDirection.Rtl, "home_ar_lit", wroteToday = true)

    @Test
    fun home_english() = shoot(AppLanguage.ENGLISH, LayoutDirection.Ltr, "home_en")
}
