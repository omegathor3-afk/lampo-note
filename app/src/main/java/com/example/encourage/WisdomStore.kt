package com.example.encourage

import android.content.Context
import android.util.Log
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
            // The day has one line, chosen once. The language only decides which
            // of its two texts is read, so what is stored is the id and the
            // version it came from, never the rendered sentence: an English
            // sentence saved as "the line of the day" would be handed back to a
            // reader whose phone is in Arabic, and an Arabic one would be handed
            // to an English reader, for the rest of the day.
            if (prefs.contains("last_id")) {
                val savedId = prefs.getLong("last_id", 0L)
                val savedVersion = prefs.getInt("last_version", kits.last().version)
                val kitFor = kits.firstOrNull { it.version == savedVersion } ?: kits.last()
                val text = kitFor.line(savedId, arabic)
                current.value = text
                return text
            }
            // An install from before the id was stored has only the sentence it
            // saw. Keeping it for the rest of that day is better than showing a
            // second line on a day that already had one.
            val saved = prefs.getString("last_text", "").orEmpty()
            if (saved.isNotEmpty()) {
                current.value = saved
                return saved
            }
        }
        val kit = kits.last()
        var seed = if (prefs.contains("seed")) prefs.getLong("seed", 0L) else newSeed()
        var counter = if (prefs.getInt("version", -1) == kit.version) prefs.getLong("counter", 0L) else 0L
        var issued = prefs.getString("issued", "").orEmpty()
            .split(',').filter { it.isNotEmpty() }
            .mapNotNull { contentKeyOf(it, kits) }
            .toMutableList()
        var shownTotal = prefs.getLong("shown_total", issued.size.toLong())
        // A full shown set means this install has seen more lines than the set holds.
        // Never quietly repeat: start a fresh order, keep the count, and say so.
        if (issued.size > ISSUED_LIMIT) {
            Log.w(TAG, "shown set full at ${issued.size}; rotating the seed, kept $shownTotal shown")
            seed = newSeed()
            issued = issued.takeLast(ISSUED_LIMIT).toMutableList()
            counter = 0
        }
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
            val candidate = kit.contentKey(id)
            // Past a full cycle every line has been shown; take one rather than hang.
            if (seen.contains(candidate) && attempts <= kit.capacity) continue
            text = kit.line(id, arabic)
            seen.add(candidate)
            issued.add(candidate)
            break
        }
        val key = "${kit.version}:$id"
        val history = (historyKeys(context) + key).takeLast(HISTORY_DAYS)
        shownTotal += 1
        // One editor, one commit: the counter, the shown set and the day can never
        // disagree, so a crash cannot repeat a line or burn one.
        prefs.edit()
            .putLong("seed", seed)
            .putInt("version", kit.version)
            .putLong("counter", counter)
            .putString("issued", issued.joinToString(","))
            .putLong("shown_total", shownTotal)
            .putString("last_date", date)
            .putLong("last_id", id)
            .putInt("last_version", kit.version)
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

    /**
     * The content key for an entry in the issued set. Entries written before the
     * set was keyed by content look like "version:id"; they are converted on read,
     * so an install that already stored one keeps the line it saw.
     */
    private fun contentKeyOf(entry: String, kits: List<WisdomKit>): String? {
        if (!entry.contains(':')) return entry
        val version = entry.substringBefore(':').toIntOrNull() ?: return null
        val id = entry.substringAfter(':').toLongOrNull() ?: return null
        return kits.firstOrNull { it.version == version }?.contentKey(id)
    }

    private fun newSeed(): Long = java.security.SecureRandom().nextLong()

    private const val GOLDEN = -7046029254386353131L // 0x9E3779B97F4A7C15

    private const val TAG = "WisdomStore"
}
