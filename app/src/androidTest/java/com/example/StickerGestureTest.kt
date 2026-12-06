package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.ui.components.BookPageSurface
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The emulator used by this project's CI cannot deliver a two-finger gesture to
 * an installed APK, so the sticker's pinch and rotate handling is proven here
 * with real pointer events against the same composable the store build renders.
 */
class StickerGestureTest {

    @get:Rule
    val rule = createComposeRule()

    private val stickerId = "sticker_proof_1"
    private val tag = "sticker_$stickerId"

    private fun render(): MutableState<BookSticker> {
        val state = mutableStateOf(
            BookSticker(id = stickerId, stickerId = "cute_teddy", xPercent = 0.5f, yPercent = 0.5f)
        )
        rule.setContent {
            Box(modifier = Modifier.fillMaxSize()) {
                BookPageSurface(
                    theme = BookPageThemeRegistry.allThemes.first(),
                    customAppearance = PageCustomAppearance(),
                    stickers = listOf(state.value),
                    selectedStickerId = state.value.id,
                    onSelectSticker = {},
                    onUpdateSticker = { state.value = it },
                    onDeleteSticker = {},
                    onDuplicateSticker = {},
                    isEditable = true
                ) {}
            }
        }
        rule.waitForIdle()
        return state
    }

    @Test
    fun twoFingerPinchScalesTheSticker() {
        val state = render()
        val before = rule.onNodeWithTag(tag).getBoundsInRoot()
        rule.onNodeWithTag(tag).performTouchInput {
            pinch(
                start0 = center + Offset(-25f, 0f),
                end0 = center + Offset(-120f, 0f),
                start1 = center + Offset(25f, 0f),
                end1 = center + Offset(120f, 0f),
                durationMillis = 400
            )
        }
        rule.waitForIdle()
        val after = rule.onNodeWithTag(tag).getBoundsInRoot()
        println("PINCH-RESULT scale=${state.value.scale} width ${before.width} -> ${after.width}")
        assertTrue(
            "two-finger pinch did not change the sticker scale: ${state.value.scale}",
            state.value.scale > 1.2f
        )
        assertTrue(
            "two-finger pinch did not change the on-screen bound: ${before.width} -> ${after.width}",
            after.width > before.width * 1.15f
        )
    }

    @Test
    fun twoFingerRotationRotatesTheSticker() {
        val state = render()
        rule.onNodeWithTag(tag).performTouchInput {
            val r = 40f
            down(0, center + Offset(-r, 0f))
            down(1, center + Offset(r, 0f))
            val steps = 12
            for (i in 1..steps) {
                val a = Math.toRadians(3.0 * i).toFloat()
                moveTo(0, center + Offset(-r * cos(a), -r * sin(a)))
                moveTo(1, center + Offset(r * cos(a), r * sin(a)))
            }
            up(0)
            up(1)
        }
        rule.waitForIdle()
        println("ROTATE-RESULT rotation=${state.value.rotation}")
        assertTrue(
            "two-finger rotation did not rotate the sticker: ${state.value.rotation}",
            abs(state.value.rotation) > 8f
        )
    }
}
