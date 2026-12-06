package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The curated core must not say the same thing twice.
 *
 * Exact-string distinctness is not enough: two reworded versions of one promise
 * are the same line to a reader. But Arabic-only overlap is not a duplicate
 * either: short Arabic lines share roots and function words across completely
 * different meanings, and a metric that fires on that deletes good material to
 * look strict. Batch 2 lost 105 real lines to that before it was measured.
 *
 * So a pair is flagged only when both languages agree, or when one language is
 * nearly word for word the same:
 *   min(arabic, english) >= 0.50   (the same sentence in both languages)
 *   or max(arabic, english) >= 0.75 (the same sentence in one, suspicious in the other)
 *
 * Each language score is the higher of shared-word overlap and shared
 * character-run overlap, after folding the Arabic spelling differences that
 * make two identical sentences look different (diacritics, tatweel, alef forms,
 * ya/alef-maqsura, ta-marbuta, punctuation, stop words).
 *
 * When a batch fails here, the fix is to rewrite the line, not to raise the
 * number. The numbers this core was measured at are printed by the test.
 */
class WisdomDuplicateTest {

    private val pairFloor = 0.50
    private val singleLanguageCeiling = 0.75

    private val arStop = setOf(
        "من", "في", "على", "الى", "إلى", "عن", "مع", "ان", "أن", "إن", "ما", "مش",
        "عشان", "كده", "كدا", "او", "أو", "اللي", "هو", "هي", "انا", "أنا", "انت",
        "أنت", "احنا", "إحنا", "كل", "بس", "لو", "حتى", "ده", "دا", "دي", "ولا",
        "ثم", "قد", "كان", "كانت", "يكون", "لكن", "فيه", "فيها", "زي", "كمان",
        "برضه", "برضو"
    )

    private val enStop = setOf(
        "a", "an", "the", "is", "are", "was", "were", "be", "been", "being", "to",
        "of", "in", "on", "at", "for", "with", "and", "or", "but", "if", "you",
        "your", "yours", "it", "its", "this", "that", "these", "those", "do",
        "does", "did", "not", "no", "so", "just", "one", "some", "any", "more",
        "most", "very", "can", "cannot", "will", "would", "could", "should",
        "have", "has", "had", "as", "by", "from", "out", "up", "down", "into",
        "over", "about", "than", "then", "there", "their", "them", "they", "we",
        "i", "me", "my", "he", "she", "his", "her", "what", "when", "who", "whom",
        "which", "how", "why", "all", "every", "each"
    )

    private fun normalizeArabic(raw: String): String = raw
        .replace(Regex("[\\u064B-\\u0652\\u0640]"), "")
        .replace(Regex("[أإآٱ]"), "ا")
        .replace(Regex("[ىي]"), "ي")
        .replace("ة", "ه")
        .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
        .lowercase()

    private fun normalizeEnglish(raw: String): String = raw
        .lowercase()
        .replace(Regex("[^a-z0-9\\s']"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun words(text: String, stop: Set<String>): Set<String> =
        text.split(' ').filter { it.length > 1 && it !in stop }.toSet()

    private fun trigrams(text: String): Set<String> {
        val flat = text.replace(" ", "")
        if (flat.length < 3) return setOf(flat)
        return (0..flat.length - 3).map { flat.substring(it, it + 3) }.toSet()
    }

    private fun jaccard(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val shared = a.count { it in b }
        if (shared == 0) return 0.0
        return shared.toDouble() / (a.size + b.size - shared)
    }

    /** Everything a comparison needs, normalized once per line instead of per pair. */
    private class Sig(
        val arWords: Set<String>,
        val arRuns: Set<String>,
        val enWords: Set<String>,
        val enRuns: Set<String>
    )

    private fun sig(line: WisdomLine): Sig {
        val ar = normalizeArabic(line.ar)
        val en = normalizeEnglish(line.en)
        return Sig(words(ar, arStop), trigrams(ar), words(en, enStop), trigrams(en))
    }

    private fun flagged(a: Sig, b: Sig): Triple<Boolean, Double, Double> {
        val ar = maxOf(jaccard(a.arWords, b.arWords), jaccard(a.arRuns, b.arRuns))
        val en = maxOf(jaccard(a.enWords, b.enWords), jaccard(a.enRuns, b.enRuns))
        val hit = minOf(ar, en) >= pairFloor || maxOf(ar, en) >= singleLanguageCeiling
        return Triple(hit, ar, en)
    }

    @Test
    fun `no two curated lines say the same thing in both languages`() {
        val core = WisdomBank.latest.curated
        println("WISDOM-CORE ${core.size}")
        val sigs = core.map { sig(it) }
        val offenders = ArrayList<String>()
        var worst = 0.0
        for (i in core.indices) {
            for (j in i + 1 until core.size) {
                val (hit, ar, en) = flagged(sigs[i], sigs[j])
                if (maxOf(ar, en) > worst) worst = maxOf(ar, en)
                if (hit) {
                    offenders.add(
                        "ar=%.2f en=%.2f%n  A: %s | %s%n  B: %s | %s".format(
                            ar, en, core[i].ar, core[i].en, core[j].ar, core[j].en
                        )
                    )
                }
            }
        }
        println("WISDOM-CLOSEST-PAIR %.3f".format(worst))
        println("WISDOM-DUPLICATE-PAIRS ${offenders.size}")
        assertTrue(
            "the core repeats itself in ${offenders.size} pairs:\n" +
                offenders.take(10).joinToString("\n"),
            offenders.isEmpty()
        )
    }

    @Test
    fun `no two curated lines are identical after folding spelling`() {
        val seenAr = HashSet<String>()
        val seenEn = HashSet<String>()
        for (line in WisdomBank.latest.curated) {
            assertTrue("duplicate Arabic line: ${line.ar}", seenAr.add(normalizeArabic(line.ar)))
            assertTrue("duplicate English line: ${line.en}", seenEn.add(normalizeEnglish(line.en)))
        }
        assertEquals(WisdomBank.latest.curated.size, seenAr.size)
    }
}
