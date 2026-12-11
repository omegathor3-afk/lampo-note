package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.example.encourage.EncourageEngine
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.screens.LampoSimpleHome
import com.example.ui.theme.SpaceOceanTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The reward moment itself: the first note of the day is written, so the lamp is
 * lit and the butterfly has arrived and is still on screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class ButterflyScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun butterfly_arrives() {
        EncourageEngine.resetSession()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            SpaceOceanTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.ARABIC,
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    LampoSimpleHome(
                        languageCode = "ar",
                        wroteToday = true,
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
        // Long enough for the arrival to be on screen, short enough that it has
        // not started to leave.
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/home_ar_butterfly.png")
    }
}
