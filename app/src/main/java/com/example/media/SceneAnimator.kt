package com.example.media

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Characters the scene animator can draw. */
enum class SceneCharacter(val labelEn: String, val labelAr: String) {
    MAN("man", "رجل"), WOMAN("woman", "امرأة"), BOY("boy", "ولد"),
    GIRL("girl", "بنت"), ROBOT("robot", "روبوت"), ASTRONAUT("astronaut", "رائد فضاء")
}

/** Actions the scene animator can play. Counted actions repeat [SceneClip.count] times. */
enum class SceneAction(val labelEn: String, val labelAr: String, val counted: Boolean) {
    WALK("walk", "يمشي", true), RUN("run", "يجري", true), JUMP("jump", "يقفز", true),
    WAVE("wave", "يلوّح", true), CLAP("clap", "يصفق", true), DANCE("dance", "يرقص", true),
    SIT("sit", "يجلس", false), OPEN_DOOR("open a door", "يفتح الباب", false)
}

data class SceneClip(val character: SceneCharacter, val action: SceneAction, val count: Int) {
    val durationMs: Int
        get() = when (action) {
            SceneAction.WALK -> 900 + count * 700
            SceneAction.RUN -> 800 + count * 380
            SceneAction.JUMP -> 700 + count * 900
            SceneAction.WAVE -> 900 + count * 650
            SceneAction.CLAP -> 900 + count * 500
            SceneAction.DANCE -> 1000 + count * 1500
            SceneAction.SIT -> 3200
            SceneAction.OPEN_DOOR -> 5200
        }
}

data class SceneScript(val clips: List<SceneClip>) {
    val durationMs: Int get() = clips.sumOf { it.durationMs }
}

/** Parses simple Arabic (or English) sentences such as "رجل يمشي ٣ خطوات" into clips. */
object SceneParser {
    private val characterWords: List<Pair<SceneCharacter, List<String>>> = listOf(
        SceneCharacter.ASTRONAUT to listOf("رائد", "رواد", "astronaut"),
        SceneCharacter.ROBOT to listOf("روبوت", "ربوت", "robot"),
        SceneCharacter.WOMAN to listOf("امراه", "سيده", "woman", "lady"),
        SceneCharacter.GIRL to listOf("بنت", "طفله", "فتاه", "girl"),
        SceneCharacter.BOY to listOf("ولد", "طفل", "صبي", "boy", "kid", "child"),
        SceneCharacter.MAN to listOf("رجل", "راجل", "شاب", "man", "guy", "person")
    )
    private val actionWords: List<Pair<SceneAction, List<String>>> = listOf(
        SceneAction.OPEN_DOOR to listOf("يفتح الباب", "تفتح الباب", "يفتح باب", "تفتح باب", "فتح الباب", "open the door", "opens the door", "opens a door", "open door"),
        SceneAction.RUN to listOf("يجري", "تجري", "يركض", "تركض", "جري", "runs", "run"),
        SceneAction.JUMP to listOf("يقفز", "تقفز", "ينط", "تنط", "قفز", "يتنطط", "jumps", "jump"),
        SceneAction.WAVE to listOf("يلوح", "تلوح", "يسلم", "تسلم", "يحي", "تحي", "waves", "wave"),
        SceneAction.CLAP to listOf("يصفق", "تصفق", "تصفيق", "claps", "clap"),
        SceneAction.DANCE to listOf("يرقص", "ترقص", "رقص", "dances", "dance"),
        SceneAction.SIT to listOf("يجلس", "تجلس", "يقعد", "تقعد", "جلس", "sits", "sit"),
        SceneAction.WALK to listOf("يمشي", "تمشي", "يسير", "تسير", "مشي", "walks", "walk")
    )
    private val numberWords = mapOf(
        "واحد" to 1, "واحده" to 1, "one" to 1, "اثنين" to 2, "اثنتين" to 2, "اتنين" to 2, "two" to 2,
        "ثلاث" to 3, "ثلاثه" to 3, "تلات" to 3, "تلاته" to 3, "three" to 3,
        "اربع" to 4, "اربعه" to 4, "four" to 4, "خمس" to 5, "خمسه" to 5, "five" to 5,
        "ست" to 6, "سته" to 6, "six" to 6, "سبع" to 7, "سبعه" to 7, "seven" to 7,
        "ثماني" to 8, "ثمانيه" to 8, "eight" to 8, "تسع" to 9, "تسعه" to 9, "nine" to 9,
        "مرتين" to 2, "خطوتين" to 2, "مره" to 1, "خطوه" to 1, "عشر" to 10, "عشره" to 10, "ten" to 10
    )

    private fun normalize(s: String): String {
        val sb = StringBuilder()
        for (c in s.lowercase()) {
            when {
                c in '\u064B'..'\u065F' || c == '\u0640' -> {}
                c in '\u0660'..'\u0669' -> sb.append('0' + (c - '\u0660'))
                c in '\u06F0'..'\u06F9' -> sb.append('0' + (c - '\u06F0'))
                c == 'أ' || c == 'إ' || c == 'آ' -> sb.append('ا')
                c == 'ة' -> sb.append('ه')
                c == 'ى' -> sb.append('ي')
                c == '،' || c == '؛' || c == '؟' || c == '!' || c == '.' || c == '\n' || c == ',' -> sb.append(" | ")
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun stem(w: String) = if (w.startsWith("ال") && w.length > 3) w.substring(2) else w
    private fun keyNorm(k: String) = normalize(k).trim().split(" ").joinToString(" ") { stem(it) }

    fun parse(text: String): SceneScript? {
        val norm = normalize(text)
        val parts = norm.split("|", " ثم ", " بعدين ", " then ").map { it.trim() }.filter { it.isNotEmpty() }
        val clips = ArrayList<SceneClip>()
        var last: SceneCharacter? = null
        for (part in parts) {
            val words = part.split(Regex("\\s+")).map { stem(it) }
            val joined = " " + words.joinToString(" ") + " "
            val actionMatch = actionWords.firstOrNull { (_, keys) ->
                keys.any { k -> joined.contains(" " + keyNorm(k) + " ") }
            }?.first ?: continue
            val character = characterWords.firstOrNull { (_, keys) ->
                words.any { w -> keys.any { k -> keyNorm(k) == w } }
            }?.first ?: last ?: SceneCharacter.MAN
            last = character
            var count = 0
            for (w in words) {
                val d = w.toIntOrNull()
                if (d != null) { count = d; break }
                val n = numberWords[w]
                if (n != null) { count = n; break }
            }
            val clamped = if (actionMatch.counted) (if (count <= 0) 3 else count).coerceIn(1, 12) else 1
            clips.add(SceneClip(character, actionMatch, clamped))
            if (clips.size >= 6) break
        }
        return if (clips.isEmpty()) null else SceneScript(clips)
    }
}

/** Free text-to-video route for sentences outside the library. Off until a free route is proven. */
object TextToVideoRoute {
    const val ENABLED = false
}

/** Draws animated stick-figure scenes with real limb motion. Same code drives preview and MP4. */
object SceneAnimator {
    private class Pose(
        var lean: Float = 0f,
        var thighL: Float = 0f, var kneeL: Float = 0f,
        var thighR: Float = 0f, var kneeR: Float = 0f,
        var armL: Float = 0f, var elbowL: Float = 0.2f,
        var armR: Float = 0f, var elbowR: Float = 0.2f,
        var lift: Float = 0f, var headTilt: Float = 0f
    )

    private fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
    private fun smooth(t: Float): Float { val x = t.coerceIn(0f, 1f); return x * x * (3 - 2 * x) }

    private fun clipAt(script: SceneScript, p: Float): Pair<SceneClip, Float> {
        var t = p.coerceIn(0f, 1f) * script.durationMs
        for (c in script.clips) {
            if (t <= c.durationMs) return c to (t / c.durationMs).coerceIn(0f, 1f)
            t -= c.durationMs
        }
        return script.clips.last() to 1f
    }

    fun drawHint(canvas: Canvas, w: Float, h: Float, isArabic: Boolean) {
        drawBackground(canvas, w, h, h * 0.78f, 0f)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textAlign = Paint.Align.CENTER; textSize = min(w, h) * 0.055f
        }
        val l1 = if (isArabic) "اكتب جملة فعل مثل:" else "Write an action sentence like:"
        val l2 = if (isArabic) "رجل يمشي ٣ خطوات" else "a man walks 3 steps"
        canvas.drawText(l1, w / 2, h * 0.42f, tp)
        tp.color = Color.parseColor("#FFD36B"); tp.isFakeBoldText = true; tp.textSize = min(w, h) * 0.07f
        canvas.drawText(l2, w / 2, h * 0.52f, tp)
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float, ground: Float, camX: Float) {
        val sky = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, ground, Color.parseColor("#1B3A6B"), Color.parseColor("#F4B985"), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, ground, sky)
        val sun = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(w * 0.82f, ground * 0.7f, h * 0.28f,
                intArrayOf(Color.argb(210, 255, 220, 140), Color.argb(0, 255, 200, 120)), null, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(w * 0.82f, ground * 0.7f, h * 0.28f, sun)
        val hill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#27456E") }
        val path = Path().apply {
            moveTo(0f, ground)
            var x = 0f
            while (x <= w + 20f) { lineTo(x, ground - h * 0.08f - h * 0.05f * sin((x + camX * 0.3f) / w * 5.0).toFloat()); x += 20f }
            lineTo(w, ground); close()
        }
        canvas.drawPath(path, hill)
        val gp = Paint().apply {
            shader = LinearGradient(0f, ground, 0f, h, Color.parseColor("#3C6B4F"), Color.parseColor("#14281F"), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, ground, w, h, gp)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(70, 255, 255, 255); strokeWidth = 3f }
        var k = ((-camX) % 120f + 120f) % 120f
        while (k < w) { canvas.drawLine(k, ground + h * 0.05f, k + 50f, ground + h * 0.05f, line); k += 120f }
    }

    fun drawFrame(canvas: Canvas, script: SceneScript, progress: Float, w: Float, h: Float) {
        val (clip, t) = clipAt(script, progress)
        val ground = h * 0.78f
        val L = min(w * 0.36f, h * 0.24f) * (if (clip.character == SceneCharacter.BOY || clip.character == SceneCharacter.GIRL) 0.78f else 1f)
        val pose = Pose()
        var hipX = w * 0.5f
        var air = 0f
        var counter = 0
        var dir = 1f
        var doorOpen = -1f
        var seated = 0f
        var camX = 0f
        var clapGap = 1f
        val ms = t * clip.durationMs
        val n = clip.count

        when (clip.action) {
            SceneAction.WALK, SceneAction.RUN -> {
                val run = clip.action == SceneAction.RUN
                val stepMs = if (run) 380f else 700f
                val lead = if (run) 400f else 450f
                val total = n * stepMs
                val s = ((ms - lead) / stepMs).coerceIn(0f, n.toFloat())
                val moving = ms > lead && ms < lead + total
                val stepLen = min(w * (if (run) 0.2f else 0.13f), w * 0.72f / n)
                val x0 = w * 0.5f - n * stepLen / 2f
                hipX = x0 + s * stepLen
                counter = if (ms <= lead) 0 else min(n, (s + 0.0001f).toInt() + if (moving) 1 else 0).coerceAtMost(n)
                if (s >= n.toFloat()) counter = n
                val ph = (PI * s).toFloat()
                val amp = if (run) 0.95f else 0.5f
                val amount = if (moving) 1f else 0f
                pose.thighL = amp * sin(ph) * amount
                pose.thighR = -amp * sin(ph) * amount
                val kb = if (run) 1.5f else 0.7f
                pose.kneeL = kb * max(0f, cos(ph)) * amount + 0.1f
                pose.kneeR = kb * max(0f, -cos(ph)) * amount + 0.1f
                pose.armL = -(amp * 0.9f) * sin(ph) * amount
                pose.armR = (amp * 0.9f) * sin(ph) * amount
                pose.elbowL = if (run) 1.5f else 0.35f
                pose.elbowR = pose.elbowL
                pose.lean = if (run) 0.28f else 0.05f
                camX = hipX
            }
            SceneAction.JUMP -> {
                val per = 900f
                val j = ((ms - 350f) / per)
                val active = j >= 0f && j < n
                val u = if (active) j - j.toInt() else 0f
                val jn = if (j < 0f) 0 else min(n, j.toInt() + 1)
                counter = if (j >= n) n else jn
                if (active) {
                    when {
                        u < 0.25f -> { val c = smooth(u / 0.25f); pose.thighL = 0.7f * c; pose.thighR = 0.7f * c; pose.kneeL = 1.3f * c; pose.kneeR = 1.3f * c; pose.armL = -0.5f * c; pose.armR = -0.5f * c; pose.lean = 0.2f * c }
                        u < 0.75f -> { val a = (u - 0.25f) / 0.5f; air = sin(a * PI.toFloat()) * L * 0.65f; pose.thighL = 0.35f; pose.thighR = -0.2f; pose.kneeL = 0.9f; pose.kneeR = 0.6f; pose.armL = 2.6f; pose.armR = 2.6f }
                        else -> { val c = 1f - smooth((u - 0.75f) / 0.25f); pose.thighL = 0.7f * c; pose.thighR = 0.7f * c; pose.kneeL = 1.3f * c; pose.kneeR = 1.3f * c; pose.armL = -0.3f * c; pose.armR = -0.3f * c }
                    }
                }
            }
            SceneAction.WAVE -> {
                val up = smooth((ms - 250f) / 400f)
                pose.armR = mix(0.1f, 2.7f, up)
                pose.elbowR = mix(0.2f, 0.4f, up) + 0.55f * sin(ms / 650f * 2 * PI.toFloat()) * up
                pose.armL = 0.1f
                counter = if (ms < 650f) 0 else min(n, ((ms - 650f) / 650f).toInt() + 1)
                pose.headTilt = 0.1f * up
            }
            SceneAction.CLAP -> {
                val raise = smooth((ms - 250f) / 350f)
                val c = ((ms - 600f) / 500f)
                val phase = if (c < 0f) 0f else abs(sin(c * PI.toFloat()))
                clapGap = phase
                pose.armL = mix(0.1f, 1.0f, raise)
                pose.armR = pose.armL
                pose.elbowL = mix(0.2f, 1.7f, raise)
                pose.elbowR = pose.elbowL
                counter = if (c < 0f) 0 else min(n, c.toInt() + 1)
            }
            SceneAction.DANCE -> {
                val cyc = ms / 750f
                val s = sin(cyc * PI.toFloat())
                val bob = abs(sin(cyc * PI.toFloat()))
                pose.thighL = 0.25f * s; pose.thighR = -0.25f * s
                pose.kneeL = 0.5f * bob + 0.1f; pose.kneeR = 0.5f * bob + 0.1f
                pose.armL = 2.3f + 0.5f * s; pose.armR = 2.3f - 0.5f * s
                pose.elbowL = 0.5f; pose.elbowR = 0.5f
                pose.lean = 0.1f * s
                pose.headTilt = 0.15f * s
                hipX = w * 0.5f + sin(cyc * PI.toFloat()) * w * 0.05f
                counter = min(n, (ms / 1500f).toInt() + 1)
            }
            SceneAction.SIT -> {
                seated = smooth((ms - 900f) / 1200f)
                hipX = mix(w * 0.42f, w * 0.52f, seated)
                pose.thighL = mix(0f, 1.5f, seated); pose.thighR = pose.thighL
                pose.kneeL = mix(0.05f, 1.5f, seated); pose.kneeR = pose.kneeL
                pose.armL = mix(0f, 0.7f, seated); pose.armR = pose.armL
                pose.elbowL = mix(0.2f, 1.2f, seated); pose.elbowR = pose.elbowL
                dir = 1f
            }
            SceneAction.OPEN_DOOR -> {
                val doorX = w * 0.72f
                val walkT = ((ms - 300f) / 2000f).coerceIn(0f, 1f)
                val sw = smooth(walkT)
                val startX = w * 0.18f
                val endX = doorX - L * 1.05f
                hipX = mix(startX, endX, sw)
                val ph = (PI * 3.2f * sw).toFloat()
                val mv = if (walkT in 0.001f..0.999f) 1f else 0f
                pose.thighL = 0.5f * sin(ph) * mv; pose.thighR = -0.5f * sin(ph) * mv
                pose.kneeL = 0.7f * max(0f, cos(ph)) * mv + 0.1f; pose.kneeR = 0.7f * max(0f, -cos(ph)) * mv + 0.1f
                pose.armL = -0.45f * sin(ph) * mv; pose.armR = 0.45f * sin(ph) * mv
                val reach = smooth((ms - 2400f) / 500f)
                pose.armR = mix(pose.armR, 1.6f, reach)
                pose.elbowR = mix(0.3f, 0.15f, reach)
                doorOpen = smooth((ms - 2900f) / 1500f)
                if (ms > 4300f) {
                    val inn = smooth((ms - 4300f) / 900f)
                    hipX = mix(endX, doorX + L * 0.2f, inn)
                }
            }
        }

        drawBackground(canvas, w, h, ground, if (clip.action == SceneAction.WALK || clip.action == SceneAction.RUN) camX else 0f)

        if (clip.action == SceneAction.OPEN_DOOR) drawDoor(canvas, w * 0.72f, ground, L, doorOpen)

        if (clip.action == SceneAction.SIT) {
            val seatY = ground - L * 0.5f
            val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8A5A34"); strokeWidth = L * 0.08f; strokeCap = Paint.Cap.ROUND }
            val cx = w * 0.52f
            canvas.drawLine(cx - L * 0.38f, seatY, cx + L * 0.38f, seatY, cp)
            canvas.drawLine(cx - L * 0.33f, seatY, cx - L * 0.33f, ground, cp)
            canvas.drawLine(cx + L * 0.33f, seatY, cx + L * 0.33f, ground, cp)
            canvas.drawLine(cx - L * 0.36f, seatY, cx - L * 0.36f, seatY - L * 0.75f, cp)
        }

        drawFigure(canvas, clip.character, pose, hipX, ground, L, dir, air, clapGap, clip.action == SceneAction.SIT)

        if (clip.action.counted && counter > 0 || clip.action.counted && ms < 300f) {
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = min(w, h) * 0.13f; isFakeBoldText = true
                textAlign = Paint.Align.CENTER; setShadowLayer(8f, 0f, 3f, Color.argb(160, 0, 0, 0))
            }
            canvas.drawText(arabicDigits(counter), w * 0.1f, h * 0.2f, bp)
        }
    }

    private fun arabicDigits(n: Int): String = n.toString().map { '\u0660' + (it - '0') }.joinToString("")

    private fun drawDoor(canvas: Canvas, x: Float, ground: Float, L: Float, open: Float) {
        val dw = L * 0.95f
        val dh = L * 2.2f
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8D8B8"); style = Paint.Style.FILL }
        canvas.drawRect(x - L * 0.08f, ground - dh - L * 0.08f, x + dw + L * 0.08f, ground, frame)
        val o = open.coerceAtLeast(0f)
        val inside = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(x, 0f, x + dw, 0f, Color.argb(255, 255, 236, 170), Color.argb(255, 255, 190, 90), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(x, ground - dh, x + dw, ground, inside)
        val panelW = dw * cos(o * 1.25f)
        val skew = dh * 0.10f * sin(o * 1.25f)
        val door = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#6B3F22") }
        val path = Path().apply {
            moveTo(x, ground - dh); lineTo(x + panelW, ground - dh + skew * 1.6f)
            lineTo(x + panelW, ground - skew * 1.6f); lineTo(x, ground); close()
        }
        canvas.drawPath(path, door)
        val knob = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD36B") }
        canvas.drawCircle(x + panelW * 0.85f, ground - dh * 0.48f, L * 0.05f, knob)
    }

    private fun drawFigure(
        canvas: Canvas, ch: SceneCharacter, pose: Pose, hipX: Float, ground: Float, L: Float,
        dir: Float, air: Float, clapGap: Float, sitting: Boolean
    ) {
        val thigh = L * 0.5f; val shin = L * 0.5f
        val torso = L * 0.9f
        val upper = L * 0.5f; val fore = L * 0.48f
        val headR = L * 0.22f

        fun legFoot(a: Float, k: Float): Pair<Float, Float> {
            val kx = thigh * sin(a); val ky = thigh * cos(a)
            val fa = a - k
            return (kx + shin * sin(fa)) to (ky + shin * cos(fa))
        }
        val fl = legFoot(pose.thighL, pose.kneeL)
        val fr = legFoot(pose.thighR, pose.kneeR)
        val hipY = ground - max(fl.second, fr.second) - air
        fun px(x: Float) = hipX + x * dir

        val skin = Color.parseColor("#F2C7A0")
        val shirt: Int; val pants: Int; val hair: Int
        when (ch) {
            SceneCharacter.MAN -> { shirt = Color.parseColor("#3E8EDE"); pants = Color.parseColor("#2B3A55"); hair = Color.parseColor("#2A1B12") }
            SceneCharacter.WOMAN -> { shirt = Color.parseColor("#D9588A"); pants = Color.parseColor("#7A3A66"); hair = Color.parseColor("#3B1E10") }
            SceneCharacter.BOY -> { shirt = Color.parseColor("#F0B429"); pants = Color.parseColor("#3C5A8A"); hair = Color.parseColor("#5A3A1E") }
            SceneCharacter.GIRL -> { shirt = Color.parseColor("#9B6BE0"); pants = Color.parseColor("#D96BA0"); hair = Color.parseColor("#1E1A12") }
            SceneCharacter.ROBOT -> { shirt = Color.parseColor("#9AA7B5"); pants = Color.parseColor("#6E7B8A"); hair = Color.parseColor("#6E7B8A") }
            SceneCharacter.ASTRONAUT -> { shirt = Color.parseColor("#F2F4F7"); pants = Color.parseColor("#DDE2E8"); hair = Color.parseColor("#F2F4F7") }
        }
        val limb = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = L * 0.15f; strokeCap = Paint.Cap.ROUND; style = Paint.Style.STROKE }

        // shadow
        val sh = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(70, 0, 0, 0) }
        val shScale = 1f - (air / (L * 2.5f)).coerceIn(0f, 0.5f)
        canvas.drawOval(hipX - L * 0.6f * shScale, ground - L * 0.05f, hipX + L * 0.6f * shScale, ground + L * 0.09f, sh)

        fun drawLeg(a: Float, k: Float, far: Boolean) {
            val kx = px(thigh * sin(a)); val ky = hipY + thigh * cos(a)
            val fa = a - k
            val ax = px(thigh * sin(a) + shin * sin(fa)); val ay = hipY + thigh * cos(a) + shin * cos(fa)
            limb.color = if (far) darken(pants) else pants
            canvas.drawLine(hipX, hipY, kx, ky, limb)
            canvas.drawLine(kx, ky, ax, ay, limb)
            limb.color = if (far) Color.parseColor("#222222") else Color.BLACK
            canvas.drawLine(ax, ay, ax + dir * L * 0.14f, ay, limb)
        }
        drawLeg(pose.thighL, pose.kneeL, true)

        // torso
        val tx = hipX + sin(pose.lean) * torso * dir
        val ty = hipY - cos(pose.lean) * torso
        limb.color = shirt; limb.strokeWidth = L * 0.30f
        canvas.drawLine(hipX, hipY, tx, ty, limb)
        if (ch == SceneCharacter.WOMAN || ch == SceneCharacter.GIRL) {
            val dr = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shirt }
            val skirt = Path().apply {
                moveTo(hipX - L * 0.08f * dir, hipY - torso * 0.35f)
                lineTo(hipX + L * 0.08f * dir, hipY - torso * 0.35f)
                lineTo(hipX + L * 0.34f * dir, hipY + L * 0.12f); lineTo(hipX - L * 0.34f * dir, hipY + L * 0.12f); close()
            }
            canvas.drawPath(skirt, dr)
        }
        limb.strokeWidth = L * 0.15f

        fun shoulder(): Pair<Float, Float> = (tx - sin(pose.lean) * L * 0.0f) to (ty + L * 0.06f)
        fun drawArm(a: Float, e: Float, far: Boolean, gap: Float) {
            val (sx, sy) = shoulder()
            val ex = sx + upper * sin(a) * dir; val ey = sy + upper * cos(a)
            val fa = a + e
            var hx = ex + fore * sin(fa) * dir; var hy = ey + fore * cos(fa)
            limb.color = if (far) darken(shirt) else shirt
            canvas.drawLine(sx, sy, ex, ey, limb)
            limb.color = skin
            canvas.drawLine(ex, ey, hx, hy, limb)
        }
        drawLeg(pose.thighR, pose.kneeR, false)
        drawArm(pose.armL, pose.elbowL, true, clapGap)
        drawArm(pose.armR, pose.elbowR, false, clapGap)

        // head
        val hx = tx + sin(pose.lean + pose.headTilt) * headR * 1.5f * dir
        val hy = ty - cos(pose.lean + pose.headTilt) * headR * 1.5f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        when (ch) {
            SceneCharacter.ROBOT -> {
                fill.color = hair
                canvas.drawRoundRect(hx - headR, hy - headR, hx + headR, hy + headR, headR * 0.3f, headR * 0.3f, fill)
                fill.color = Color.parseColor("#22D3EE")
                canvas.drawCircle(hx + dir * headR * 0.35f - headR * 0.3f, hy - headR * 0.1f, headR * 0.17f, fill)
                canvas.drawCircle(hx + dir * headR * 0.35f + headR * 0.3f, hy - headR * 0.1f, headR * 0.17f, fill)
                limb.color = hair; limb.strokeWidth = L * 0.05f
                canvas.drawLine(hx, hy - headR, hx, hy - headR * 1.7f, limb)
                limb.strokeWidth = L * 0.15f
            }
            SceneCharacter.ASTRONAUT -> {
                fill.color = Color.parseColor("#F2F4F7")
                canvas.drawCircle(hx, hy, headR * 1.25f, fill)
                fill.color = Color.parseColor("#1D3557")
                canvas.drawCircle(hx + dir * headR * 0.2f, hy, headR * 0.85f, fill)
                fill.color = Color.argb(120, 255, 255, 255)
                canvas.drawCircle(hx + dir * headR * 0.0f, hy - headR * 0.3f, headR * 0.22f, fill)
            }
            else -> {
                fill.color = skin
                canvas.drawCircle(hx, hy, headR, fill)
                fill.color = hair
                canvas.drawArc(hx - headR * 1.05f, hy - headR * 1.1f, hx + headR * 1.05f, hy + headR * 0.7f, 180f, 180f, true, fill)
                if (ch == SceneCharacter.WOMAN) canvas.drawRect(hx - dir * headR * 1.05f - (if (dir > 0) 0f else -headR * 0.6f), hy - headR * 0.2f, hx - dir * headR * 0.45f, hy + headR * 1.7f, fill)
                if (ch == SceneCharacter.GIRL) {
                    canvas.drawCircle(hx - headR * 1.15f, hy + headR * 0.2f, headR * 0.35f, fill)
                    canvas.drawCircle(hx + headR * 1.15f, hy + headR * 0.2f, headR * 0.35f, fill)
                }
                fill.color = Color.parseColor("#222222")
                canvas.drawCircle(hx + dir * headR * 0.45f, hy + headR * 0.05f, headR * 0.1f, fill)
            }
        }
    }

    private fun darken(c: Int): Int =
        Color.rgb((Color.red(c) * 0.72f).toInt(), (Color.green(c) * 0.72f).toInt(), (Color.blue(c) * 0.72f).toInt())
}
