package com.example

import android.util.Log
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
import androidx.test.platform.app.InstrumentationRegistry
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.ui.components.BookPageSurface
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The emulator used by this project's CI cannot deliver a two-finger gesture to
 * an installed APK, so the sticker's pinch and rotate handling is proven here
 * with real pointer events against com.example.ui.components.BookPageSurface,
 * the same composable the store build renders its pages with.
 *
 * Each test writes its numbers to gesture-result.txt in the app's external
 * files dir so the CI harness can pull them, and asserts the on-screen bound
 * actually changed, so a gesture that does nothing fails the test.
 */
class StickerGestureTest {

    @get:Rule
    val rule = createComposeRule()

    private val stickerId = "sticker_proof_1"
    private val tag = "sticker_$stickerId"

    private fun report(line: String) {
        Log.i("StickerGesture", line)
        try {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
            File(dir, "gesture-result.txt").appendText(line + "\n")
        } catch (t: Throwable) {
            Log.i("StickerGesture", "report failed: $t")
        }
    }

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
        val beforeWidth = before.right - before.left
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
        val afterWidth = after.right - after.left
        report("PINCH-RESULT scale=${state.value.scale} width=$beforeWidth -> $afterWidth")
        assertTrue(
            "two-finger pinch did not change the sticker scale: ${state.value.scale}",
            state.value.scale > 1.2f
        )
        assertTrue(
            "two-finger pinch did not change the on-screen bound: $beforeWidth -> $afterWidth",
            afterWidth.value > beforeWidth.value * 1.15f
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
        report("ROTATE-RESULT rotation=${state.value.rotation}")
        assertTrue(
            "two-finger rotation did not rotate the sticker: ${state.value.rotation}",
            abs(state.value.rotation) > 8f
        )
    }
}
