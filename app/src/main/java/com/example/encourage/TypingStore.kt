package com.example.encourage

import android.content.Context

/**
 * Where the typing counters live between keystrokes.
 *
 * One small record per note, so a note written over several sittings keeps its
 * count, and one record per day for the ceiling. Kept next to the reward ledger
 * in SharedPreferences so it survives an update and a cloud restore.
 */
object TypingStore {

    const val PREFS = "typing"

    fun read(context: Context, noteId: Long): TypingLedger.Counters {
        val raw = prefs(context).getString(key(noteId), null) ?: return TypingLedger.Counters()
        val p = raw.split(',')
        if (p.size != 4) return TypingLedger.Counters()
        return TypingLedger.Counters(
            typed = p[0].toIntOrNull() ?: 0,
            erased = p[1].toIntOrNull() ?: 0,
            pasted = p[2].toIntOrNull() ?: 0,
            pasteSeen = p[3] == "1"
        )
    }

    fun save(context: Context, noteId: Long, c: TypingLedger.Counters) {
        prefs(context).edit()
            .putString(key(noteId), "${c.typed},${c.erased},${c.pasted},${if (c.pasteSeen) 1 else 0}")
            .apply()
    }

    fun readDay(context: Context, dayKey: Long): TypingRules.Day {
        val p = prefs(context).getString(day(dayKey), null) ?: return TypingRules.Day(dayKey)
        val v = p.split(',')
        if (v.size != 2) return TypingRules.Day(dayKey)
        return TypingRules.Day(
            dayKey = dayKey,
            rewardedNotes = v[0].toIntOrNull() ?: 0,
            grants = v[1].toIntOrNull() ?: 0
        )
    }

    fun saveDay(context: Context, d: TypingRules.Day) {
        prefs(context).edit()
            .putString(day(d.dayKey), "${d.rewardedNotes},${d.grants}")
            .apply()
    }

    private fun key(noteId: Long) = "n$noteId"
    private fun day(dayKey: Long) = "d$dayKey"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
