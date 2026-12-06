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
 * The permutation does the work inside a bank version: index k never produces a
 * line another index produced. Across versions the kit grows and the permutation
 * is re-derived, so the store also remembers which lines it has already shown
 * (the issued set) and skips those. That set is the only thing here that grows,
 * and it grows by one entry a day, not with the size of the bank.
 *
 * SharedPreferences survive an app update and are included in cloud backup and
 * device transfer, so the counter and the issued set survive a restore too.
 * The day boundary is the phone's local date, not UTC.
 */
object WisdomStore {

    const val PREFS = "wisdom_bank"
    const val HISTORY_DAYS = 30

    /** One entry a day; this holds about fifty years before the oldest fall off. */
    const val ISSUED_LIMIT = 20_000

    val supportedLanguages = setOf("ar", "en")

    private val current = MutableStateFlow("")
    val line = current.asStateFlow()

    fun today(now: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zone }.format(Date(now))

    fun supports(languageCode: String): Boolean =
        supportedLanguages.contains(languageCode.lowercase(Locale.US).substringBefore('-'))

    /**
     * The line for [date]. Asking twice for the same date returns the same line;
     * a new date advances the bank by one and never returns a line already shown,
     * including across a bank version change.
     */
    fun lineFor(
        context: Context,
        date: String = today(),
        arabic: Boolean = true,
        kits: List<WisdomKit> = WisdomBank.kits
    ): String {
        require(kits.isNotEmpty()) { "the bank has no version" }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString("last_date", null) == date) {
            val saved = prefs.getString("last_text", "").orEmpty()
            if (saved.isNotEmpty()) {
                current.value = saved
                return saved
            }
        }
        val kit = kits.last()
        val seed = if (prefs.contains("seed")) prefs.getLong("seed", 0L) else newSeed()
        var counter = if (prefs.getInt("version", -1) == kit.version) prefs.getLong("counter", 0L) else 0L
        val issued = prefs.getString("issued", "").orEmpty()
            .split(',').filter { it.isNotEmpty() }.toMutableList()
        val seen = issued.toHashSet()
        val versionSeed = seed xor (kit.version.toLong() * GOLDEN)
        var id = 0L
        var text = ""
        var attempts = 0
        while (true) {
            if (counter >= kit.capacity) counter = 0
            id = WisdomPermutation.permute(versionSeed, counter, kit.capacity)
            counter += 1
            attempts += 1
            val candidate = "${kit.version}:$id"
            // Past a full cycle every line has been shown; take one rather than hang.
            if (seen.contains(candidate) && attempts <= kit.capacity) continue
            text = kit.line(id, arabic)
            seen.add(candidate)
            issued.add(candidate)
            break
        }
        val key = "${kit.version}:$id"
        val history = (historyKeys(context) + key).takeLast(HISTORY_DAYS)
        val trimmed = if (issued.size > ISSUED_LIMIT) issued.takeLast(ISSUED_LIMIT) else issued
        prefs.edit()
            .putLong("seed", seed)
            .putInt("version", kit.version)
            .putLong("counter", counter)
            .putString("issued", trimmed.joinToString(","))
            .putString("last_date", date)
            .putString("last_text", text)
            .putString("history", history.joinToString(","))
            .commit()
        current.value = text
        return text
    }

    /** "version:id" for the lines shown on the last [HISTORY_DAYS] days, oldest first. */
    fun historyKeys(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("history", "")
            .orEmpty()
            .split(',')
            .filter { it.contains(':') }

    /** The house screen: the lines behind those keys, newest first. */
    fun recentLines(
        context: Context,
        arabic: Boolean = true,
        kits: List<WisdomKit> = WisdomBank.kits
    ): List<String> = historyKeys(context).asReversed().mapNotNull { key ->
        val version = key.substringBefore(':').toIntOrNull() ?: return@mapNotNull null
        val id = key.substringAfter(':').toLongOrNull() ?: return@mapNotNull null
        kits.firstOrNull { it.version == version }?.line(id, arabic)
    }

    private fun newSeed(): Long = java.security.SecureRandom().nextLong()

    private const val GOLDEN = -7046029254386353131L // 0x9E3779B97F4A7C15
}
