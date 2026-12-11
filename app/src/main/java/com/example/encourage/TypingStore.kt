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

    /** One more grant paid out today. The day's ceiling is the one TypingRules.allowGrant reads. */
    fun addGrants(context: Context, dayKey: Long, added: Int) {
        if (added <= 0) return
        val day = readDay(context, dayKey)
        saveDay(context, day.copy(grants = day.grants + added))
    }

    // ---- What was actually paid for ----------------------------------------
    //
    // A note pays only when the whole of it was typed by hand. That decision is
    // made once, while writing, and written down here: the achievements and the
    // companions are then counted from this record, never from how many notes
    // exist. A note that arrived by paste is still a note in the notebook, and
    // still counts as a day written, but it is not in this ledger.

    private const val PAID_IDS = "paid_ids"
    private const val PAID_DAYS = "paid_days"
    private const val RECENT = "recent_paid"
    private const val RECENT_SEP = '\u0001'
    private const val KEEP_RECENT = 20

    /** Writes down that this note paid. Calling it twice for the same note changes nothing. */
    fun markPaid(context: Context, noteKey: Long, dayKey: Long, text: String) {
        val p = prefs(context)
        val ids = p.getString(PAID_IDS, "").orEmpty()
            .split(',').filter { it.isNotBlank() }.toMutableSet()
        if (!ids.add(noteKey.toString())) return
        val days = p.getString(PAID_DAYS, "").orEmpty()
            .split(',').filter { it.isNotBlank() }.toMutableSet()
        days.add(dayKey.toString())
        val recent = p.getString(RECENT, "").orEmpty()
            .split(RECENT_SEP).filter { it.isNotBlank() }.toMutableList()
        recent.add(text)
        while (recent.size > KEEP_RECENT) recent.removeAt(0)
        p.edit()
            .putString(PAID_IDS, ids.joinToString(","))
            .putString(PAID_DAYS, days.joinToString(","))
            .putString(RECENT, recent.joinToString(RECENT_SEP.toString()))
            .apply()
    }

    /** Notes that were typed by hand, all time. */
    fun paidNotes(context: Context): Int =
        prefs(context).getString(PAID_IDS, "").orEmpty().split(',').count { it.isNotBlank() }

    /** Days that had at least one hand-typed note. */
    fun paidDays(context: Context): Int =
        prefs(context).getString(PAID_DAYS, "").orEmpty().split(',').count { it.isNotBlank() }

    /** The last paid notes' text, so a repeat of one of them pays nothing. */
    fun recentPaidTexts(context: Context): List<String> =
        prefs(context).getString(RECENT, "").orEmpty()
            .split(RECENT_SEP).filter { it.isNotBlank() }

    private fun key(noteId: Long) = "n$noteId"
    private fun day(dayKey: Long) = "d$dayKey"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
