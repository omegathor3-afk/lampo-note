package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextDirectionHeuristics
import java.io.File
import java.nio.ByteBuffer
import java.util.Locale
import kotlin.math.sin

enum class StoryVideoStyle { TYPEWRITER, CINEMATIC_SCROLL, COSMIC_GLOW, SCENE }

enum class StoryVideoRatio(val width: Int, val height: Int, val labelEn: String, val labelAr: String) {
    LANDSCAPE(1280, 720, "16:9 Cinema", "16:9 سينمائي"),
    PORTRAIT(720, 1280, "9:16 Shorts", "9:16 ريلز/تيك توك"),
    SQUARE(720, 720, "1:1 Square", "1:1 مربع")
}

data class StoryVideoSpec(
    val title: String,
    val content: String,
    val typeLabel: String,
    val ratio: StoryVideoRatio,
    val style: StoryVideoStyle,
    val isArabic: Boolean,
    val durationMs: Int,
    val withMusic: Boolean
) {
    val displayTitle: String
        get() = title.ifBlank { if (isArabic) "ملاحظة جديدة" else "Untitled Story" }

    val displayContent: String
        get() = content.ifBlank {
            if (isArabic) "صفحة هادئة تروي أفكاراً عميقة وتأملات خيالية في أعماق الفضاء والمحيط."
            else "A calm page holding deep thoughts and quiet imagination, drifting between the ocean and the stars."
        }
}

/**
 * Draws the story video frames and encodes them into a real MP4 (H.264 video, optional AAC
 * ambient pad) with MediaCodec + MediaMuxer. The same [drawFrame] is used for the on-screen
 * preview, so what the user previews is exactly what gets exported.
 */
object StoryVideoRenderer {

    private const val MIME_VIDEO = "video/avc"
    private const val MIME_AUDIO = "audio/mp4a-latm"
    private const val FPS = 24
    private const val AUDIO_RATE = 44100
    @Volatile private var videoOutFormat: MediaFormat? = null
    @Volatile private var audioOutFormat: MediaFormat? = null

    // ---------- Drawing ----------

    fun drawFrame(canvas: Canvas, spec: StoryVideoSpec, progress: Float, width: Int, height: Int) {
        val p = progress.coerceIn(0f, 1f)
        val w = width.toFloat()
        val h = height.toFloat()
        val pad = w * 0.075f
        if (spec.style == StoryVideoStyle.SCENE) {
            val script = SceneParser.parse(spec.content)
            if (script == null) SceneAnimator.drawHint(canvas, w, h, spec.isArabic)
            else SceneAnimator.drawFrame(canvas, script, p, w, h)
            return
        }

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(Color.parseColor("#040A16"), Color.parseColor("#0A1930"), Color.parseColor("#01040C")),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bg)

        // Soft breathing glow that follows the playback, so the frame is never static.
        val glowPulse = 0.55f + 0.45f * sin(p * 6.28318f).toFloat()
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.32f, h * 0.55f,
                intArrayOf(
                    Color.argb((70 * glowPulse).toInt(), 34, 211, 238),
                    Color.argb((28 * glowPulse).toInt(), 16, 90, 160),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        // A handful of drifting stars for the cinematic feel.
        val stars = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        var seed = 20260307L
        repeat(42) { i ->
            seed = seed * 6364136223846793005L + 1442695040888963407L
            val sx = ((seed ushr 16) % 1000L) / 1000f * w
            val sy = ((seed ushr 8) % 1000L) / 1000f * h
            val twinkle = 0.25f + 0.55f * kotlin.math.abs(sin((p * 4f + i * 0.7f)))
            stars.alpha = (twinkle * 190).toInt().coerceIn(0, 255)
            val starRadius = w * (0.0016f + (i % 3) * 0.0009f)
            canvas.drawCircle(sx, sy, starRadius, stars)
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = w * 0.052f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = w * 0.040f
            textAlign = Paint.Align.LEFT
            isAntiAlias = true
        }
        val goldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C86B")
            textSize = w * 0.032f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.12f
        }
        val cyanPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            textSize = w * 0.028f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val direction = if (spec.isArabic) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR
        val textWidth = (w - pad * 2).toInt().coerceAtLeast(80)

        when {
            p < 0.16f -> {
                // Title card
                val alpha = (p / 0.16f * 2f).coerceAtMost(1f)
                cyanPaint.alpha = (alpha * 255).toInt()
                drawPill(canvas, spec.typeLabel.uppercase(Locale.getDefault()), cyanPaint, w * 0.5f, h * 0.40f)

                titlePaint.alpha = (alpha * 255).toInt()
                val titleLayout = layoutOf(spec.displayTitle, titlePaint, textWidth, Layout.Alignment.ALIGN_CENTER, direction, w)
                canvas.save()
                canvas.translate(w * 0.5f - textWidth / 2f, h * 0.47f)
                titleLayout.draw(canvas)
                canvas.restore()

                goldPaint.alpha = (alpha * 255).toInt()
                canvas.drawText(
                    if (spec.isArabic) "عرض سينمائي • لامبو" else "A LAMPO CINEMATIC STORY",
                    w * 0.5f, h * 0.47f + titleLayout.height + w * 0.06f, goldPaint
                )
            }

            p >= 0.93f -> {
                val alpha = ((p - 0.93f) / 0.07f).coerceIn(0f, 1f)
                goldPaint.alpha = (alpha * 255).toInt()
                canvas.drawText(if (spec.isArabic) "— النهاية —" else "— THE END —", w * 0.5f, h * 0.47f, goldPaint)
                titlePaint.alpha = (alpha * 220).toInt()
                titlePaint.textSize = w * 0.040f
                val t = layoutOf(spec.displayTitle, titlePaint, textWidth, Layout.Alignment.ALIGN_CENTER, direction, w)
                canvas.save()
                canvas.translate(w * 0.5f - textWidth / 2f, h * 0.53f)
                t.draw(canvas)
                canvas.restore()
                val words = spec.displayContent.split(Regex("\\s+")).count { it.isNotBlank() }
                bodyPaint.alpha = (alpha * 160).toInt()
                bodyPaint.textSize = w * 0.030f
                bodyPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(
                    if (spec.isArabic) "$words كلمة" else "$words words",
                    w * 0.5f, h * 0.53f + t.height + w * 0.05f, bodyPaint
                )
                bodyPaint.textAlign = Paint.Align.LEFT
            }

            else -> {
                val local = ((p - 0.16f) / (0.93f - 0.16f)).coerceIn(0f, 1f)
                when (spec.style) {
                    StoryVideoStyle.SCENE -> {}
                    StoryVideoStyle.TYPEWRITER -> {
                        val text = spec.displayContent
                        val total = text.length.coerceAtLeast(1)
                        val revealed = (total * local).toInt().coerceIn(1, total)
                        val shown = text.substring(0, revealed)
                        bodyPaint.textSize = w * 0.040f
                        bodyPaint.color = Color.WHITE
                        val layout = layoutOf(shown + "▌", bodyPaint, textWidth, Layout.Alignment.ALIGN_NORMAL, direction, w)
                        canvas.save()
                        canvas.translate(pad, h * 0.30f)
                        layout.draw(canvas)
                        canvas.restore()
                    }

                    StoryVideoStyle.CINEMATIC_SCROLL -> {
                        val lines = spec.displayContent.lines().filter { it.isNotBlank() }.ifEmpty { listOf(spec.displayContent) }
                        bodyPaint.textSize = w * 0.044f
                        val blockHeight = h * 0.30f
                        val scroll = local * (lines.size * blockHeight)
                        canvas.save()
                        canvas.clipRect(0f, h * 0.20f, w, h * 0.86f)
                        lines.forEachIndexed { index, line ->
                            val y = h * 0.30f + index * blockHeight - scroll
                            val distance = kotlin.math.abs(y - h * 0.48f) / (h * 0.30f)
                            val fade = (1f - distance).coerceIn(0.12f, 1f)
                            bodyPaint.alpha = (fade * 255).toInt()
                            bodyPaint.textSize = w * (0.040f + 0.012f * fade)
                            val l = layoutOf(line, bodyPaint, textWidth, Layout.Alignment.ALIGN_CENTER, direction, w)
                            canvas.save()
                            canvas.translate(pad, y)
                            l.draw(canvas)
                            canvas.restore()
                        }
                        canvas.restore()
                    }

                    StoryVideoStyle.COSMIC_GLOW -> {
                        val pulse = 0.6f + 0.4f * sin(local * 6.28318f * 1.5f).toFloat()
                        bodyPaint.textSize = w * 0.042f
                        bodyPaint.color = Color.parseColor("#B9F6FF")
                        bodyPaint.maskFilter = BlurMaskFilter(w * 0.014f, BlurMaskFilter.Blur.NORMAL)
                        bodyPaint.alpha = (90 + 90 * pulse).toInt().coerceIn(0, 255)
                        val layout = layoutOf(spec.displayContent, bodyPaint, textWidth, Layout.Alignment.ALIGN_CENTER, direction, w)
                        canvas.save()
                        canvas.translate(pad, h * 0.26f)
                        layout.draw(canvas)
                        canvas.restore()
                        bodyPaint.maskFilter = null
                        bodyPaint.alpha = 255
                        bodyPaint.color = Color.parseColor("#EAFFFF")
                        val crisp = layoutOf(spec.displayContent, bodyPaint, textWidth, Layout.Alignment.ALIGN_CENTER, direction, w)
                        canvas.save()
                        canvas.translate(pad, h * 0.26f)
                        crisp.draw(canvas)
                        canvas.restore()
                    }
                }

                // Fade the content in and out so no frame is a hard cut.
                val edgeFade = when {
                    local < 0.08f -> local / 0.08f
                    local > 0.94f -> (1f - local) / 0.06f
                    else -> 1f
                }.coerceIn(0f, 1f)
                if (edgeFade < 1f) {
                    val veil = Paint().apply { color = Color.argb(((1f - edgeFade) * 255).toInt(), 2, 6, 16) }
                    canvas.drawRect(0f, 0f, w, h, veil)
                }
            }
        }

        // Watermark
        val markPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            textSize = w * 0.022f
            letterSpacing = 0.25f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("LAMPO VIDEO", w - w * 0.04f, h - h * 0.035f, markPaint)
    }

    private fun drawPill(canvas: Canvas, text: String, paint: TextPaint, cx: Float, cy: Float) {
        val bounds = android.graphics.Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val padX = paint.textSize * 0.8f
        val padY = paint.textSize * 0.55f
        val rect = android.graphics.RectF(
            cx - bounds.width() / 2f - padX, cy - bounds.height() / 2f - padY,
            cx + bounds.width() / 2f + padX, cy + bounds.height() / 2f + padY
        )
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(38, 34, 211, 238) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 34, 211, 238); style = Paint.Style.STROKE; strokeWidth = 2f
        }
        canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, fill)
        canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, stroke)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(text, cx, cy + bounds.height() / 2f, paint)
    }

    private fun layoutOf(
        text: String,
        paint: TextPaint,
        width: Int,
        align: Layout.Alignment,
        direction: android.text.TextDirectionHeuristic,
        maxWidth: Float
    ): StaticLayout {
        val builder = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(align)
            .setTextDirection(direction)
            .setLineSpacing(0f, 1.28f)
            .setIncludePad(false)
            .setMaxLines(40)
        return builder.build()
    }

    // ---------- Encoding ----------

    private data class Sample(val data: ByteArray, val ptsUs: Long, val flags: Int)

    fun outputFile(context: Context, title: String): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        val safe = title.ifBlank { "lampo-story" }.replace(Regex("[^\\p{L}\\p{N}_ -]"), "").trim().replace(" ", "-").take(40)
        val name = if (safe.isBlank()) "lampo-story" else "lampo-$safe"
        return File(dir, "$name-${System.currentTimeMillis() / 1000}.mp4")
    }

    /**
     * Renders and encodes the whole video. [onProgress] receives 0f..1f.
     */
    fun export(
        context: Context,
        spec: StoryVideoSpec,
        outFile: File,
        onProgress: (Float) -> Unit
    ): File {
        videoOutFormat = null
        audioOutFormat = null
        val video = encodeVideo(spec) { onProgress(it * 0.72f) }
        val audio = if (spec.withMusic) encodeAudio(spec.durationMs) { onProgress(0.72f + it * 0.20f) } else emptyList()
        onProgress(0.93f)
        mux(outFile, spec, video, audio)
        onProgress(1f)
        return outFile
    }

    private fun pickColorFormat(codec: MediaCodec): Int {
        val formats = codec.codecInfo.getCapabilitiesForType(MIME_VIDEO).colorFormats.toList()
        return when {
            formats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
            formats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
            else -> MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        }
    }

    private fun encodeVideo(spec: StoryVideoSpec, onProgress: (Float) -> Unit): List<Sample> {
        val w = spec.ratio.width
        val h = spec.ratio.height
        val totalFrames = ((spec.durationMs / 1000f) * FPS).toInt().coerceIn(FPS, FPS * 60)
        val codec = MediaCodec.createEncoderByType(MIME_VIDEO)
        val colorFormat = pickColorFormat(codec)
        val format = MediaFormat.createVideoFormat(MIME_VIDEO, w, h).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
            setInteger(MediaFormat.KEY_BIT_RATE, 4_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val pixels = IntArray(w * h)
        val samples = ArrayList<Sample>(totalFrames)
        val info = MediaCodec.BufferInfo()
        var frame = 0
        var inputDone = false
        var outputDone = false

        try {
            while (!outputDone) {
                if (!inputDone) {
                    val inIndex = codec.dequeueInputBuffer(10_000)
                    if (inIndex >= 0) {
                        val buffer = codec.getInputBuffer(inIndex)
                        if (frame < totalFrames && buffer != null) {
                            val progress = if (totalFrames <= 1) 1f else frame / (totalFrames - 1f)
                            drawFrame(canvas, spec, progress, w, h)
                            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
                            buffer.clear()
                            fillYuv(buffer, pixels, w, h, colorFormat)
                            val pts = frame * 1_000_000L / FPS
                            codec.queueInputBuffer(inIndex, 0, buffer.position(), pts, 0)
                            frame++
                            onProgress(frame / totalFrames.toFloat())
                        } else {
                            val pts = frame * 1_000_000L / FPS
                            codec.queueInputBuffer(inIndex, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        }
                    }
                }
                val outIndex = codec.dequeueOutputBuffer(info, 10_000)
                if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    videoOutFormat = codec.outputFormat
                } else if (outIndex >= 0) {
                    val outBuffer = codec.getOutputBuffer(outIndex)
                    if (outBuffer != null && info.size > 0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        outBuffer.position(info.offset)
                        outBuffer.limit(info.offset + info.size)
                        val data = ByteArray(info.size)
                        outBuffer.get(data)
                        samples.add(Sample(data, info.presentationTimeUs, info.flags))
                    }
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    codec.releaseOutputBuffer(outIndex, false)
                }
            }
        } finally {
            runCatching { codec.stop() }
            codec.release()
            bitmap.recycle()
        }
        return samples
    }

    private fun encodeAudio(durationMs: Int, onProgress: (Float) -> Unit): List<Sample> {
        val channels = 1
        val totalSamples = (AUDIO_RATE * durationMs / 1000)
        val codec = MediaCodec.createEncoderByType(MIME_AUDIO)
        val format = MediaFormat.createAudioFormat(MIME_AUDIO, AUDIO_RATE, channels).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 96_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        val samples = ArrayList<Sample>()
        val info = MediaCodec.BufferInfo()
        var written = 0
        var inputDone = false
        var outputDone = false
        val chord = floatArrayOf(110f, 164.81f, 220f, 277.18f)

        try {
            while (!outputDone) {
                if (!inputDone) {
                    val inIndex = codec.dequeueInputBuffer(10_000)
                    if (inIndex >= 0) {
                        val buffer = codec.getInputBuffer(inIndex)
                        if (buffer != null && written < totalSamples) {
                            val chunk = minOf(2048, totalSamples - written)
                            buffer.clear()
                            val shorts = ShortArray(chunk)
                            for (i in 0 until chunk) {
                                val t = (written + i).toFloat() / AUDIO_RATE
                                val env = fadeEnvelope(t, durationMs / 1000f)
                                var value = 0f
                                for (k in chord.indices) {
                                    val slow = 1f + 0.06f * sin(2f * 6.28318f * (0.07f + k * 0.013f) * t)
                                    value += sin(2f * 6.28318f * chord[k] * t) * slow / (k + 2)
                                }
                                val sample = (value * env * 5200f).toInt().coerceIn(-32768, 32767)
                                shorts[i] = sample.toShort()
                            }
                            val bytes = ByteBuffer.allocate(chunk * 2)
                            bytes.order(java.nio.ByteOrder.LITTLE_ENDIAN)
                            for (s in shorts) bytes.putShort(s)
                            bytes.flip()
                            buffer.put(bytes)
                            val pts = written * 1_000_000L / AUDIO_RATE
                            codec.queueInputBuffer(inIndex, 0, chunk * 2, pts, 0)
                            written += chunk
                            onProgress(written / totalSamples.toFloat())
                        } else {
                            val pts = written * 1_000_000L / AUDIO_RATE
                            codec.queueInputBuffer(inIndex, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        }
                    }
                }
                val outIndex = codec.dequeueOutputBuffer(info, 10_000)
                if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    audioOutFormat = codec.outputFormat
                } else if (outIndex >= 0) {
                    val outBuffer = codec.getOutputBuffer(outIndex)
                    if (outBuffer != null && info.size > 0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        outBuffer.position(info.offset)
                        outBuffer.limit(info.offset + info.size)
                        val data = ByteArray(info.size)
                        outBuffer.get(data)
                        samples.add(Sample(data, info.presentationTimeUs, info.flags))
                    }
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    codec.releaseOutputBuffer(outIndex, false)
                }
            }
        } finally {
            runCatching { codec.stop() }
            codec.release()
        }
        return samples
    }

    private fun fadeEnvelope(t: Float, durationSec: Float): Float {
        val fadeIn = (t / 1.2f).coerceIn(0f, 1f)
        val fadeOut = ((durationSec - t) / 1.5f).coerceIn(0f, 1f)
        val breath = 0.85f + 0.15f * sin(2f * 6.28318f * 0.12f * t)
        return fadeIn * fadeOut * breath
    }

    private fun mux(outFile: File, spec: StoryVideoSpec, video: List<Sample>, audio: List<Sample>) {
        outFile.parentFile?.mkdirs()
        if (outFile.exists()) outFile.delete()
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val videoFormat = videoOutFormat ?: MediaFormat.createVideoFormat(MIME_VIDEO, spec.ratio.width, spec.ratio.height)
        val videoTrack = muxer.addTrack(videoFormat)
        val audioTrack = if (audio.isNotEmpty()) {
            muxer.addTrack(
                audioOutFormat ?: MediaFormat.createAudioFormat(MIME_AUDIO, AUDIO_RATE, 1).apply {
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                }
            )
        } else -1
        muxer.start()
        var vi = 0
        var ai = 0
        while (vi < video.size || ai < audio.size) {
            val takeVideo = ai >= audio.size ||
                (vi < video.size && video[vi].ptsUs <= audio[ai].ptsUs)
            if (takeVideo) {
                val s = video[vi++]
                val buf = ByteBuffer.wrap(s.data)
                muxer.writeSampleData(videoTrack, buf, MediaCodec.BufferInfo().apply {
                    set(0, s.data.size, s.ptsUs, s.flags)
                })
            } else {
                val s = audio[ai++]
                val buf = ByteBuffer.wrap(s.data)
                muxer.writeSampleData(audioTrack, buf, MediaCodec.BufferInfo().apply {
                    set(0, s.data.size, s.ptsUs, s.flags)
                })
            }
        }
        muxer.stop()
        muxer.release()
    }

    private fun fillYuv(buffer: ByteBuffer, argb: IntArray, width: Int, height: Int, colorFormat: Int) {
        val frameSize = width * height
        val ySize = frameSize
        val uvSize = frameSize / 4
        if (colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) {
            val out = ByteArray(frameSize + uvSize * 2)
            var uvIndex = frameSize
            var yIndex = 0
            for (j in 0 until height) {
                for (i in 0 until width) {
                    val c = argb[yIndex]
                    val r = (c shr 16) and 0xff
                    val g = (c shr 8) and 0xff
                    val b = c and 0xff
                    out[yIndex] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).toByte()
                    if (j % 2 == 0 && i % 2 == 0) {
                        val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).toByte()
                        val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).toByte()
                        out[uvIndex++] = u
                        out[uvIndex++] = v
                    }
                    yIndex++
                }
            }
            buffer.put(out)
        } else {
            val out = ByteArray(frameSize + uvSize * 2)
            var uIndex = frameSize
            var vIndex = frameSize + uvSize
            var yIndex = 0
            for (j in 0 until height) {
                for (i in 0 until width) {
                    val c = argb[yIndex]
                    val r = (c shr 16) and 0xff
                    val g = (c shr 8) and 0xff
                    val b = c and 0xff
                    out[yIndex] = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).toByte()
                    if (j % 2 == 0 && i % 2 == 0) {
                        out[uIndex++] = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).toByte()
                        out[vIndex++] = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).toByte()
                    }
                    yIndex++
                }
            }
            buffer.put(out)
        }
    }
}
