/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * كشف اللصق، ومصدر واحد للكلمات المكتوبة بالإيد.
 *
 * أي كتابة بشرية بتيجي حرف حرف أو كلمة كلمة، فأكبر زيادة في نص واحد بتكون صغيرة.
 * اللصق بيزقّ دفعة كبيرة مرة واحدة. الزيادة الأكبر من [PASTE_THRESHOLD] حرف = لصق،
 * واللي جاي باللصق مش بيتحسب كتابة ولا بيدخل في المكافآت ولا في الإنجازات.
 *
 * الإدخال البرمجي (أزرار «قالب» وأزرار النوع) بيمر على commitContent مش على
 * onValueChange، فالحارس ده مايشوفهوش أصلاً — وده مقصود: نص القالب مش كتابة المستخدم.
 *
 * كل ملاحظة ليها عدّاد كلماتها المكتوبة بالإيد، ومحفوظ على الجهاز عشان يفضل
 * بعد ما التطبيق يتقفل. المهام والإنجازات الاتنين بيقروا من العدّاد ده.
 */
object PasteGuard {

    const val PASTE_THRESHOLD = 12
    private const val PREFS = "lampo_typed_words"
    private const val KEY_DAY = "day"
    private const val KEY_TODAY = "today_words"
    private const val TAG = "LBCON"

    @Volatile private var typedChars: Long = 0L
    @Volatile private var pastedChars: Long = 0L
    @Volatile private var lastLoggedPaste: Long = 0L

    private var appCtx: Context? = null
    private var noteId: Long = 0L

    /** النص اللي اتكتب بإيد فعلًا في الملاحظة المفتوحة. */
    private val typedBuf = StringBuilder()
    /** نفس الحاجة لكل ملاحظة، عشان الإنجازات تقرا من كل الملاحظات. */
    private val perNote = HashMap<Long, StringBuilder>()
    private val lastWords = HashMap<Long, Int>()

    fun init(ctx: Context) {
        if (appCtx == null) appCtx = ctx.applicationContext
    }

    /** بيفتح ملاحظة: بنقرا اللي اتكتب فيها بالإيد قبل كده. */
    fun openNote(id: Long) {
        noteId = id
        if (!perNote.containsKey(id)) {
            val saved = prefs()?.getString("note_$id", null).orEmpty()
            perNote[id] = StringBuilder(saved)
            typedBuf.setLength(0)
            typedBuf.append(saved)
            lastWords[id] = countWords(saved)
        } else {
            typedBuf.setLength(0)
            typedBuf.append(perNote[id].toString())
        }
        Log.i(TAG, "NOTE open id=$id typedWords=${wordsForNote(id)}")
    }

    private fun prefs() = appCtx?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /**
     * بيترجع true لو التغيير ده لصق.
     * بياخد النص القديم والجديد عشان يعرف إذا كانت الزيادة إضافة في الآخر ولا تعديل.
     */
    fun onTextChanged(oldText: String, newText: String): Boolean {
        val delta = newText.length - oldText.length
        if (delta <= 0) return false                       // مسح أو تعديل — مش لصق
        if (delta > PASTE_THRESHOLD) {
            pastedChars += delta
            val now = System.currentTimeMillis()
            if (now - lastLoggedPaste > 1000L) {
                lastLoggedPaste = now
                Log.i(TAG, "PASTE rejected delta=$delta pastedChars=$pastedChars")
            }
            return true
        }
        typedChars += delta
        if (!newText.startsWith(oldText)) {
            // تعديل في وسط النص: بنعدّ حروف بس، والكلمات مش هتزيد
            return false
        }
        val added = newText.substring(oldText.length)
        if (typedBuf.length + added.length < 40000) typedBuf.append(added)
        val buf = perNote.getOrPut(noteId) { StringBuilder() }
        if (buf.length + added.length < 40000) buf.append(added)
        val words = countWords(buf.toString())
        val before = lastWords[noteId] ?: 0
        if (words != before) {
            lastWords[noteId] = words
            prefs()?.edit()?.putString("note_$noteId", buf.toString())?.apply()
            bumpToday(words - before)
            Log.i(TAG, "TYPEDWORDS note=$noteId words=$words today=${typedWordsToday()}")
        }
        return false
    }

    /** عدّاد اليوم: بيترجع لصفر لما اليوم يتغير. */
    private fun bumpToday(added: Int) {
        if (added <= 0) return
        val p = prefs() ?: return
        val d = today()
        val storedDay = p.getString(KEY_DAY, "")
        val base = if (storedDay == d) p.getInt(KEY_TODAY, 0) else 0
        p.edit().putString(KEY_DAY, d).putInt(KEY_TODAY, base + added).apply()
    }

    /** كلمات النهاردة المكتوبة بالإيد — ده اللي المهمة بتقيس بيه. */
    fun typedWordsToday(): Int {
        val p = prefs() ?: return typedWords()
        if (p.getString(KEY_DAY, "") != today()) return 0
        return p.getInt(KEY_TODAY, 0)
    }

    /** كلمات ملاحظة واحدة، من الذاكرة أو من الجهاز. */
    fun wordsForNote(id: Long): Int {
        val buf = perNote[id]
        if (buf != null) return countWords(buf.toString())
        return prefs()?.getString("note_$id", null)?.let { countWords(it) } ?: 0
    }

    fun typed(): Long = typedChars

    fun pasted(): Long = pastedChars

    /** كلمات الملاحظة المفتوحة دلوقتي. */
    fun typedWords(): Int = countWords(typedBuf.toString())

    /**
     * كلمة حقيقية = توكن من حرفين على الأقل.
     * عشرين ضغطة على "أ" مش عشرين كلمة.
     */
    private fun countWords(t: String): Int {
        if (t.isEmpty()) return 0
        var n = 0
        var run = 0
        for (c in t) {
            if (c.isWhitespace()) {
                if (run >= 2) n++
                run = 0
            } else run++
        }
        if (run >= 2) n++
        return n
    }
}
