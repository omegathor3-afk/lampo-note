/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note

import com.lampo.note.reader.AudioCacheManager
import com.lampo.note.reader.PronunciationRule
import com.lampo.note.reader.ReadingStyle
import com.lampo.note.reader.SmartTextPreparer
import com.lampo.note.reader.SupportedLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceReaderTest {

    @Test
    fun `test Arabic text detection and RTL classification`() {
        val arabicText = "الفصل الأول: في ظلمات البحر العميق، تجلت نجوم المساء"
        assertTrue(SmartTextPreparer.isArabicText(arabicText))

        val englishText = "Chapter One: The deep abyss holds ancient mysteries."
        assertFalse(SmartTextPreparer.isArabicText(englishText))

        val mixedArabicDominant = "الفصل الثالث - Chapter 3: حكايات النجوم"
        assertTrue(SmartTextPreparer.isArabicText(mixedArabicDominant))
    }

    @Test
    fun `test chapter detection and speech segment preparation`() {
        val bookContent = """
            Chapter 1: The Departure
            The ship weighed anchor in the quiet moonlight.
            
            "Are you ready for the crossing?" asked Captain Miller.
            "More than ever," she whispered softly.
            
            Chapter 2: The Open Ocean
            Waves crested like silver hills under the starry night sky.
        """.trimIndent()

        val segments = SmartTextPreparer.prepareSegments(
            title = "Ocean Odyssey",
            content = bookContent,
            style = ReadingStyle.STORYTELLING,
            pronunciationRules = emptyList(),
            enableSmartReading = true
        )

        assertTrue(segments.size >= 4)
        // First chapter title should be identified
        val chapter1 = segments.firstOrNull { it.isChapterHeading }
        assertNotNull(chapter1)
        assertEquals("Chapter 1: The Departure", chapter1?.spokenText)

        // Chapter 2 segment should be assigned chapterIndex 1
        val chapter2 = segments.firstOrNull { it.spokenText.contains("Chapter 2") }
        assertNotNull(chapter2)
        assertEquals(1, chapter2?.chapterIndex)
    }

    @Test
    fun `test dialogue speaker differentiation`() {
        val dialogueText = """
            Alice: "We must proceed into the cavern now."
            Bob: "I will follow with the lantern."
        """.trimIndent()

        val segments = SmartTextPreparer.prepareSegments(
            title = "The Cave",
            content = dialogueText,
            style = ReadingStyle.CONVERSATION,
            pronunciationRules = emptyList(),
            enableSmartReading = true
        )

        val aliceSeg = segments.find { it.speakerName == "Alice" }
        val bobSeg = segments.find { it.speakerName == "Bob" }

        assertNotNull(aliceSeg)
        assertNotNull(bobSeg)
        assertEquals("Alice", aliceSeg?.speakerName)
        assertEquals("Bob", bobSeg?.speakerName)
    }

    @Test
    fun `test custom pronunciation rule application`() {
        val text = "The commander sent Alex to speak with LAMPO."
        val rules = listOf(
            PronunciationRule(word = "LAMPO", pronounceAs = "Lahm-poh"),
            PronunciationRule(word = "Alex", pronounceAs = "Ah-lex")
        )

        val prepared = SmartTextPreparer.prepareSegments(
            title = "Sci-Fi Story",
            content = text,
            style = ReadingStyle.NATURAL,
            pronunciationRules = rules,
            enableSmartReading = true
        )

        val spoken = prepared.first().spokenText
        assertTrue(spoken.contains("Lahm-poh"))
        assertTrue(spoken.contains("Ah-lex"))
        assertFalse(spoken.contains("LAMPO"))
    }

    @Test
    fun `test reading style distinct profiles and pauses`() {
        val styles = ReadingStyle.entries
        assertEquals(9, styles.size)

        val poetry = ReadingStyle.POETRY
        val news = ReadingStyle.BROADCAST
        val fast = ReadingStyle.FAST

        assertTrue(poetry.paragraphPauseMs > news.paragraphPauseMs)
        assertTrue(fast.speechRateMultiplier > news.speechRateMultiplier)
        assertEquals("Poetry", poetry.displayName)
    }

    @Test
    fun `test cache key generation uniqueness`() {
        val key1 = AudioCacheManager.computeKey("Hello world", "en-us-voice1", "natural", 1.0f)
        val key2 = AudioCacheManager.computeKey("Hello world", "en-us-voice2", "natural", 1.0f)
        val key3 = AudioCacheManager.computeKey("Hello world", "en-us-voice1", "storytelling", 1.0f)
        val key4 = AudioCacheManager.computeKey("Hello world", "en-us-voice1", "natural", 1.25f)

        assertNotEquals(key1, key2)
        assertNotEquals(key1, key3)
        assertNotEquals(key1, key4)
    }

    @Test
    fun `test supported languages include Arabic as first-class`() {
        val arabic = SupportedLanguage.ARABIC
        assertEquals("Arabic", arabic.displayName)
        assertEquals("ar", arabic.locale.language)
        assertEquals("🇸🇦", arabic.flag)
    }
}
