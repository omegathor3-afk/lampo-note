package com.example.encourage

import android.content.Context

/**
 * What an achievement hands over.
 *
 * The cosmetic prizes cost the owner nothing and can be handed out often. The
 * two timed prizes cost real money (one removes the banner, the other spends
 * inference), so each is attached to exactly one milestone and fires once, ever.
 */
enum class Reward(
    val id: String,
    val arabic: String,
    val english: String,
    val hours: Long = 0L
) {
    LINE_STYLE("line_style", "شكل سطر جديد", "A new line style"),
    HOUSE_NIGHT("house_night", "بيت الحكمة بالليل", "The house at night"),
    STICKER_PACK("sticker_pack", "حزمة ملصقات إضافية", "An extra sticker pack"),
    EXTRA_PAPER("extra_paper", "أوراق إضافية", "An extra paper"),
    AD_FREE("ad_free", "بدون إعلانات", "No ads", hours = 24L),
    AI("ai", "المساعد", "The writing assistant", hours = 24L);

    val timed: Boolean get() = hours > 0L

    fun name(arabic: Boolean): String = if (arabic) this.arabic else this.english

    /** The exact way back, named in the closing notice. Never a vague "later". */
    fun reopen(arabic: Boolean): String = when (this) {
        AD_FREE -> if (arabic) "شاهد إعلانًا واحدًا" else "watch one rewarded ad"
        AI -> if (arabic) "صل إلى سبعة أيام كتابة" else "reach seven days of writing"
        else -> ""
    }
}

/**
 * The milestones. Each one is a fact the app already records, so nothing has to
 * be stored to know whether it happened, and nothing can be claimed twice.
 */
enum class Achievement(
    val id: String,
    val arabic: String,
    val english: String,
    val reward: Reward,
    val target: Int
) {
    FIRST_NOTE("first_note", "أول ملاحظة", "First note", Reward.LINE_STYLE, 1),
    FIVE_NOTES("five_notes", "خمس ملاحظات", "Five notes", Reward.EXTRA_PAPER, 5),
    THIRTY_NOTES("thirty_notes", "ثلاثين ملاحظة", "Thirty notes", Reward.AD_FREE, 30),
    FIRST_STICKER("first_sticker", "أول ستيكر", "First sticker", Reward.STICKER_PACK, 1),
    FIRST_FOCUS("first_focus", "أول جلسة تركيز", "First focus session", Reward.HOUSE_NIGHT, 1),
    SEVEN_DAYS("seven_days", "سبع أيام كتابة", "Seven days of writing", Reward.AI, 7)
}

/**
 * The reward ledger.
 *
 * Two rules decide everything here:
 *   - an achievement is earned once and stays earned, so deleting notes and
 *     writing them again cannot re-earn it;
 *   - a grant fires once per achievement, ever, so the two timed prizes cannot
 *     be farmed, and a second grant never stretches an open window.
 *
 * The ledger lives in SharedPreferences next to the wisdom store, so it
 * survives an update and comes back with a cloud restore.
 */
object Rewards {

    const val PREFS = "rewards"
    const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    /** The facts the app already has, counted. */
    data class Counts(
        val notes: Int = 0,
        val stickers: Int = 0,
        val focusSessions: Int = 0,
        val daysWritten: Int = 0,
        /** Timed prizes already handed out today. TypingRules.allowGrant reads it. */
        val grantsToday: Int = 0
    )

    data class State(
        val earned: Set<String>,
        val granted: Set<String>,
        val adFreeUntil: Long,
        val aiUntil: Long,
        val closedPending: String
    )

    fun read(context: Context): State {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return State(
            earned = ids(prefs.getString("earned", "")),
            granted = ids(prefs.getString("granted", "")),
            adFreeUntil = prefs.getLong("ad_free_until", 0L),
            aiUntil = prefs.getLong("ai_until", 0L),
            closedPending = prefs.getString("closed_pending", "").orEmpty()
        )
    }

    private fun ids(raw: String?): Set<String> =
        raw.orEmpty().split(',').filter { it.isNotBlank() }.toSet()

    fun countFor(achievement: Achievement, counts: Counts): Int = when (achievement) {
        Achievement.FIRST_NOTE, Achievement.FIVE_NOTES, Achievement.THIRTY_NOTES -> counts.notes
        Achievement.FIRST_STICKER -> counts.stickers
        Achievement.FIRST_FOCUS -> counts.focusSessions
        Achievement.SEVEN_DAYS -> counts.daysWritten
    }

    /**
     * The rule, with no Android in it: what the counts have earned, what that
     * hands over, and what the ledger looks like afterwards. Kept separate so
     * the rule can be tested as plain Kotlin, without a Robolectric runtime.
     */
    data class Outcome(
        val state: State,
        val fresh: List<Achievement>
    )

    fun decide(state: State, counts: Counts, now: Long): Outcome {
        val earned = state.earned.toMutableSet()
        val granted = state.granted.toMutableSet()
        var adFreeUntil = state.adFreeUntil
        var aiUntil = state.aiUntil
        var closed = state.closedPending
        val fresh = ArrayList<Achievement>()
        var grantsToday = counts.grantsToday

        for (achievement in Achievement.values()) {
            if (countFor(achievement, counts) < achievement.target) continue
            earned.add(achievement.id)
            if (achievement.id in granted) continue
            // The two timed prizes cost real money, so the day's grant budget is
            // asked before one is handed over. Out of budget, the prize is not
            // lost: it stays earned and ungranted, and pays on a later day.
            if (achievement.reward.timed) {
                if (!TypingRules.allowGrant(TypingRules.Day(grants = grantsToday))) continue
                grantsToday++
            }
            granted.add(achievement.id)
            fresh.add(achievement)
            when (achievement.reward) {
                Reward.AD_FREE -> if (now >= adFreeUntil) adFreeUntil = now + DAY_MILLIS
                Reward.AI -> if (now >= aiUntil) aiUntil = now + DAY_MILLIS
                else -> Unit
            }
        }

        // A window that has run out becomes one notice, once, naming what closed.
        if (closed.isBlank()) {
            if (adFreeUntil > 0L && now >= adFreeUntil) {
                closed = Reward.AD_FREE.id
            } else if (aiUntil > 0L && now >= aiUntil) {
                closed = Reward.AI.id
            }
        }

        return Outcome(
            state = State(earned, granted, adFreeUntil, aiUntil, closed),
            fresh = fresh
        )
    }

    /** Awards whatever the counts have reached and returns what is new. */
    fun evaluate(
        context: Context,
        counts: Counts,
        now: Long = System.currentTimeMillis()
    ): List<Achievement> {
        val outcome = decide(read(context), counts, now)
        write(context, outcome.state)
        return outcome.fresh
    }

    fun write(context: Context, state: State) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("earned", state.earned.joinToString(","))
            .putString("granted", state.granted.joinToString(","))
            .putLong("ad_free_until", state.adFreeUntil)
            .putLong("ai_until", state.aiUntil)
            .putString("closed_pending", state.closedPending)
            .commit()
    }

    fun remaining(until: Long, now: Long = System.currentTimeMillis()): Long =
        if (until > now) until - now else 0L

    fun adFreeRemaining(context: Context, now: Long = System.currentTimeMillis()): Long =
        remaining(read(context).adFreeUntil, now)

    fun aiRemaining(context: Context, now: Long = System.currentTimeMillis()): Long =
        remaining(read(context).aiUntil, now)

    /** What closed and the exact way to open it again, or null when nothing closed. */
    fun closingNotice(state: State, arabic: Boolean): String? {
        if (state.closedPending.isBlank()) return null
        val reward = Reward.values().firstOrNull { it.id == state.closedPending } ?: return null
        return if (arabic) {
            "قفل ${reward.arabic}. ترجّعه: ${reward.reopen(true)}."
        } else {
            "${reward.name(false)} has closed. To get it back: ${reward.reopen(false)}."
        }
    }

    /** The notice was shown; it does not come back. */
    fun acknowledgeClosed(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("closed_pending", "")
            .commit()
    }
}
