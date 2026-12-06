package com.example.encourage

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * One line a day, never repeated.
 *
 * State is a seed, a counter, the last date and the last 30 ids: 12 bytes plus a
 * short history. The permutation does the rest, so nothing here grows with use.
 * SharedPreferences survive an app update and are included in cloud backup and
 * device transfer, so the counter survives a restore too; a restored install
 * keeps the same order and never repeats a line it already showed.
 *
 * The day boundary is the phone's local date, not UTC, so the line turns over at
 * local midnight.
 */
object WisdomStore {

    const val PREFS = "wisdom_bank"
    const val HISTORY_DAYS = 30
    val supportedLanguages = setOf("ar", "en")

    private val current = MutableStateFlow("")
    val line = current.asStateFlow()

    fun today(now: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zone }.format(Date(now))

    fun supports(languageCode: String): Boolean =
        supportedLanguages.contains(languageCode.lowercase(Locale.US).substringBefore('-'))

    /**
     * The line for [date]. Asking twice for the same date returns the same line;
     * a new date advances the counter by one.
     */
    fun lineFor(context: Context, date: String = today(), arabic: Boolean = true): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString("last_date", null) == date) {
            val saved = prefs.getString("last_text", "").orEmpty()
            if (saved.isNotEmpty()) {
                current.value = saved
                return saved
            }
        }
        val seed = if (prefs.contains("seed")) prefs.getLong("seed", 0L) else newSeed()
        val counter = prefs.getLong("counter", 0L)
        val id = WisdomPermutation.permute(seed, counter, WisdomBank.capacity)
        val text = WisdomBank.line(id, arabic)
        val history = (history(context) + id).takeLast(HISTORY_DAYS)
        prefs.edit()
            .putLong("seed", seed)
            .putLong("counter", counter + 1)
            .putString("last_date", date)
            .putString("last_text", text)
            .putString("history", history.joinToString(","))
            .commit()
        current.value = text
        return text
    }

    /** The ids of the lines shown on the last [HISTORY_DAYS] days, oldest first. */
    fun history(context: Context): List<Long> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("history", "")
            .orEmpty()
            .split(',')
            .mapNotNull { it.trim().toLongOrNull() }

    /** The house screen: the lines behind those ids, newest first. */
    fun recentLines(context: Context, arabic: Boolean = true): List<String> =
        history(context).asReversed().map { WisdomBank.line(it, arabic) }

    private fun newSeed(): Long = java.security.SecureRandom().nextLong()
}
