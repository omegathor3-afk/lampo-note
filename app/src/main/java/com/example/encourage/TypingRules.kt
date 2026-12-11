package com.example.encourage

/**
 * When a note has earned a reward, and when the day has had enough.
 *
 * The rule the owner chose is the strict one: any paste in the note cancels that
 * note's reward completely. The note itself is still saved, and still counts as
 * a day written, but it pays nothing.
 */
object TypingRules {

    const val MIN_HAND_TYPED = 15
    const val MIN_WORDS = 3
    const val DAILY_REWARDED_NOTES = 5
    const val DAILY_GRANTS = 2
    const val DUPLICATE_SIMILARITY = 0.85

    fun words(text: String): Int =
        if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    /** The whole note has to be hand typed: one paste and it earns nothing. */
    fun earnsReward(counters: TypingLedger.Counters, text: String): Boolean =
        !counters.pasteSeen &&
            counters.handTyped >= MIN_HAND_TYPED &&
            words(text) >= MIN_WORDS

    private val TASHKEEL = Regex("[\\u064B-\\u0652\\u0670\\u0640]")
    private val PUNCT = Regex("[^\\p{L}\\p{Nd}\\s]")

    /** Comparable form: no diacritics, one alef, one ya, no punctuation, one space. */
    fun normalize(text: String): String {
        var t = text.lowercase()
        t = TASHKEEL.replace(t, "")
        t = t.replace('\u0623', '\u0627').replace('\u0625', '\u0627')
        t = t.replace('\u0622', '\u0627').replace('\u0671', '\u0627')
        t = t.replace('\u0649', '\u064A').replace('\u0629', '\u0647')
        t = PUNCT.replace(t, " ")
        return t.trim().replace(Regex("\\s+"), " ")
    }

    private fun shingles(normalized: String): Set<String> {
        val w = normalized.split(' ').filter { it.isNotBlank() }
        if (w.size < 3) return w.toSet()
        return (0..w.size - 3).map { w[it] + " " + w[it + 1] + " " + w[it + 2] }.toSet()
    }

    fun similarity(a: String, b: String): Double {
        val x = shingles(normalize(a))
        val y = shingles(normalize(b))
        if (x.isEmpty() || y.isEmpty()) return 0.0
        val both = x.count { it in y }.toDouble()
        return both / (x.size + y.size - both)
    }

    /**
     * A repeat of anything recent, exact or near enough, earns nothing.
     *
     * The ledger remembers the words a note had when it paid, which is not
     * always the whole note: a note keeps growing after it pays. So a note that
     * begins with words already paid for is that note being written again, and
     * a note whose opening was already paid for is refused the same way.
     */
    fun isDuplicate(text: String, recent: List<String>): Boolean {
        val n = normalize(text)
        if (n.isEmpty()) return true
        return recent.any { other ->
            val o = normalize(other)
            o == n ||
                similarity(text, other) >= DUPLICATE_SIMILARITY ||
                (o.isNotEmpty() && n.length >= MIN_HAND_TYPED && (o.startsWith(n) || n.startsWith(o)))
        }
    }

    /** How much of the day has been paid out already. */
    data class Day(val dayKey: Long = 0L, val rewardedNotes: Int = 0, val grants: Int = 0)

    fun allowReward(day: Day): Boolean = day.rewardedNotes < DAILY_REWARDED_NOTES

    fun allowGrant(day: Day): Boolean = day.grants < DAILY_GRANTS
}
