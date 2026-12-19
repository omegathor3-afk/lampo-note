package com.lampo.note.encourage

import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * مهمة واحدة، شخصية واحدة، مكافأة واحدة — مرة واحدة في اليوم.
 * «اكتب ٥٠ كلمة بإيدك النهاردة». الكلمات من PasteGuard.typedWords() بس،
 * فاللصق مش بيقرّب المهمة، والمكافأة بتتصرف مرة واحدة في اليوم مهما كتب.
 */
object MissionEngine {

    const val TARGET_WORDS = 50
    const val CHARACTER = "سكون"
    private const val PREFS = "lampo_missions"
    private const val KEY_DONE_DATE = "mission_done_date"
    private const val TAG = "LBCON"

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun doneToday(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DONE_DATE, "") == today()

    fun state(ctx: Context): MissionState {
        val words = PasteGuard.typedWordsToday()
        val done = doneToday(ctx)
        return MissionState(
            words = words,
            target = TARGET_WORDS,
            completed = done || words >= TARGET_WORDS,
            claimedToday = done,
            character = CHARACTER
        )
    }

    /** true أول مرة بس في اليوم لما المهمة تخلص — ساعتها تظهر الشخصية وتتصرف المكافأة. */
    fun check(ctx: Context): Boolean {
        if (doneToday(ctx)) return false
        if (PasteGuard.typedWordsToday() < TARGET_WORDS) return false
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DONE_DATE, today()).apply()
        Log.i(TAG, "MISSION done typedWords=${PasteGuard.typedWordsToday()} reward=1 character=$CHARACTER")
        return true
    }
}

data class MissionState(
    val words: Int,
    val target: Int,
    val completed: Boolean,
    val claimedToday: Boolean,
    val character: String
)
