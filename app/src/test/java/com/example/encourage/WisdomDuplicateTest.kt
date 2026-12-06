package com.example.encourage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The curated core must not say the same thing twice.
 *
 * Exact-string distinctness is not enough: "one line is enough to keep the day
 * from being lost" and a reworded version of it are the same promise to a
 * reader, and the whole point of the bank is that nothing comes back. So this
 * test compares every pair in both languages, on shared words and on shared
 * character runs, after folding the Arabic spelling differences that make two
 * identical sentences look different.
 *
 * The threshold is a judgement, not a law: 0.50 flags the pairs a reader would
 * call the same line, and the last core passed with 0.49 as its closest pair.
 * When a batch fails here, the fix is to rewrite the line, not to raise the
 * number.
 */
class WisdomDuplicateTest {

    private val threshold = 0.50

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
        return shared.toDouble() / (a.size + b.size - shared)
    }

    private fun similarity(a: WisdomLine, b: WisdomLine): Double {
        val arWords = jaccard(words(normalizeArabic(a.ar), arStop), words(normalizeArabic(b.ar), arStop))
        val arRuns = jaccard(trigrams(normalizeArabic(a.ar)), trigrams(normalizeArabic(b.ar)))
        val enWords = jaccard(words(normalizeEnglish(a.en), enStop), words(normalizeEnglish(b.en), enStop))
        val enRuns = jaccard(trigrams(normalizeEnglish(a.en)), trigrams(normalizeEnglish(b.en)))
        return maxOf(arWords, arRuns, enWords, enRuns)
    }

    @Test
    fun `no two curated lines say the same thing`() {
        val core = WisdomBank.latest.curated
        println("WISDOM-CORE ${core.size}")
        val offenders = ArrayList<String>()
        var worst = 0.0
        for (i in core.indices) {
            for (j in i + 1 until core.size) {
                val score = similarity(core[i], core[j])
                if (score > worst) worst = score
                if (score >= threshold) {
                    offenders.add(
                        "%.2f%n  A: %s | %s%n  B: %s | %s".format(
                            score, core[i].ar, core[i].en, core[j].ar, core[j].en
                        )
                    )
                }
            }
        }
        println("WISDOM-CLOSEST-PAIR %.3f".format(worst))
        println("WISDOM-NEAR-DUPLICATES ${offenders.size}")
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
