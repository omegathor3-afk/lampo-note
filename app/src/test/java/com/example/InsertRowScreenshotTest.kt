package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.components.EditorInsertRow
import com.example.ui.theme.SpaceOceanTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The insert row of the editor page, folded and open, on the paper it sits on. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class InsertRowScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private fun shoot(expanded: Boolean, name: String) {
        composeTestRule.setContent {
            SpaceOceanTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.ARABIC,
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFAF7F0))
                            .padding(18.dp)
                    ) {
                        Column {
                            EditorInsertRow(
                                isArabic = true,
                                textColor = Color(0xFF1E2430),
                                accentColor = Color(0xFF8A6B2F),
                                templateLabel = "قالب",
                                insertLabels = listOf("فصل", "فاصل مشهد", "حوار", "انتقال زمني"),
                                onTemplate = {},
                                onInsert = {},
                                initiallyExpanded = expanded
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }

    @Test
    fun insert_row_folded() = shoot(false, "insert_row_folded")

    @Test
    fun insert_row_open() = shoot(true, "insert_row_open")
}
