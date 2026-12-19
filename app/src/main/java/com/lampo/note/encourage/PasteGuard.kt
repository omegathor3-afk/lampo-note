/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import android.util.Log

/**
 * كشف اللصق من غير ClipboardManager.
 *
 * أي كتابة بشرية بتيجي حرف حرف أو كلمة كلمة، فأكبر زيادة في نص واحد بتكون صغيرة.
 * اللصق بيزقّ دفعة كبيرة مرة واحدة. الزيادة الأكبر من [PASTE_THRESHOLD] حرف = لصق،
 * واللي جاي باللصق مش بيتحسب كتابة ولا بيدخل في المكافآت.
 */
object PasteGuard {

    const val PASTE_THRESHOLD = 12

    @Volatile private var typedChars: Long = 0L
    @Volatile private var pastedChars: Long = 0L
    @Volatile private var lastLoggedPaste: Long = 0L

    /** النص اللي اتكتب بإيد فعلًا — بنعدّ منه كلمات حقيقية، مش ضغطات. */
    private val typedBuf = StringBuilder()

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
        // لو الزيادة إضافة في آخر النص، نعرف الحروف بالظبط
        if (newText.startsWith(oldText)) {
            val added = newText.substring(oldText.length)
            if (typedBuf.length + added.length < 40000) typedBuf.append(added)
        } else {
            // تعديل في النص: نعدّ حروف بس، والكلمات مش هتزيد
            if (typedChars <= 40L || typedChars % 50L == 0L) {
                Log.i(TAG, "TYPED accepted delta=$delta typedChars=$typedChars")
            }
            return false
        }
        if (typedChars <= 40L || typedChars % 50L == 0L) {
            Log.i(TAG, "TYPED accepted delta=$delta typedChars=$typedChars")
        }
        return false
    }

    fun typed(): Long = typedChars

    fun pasted(): Long = pastedChars

    /**
     * كلمات مكتوبة بإيد. كلمة حقيقية = توكن من حرفين على الأقل.
     * عشرين ضغطة على "أ" مش عشرين كلمة.
     */
    fun typedWords(): Int {
        val t = typedBuf.toString()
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

    private const val TAG = "LBCON"
}
