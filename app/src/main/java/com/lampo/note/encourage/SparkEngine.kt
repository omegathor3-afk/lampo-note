/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 */

package com.lampo.note.encourage

import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * «لمعة» — أول ضوء في اليوم: ١٠ كلمات بإيدك، مرة واحدة في اليوم.
 * الكلمات من PasteGuard بس. القاعدة نفسها في SparkRule عشان تتختبر.
 */
object SparkEngine {

    private const val PREFS = "lampo_spark"
    private const val KEY_DONE_DATE = "spark_done_date"
    private const val TAG = "LBCON"

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun doneDate(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DONE_DATE, "") ?: ""

    fun doneToday(ctx: Context): Boolean = doneDate(ctx) == today()

    /** true أول مرة بس في اليوم لما الـ١٠ كلمات تخلص — ساعتها تظهر لمعة. */
    fun check(ctx: Context): Boolean {
        val words = PasteGuard.typedWordsToday()
        if (!SparkRule.shouldUnlock(words, doneDate(ctx), today())) return false
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DONE_DATE, today()).apply()
        Log.i(TAG, "SPARK done typedWords=$words reward=1 character=${SparkRule.CHARACTER}")
        return true
    }
}
