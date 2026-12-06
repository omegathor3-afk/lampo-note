package com.example.encourage

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The shared picture, on the runtime.
 *
 * What this proves: the picture is one screen at the size the card promises, the
 * line is actually drawn on it (not just a background), the file written for the
 * share sheet is a real PNG of the same size, and the uri handed to the share
 * sheet comes from our own FileProvider. What it cannot prove is whether the
 * Arabic looks right to a person: that is the emulator screenshot's job.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WisdomShareTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private val colors = WisdomShare.Colors(
        background = 0xFF261A10.toInt(),
        text = 0xFFFEF3C7.toInt(),
        accent = 0xFFFBBF24.toInt()
    )

    @Test
    fun `the picture is one screen with the line drawn on it`() {
        val picture = WisdomShare.render(
            "الصفحة الفاضية مش حكم عليك، هي بس مستنية أول سطر.",
            "LAMPO Note",
            arabic = true,
            colors = colors
        )
        assertEquals("the picture is not the promised width", WisdomShare.WIDTH, picture.width)
        assertEquals("the picture is not the promised height", WisdomShare.HEIGHT, picture.height)
        assertEquals("the corner must be the background", colors.background, picture.getPixel(2, 2))

        val seen = HashSet<Int>()
        for (x in 0 until picture.width step 6) {
            for (y in 0 until picture.height step 6) {
                seen.add(picture.getPixel(x, y))
            }
        }
        println("WISDOM-SHARE colors ${seen.size} on ${picture.width}x${picture.height}")
        assertTrue("nothing was drawn: the picture is one flat color", seen.size > 2)
    }

    @Test
    fun `the shared file is a real png of that size`() {
        val picture = WisdomShare.render(
            "Write the sentence as it came.",
            "LAMPO Note",
            arabic = false,
            colors = colors
        )
        val file = WisdomShare.write(context, picture, stamp = 1L)
        assertTrue("the picture was not written", file.exists())
        assertTrue("the file is empty", file.length() > 1000L)

        val decoded = BitmapFactory.decodeFile(file.absolutePath)
        assertTrue("the file is not a readable png", decoded != null)
        assertEquals(WisdomShare.WIDTH, decoded!!.width)
        assertEquals(WisdomShare.HEIGHT, decoded.height)

        val uri = WisdomShare.uriFor(context, file)
        println("WISDOM-SHARE uri $uri")
        assertTrue(
            "the share uri is not a content uri from our own provider: $uri",
            uri.toString().startsWith("content://") && uri.toString().contains(".provider")
        )
    }

    @Test
    fun `the arabic picture and the english picture are not the same`() {
        val arabic = WisdomShare.render(
            "سطر واحد النهاردة أفضل من صفحة كاملة بكرة.",
            "LAMPO Note",
            arabic = true,
            colors = colors
        )
        val english = WisdomShare.render(
            "One line today beats a whole page tomorrow.",
            "LAMPO Note",
            arabic = false,
            colors = colors
        )
        var differing = 0
        for (x in 0 until arabic.width step 9) {
            for (y in 0 until arabic.height step 9) {
                if (arabic.getPixel(x, y) != english.getPixel(x, y)) differing++
            }
        }
        println("WISDOM-SHARE differing samples $differing")
        assertTrue("the two pictures are identical", differing > 0)
    }
}
