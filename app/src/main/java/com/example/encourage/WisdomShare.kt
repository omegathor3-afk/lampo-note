package com.example.encourage

import com.example.ui.AppLanguage
import com.example.ui.AppStrings

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * The day's line as a picture: the line, and the app's name. Nothing else.
 *
 * No link, no logo, no watermark, no second file. One screen, one image, so the
 * person who receives it sees the line the way it was written to be read.
 *
 * The drawing is plain Android graphics rather than a Compose screenshot: it
 * needs no Activity, it renders the same whatever screen density the phone has,
 * and it can be tested without a device. Arabic is laid out by StaticLayout with
 * an RTL direction, which shapes the script properly instead of drawing the
 * letters one by one.
 */
object WisdomShare {

    const val WIDTH = 1080
    const val HEIGHT = 1350

    private const val PADDING = 130f
    private const val LINE_TEXT_SIZE = 68f
    private const val NAME_TEXT_SIZE = 34f
    private const val NAME_BASELINE_FROM_BOTTOM = 120f

    /** The three colors the picture needs, taken from the theme the reader is looking at. */
    data class Colors(val background: Int, val text: Int, val accent: Int)

    /** The picture itself. Pure drawing: no context, no files, no share sheet. */
    fun render(line: String, appName: String, arabic: Boolean, colors: Colors): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(colors.background)

        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.text
            textSize = LINE_TEXT_SIZE
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder
            .obtain(line, 0, line.length, body, (WIDTH - PADDING * 2).toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, 1.35f)
            .setTextDirection(
                if (arabic) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
            )
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(PADDING, (HEIGHT - layout.height) / 2f)
        layout.draw(canvas)
        canvas.restore()

        val name = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent
            textSize = NAME_TEXT_SIZE
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(appName, WIDTH / 2f, HEIGHT - NAME_BASELINE_FROM_BOTTOM, name)
        return bitmap
    }

    /** Where the picture goes: the same cache folder the note exports already share from. */
    fun fileFor(context: Context, stamp: Long): File {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        return File(dir, "wisdom_$stamp.png")
    }

    fun write(context: Context, bitmap: Bitmap, stamp: Long): File {
        val file = fileFor(context, stamp)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    /** The uri the share sheet needs; the FileProvider is the one already in the manifest. */
    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

    /**
     * The chooser. The context handed in from Compose is a configuration
     * wrapper, not the Activity, and a plain startActivity on it throws
     * "Calling startActivity() from outside of an Activity context requires the
     * FLAG_ACTIVITY_NEW_TASK flag", which takes the app down. The flag is
     * harmless when the caller is an Activity, so it is always set.
     */
    fun openChooser(context: Context, uri: Uri, arabic: Boolean) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val title = if (arabic) "مشاركة السطر" else "Share the line"
        val chooser = Intent.createChooser(send, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (e: Exception) {
            android.util.Log.e("WisdomShare", "the share sheet did not open", e)
        }
    }
}
