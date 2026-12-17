/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.reader

import java.util.regex.Pattern

/**
 * Prepares and structures written content for natural, human-like voice synthesis.
 * Crucially, does NOT modify the original text. It creates a temporary sequence
 * of SpeechSegments containing original text for UI mapping and enhanced spoken text.
 */
object SmartTextPreparer {

    // Regex patterns for Chapter detection
    private val CHAPTER_REGEX_EN = Pattern.compile(
        """(?i)^(?:#+\s*)?(?:chapter|act|book|part|prologue|epilogue)\s+([0-9ivxlcdm]+|[a-z]+)(?::?\s*(.*))?$""",
        Pattern.MULTILINE
    )

    private val CHAPTER_REGEX_AR = Pattern.compile(
        """^(?:#+\s*)?(?:الفصل|الباب|الجزء|المشهد|المقدمة|الخاتمة)\s+([0-9\u0660-\u0669]+|الأول|الثاني|الثالث|الرابع|الخامس|السادس|السابع|الثامن|التاسع|العاشر|الحادي\s+عشر|الثاني\s+عشر)?(?::?\s*(.*))?$""",
        Pattern.MULTILINE
    )

    // Dialogue patterns: "Speaker: Text" or "المتحدث: النص"
    private val DIALOGUE_PATTERN = Pattern.compile(
        """^([A-Z\u0600-\u06FF][A-Za-z\u0600-\u06FF\s]{1,24}):\s*(.*)$"""
    )

    /**
     * Common Arabic abbreviations expansion map.
     */
    private val ARABIC_ABBREVIATIONS = mapOf(
        "إلخ" to "إلى آخره",
        "ص." to "صفحة ",
        "د." to "دكتور ",
        "م." to "ميلادي ",
        "ق.م" to "قبل الميلاد ",
        "هـ" to "هجرية ",
        "ج." to "جزء "
    )

    /**
     * Common English abbreviations expansion map.
     */
    private val ENGLISH_ABBREVIATIONS = mapOf(
        "Dr." to "Doctor",
        "Mr." to "Mister",
        "Mrs." to "Missus",
        "Ms." to "Miz",
        "Prof." to "Professor",
        "e.g." to "for example",
        "i.e." to "that is",
        "etc." to "et cetera",
        "vs." to "versus",
        "ch." to "chapter",
        "p." to "page",
        "pp." to "pages",
        "no." to "number"
    )

    /**
     * Splits and prepares text into structured speech segments.
     */
    fun prepareSegments(
        title: String,
        content: String,
        style: ReadingStyle,
        pronunciationRules: List<PronunciationRule> = emptyList(),
        enableSmartReading: Boolean = true
    ): List<SpeechSegment> {
        val segments = mutableListOf<SpeechSegment>()

        val lines = content.lines().map { it.trim() }
        val rawBlocks = mutableListOf<String>()
        val currentBlock = StringBuilder()

        for (line in lines) {
            if (line.isBlank()) {
                if (currentBlock.isNotBlank()) {
                    rawBlocks.add(currentBlock.toString().trim())
                    currentBlock.clear()
                }
            } else if (isChapterHeadingText(line) || DIALOGUE_PATTERN.matcher(line).matches()) {
                if (currentBlock.isNotBlank()) {
                    rawBlocks.add(currentBlock.toString().trim())
                    currentBlock.clear()
                }
                rawBlocks.add(line)
            } else {
                if (currentBlock.isNotEmpty()) {
                    currentBlock.append("\n")
                }
                currentBlock.append(line)
            }
        }
        if (currentBlock.isNotBlank()) {
            rawBlocks.add(currentBlock.toString().trim())
        }

        val paragraphs = if (rawBlocks.isEmpty() && title.isNotBlank()) {
            listOf(title.trim())
        } else {
            rawBlocks
        }

        var currentChapterIndex = 0
        var hasFoundFirstChapter = false
        var currentChapterTitle = title.ifBlank { "Chapter 1" }
        var segmentCounter = 0

        for (para in paragraphs) {
            // Check if this paragraph is a chapter heading
            val isChapterHeading = isChapterHeadingText(para)
            if (isChapterHeading) {
                if (hasFoundFirstChapter) {
                    currentChapterIndex++
                } else {
                    hasFoundFirstChapter = true
                }
                currentChapterTitle = extractChapterTitle(para)

                val spokenHeading = enhanceSpokenText(
                    para,
                    pronunciationRules,
                    enableSmartReading
                )

                segments.add(
                    SpeechSegment(
                        segmentIndex = segmentCounter++,
                        chapterIndex = currentChapterIndex,
                        chapterTitle = currentChapterTitle,
                        originalText = para,
                        spokenText = spokenHeading,
                        isChapterHeading = true,
                        pauseAfterMs = 1200L
                    )
                )
                continue
            }

            // Check if this is poetry (contains multiple lines with stanza spacing)
            val lines = para.split("\n").map { it.trim() }.filter { it.isNotBlank() }
            val isPoetryBlock = isPoeticBlock(lines, style)

            if (isPoetryBlock && lines.size > 1) {
                // Break into rhythmic poetry lines
                for ((lineIdx, line) in lines.withIndex()) {
                    val isLastLineOfStanza = lineIdx == lines.lastIndex
                    val spokenLine = enhanceSpokenText(
                        line,
                        pronunciationRules,
                        enableSmartReading
                    )

                    segments.add(
                        SpeechSegment(
                            segmentIndex = segmentCounter++,
                            chapterIndex = currentChapterIndex,
                            chapterTitle = currentChapterTitle,
                            originalText = line,
                            spokenText = spokenLine,
                            isPoetryVerse = true,
                            pauseAfterMs = if (isLastLineOfStanza) style.stanzaPauseMs else style.sentencePauseMs
                        )
                    )
                }
            } else {
                // Check if dialogue
                val dialogueMatcher = DIALOGUE_PATTERN.matcher(para)
                val speakerName = if (dialogueMatcher.matches()) dialogueMatcher.group(1)?.trim() else null

                val spokenPara = enhanceSpokenText(
                    para,
                    pronunciationRules,
                    enableSmartReading
                )

                segments.add(
                    SpeechSegment(
                        segmentIndex = segmentCounter++,
                        chapterIndex = currentChapterIndex,
                        chapterTitle = currentChapterTitle,
                        originalText = para,
                        spokenText = spokenPara,
                        speakerName = speakerName,
                        pauseAfterMs = style.paragraphPauseMs
                    )
                )
            }
        }

        return segments
    }

    /**
     * Determines whether a paragraph is a chapter or section heading.
     */
    fun isChapterHeadingText(text: String): Boolean {
        val clean = text.trim()
        if (clean.length > 80) return false
        return CHAPTER_REGEX_EN.matcher(clean).find() || CHAPTER_REGEX_AR.matcher(clean).find()
    }

    /**
     * Extracts a clean chapter title from heading text.
     */
    fun extractChapterTitle(text: String): String {
        val clean = text.replace(Regex("^#+\\s*"), "").trim()
        return clean.ifBlank { "Chapter" }
    }

    /**
     * Detects if lines form a poem (short lines, stanzas, rhythmic structure).
     */
    private fun isPoeticBlock(lines: List<String>, style: ReadingStyle): Boolean {
        if (style == ReadingStyle.POETRY) return true
        if (lines.size < 2) return false
        if (lines.any { DIALOGUE_PATTERN.matcher(it.trim()).matches() }) return false
        val averageLength = lines.map { it.length }.average()
        return averageLength < 55 // Typical poetic line length threshold
    }

    /**
     * Enhances spoken representation with natural pauses, abbreviation expansions,
     * and pronunciation replacements without touching the original text.
     */
    fun enhanceSpokenText(
        text: String,
        pronunciationRules: List<PronunciationRule>,
        enableSmartReading: Boolean
    ): String {
        var result = text

        // 1. Apply user pronunciation substitutions
        for (rule in pronunciationRules) {
            if (rule.word.isNotBlank() && rule.pronounceAs.isNotBlank()) {
                val escapedWord = Pattern.quote(rule.word)
                result = result.replace(Regex("\\b$escapedWord\\b", RegexOption.IGNORE_CASE), rule.pronounceAs)
                // Also match Arabic words without word-boundary constraints
                if (rule.word.any { it in '\u0600'..'\u06FF' }) {
                    result = result.replace(rule.word, rule.pronounceAs)
                }
            }
        }

        if (!enableSmartReading) {
            return result
        }

        // 2. Expand Arabic abbreviations
        for ((abbr, expansion) in ARABIC_ABBREVIATIONS) {
            result = result.replace(abbr, expansion)
        }

        // 3. Expand English abbreviations
        for ((abbr, expansion) in ENGLISH_ABBREVIATIONS) {
            val escapedAbbr = Pattern.quote(abbr)
            result = result.replace(Regex("\\b$escapedAbbr", RegexOption.IGNORE_CASE), expansion)
        }

        // 4. Smooth punctuation pauses for natural pacing
        // Replace ellipsis with gentle cadence
        result = result.replace("...", "… ")
        result = result.replace("..", ". ")

        // Em dash smoothing
        result = result.replace("—", ", ")
        result = result.replace("--", ", ")

        // Arabic punctuation spacing for clear articulation
        result = result.replace("،", "، ")
        result = result.replace("؛", "؛ ")
        result = result.replace("؟", "؟ ")

        // Clean redundant whitespace
        result = result.replace(Regex("\\s{2,}"), " ").trim()

        return result
    }

    /**
     * Heuristic to detect if text is predominantly Arabic.
     */
    fun isArabicText(text: String): Boolean {
        var arabicCharCount = 0
        var latinCharCount = 0

        for (char in text) {
            when {
                char in '\u0600'..'\u06FF' || char in '\u0750'..'\u077F' || char in '\u08A0'..'\u08FF' -> arabicCharCount++
                char in 'A'..'Z' || char in 'a'..'z' -> latinCharCount++
            }
        }

        return arabicCharCount > latinCharCount || (arabicCharCount > 0 && latinCharCount == 0)
    }

    /**
     * Recommends the most suitable default ReadingStyle for a text block.
     */
    fun recommendReadingStyle(title: String, content: String): ReadingStyle {
        val lower = "$title\n$content".lowercase()

        // Check for poetry keywords or characteristics
        if (lower.contains("قصيدة") || lower.contains("شعر") || lower.contains("poem") || lower.contains("poetry") || lower.contains("stanza")) {
            return ReadingStyle.POETRY
        }

        // Check for story / novel keywords
        if (lower.contains("chapter") || lower.contains("فصل") || lower.contains("novel") || lower.contains("رواية") || lower.contains("حكاية") || lower.contains("قصة")) {
            return ReadingStyle.STORYTELLING
        }

        // Check for dialogue / script
        if (lower.lines().count { it.contains(":") } >= 3) {
            return ReadingStyle.CONVERSATION
        }

        // Check for news / broadcast / article
        if (lower.contains("خبر") || lower.contains("تقرير") || lower.contains("broadcast") || lower.contains("bulletin") || lower.contains("article")) {
            return ReadingStyle.BROADCAST
        }

        return ReadingStyle.NATURAL
    }
}
