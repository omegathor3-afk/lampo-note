/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.reader

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Supported language classifications with first-class Arabic support.
 */
enum class SupportedLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flag: String,
    val defaultSampleSentence: String,
    val isRtl: Boolean = false
) {
    ARABIC(
        code = "ar",
        displayName = "Arabic",
        nativeName = "العربية",
        flag = "🇸🇦",
        defaultSampleSentence = "القراءة تفتح لنا أبواب عوالم لا حدود لها وتوقظ فينا حكمة القرون.",
        isRtl = true
    ),
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        flag = "🇬🇧",
        defaultSampleSentence = "Reading gives us someplace to go when we have to stay where we are."
    ),
    FRENCH(
        code = "fr",
        displayName = "French",
        nativeName = "Français",
        flag = "🇫🇷",
        defaultSampleSentence = "La lecture est une porte ouverte sur un monde enchanté."
    ),
    SPANISH(
        code = "es",
        displayName = "Spanish",
        nativeName = "Español",
        flag = "🇪🇸",
        defaultSampleSentence = "Un libro es un sueño que tienes en la mano."
    ),
    GERMAN(
        code = "de",
        displayName = "German",
        nativeName = "Deutsch",
        flag = "🇩🇪",
        defaultSampleSentence = "Lesen stärkt die Seele und öffnet den Geist."
    ),
    ITALIAN(
        code = "it",
        displayName = "Italian",
        nativeName = "Italiano",
        flag = "🇮🇹",
        defaultSampleSentence = "Leggere è viaggiare senza la seccatura di dover preparare le valigie."
    ),
    PORTUGUESE(
        code = "pt",
        displayName = "Portuguese",
        nativeName = "Português",
        flag = "🇵🇹",
        defaultSampleSentence = "A leitura enriquece a mente e acalma o coração."
    ),
    JAPANESE(
        code = "ja",
        displayName = "Japanese",
        nativeName = "日本語",
        flag = "🇯🇵",
        defaultSampleSentence = "読書は心に新しい光を灯し、世界を広げてくれます。"
    ),
    KOREAN(
        code = "ko",
        displayName = "Korean",
        nativeName = "한국어",
        flag = "🇰🇷",
        defaultSampleSentence = "독서는 우리가 어디에 있든 새로운 세상으로 여행하게 해줍니다."
    ),
    CHINESE(
        code = "zh",
        displayName = "Chinese",
        nativeName = "中文",
        flag = "🇨🇳",
        defaultSampleSentence = "书中自有黄金屋，阅读让我们遇见更美好的自己。"
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeName = "हिन्दी",
        flag = "🇮🇳",
        defaultSampleSentence = "किताबें हमारे विचारों को नई दिशा और जीवन को ज्ञान देती हैं।"
    ),
    OTHER(
        code = "other",
        displayName = "Other Language",
        nativeName = "Other",
        flag = "🌐",
        defaultSampleSentence = "Reading illuminates the quiet corners of our thoughts."
    );

    val locale: Locale
        get() = Locale.forLanguageTag(code)

    companion object {
        fun fromLocale(locale: Locale): SupportedLanguage {
            val lang = locale.language.lowercase()
            return entries.find { it.code == lang } ?: OTHER
        }

        fun fromCode(code: String): SupportedLanguage {
            val c = code.lowercase().take(2)
            return entries.find { it.code == c } ?: OTHER
        }
    }
}

enum class VoiceGender {
    FEMALE,
    MALE,
    NEUTRAL
}

/**
 * Human-friendly voice metadata with support for local & AI cloud tiers.
 */
data class VoiceItem(
    val id: String,
    val displayName: String,
    val subDescription: String,
    val language: SupportedLanguage,
    val gender: VoiceGender,
    val styleCategory: String, // e.g., "Natural", "Story", "News / Broadcast", "Warm"
    val isCloudVoice: Boolean = false,
    val isOfflineAvailable: Boolean = true,
    val sampleText: String = language.defaultSampleSentence,
    val dialectName: String = if (language == SupportedLanguage.ARABIC) "Modern Standard Arabic" else "",
    val nativeVoiceObj: Any? = null
)

/**
 * Reading styles that govern speech rate, pitch, cadence, and pause pacing.
 */
enum class ReadingStyle(
    val id: String,
    val displayName: String,
    val description: String,
    val pitchMultiplier: Float,
    val rateMultiplier: Float,
    val sentencePauseMs: Long,
    val paragraphPauseMs: Long,
    val stanzaPauseMs: Long,
    val iconName: String
) {
    NATURAL(
        id = "natural",
        displayName = "Natural",
        description = "Balanced, conversational everyday cadence",
        pitchMultiplier = 1.0f,
        rateMultiplier = 1.0f,
        sentencePauseMs = 450L,
        paragraphPauseMs = 800L,
        stanzaPauseMs = 900L,
        iconName = "RecordVoiceOver"
    ),
    STORYTELLING(
        id = "storytelling",
        displayName = "Storytelling",
        description = "Expressive narration with immersive pauses for novels & tales",
        pitchMultiplier = 1.04f,
        rateMultiplier = 0.94f,
        sentencePauseMs = 600L,
        paragraphPauseMs = 1100L,
        stanzaPauseMs = 1200L,
        iconName = "AutoStories"
    ),
    CALM(
        id = "calm",
        displayName = "Calm",
        description = "Gentle, relaxing tempo for quiet bedtime reading",
        pitchMultiplier = 0.94f,
        rateMultiplier = 0.86f,
        sentencePauseMs = 650L,
        paragraphPauseMs = 1200L,
        stanzaPauseMs = 1300L,
        iconName = "Spa"
    ),
    DRAMATIC(
        id = "dramatic",
        displayName = "Dramatic",
        description = "Dynamic emphasis and suspenseful pauses for tense moments",
        pitchMultiplier = 1.08f,
        rateMultiplier = 0.92f,
        sentencePauseMs = 700L,
        paragraphPauseMs = 1300L,
        stanzaPauseMs = 1400L,
        iconName = "TheaterComedy"
    ),
    POETRY(
        id = "poetry",
        displayName = "Poetry",
        description = "Rhythmic pacing with deliberate pauses between verses and stanzas",
        pitchMultiplier = 0.98f,
        rateMultiplier = 0.84f,
        sentencePauseMs = 500L,
        paragraphPauseMs = 1000L,
        stanzaPauseMs = 1500L,
        iconName = "Favorite"
    ),
    BROADCAST(
        id = "broadcast",
        displayName = "News / Broadcast",
        description = "Clear, articulate, and professional delivery",
        pitchMultiplier = 1.0f,
        rateMultiplier = 1.06f,
        sentencePauseMs = 380L,
        paragraphPauseMs = 700L,
        stanzaPauseMs = 800L,
        iconName = "Campaign"
    ),
    CONVERSATION(
        id = "conversation",
        displayName = "Conversation",
        description = "Optimized for dialogue and back-and-forth character exchanges",
        pitchMultiplier = 1.02f,
        rateMultiplier = 1.02f,
        sentencePauseMs = 400L,
        paragraphPauseMs = 750L,
        stanzaPauseMs = 850L,
        iconName = "Forum"
    ),
    FAST(
        id = "fast",
        displayName = "Fast",
        description = "Brisk tempo for rapid skimming and review",
        pitchMultiplier = 1.0f,
        rateMultiplier = 1.30f,
        sentencePauseMs = 250L,
        paragraphPauseMs = 500L,
        stanzaPauseMs = 600L,
        iconName = "Speed"
    ),
    STUDY(
        id = "study",
        displayName = "Study",
        description = "Slower, analytical reading designed for deep retention",
        pitchMultiplier = 0.96f,
        rateMultiplier = 0.82f,
        sentencePauseMs = 600L,
        paragraphPauseMs = 1100L,
        stanzaPauseMs = 1200L,
        iconName = "MenuBook"
    );

    val speechRateMultiplier: Float
        get() = rateMultiplier

    companion object {
        fun fromId(id: String): ReadingStyle {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: NATURAL
        }
    }
}

/**
 * Custom pronunciation substitution rule.
 */
data class PronunciationRule(
    val word: String,
    val pronounceAs: String,
    val languageCode: String = "any"
) {
    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("word", word)
        obj.put("pronounceAs", pronounceAs)
        obj.put("languageCode", languageCode)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): PronunciationRule {
            return PronunciationRule(
                word = obj.optString("word", ""),
                pronounceAs = obj.optString("pronounceAs", ""),
                languageCode = obj.optString("languageCode", "any")
            )
        }

        fun parseList(jsonStr: String?): List<PronunciationRule> {
            if (jsonStr.isNullOrBlank()) return emptyList()
            val list = mutableListOf<PronunciationRule>()
            try {
                val arr = JSONArray(jsonStr)
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    list.add(fromJson(item))
                }
            } catch (_: Exception) {
            }
            return list
        }

        fun serializeList(rules: List<PronunciationRule>): String {
            val arr = JSONArray()
            rules.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }
    }
}

/**
 * A segmented unit of speech prepared for reading aloud.
 */
data class SpeechSegment(
    val segmentIndex: Int,
    val chapterIndex: Int = 0,
    val chapterTitle: String = "",
    val originalText: String,
    val spokenText: String,
    val speakerName: String? = null,
    val isPoetryVerse: Boolean = false,
    val isChapterHeading: Boolean = false,
    val pauseAfterMs: Long = 500L
)
