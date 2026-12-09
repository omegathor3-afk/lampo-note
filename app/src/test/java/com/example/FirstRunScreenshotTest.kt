package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.dialogs.TutorialCard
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
 * The guide a reader meets on the first launch, rendered from the real card so
 * it can be looked at without a device.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class FirstRunScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private fun shoot(lang: AppLanguage, dir: LayoutDirection, name: String) {
        composeTestRule.setContent {
            SpaceOceanTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides lang,
                    LocalLayoutDirection provides dir
                ) {
                    TutorialCard(onFinished = {})
                }
            }
        }
        composeTestRule.onNodeWithTag("tutorial_overlay").captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }

    @Test
    fun tour_arabic() = shoot(AppLanguage.ARABIC, LayoutDirection.Rtl, "first_run_ar")

    @Test
    fun tour_english() = shoot(AppLanguage.ENGLISH, LayoutDirection.Ltr, "first_run_en")
}
