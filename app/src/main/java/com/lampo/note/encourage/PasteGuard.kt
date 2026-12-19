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
 * الفكرة: أي كتابة بشرية بتيجي حرف حرف أو كلمة كلمة، فأكبر زيادة في نص واحد
 * بتكون صغيرة. اللصق بيزقّ دفعة كبيرة مرة واحدة.
 * كل زيادة أكبر من [PASTE_THRESHOLD] حرف بتتحسب لصق، والكلمات اللي جت باللصق
 * مش بتتحسب في التقدم ولا في المكافآت.
 */
object PasteGuard {

    /** أكبر زيادة ممكنة من ضغطة واحدة (حرف أو تصحيح تلقائي أو إكمال كلمة). */
    const val PASTE_THRESHOLD = 12

    @Volatile private var typedChars: Long = 0L
    @Volatile private var pastedChars: Long = 0L
    @Volatile private var lastLoggedPaste: Long = 0L

    /** بيترجع true لو التغيير ده لصق. */
    fun onTextChanged(oldLength: Int, newLength: Int): Boolean {
        val delta = newLength - oldLength
        if (delta <= 0) return false            // مسح أو تعديل — مش لصق
        return if (delta > PASTE_THRESHOLD) {
            pastedChars += delta
            val now = System.currentTimeMillis()
            // سطر لوج واحد لكل ثانية بحد أقصى، عشان اللوج مايغرقش
            if (now - lastLoggedPaste > 1000L) {
                lastLoggedPaste = now
                Log.i(TAG, "PASTE rejected delta=$delta pastedChars=$pastedChars")
            }
            true
        } else {
            typedChars += delta
            if (typedChars <= 40L || typedChars % 50L == 0L) {
                Log.i(TAG, "TYPED accepted delta=$delta typedChars=$typedChars")
            }
            false
        }
    }

    /** الحروف المكتوبة بإيد — دي اللي بتتحسب في المكافآت. */
    fun typed(): Long = typedChars

    fun pasted(): Long = pastedChars

    /** كلمات مكتوبة بإيد فقط، لتغذية محرك التشجيع والمهام. */
    fun typedWords(avgCharsPerWord: Int = 5): Int =
        if (avgCharsPerWord <= 0) 0 else (typedChars / avgCharsPerWord).toInt()

    private const val TAG = "LBCON"
}
