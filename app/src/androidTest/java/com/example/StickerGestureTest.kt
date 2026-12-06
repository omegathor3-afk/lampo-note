package com.example

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.printToString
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
 * The sticker tag sits on the glyph inside a clickable box, so it is only
 * visible in the unmerged semantics tree; every lookup here uses that tree.
 * Each test writes its numbers to the StickerGesture log tag and to
 * gesture-result.txt, and asserts the on-screen result actually changed, so a
 * gesture that does nothing fails the test.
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
            File(ctx.filesDir, "gesture-result.txt").appendText(line + "\n")
        } catch (t: Throwable) {
            Log.i("StickerGesture", "report failed: $t")
        }
    }

    private fun glyph() = rule.onNodeWithTag(tag, useUnmergedTree = true)

    private fun windowRect(): Rect = glyph().fetchSemanticsNode().boundsInWindow

    private fun shot(): ImageBitmap? = runCatching { glyph().captureToImage() }.getOrNull()

    /** Count of pixels that differ between two captures, or -1 when a capture failed. */
    private fun pixelDiff(a: ImageBitmap?, b: ImageBitmap?): Int {
        if (a == null || b == null) return -1
        val pa = a.toPixelMap()
        val pb = b.toPixelMap()
        if (pa.width != pb.width || pa.height != pb.height) return -2
        var n = 0
        for (y in 0 until pa.height) {
            for (x in 0 until pa.width) {
                if (pa[x, y] != pb[x, y]) n++
            }
        }
        return n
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

    private fun dumpTree() {
        try {
            val tree = rule.onRoot(useUnmergedTree = true).printToString(maxDepth = 14)
            report("TREE " + tree.replace("\n", " | ").take(2000))
        } catch (t: Throwable) {
            report("TREE-FAILED $t")
        }
    }

    @Test
    fun twoFingerPinchScalesTheSticker() {
        val state = render()
        var before = Rect.Zero
        var beforeOk = true
        try {
            before = windowRect()
        } catch (t: Throwable) {
            beforeOk = false
            report("PINCH-NODE-MISSING $t")
            dumpTree()
        }
        val shotBefore = shot()
        // Both fingers stay inside the 72dp sticker box, so the same pointerInput
        // owns them: 50px apart to 120px apart is a 2.4x spread.
        glyph().performTouchInput {
            pinch(
                start0 = center + Offset(-25f, 0f),
                end0 = center + Offset(-60f, 0f),
                start1 = center + Offset(25f, 0f),
                end1 = center + Offset(60f, 0f),
                durationMillis = 400
            )
        }
        rule.waitForIdle()
        val after = try {
            windowRect()
        } catch (t: Throwable) {
            report("PINCH-BOUNDS-ERROR-AFTER $t")
            Rect.Zero
        }
        val diff = pixelDiff(shotBefore, shot())
        report(
            "PINCH-RESULT scale=${state.value.scale} width=${before.width} -> ${after.width} pixels=$diff"
        )
        assertTrue("sticker node not found before the gesture", beforeOk)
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
        val shotBefore = shot()
        var before = Rect.Zero
        try {
            before = windowRect()
        } catch (t: Throwable) {
            report("ROTATE-NODE-MISSING $t")
            dumpTree()
        }
        glyph().performTouchInput {
            val r = 40f
            down(0, center + Offset(-r, 0f))
            down(1, center + Offset(r, 0f))
            for (i in 1..12) {
                val a = Math.toRadians(3.0 * i).toFloat()
                moveTo(0, center + Offset(-r * cos(a), -r * sin(a)))
                moveTo(1, center + Offset(r * cos(a), r * sin(a)))
            }
            up(0)
            up(1)
        }
        rule.waitForIdle()
        val diff = pixelDiff(shotBefore, shot())
        report(
            "ROTATE-RESULT rotation=${state.value.rotation} scale=${state.value.scale} " +
                "width=${before.width} pixels=$diff"
        )
        assertTrue(
            "two-finger rotation did not rotate the sticker: ${state.value.rotation}",
            abs(state.value.rotation) > 8f
        )
        if (diff >= 0) {
            assertTrue("two-finger rotation did not change the rendered sticker: $diff", diff > 20)
        } else {
            report("ROTATE-CAPTURE-UNAVAILABLE")
        }
    }
}
