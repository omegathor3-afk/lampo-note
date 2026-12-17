/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.lampo.note.book.BookPageThemeData
import com.lampo.note.book.BookSticker
import com.lampo.note.book.StickerLibrary
import com.lampo.note.data.model.BookChapter
import com.lampo.note.data.model.WritingType
import java.io.File
import java.io.FileOutputStream

object ShareExportHelper {

    /**
     * Shares content as plain text using Android system share sheet.
     */
    fun shareText(context: Context, title: String, text: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "Writing" })
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$text")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share writing via"))
    }

    /**
     * Generates a high-resolution book page image rendering paper texture, typography,
     * title, chapter info, stanzas, and placed stickers, and launches the share sheet.
     */
    fun shareAsImage(
        context: Context,
        title: String,
        subtitleOrChapter: String = "",
        content: String,
        theme: BookPageThemeData,
        stickers: List<BookSticker> = emptyList(),
        writingType: WritingType = WritingType.NOTE
    ) {
        try {
            val width = 1080
            val padding = 80
            val contentWidth = width - (padding * 2)

            // Setup paints
            val bgPaint = Paint().apply {
                color = theme.paperColor.value.toInt()
                style = Paint.Style.FILL
            }

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.titleColor.value.toInt()
                textSize = 52f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }

            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.value.toInt()
                textSize = 34f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.textColor.value.toInt()
                textSize = 38f
                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            }

            // Word wrap content lines
            val wrappedLines = mutableListOf<String>()
            val rawParagraphs = content.split("\n")
            for (para in rawParagraphs) {
                if (para.isBlank()) {
                    wrappedLines.add("") // Preserve stanzas / line breaks!
                    continue
                }
                var currentLine = ""
                for (word in para.split(" ")) {
                    val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (textPaint.measureText(testLine) > contentWidth) {
                        wrappedLines.add(currentLine)
                        currentLine = word
                    } else {
                        currentLine = testLine
                    }
                }
                if (currentLine.isNotEmpty()) {
                    wrappedLines.add(currentLine)
                }
            }

            val lineHeight = 58f
            val calculatedHeight = (padding * 2 + 180 + (wrappedLines.size * lineHeight) + 120).toInt()
                .coerceIn(1200, 4000)

            val bitmap = Bitmap.createBitmap(width, calculatedHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Draw paper background
            canvas.drawRect(0f, 0f, width.toFloat(), calculatedHeight.toFloat(), bgPaint)

            // Left spine depth line
            val spinePaint = Paint().apply {
                color = 0x22000000
                strokeWidth = 14f
            }
            canvas.drawLine(18f, 0f, 18f, calculatedHeight.toFloat(), spinePaint)

            // Subtle page border
            val borderPaint = Paint().apply {
                color = theme.borderColor.value.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRect(28f, 28f, width - 28f, calculatedHeight - 28f, borderPaint)

            var yPos = padding.toFloat() + 60f

            // Draw Title
            if (title.isNotBlank()) {
                canvas.drawText(title, padding.toFloat(), yPos, titlePaint)
                yPos += 70f
            }

            // Draw Chapter or Subtitle
            if (subtitleOrChapter.isNotBlank()) {
                canvas.drawText(subtitleOrChapter, padding.toFloat(), yPos, subtitlePaint)
                yPos += 60f
            }

            yPos += 30f

            // Draw Text Lines
            for (line in wrappedLines) {
                if (yPos > calculatedHeight - padding - 40) break
                if (line.isNotEmpty()) {
                    if (writingType == WritingType.POETRY) {
                        // Centered poetry lines
                        val lineWidth = textPaint.measureText(line)
                        val xPos = (width - lineWidth) / 2f
                        canvas.drawText(line, xPos, yPos, textPaint)
                    } else {
                        canvas.drawText(line, padding.toFloat(), yPos, textPaint)
                    }
                }
                yPos += lineHeight
            }

            // Draw placed stickers
            val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 64f
            }
            val shadowStickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 64f
                color = 0x33000000
            }
            val outlineStickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 64f
                color = 0xFFFFFFFF.toInt()
            }

            for (sticker in stickers) {
                val sDef = StickerLibrary.findDefinition(sticker.stickerId)
                val sx = sticker.xPercent * width
                val sy = sticker.yPercent * calculatedHeight

                canvas.save()
                canvas.rotate(sticker.rotation, sx, sy)

                if (sticker.hasShadow) {
                    canvas.drawText(sDef.glyph, sx + 4f, sy + 6f, shadowStickerPaint)
                }

                if (sticker.hasWhiteOutline) {
                    listOf(-3f to -3f, 3f to -3f, -3f to 3f, 3f to 3f, 0f to -4f, 0f to 4f, -4f to 0f, 4f to 0f).forEach { (ox, oy) ->
                        canvas.drawText(sDef.glyph, sx + ox, sy + oy, outlineStickerPaint)
                    }
                }

                canvas.drawText(sDef.glyph, sx, sy, stickerPaint)
                canvas.restore()
            }

            // Save to shared cache file
            val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
            val imageFile = File(sharedDir, "book_page_${System.currentTimeMillis()}.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Book Page Image"))
        } catch (e: Exception) {
            Toast.makeText(context, "Error generating page image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Exports content as a formatted PDF document respecting chapters, stanzas, and typography.
     */
    fun exportAsPdf(
        context: Context,
        title: String,
        content: String,
        chapters: List<BookChapter> = emptyList(),
        writingType: WritingType = WritingType.NOTE
    ) {
        try {
            val doc = PdfDocument()
            val pageWidth = 595 // A4 standard
            val pageHeight = 842
            val margin = 50

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 22f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val chapterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 16f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 12f
                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            }

            var pageNumber = 1

            fun createPdfPage(pageHeader: String, pageContent: String) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas

                var y = margin.toFloat() + 30f

                if (pageNumber == 1 && title.isNotBlank()) {
                    canvas.drawText(title, margin.toFloat(), y, titlePaint)
                    y += 35f
                }

                if (pageHeader.isNotBlank()) {
                    canvas.drawText(pageHeader, margin.toFloat(), y, chapterPaint)
                    y += 30f
                }

                val wrapped = mutableListOf<String>()
                val paras = pageContent.split("\n")
                val contentWidth = pageWidth - (margin * 2)
                for (para in paras) {
                    if (para.isBlank()) {
                        wrapped.add("")
                        continue
                    }
                    var cur = ""
                    for (word in para.split(" ")) {
                        val test = if (cur.isEmpty()) word else "$cur $word"
                        if (textPaint.measureText(test) > contentWidth) {
                            wrapped.add(cur)
                            cur = word
                        } else {
                            cur = test
                        }
                    }
                    if (cur.isNotEmpty()) wrapped.add(cur)
                }

                for (line in wrapped) {
                    if (y > pageHeight - margin) break
                    if (line.isNotEmpty()) {
                        if (writingType == WritingType.POETRY) {
                            val lw = textPaint.measureText(line)
                            canvas.drawText(line, (pageWidth - lw) / 2f, y, textPaint)
                        } else {
                            canvas.drawText(line, margin.toFloat(), y, textPaint)
                        }
                    }
                    y += 18f
                }

                doc.finishPage(page)
                pageNumber++
            }

            if (chapters.isNotEmpty()) {
                chapters.forEach { ch ->
                    createPdfPage("Chapter ${ch.number}: ${ch.title}", ch.content)
                }
            } else {
                createPdfPage("", content)
            }

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportDir, "${title.ifBlank { "writing" }.replace(" ", "_")}.pdf")
            FileOutputStream(pdfFile).use { out ->
                doc.writeTo(out)
            }
            doc.close()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF Export"))
        } catch (e: Exception) {
            Toast.makeText(context, "Error exporting PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
