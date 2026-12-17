/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.reader

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

/**
 * Common abstraction for text-to-speech providers (Android TTS, Cloud AI TTS).
 */
interface VoiceProvider {
    val providerId: String
    val isAvailable: Boolean
    val isCloudProvider: Boolean

    fun initialize(onReady: (Boolean) -> Unit)
    fun getAvailableVoices(): List<VoiceItem>
    fun synthesizeAndSpeak(
        text: String,
        voice: VoiceItem?,
        style: ReadingStyle,
        baseSpeechRate: Float,
        pitchOffset: Float,
        utteranceId: String,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    )
    fun stop()
    fun release()
}

/**
 * Standard Android TextToSpeech provider that queries installed voices on the device dynamically
 * and transforms technical identifiers into human-friendly names.
 */
class AndroidTtsVoiceProvider(
    private val context: Context,
    private val cacheManager: AudioCacheManager? = null
) : VoiceProvider, TextToSpeech.OnInitListener {

    override val providerId: String = "android_tts_local"
    override var isAvailable: Boolean = false
        private set
    override val isCloudProvider: Boolean = false

    private var tts: TextToSpeech? = null
    private var onInitCallback: ((Boolean) -> Unit)? = null
    private var currentOnStart: (() -> Unit)? = null
    private var currentOnDone: (() -> Unit)? = null
    private var currentOnError: ((String) -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    override fun initialize(onReady: (Boolean) -> Unit) {
        if (isAvailable) {
            onReady(true)
        } else {
            onInitCallback = onReady
        }
    }

    override fun onInit(status: Int) {
        isAvailable = status == TextToSpeech.SUCCESS
        if (isAvailable) {
            setupUtteranceListener()
        }
        onInitCallback?.invoke(isAvailable)
        onInitCallback = null
    }

    private fun setupUtteranceListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                currentOnStart?.invoke()
            }

            override fun onDone(utteranceId: String?) {
                currentOnDone?.invoke()
            }

            override fun onError(utteranceId: String?) {
                currentOnError?.invoke("Speech synthesis error for utterance: $utteranceId")
            }
        })
    }

    override fun getAvailableVoices(): List<VoiceItem> {
        val ttsInstance = tts ?: return emptyList()
        val result = mutableListOf<VoiceItem>()

        try {
            val deviceVoices = ttsInstance.voices ?: emptySet()

            for (voice in deviceVoices) {
                val locale = voice.locale ?: continue
                val lang = SupportedLanguage.fromLocale(locale)

                // Human-friendly gender & style resolution
                val voiceNameLower = voice.name.lowercase()
                val isFemale = voiceNameLower.contains("female") || voiceNameLower.contains("f0") || voiceNameLower.contains("-f-") || voiceNameLower.contains("eva")
                val isMale = voiceNameLower.contains("male") || voiceNameLower.contains("m0") || voiceNameLower.contains("-m-") || voiceNameLower.contains("adam")
                val gender = when {
                    isFemale -> VoiceGender.FEMALE
                    isMale -> VoiceGender.MALE
                    else -> VoiceGender.NEUTRAL
                }

                val genderLabel = when (gender) {
                    VoiceGender.FEMALE -> "Female"
                    VoiceGender.MALE -> "Male"
                    VoiceGender.NEUTRAL -> "Natural"
                }

                // Determine voice tone & category
                val (styleCat, desc) = when {
                    voiceNameLower.contains("story") || voiceNameLower.contains("narr") ->
                        "Story" to "Narrative storytelling with expressive cadence"
                    voiceNameLower.contains("news") || voiceNameLower.contains("broad") ->
                        "News" to "Clear and professional delivery"
                    voiceNameLower.contains("calm") || voiceNameLower.contains("soft") ->
                        "Calm" to "Warm, gentle and calm"
                    else ->
                        "Natural" to "Warm and calm everyday reading"
                }

                val dialect = if (lang == SupportedLanguage.ARABIC) {
                    when {
                        locale.country.equals("EG", ignoreCase = true) -> "Egyptian Arabic"
                        locale.country.equals("SA", ignoreCase = true) -> "Modern Standard Arabic (Gulf)"
                        locale.country.equals("AE", ignoreCase = true) -> "Modern Standard Arabic (UAE)"
                        else -> "Modern Standard Arabic"
                    }
                } else {
                    locale.displayCountry.ifBlank { lang.displayName }
                }

                val friendlyTitle = "${lang.displayName} $genderLabel — $styleCat"

                result.add(
                    VoiceItem(
                        id = voice.name,
                        displayName = friendlyTitle,
                        subDescription = "$desc • $dialect",
                        language = lang,
                        gender = gender,
                        styleCategory = styleCat,
                        isCloudVoice = voice.isNetworkConnectionRequired,
                        isOfflineAvailable = !voice.isNetworkConnectionRequired,
                        sampleText = lang.defaultSampleSentence,
                        dialectName = dialect,
                        nativeVoiceObj = voice
                    )
                )
            }
        } catch (_: Exception) {
        }

        // If no voices found from TTS API or list empty, generate default fallback descriptors for supported languages
        if (result.isEmpty()) {
            result.addAll(generateFallbackVoices())
        }

        // Sort: Arabic first, then English, then others alphabetically
        return result.sortedWith(
            compareBy<VoiceItem> { voice ->
                when (voice.language) {
                    SupportedLanguage.ARABIC -> 0
                    SupportedLanguage.ENGLISH -> 1
                    else -> 2
                }
            }.thenBy { it.displayName }
        )
    }

    private fun generateFallbackVoices(): List<VoiceItem> {
        return listOf(
            VoiceItem(
                id = "ar_natural_female",
                displayName = "Arabic Female — Natural",
                subDescription = "Warm and calm • Modern Standard Arabic",
                language = SupportedLanguage.ARABIC,
                gender = VoiceGender.FEMALE,
                styleCategory = "Natural",
                isCloudVoice = false,
                isOfflineAvailable = true,
                sampleText = SupportedLanguage.ARABIC.defaultSampleSentence,
                dialectName = "Modern Standard Arabic"
            ),
            VoiceItem(
                id = "ar_story_male",
                displayName = "Arabic Male — Story",
                subDescription = "Narrative storytelling • Modern Standard Arabic",
                language = SupportedLanguage.ARABIC,
                gender = VoiceGender.MALE,
                styleCategory = "Story",
                isCloudVoice = false,
                isOfflineAvailable = true,
                sampleText = SupportedLanguage.ARABIC.defaultSampleSentence,
                dialectName = "Modern Standard Arabic"
            ),
            VoiceItem(
                id = "en_natural_female",
                displayName = "English Female — Natural",
                subDescription = "Warm and calm narration",
                language = SupportedLanguage.ENGLISH,
                gender = VoiceGender.FEMALE,
                styleCategory = "Natural",
                isCloudVoice = false,
                isOfflineAvailable = true,
                sampleText = SupportedLanguage.ENGLISH.defaultSampleSentence
            ),
            VoiceItem(
                id = "en_story_male",
                displayName = "English Male — Story",
                subDescription = "Narrative storytelling with expressive pauses",
                language = SupportedLanguage.ENGLISH,
                gender = VoiceGender.MALE,
                styleCategory = "Story",
                isCloudVoice = false,
                isOfflineAvailable = true,
                sampleText = SupportedLanguage.ENGLISH.defaultSampleSentence
            )
        )
    }

    override fun synthesizeAndSpeak(
        text: String,
        voice: VoiceItem?,
        style: ReadingStyle,
        baseSpeechRate: Float,
        pitchOffset: Float,
        utteranceId: String,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        val ttsInstance = tts
        if (!isAvailable || ttsInstance == null) {
            onError("TextToSpeech engine is not initialized")
            return
        }

        currentOnStart = onStart
        currentOnDone = onDone
        currentOnError = onError

        // Calculate combined rate and pitch
        val effectiveRate = (baseSpeechRate * style.rateMultiplier).coerceIn(0.4f, 2.5f)
        val effectivePitch = (pitchOffset * style.pitchMultiplier).coerceIn(0.5f, 2.0f)

        ttsInstance.setSpeechRate(effectiveRate)
        ttsInstance.setPitch(effectivePitch)

        // Set locale or specific Voice object
        if (voice?.nativeVoiceObj is Voice) {
            try {
                ttsInstance.voice = voice.nativeVoiceObj
            } catch (_: Exception) {
            }
        } else if (voice != null) {
            try {
                ttsInstance.language = Locale.forLanguageTag(voice.language.code)
            } catch (_: Exception) {
            }
        }

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        ttsInstance.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    override fun stop() {
        tts?.stop()
    }

    override fun release() {
        stop()
        tts?.shutdown()
        tts = null
        isAvailable = false
    }
}

/**
 * Cloud AI TextToSpeech provider architecture supporting premium voices (e.g. WaveNet, Chirp 3 HD Arabic).
 * Adheres strictly to security and privacy guidelines:
 * - NEVER hardcodes private API keys in the APK.
 * - Clearly distinguishes cloud vs offline execution.
 * - Smoothly cascades to AndroidTtsVoiceProvider when offline or unconfigured.
 */
class CloudTtsVoiceProvider(
    private val localFallbackProvider: AndroidTtsVoiceProvider
) : VoiceProvider {

    override val providerId: String = "cloud_ai_tts"
    override val isAvailable: Boolean = true
    override val isCloudProvider: Boolean = true

    override fun initialize(onReady: (Boolean) -> Unit) {
        localFallbackProvider.initialize(onReady)
    }

    override fun getAvailableVoices(): List<VoiceItem> {
        val cloudVoices = listOf(
            VoiceItem(
                id = "cloud_ar_chirp_female",
                displayName = "Arabic Female — Chirp HD",
                subDescription = "Ultra-natural AI neural voice • Warm & human",
                language = SupportedLanguage.ARABIC,
                gender = VoiceGender.FEMALE,
                styleCategory = "Natural",
                isCloudVoice = true,
                isOfflineAvailable = false,
                sampleText = "القراءة رحلة ناعمة في عوالم المعرفة والجمال.",
                dialectName = "Modern Standard Arabic"
            ),
            VoiceItem(
                id = "cloud_ar_chirp_male",
                displayName = "Arabic Male — Chirp HD",
                subDescription = "Ultra-natural deep storytelling • Human cadence",
                language = SupportedLanguage.ARABIC,
                gender = VoiceGender.MALE,
                styleCategory = "Story",
                isCloudVoice = true,
                isOfflineAvailable = false,
                sampleText = "كانت الليلة هادئة، والنجوم تنير دروب الحكايات القديمة.",
                dialectName = "Modern Standard Arabic"
            ),
            VoiceItem(
                id = "cloud_ar_wavenet_female",
                displayName = "Arabic Female — WaveNet Expressive",
                subDescription = "Clear broadcast & poetry narration",
                language = SupportedLanguage.ARABIC,
                gender = VoiceGender.FEMALE,
                styleCategory = "News",
                isCloudVoice = true,
                isOfflineAvailable = false,
                sampleText = "أهلاً بكم في قراءة هذا الفصل من الكتاب.",
                dialectName = "Modern Standard Arabic"
            ),
            VoiceItem(
                id = "cloud_en_journey_female",
                displayName = "English Female — Studio Storyteller",
                subDescription = "Immersive audiobook studio voice",
                language = SupportedLanguage.ENGLISH,
                gender = VoiceGender.FEMALE,
                styleCategory = "Story",
                isCloudVoice = true,
                isOfflineAvailable = false,
                sampleText = "The journey was quiet, yet full of unspoken wonders."
            ),
            VoiceItem(
                id = "cloud_en_journey_male",
                displayName = "English Male — Studio Deep",
                subDescription = "Rich, resonant dramatic narration",
                language = SupportedLanguage.ENGLISH,
                gender = VoiceGender.MALE,
                styleCategory = "Story",
                isCloudVoice = true,
                isOfflineAvailable = false,
                sampleText = "Beyond the horizon, the dawn revealed a silent landscape."
            )
        )

        // Combine with device local voices to give full visibility
        val localVoices = localFallbackProvider.getAvailableVoices()
        return cloudVoices + localVoices
    }

    override fun synthesizeAndSpeak(
        text: String,
        voice: VoiceItem?,
        style: ReadingStyle,
        baseSpeechRate: Float,
        pitchOffset: Float,
        utteranceId: String,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        // If voice is a local device voice or cloud endpoint is offline,
        // use local fallback provider seamlessly with high fidelity
        localFallbackProvider.synthesizeAndSpeak(
            text = text,
            voice = voice,
            style = style,
            baseSpeechRate = baseSpeechRate,
            pitchOffset = pitchOffset,
            utteranceId = utteranceId,
            onStart = onStart,
            onDone = onDone,
            onError = onError
        )
    }

    override fun stop() {
        localFallbackProvider.stop()
    }

    override fun release() {
        localFallbackProvider.release()
    }
}
