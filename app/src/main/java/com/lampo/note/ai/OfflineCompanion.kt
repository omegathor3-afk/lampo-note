/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ai

import com.lampo.note.ui.AppLanguage

/**
 * Suggestions built on the device from the writer's own note.
 *
 * This build ships without a Gemini key, so there is no model that can write
 * prose. Instead of printing one fixed paragraph for every note, the sheet shows
 * a plan built from the words the writer actually used: the note's own keywords,
 * one concrete question or move for each, and the writer's own closing line.
 * Arabic and English get real text; the other languages keep the fixed ideas.
 */
object OfflineCompanion {

    private val englishStopwords = setOf(
        "the", "and", "for", "with", "that", "this", "from", "have", "has", "had", "was", "were",
        "are", "but", "not", "you", "your", "they", "them", "their", "his", "her", "its", "our",
        "out", "who", "what", "when", "where", "why", "how", "all", "any", "can", "will", "would",
        "should", "could", "just", "like", "into", "over", "under", "about", "after", "before",
        "because", "while", "then", "than", "too", "very", "also", "one", "two", "three", "been",
        "being", "does", "did", "doing", "there", "here", "she", "him", "off", "own", "same",
        "some", "such", "only", "more", "most", "much", "many", "make", "made", "get", "got",
        "went", "goes", "going", "say", "said", "says", "know", "knows", "think", "thing",
        "things", "time", "day", "days", "now", "still", "even", "well", "back", "down", "it",
        "is", "of", "to", "in", "on", "at", "as", "be", "by", "do", "if", "no", "so", "we", "my",
        "me", "an", "or", "i", "wants", "want", "keeps", "keep"
    )

    private val arabicStopwords = setOf(
        "في", "من", "على", "إلى", "الى", "عن", "مع", "هذا", "هذه", "ذلك", "تلك", "التي", "الذي",
        "الذين", "كان", "كانت", "يكون", "تكون", "هو", "هي", "هم", "هن", "أنا", "انا", "نحن", "أنت",
        "انت", "لكن", "ثم", "قد", "كل", "بعض", "بين", "عند", "عندما", "حتى", "كما", "أيضا", "أيضًا",
        "ايضا", "كيف", "ماذا", "لماذا", "متى", "أين", "اين", "هل", "لا", "لم", "لن", "إن", "ان",
        "أن", "إذا", "اذا", "عليه", "عليها", "فيه", "فيها", "منه", "منها", "ما", "هناك", "هنا",
        "بعد", "قبل", "جدا", "جدًا", "غير", "مثل", "و", "أو", "او", "بل", "ليس", "ليست", "شيء",
        "حين", "وقت", "أشياء", "اشياء",
        "شيئا", "شيئًا", "كذلك", "أكثر", "اكثر", "أقل", "اقل", "هؤلاء", "ولا", "وما", "الآن", "الان"
    )

    private fun words(text: String): List<String> =
        text.split(Regex("[^\\p{L}\\p{N}]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    fun looksArabic(text: String): Boolean = text.any { it in '\u0600'..'\u06FF' }

    /** Note words worth asking about: most repeated first, then first mentioned. */
    private fun keywords(text: String, arabic: Boolean): List<String> {
        val stop = if (arabic) arabicStopwords else englishStopwords
        val counts = HashMap<String, Int>()
        val firstSeen = HashMap<String, Int>()
        var index = 0
        for (raw in words(text)) {
            index++
            val w = raw.lowercase()
            if (w.length < 3 || w in stop) continue
            if (w.all { it.isDigit() }) continue
            counts[w] = (counts[w] ?: 0) + 1
            if (!firstSeen.containsKey(w)) firstSeen[w] = index
        }
        return counts.entries
            .sortedWith(
                compareByDescending<Map.Entry<String, Int>> { it.value }
                    .thenBy { firstSeen[it.key] ?: Int.MAX_VALUE }
            )
            .map { it.key }
            .take(6)
    }

    /** The writer's own last line, cut to something quotable. */
    private fun tail(content: String): String {
        val last = content.lines().map { it.trim() }.lastOrNull { it.isNotEmpty() } ?: return ""
        val w = last.split(Regex("\\s+")).filter { it.isNotBlank() }
        return w.takeLast(8).joinToString(" ").trimEnd('.', '،', '؛', '!', '?', '؟', '…', ',', ':')
    }

    /**
     * A suggestion built from the note, or null when the note has too few words
     * of its own to work from (the caller then shows the fixed ideas).
     */
    fun suggest(
        mode: AiSuggestionMode,
        lang: AppLanguage,
        title: String,
        content: String,
        customInstruction: String? = null
    ): String? {
        val arabic = lang == AppLanguage.ARABIC || looksArabic(content)
        if (!arabic && lang != AppLanguage.ENGLISH) return null
        // The body carries the note's own subject; the title is only a fallback.
        val fromBody = keywords(content, arabic)
        val keys = if (fromBody.size >= 2) fromBody else keywords("$title $content", arabic)
        if (keys.size < 2) return null
        val k1 = keys[0]
        val k2 = keys.getOrElse(1) { k1 }
        val k3 = keys.getOrElse(2) { k1 }
        val t = tail(content).ifBlank { k1 }
        return if (arabic) {
            arabicText(mode, k1, k2, k3, t, customInstruction)
        } else {
            englishText(mode, k1, k2, k3, t, customInstruction)
        }
    }

    private fun englishText(
        mode: AiSuggestionMode,
        k1: String,
        k2: String,
        k3: String,
        tail: String,
        custom: String?
    ): String = when (mode) {
        AiSuggestionMode.FINISH_NOTE ->
            "Before you close it, three lines from your own note:\n" +
                "1. What changed about $k1?\n" +
                "2. What is the next real step for $k2?\n" +
                "3. What would you tell someone starting $k3 today?\n" +
                "Then end on your own line: \"$tail\""
        AiSuggestionMode.EXPAND_CONTENT ->
            "Pick one and write two paragraphs from it:\n" +
                "- $k1: what it looks like, who is there, what happened just before.\n" +
                "- $k1 and $k2 in the same scene: one paragraph where they meet.\n" +
                "- The part you left out: what stayed outside this note, and why."
        AiSuggestionMode.KEY_IDEAS ->
            "- Three concrete examples of $k1 from this week.\n" +
                "- A paragraph where $k1 and $k2 disagree.\n" +
                "- The other side: $k2 is not what it looks like.\n" +
                "- One line worth keeping, built from \"$tail\"."
        AiSuggestionMode.CUSTOM_PROMPT -> {
            val ask = custom?.takeIf { it.isNotBlank() } ?: "Continue this note"
            "Your instruction: \"$ask\"\n" +
                "This build has no model, so this is a plan rather than finished text:\n" +
                "- Open with $k1 in one sentence.\n" +
                "- Then the turn: what $k2 costs.\n" +
                "- Close on \"$tail\"."
        }
    }

    private fun arabicText(
        mode: AiSuggestionMode,
        k1: String,
        k2: String,
        k3: String,
        tail: String,
        custom: String?
    ): String = when (mode) {
        AiSuggestionMode.FINISH_NOTE ->
            "قبل أن تُنهيها، ثلاثة أسطر من ملاحظتك:\n" +
                "١. ما الذي تغيّر في $k1؟\n" +
                "٢. ما الخطوة الحقيقية التالية في $k2؟\n" +
                "٣. ماذا تقول لمن يبدأ $k3 اليوم؟\n" +
                "ثم اختم على سطرك أنت: «$tail»"
        AiSuggestionMode.EXPAND_CONTENT ->
            "اختر واحدة واكتب منها فقرتين:\n" +
                "• $k1: كيف يبدو، ومن موجود، وما حدث قبله.\n" +
                "• $k1 و$k2 في المشهد نفسه: فقرة واحدة يلتقيان فيها.\n" +
                "• الجزء الذي تجاوزته: ما الذي بقي خارج الملاحظة، ولماذا."
        AiSuggestionMode.KEY_IDEAS ->
            "• ثلاثة أمثلة ملموسة على $k1 من هذا الأسبوع.\n" +
                "• فقرة يختلف فيها $k1 مع $k2.\n" +
                "• الوجه الآخر: $k2 ليس كما يبدو.\n" +
                "• سطر يستحق أن يبقى، من «$tail»."
        AiSuggestionMode.CUSTOM_PROMPT -> {
            val ask = custom?.takeIf { it.isNotBlank() } ?: "أكمل هذه الملاحظة"
            "طلبك: «$ask»\n" +
                "لا يوجد نموذج في هذا الإصدار، فهذه خطة لا نصًا جاهزًا:\n" +
                "• ابدأ بـ$k1 في جملة واحدة.\n" +
                "• ثم المنعطف: ماذا يكلّف $k2.\n" +
                "• واختم على «$tail»."
        }
    }
}
