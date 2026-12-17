/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ai

import com.lampo.note.ui.AppStrings

import com.lampo.note.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.random.Random

data class WritingPrompt(
    val category: String,
    val title: String,
    val promptText: String,
    val starterSentence: String,
    val inspiringVocabulary: List<String> = emptyList()
)

object OfflinePrompts {
    val allPrompts = listOf(
        // 1. SPACE & SCI-FI STORIES
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "The Starlight Archive",
            promptText = "You are the solitary archivist aboard an orbital observatory drifting along Saturn's celestial rings. Deep within the radio noise of empty space, an anomalous harmonic frequency begins to resonate with crystal clarity.",
            starterSentence = "The icy rings of Saturn hummed at forty hertz, but at the dawn of the third solar cycle, the silence fractured into pure luminous sound.",
            inspiringVocabulary = listOf(
                "Stardust", "Nebula", "Singularity", "Interstellar", "Constellation",
                "Celestial", "Event Horizon", "Cosmic Resonance", "Gravitational Lensing",
                "Pulsar", "Zero Gravity", "Ethereal", "Supernova", "Observatory", "Orbit"
            )
        ),
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "A Message Across Light-Years",
            promptText = "A transmission from Kepler-452b arrives after a thousand years across the dark expanse. It carries no mathematical proof or declaration—only a quiet lullaby meant to lull an ancient civilization to peaceful sleep.",
            starterSentence = "When the deep space telescope decoded the radio transmission, we realized it was never a puzzle to be solved, but a quiet benediction to be felt.",
            inspiringVocabulary = listOf(
                "Telemetry", "Light-Years", "Frequency", "Transmission", "Beacon",
                "Vastness", "Timeless", "Exoplanet", "Cosmic Dust", "Radiance",
                "Drifting", "Antenna", "Zenith", "Atmosphere", "Infinite"
            )
        ),
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "The Wandering Comet",
            promptText = "Describe stepping onto the frozen crystalline core of a rogue interstellar comet, gazing backward toward a distant sun that has dwindled into a single solitary diamond.",
            starterSentence = "Here at the rim of nothingness, the sun was no longer a furnace, but a lonely pinpoint of silver starlight.",
            inspiringVocabulary = listOf(
                "Crystalline", "Permafrost", "Solitude", "Diamond Sky", "Cometary Tail",
                "Abyss", "Void", "Drifting", "Deep Freeze", "Spectral",
                "Starlight", "Sublime", "Trajectory", "Milky Way", "Aurora"
            )
        ),

        // 2. DEEP OCEAN REFLECTIONS
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "The Mariana Trench Sanctuary",
            promptText = "Imagine descending eleven thousand meters into the deepest trench on Earth. Where no sunlight has ever touched, life does not merely survive—it illuminates itself with bioluminescent wonder. What does this reveal about your inner strength?",
            starterSentence = "Ten thousand fathoms beneath the surface of the world, light was not received—it was born from within.",
            inspiringVocabulary = listOf(
                "Bioluminescence", "Abyssal", "Trench", "Tranquility", "Stillness",
                "Hydrothermal", "Iridescent", "Deep Current", "Weightless", "Clarity",
                "Sanctuary", "Submerged", "Unbroken", "Oceanic", "Depths"
            )
        ),
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "Dissolving Burdens in the Tides",
            promptText = "Think of a heavy knot of worry or tension you have carried this week. Picture placing it gently upon the foam of an outgoing nocturnal tide, watching the oceanic horizon absorb it into peace.",
            starterSentence = "I left the heavy thoughts at the water's edge and watched the rhythm of the waves dissolve them into salt and foam.",
            inspiringVocabulary = listOf(
                "Tide", "Dissolution", "Ebb & Flow", "Surrender", "Swell",
                "Shoreline", "Saltwater", "Catharsis", "Calmness", "Rebirth",
                "Breath", "Rhythm", "Horizon", "Embrace", "Still Waters"
            )
        ),

        // 3. CREATIVE IDEAS & INVENTIONS
        WritingPrompt(
            category = "Creative Ideas & Inventions",
            title = "The Living Coral Architecture",
            promptText = "Envision an architectural city or personal sanctuary designed to breathe like ocean reefs, filtering noise, sunlight, and thoughts to create absolute mental calm.",
            starterSentence = "What if buildings didn't isolate us from nature, but breathed with starlight and quiet sea currents?",
            inspiringVocabulary = listOf(
                "Biomimicry", "Living Walls", "Photosynthesis", "Harmonic", "Ecosystem",
                "Sanctuary", "Organic", "Sustainable", "Fluidity", "Regenerative",
                "Aeration", "Geometry", "Shelter", "Equilibrium", "Resilience"
            )
        ),
        WritingPrompt(
            category = "Creative Ideas & Inventions",
            title = "The Internal Focus Compass",
            promptText = "Imagine creating a tool or personal ritual that immediately silences all digital chatter and redirects your attention directly to deep creative flow.",
            starterSentence = "The compass had no magnetic needle; it turned inward, pointing toward the unhurried present moment.",
            inspiringVocabulary = listOf(
                "Mindfulness", "Clarity", "Intentionality", "Zenith", "Anchor",
                "Singular", "Resonance", "Focus", "Stillness", "Ritual",
                "Presence", "Unplugged", "Clarity", "Insight", "Flow State"
            )
        ),

        // 4. MIDNIGHT JOURNAL & PEACE
        WritingPrompt(
            category = "Midnight Journal & Peace",
            title = "What the Midnight Quiet Whispers",
            promptText = "Sit with the absolute silence of late night. When the world has finished performing and speaking, what quiet truth remains in your heart?",
            starterSentence = "In the quiet of two in the morning, the soul stops defending itself and begins to speak in honest whispers.",
            inspiringVocabulary = listOf(
                "Quietude", "Vulnerability", "Truth", "Midnight", "Candlelight",
                "Confession", "Rest", "Gentle", "Patience", "Solace",
                "Healing", "Sanctuary", "Honesty", "Intimacy", "Peace"
            )
        ),
        WritingPrompt(
            category = "Midnight Journal & Peace",
            title = "Gratitude for the Unseen",
            promptText = "Reflect deeply on three quiet, invisible blessings that carried you today without demanding applause or recognition.",
            starterSentence = "The steady rhythm of my breathing, the quiet safety of this shelter, and the faithful gravity holding my world together...",
            inspiringVocabulary = listOf(
                "Gratitude", "Grace", "Unsung", "Nourishment", "Anchor",
                "Warmth", "Abundance", "Contentment", "Mercy", "Softness",
                "Remembrance", "Stillness", "Kindness", "Breath", "Grounded"
            )
        ),

        // 5. PHILOSOPHY & WONDER
        WritingPrompt(
            category = "Philosophy & Wonder",
            title = "The Stardust Awakening",
            promptText = "Carl Sagan famously remarked that we are the universe experiencing itself. How does looking at your life through cosmic time reshape what matters today?",
            starterSentence = "The calcium in our bones and the iron in our veins were forged in the hearts of collapsing stars; we are memory made manifest.",
            inspiringVocabulary = listOf(
                "Cosmos", "Ancient", "Inheritance", "Wonder", "Perspective",
                "Ephemeral", "Eternal", "Existence", "Sublime", "Interconnected",
                "Awe", "Luminous", "Consciousness", "Continuum", "Infinity"
            )
        ),

        // 6. WORK, FLOW & CLARITY
        WritingPrompt(
            category = "Work, Flow & Clarity",
            title = "The Singular Essential Priority",
            promptText = "Strip away all trivial obligations, surface noise, and urgent illusions. What is the one singular creation or milestone that truly deserves your deep energy?",
            starterSentence = "If I could build or complete only one essential masterpiece in this season of my life, it would be...",
            inspiringVocabulary = listOf(
                "Essentialism", "Mastery", "Deep Work", "Clarity", "Purpose",
                "Execution", "Simplicity", "Dedication", "Focus", "Vision",
                "Priorities", "Discipline", "Impact", "Substance", "Refinement",
                "Elevation", "Persistence", "Pinnacle", "Craftsmanship", "Unwavering"
            )
        ),

        // 7. EXPANDED SPACE ODYSSEY & COSMIC VOYAGES
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "The Nebula of Whispering Echoes",
            promptText = "Entering the ionized crimson gas clouds of the Cygnus Rift, the starship's long-range quantum sensors capture ancient radio frequencies from civilisations long turned to stardust.",
            starterSentence = "Through the ionized crimson clouds of the Cygnus Rift, the quantum antenna picked up a melody older than our sun.",
            inspiringVocabulary = listOf(
                "Stardust", "Nebula", "Ionized", "Cygnus", "Quantum", "Exoplanet",
                "Supernova", "Celestial", "Interstellar", "Cosmic Dust", "Event Horizon",
                "Singularity", "Relativity", "Radiance", "Spectral", "Chrono-drift",
                "Orbital", "Zenith", "Aphelion", "Void", "Constellation", "Harmonics",
                "Telescope", "Beacon", "Sublime", "Galactic", "Infinite", "Solar Wind",
                "Starlight", "Astral", "Aurora", "Permafrost", "Ethereal", "Pulsar"
            )
        ),
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "Station at the Edge of Time",
            promptText = "Perched on the gravitational crest of a gentle supermassive black hole, time outside accelerates by millennia each hour. What does looking back at the universe teach you about patience?",
            starterSentence = "From the observation cupola, entire dynasties of stars flared and faded in the blink of an afternoon.",
            inspiringVocabulary = listOf(
                "Gravitational", "Dilation", "Horizon", "Millennia", "Cupola", "Black Hole",
                "Dynasty", "Luminosity", "Perspective", "Patience", "Timeless", "Velocity",
                "Photon Sphere", "Spacetime", "Singularity", "Tidal Force", "Vastness",
                "Stillness", "Continuum", "Cosmic Ray", "Astronomy", "Eternity", "Solitude"
            )
        ),

        // 8. DEEP OCEAN & ABYSSAL MYSTERIES
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "The Bioluminescent Reef of Midnight",
            promptText = "Drifting silently alongside an ancient thermal vent, bioluminescent siphonophores weave ribbons of turquoise light that pulse with organic rhythm.",
            starterSentence = "In the midnight trench, millions of iridescent creatures lit up the water like a underwater galaxy suspended in liquid space.",
            inspiringVocabulary = listOf(
                "Bioluminescence", "Siphonophore", "Turquoise", "Abyssal", "Pelagic",
                "Thermal Vent", "Iridescent", "Submerged", "Weightless", "Current",
                "Marine Snow", "Oceanic", "Depths", "Sanctuary", "Coral Reef", "Tranquil",
                "Phosphorescence", "Deep Blue", "Nadir", "Hydrothermal", "Serenity",
                "Drifting", "Pressure", "Luminous", "Fluidity", "Still Waters", "Equilibrium"
            )
        ),

        // 9. ARABIC CELESTIAL & POETIC MEDITATIONS (مُلهِمات الفضاء والسكينة العربية)
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "سديم الأندلس الكوني",
            promptText = "تأمل رحلة مركبة فضائية تعبر سديماً زمردياً شاسعاً، حيث ترسم أشعة النجوم دروباً كأنها سطور شعرية منقوشة بالنور على صفحة الليل الأزلي.",
            starterSentence = "في هدوء السديم الزمردي المتلألئ، بدت النجوم كأنها أبيات شعر كوني كُتبت بمداد من ضياء.",
            inspiringVocabulary = listOf(
                "سديم", "مجرة", "كواكب", "شهب", "نيازك", "أفلاك", "مدار", "فضاء", "كون",
                "ضياء", "سرمدي", "تأمل", "سكينة", "نجوم", "أفق", "جاذبية", "وميض",
                "أنوار", "سماء", "إشراق", "خلود", "أثير", "بلورات", "رحاب", "صفاء", "هدوء"
            )
        ),
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "أعماق المحيط الأزلية",
            promptText = "تخيل نفسك في غواصة بلورية تغوص في أعمق خندق بحري، حيث ينعدم كل ضجيج سطحي وتتوهج المخلوقات بنورها الداخلي الذاتي.",
            starterSentence = "عشرة آلاف متر تحت سطح البحر، انعدم كل ضجيج وبقي صدى نبض القلب ونور اليقين الداخلي.",
            inspiringVocabulary = listOf(
                "أعماق", "أمواج", "محيط", "تيارات", "مرجان", "سكينة", "طمأنينة", "لؤلؤ",
                "صفاء", "سلام", "أمواج هادئة", "انعكاس", "أسرار", "رحابة", "ينابيع", "هدوء تام",
                "إشراق", "تأمل عميق", "خلوة", "نقاء", "توازن", "حكمة", "نور ذاتي"
            )
        ),
        WritingPrompt(
            category = "Midnight Journal & Peace",
            title = "بوح هدوء السحر والليل",
            promptText = "عندما ينام العالم وتهدأ الأصوات، يفيض القلب بأصدق الكلمات والمشاعر التي لا تقال في وضح النهار.",
            starterSentence = "في سكون الليل البهيم، تتنفس الروح بحرية وتستعيد بوصلتها الهادئة نحو النور الداخلي.",
            inspiringVocabulary = listOf(
                "سكينة", "هدوء", "اطمئنان", "راحة", "صمت", "حنين", "أمل", "صدق", "بوح",
                "تجدد", "يقين", "أمان", "سلام داخلي", "امتنان", "رحمة", "نقاء سريرة",
                "صفاء الذهن", "شكر", "انشراح", "استقرار", "نور الهدوء", "بركة", "وعي"
            )
        ),

        // 10. JAPANESE CELESTIAL & DEEP REFLECTIONS (宇宙と深海の静寂)
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "星屑のアーカイブ",
            promptText = "土星の環を周回する孤独な観測船の記録官。深宇宙のノイズの中から、突如として澄み切った和音の周波数が響き始めます。",
            starterSentence = "土星の氷の環が静かに唸りを上げる中、第三太陽周期の幕開けとともに沈黙は純粋な光の音へと変わった。",
            inspiringVocabulary = listOf(
                "星屑", "星雲", "特異点", "恒星間", "星座", "事象の地平線", "共鳴",
                "重力レンズ", "パルサー", "超新星", "観測所", "軌道", "永遠", "静寂"
            )
        ),
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "マリアナ海溝の聖域",
            promptText = "太陽光が一切届かない深海一万メートル。生命は光を待つのではなく、自らの身体から幻想的な生物発光を放ちます。この静寂があなたの心に語りかけるものは何ですか？",
            starterSentence = "水面下万尋の深淵において、光は与えられるものではなく、内なる生命から紡ぎ出されるものだった。",
            inspiringVocabulary = listOf(
                "深海", "生物発光", "静寂", "深流", "無重力", "透明感", "聖域",
                "波紋", "安らぎ", "瞑想", "平穏", "内省", "深淵", "生命"
            )
        ),
        WritingPrompt(
            category = "Midnight Journal & Peace",
            title = "真夜中の静寂が囁くこと",
            promptText = "世界の物音がすべて鎮まった真夜中。誰かに見せるための言葉を脱ぎ捨てたとき、あなたの心の一番奥に残る静かな真実は何でしょうか。",
            starterSentence = "午前二時の静まり返った部屋で、心は繕うことをやめ、ありのままの想いを静かに語り始めた。",
            inspiringVocabulary = listOf(
                "静寂", "素直", "真実", "真夜中", "灯火", "休息", "癒やし",
                "安らぎ", "感謝", "調和", "温もり", "平穏", "希望"
            )
        ),

        // 11. GERMAN COSMIC & CONTEMPLATIVE PROMPTS (Kosmische & Tiefgründige Reflexionen)
        WritingPrompt(
            category = "Cosmic & Sci-Fi Stories",
            title = "Das Sternenstaub-Archiv",
            promptText = "Als einsamer Chronist auf einem orbitalen Observatorium an den Ringen des Saturns empfangen Sie mitten im kosmischen Rauschen eine klare harmonische Frequenz.",
            starterSentence = "Die eisigen Ringe des Saturns summten leise, als das Schweigen des Weltraums in einen leuchtenden Klang überging.",
            inspiringVocabulary = listOf(
                "Sternenstaub", "Nebel", "Singularität", "Interstellar", "Sternbild",
                "Ereignishorizont", "Resonanz", "Supernova", "Umlaufbahn", "Ewigkeit", "Stille"
            )
        ),
        WritingPrompt(
            category = "Deep Ocean Reflections",
            title = "Die Stille des Marianengrabens",
            promptText = "Elf Kilometer unter der Meeresoberfläche, wo kein Sonnenstrahl je hinreichte, erzeugt das Leben sein eigenes Licht durch Biolumineszenz. Was verrät Ihnen diese Tiefe über Ihre innere Ruhe?",
            starterSentence = "Tausende Meter unter der Meeresoberfläche wurde das Licht nicht empfangen – es entsprang aus dem tiefsten Inneren.",
            inspiringVocabulary = listOf(
                "Biolumineszenz", "Tiefsee", "Stille", "Klarheit", "Zuflucht",
                "Schwerelosigkeit", "Meeresströmung", "Einklang", "Tiefe", "Ruhe", "Gelassenheit"
            )
        ),
        WritingPrompt(
            category = "Midnight Journal & Peace",
            title = "Was die mitternächtliche Stille flüstert",
            promptText = "In der absoluten Stille der späten Nacht, wenn die Welt zur Ruhe gekommen ist: Welche stille Wahrheit bleibt in Ihrem Herzen zurück?",
            starterSentence = "In der Stille um zwei Uhr nachts schweigen die Zweifel des Tages, und die Seele beginnt wieder ruhig zu atmen.",
            inspiringVocabulary = listOf(
                "Stille", "Aufrichtigkeit", "Wahrheit", "Mitternacht", "Kerzenlicht",
                "Geborgenheit", "Ruhe", "Geduld", "Gelassenheit", "Frieden", "Dankbarkeit"
            )
        )
    )

    fun getRandomPrompt(category: String? = null, lang: com.lampo.note.ui.AppLanguage? = null): WritingPrompt {
        val targetLang = lang ?: com.lampo.note.ui.LocaleManager.currentLanguage.value
        val langMatched = when (targetLang) {
            com.lampo.note.ui.AppLanguage.ARABIC -> allPrompts.filter { it.title.any { c -> c in '\u0600'..'\u06FF' } }
            com.lampo.note.ui.AppLanguage.JAPANESE -> allPrompts.filter { it.title.any { c -> c in '\u3040'..'\u30FF' || c in '\u4E00'..'\u9FFF' } }
            com.lampo.note.ui.AppLanguage.GERMAN -> allPrompts.filter { it.title.startsWith("Das ") || it.title.startsWith("Die ") || it.title.startsWith("Was ") }
            else -> allPrompts.filter { !it.title.any { c -> c in '\u0600'..'\u06FF' || c in '\u3040'..'\u30FF' || c in '\u4E00'..'\u9FFF' } && !it.title.startsWith("Das ") && !it.title.startsWith("Die ") && !it.title.startsWith("Was ") }
        }

        val pool = if (langMatched.isNotEmpty()) langMatched else allPrompts
        val filtered = if (category != null && category != "All") {
            val byCat = pool.filter { it.category == category }
            if (byCat.isNotEmpty()) byCat else allPrompts.filter { it.category == category }
        } else {
            pool
        }
        return if (filtered.isNotEmpty()) {
            filtered[Random.nextInt(filtered.size)]
        } else {
            allPrompts[Random.nextInt(allPrompts.size)]
        }
    }
}

enum class AiSuggestionMode(val displayNameEn: String, val displayNameAr: String) {
    FINISH_NOTE("Finish Note", "إنهاء الملاحظة"),
    EXPAND_CONTENT("Expand & Elaborate", "توسيع وتفصيل"),
    KEY_IDEAS("Creative Ideas", "أفكار إبداعية"),
    CUSTOM_PROMPT("Custom Instruction", "طلب مخصص")
}

class GeminiWritingAssistant {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateNoteSuggestion(
        mode: AiSuggestionMode,
        tone: String,
        currentTitle: String,
        currentContent: String,
        customInstruction: String? = null
    ): String = withContext(Dispatchers.IO) {
        val isArabic = currentContent.any { it in '\u0600'..'\u06FF' } || currentTitle.any { it in '\u0600'..'\u06FF' }
        val apiKey = BuildConfig.GEMINI_API_KEY

        val safeTitle = currentTitle.ifBlank { AppStrings.untitledCosmicNote() }
        val safeContent = currentContent.ifBlank { AppStrings.quietThoughtDefault() }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            val currentLang = com.lampo.note.ui.LocaleManager.currentLanguage.value
            return@withContext getOfflineFallback(mode, currentLang, currentTitle, currentContent, customInstruction)
        }

        try {
            val systemTone = when (tone.lowercase()) {
                "cosmic & poetic", "cosmic", "poetic" -> "deeply poetic, atmospheric, rich with celestial, oceanic and starry imagery"
                "deep & reflective", "reflective" -> "philosophical, mindful, grounded, deeply contemplative and serene"
                "clear & concise", "concise" -> "crystal clear, articulate, structured, elegant without excessive flourish"
                "creative story", "story" -> "narrative-driven, vivid world-building, emotionally resonant and engaging"
                else -> "tranquil, inspiring, creative and sophisticated"
            }

            val actionGoal = when (mode) {
                AiSuggestionMode.FINISH_NOTE -> {
                    if (isArabic) {
                        "اكتب خاتمة متكاملة ومؤثرة تنهي هذه الملاحظة بأسلوب بديع يلائم الفكرة العامة. اجعلها فقرة متماسكة من 3 إلى 5 جمل تختم الأفكار بسلام وصفاء."
                    } else {
                        "Write a satisfying, memorable concluding paragraph (3 to 5 sentences) that gracefully finishes this note, tying together its themes into an inspiring resolution."
                    }
                }
                AiSuggestionMode.EXPAND_CONTENT -> {
                    if (isArabic) {
                        "قم بتوسيع الفكرة الرئيسية للملاحظة بإضافة أبعاد جديدة وتفاصيل ملهمة وأفكار متعمقة. اكتب فقرتين غنيتين بالمعاني البلاغية والهدوء."
                    } else {
                        "Expand and elaborate on the core premise of this note. Deepen the reflection, introduce vivid nuances, evocative metaphors, and thoughtful development across 1-2 substantial paragraphs."
                    }
                }
                AiSuggestionMode.KEY_IDEAS -> {
                    if (isArabic) {
                        "اقترح 3 إلى 4 أفكار إبداعية أو زوايا تأملية ملهمة يمكن للكاتب استكشافها بعد هذه الملاحظة. اكتبها كنقاط واضحة وجميلة."
                    } else {
                        "Generate 3 to 4 compelling creative angles, reflective questions, or next avenues of thought that stem directly from this note, formatted as elegant bullet points."
                    }
                }
                AiSuggestionMode.CUSTOM_PROMPT -> {
                    val custom = customInstruction?.takeIf { it.isNotBlank() } ?: "Enhance and continue this note creatively."
                    if (isArabic) {
                        "نفذ هذا الطلب المحدد للكاتب بدقة وإبداع: $custom"
                    } else {
                        "Fulfill this specific user instruction regarding the note with high creativity and craft: $custom"
                    }
                }
            }

            val langDirective = when (com.lampo.note.ui.LocaleManager.currentLanguage.value) {
                com.lampo.note.ui.AppLanguage.ARABIC -> "Language requirement: Respond entirely in high-level, elegant Modern Standard Arabic (العربية الفصحى). Do not use English."
                com.lampo.note.ui.AppLanguage.JAPANESE -> "Language requirement: Respond entirely in natural, expressive Japanese (日本語) using kanji/kana and Japanese punctuation (。、「」). Do not use English."
                com.lampo.note.ui.AppLanguage.GERMAN -> "Language requirement: Respond entirely in elegant German (Deutsch) with proper capitalization and grammar. Do not use English."
                else -> "Language requirement: Respond in English with exquisite prose and rich vocabulary."
            }

            val prompt = """
                You are Gemini AI, a master co-author and creative muse inside a tranquil cosmic notebook.
                Tone: $systemTone.
                $langDirective

                Context:
                Title: $safeTitle
                Content:
                ${safeContent.takeLast(1500)}

                Task:
                $actionGoal

                Provide ONLY the suggested text continuation/expansion directly, without meta-commentary, greetings, or prefixes like "Here is your suggestion:".
            """.trimIndent()

            val response = callGemini(apiKey, prompt)
            val currentLang = com.lampo.note.ui.LocaleManager.currentLanguage.value
            if (response.isNotBlank()) {
                response
            } else {
                getOfflineFallback(mode, currentLang, currentTitle, currentContent, customInstruction)
            }
        } catch (e: Exception) {
            val currentLang = com.lampo.note.ui.LocaleManager.currentLanguage.value
            getOfflineFallback(mode, currentLang, safeTitle, safeContent)
        }
    }

    private fun getOfflineFallback(
        mode: AiSuggestionMode,
        lang: com.lampo.note.ui.AppLanguage,
        title: String,
        content: String,
        customInstruction: String? = null
    ): String {
        // Keyless build: build the idea from the note's own words first, and keep
        // the fixed paragraphs only for an empty note or a language without them.
        OfflineCompanion.suggest(mode, lang, title, content, customInstruction)?.let { return it }
        return when (lang) {
            com.lampo.note.ui.AppLanguage.ARABIC -> when (mode) {
                AiSuggestionMode.FINISH_NOTE ->
                    "وهكذا تستقر الأفكار في سكونها الأخير، كرسالة أودعت في زجاجة بلورية لتطفو فوق أمواج المحيط السرمدي. في هذه النهاية، نجد أن ما سُطر لم يكن مجرد كلمات، بل كان نوراً ينبثق من أعماق القلب ليبقى ثابتاً في ذاكرة الزمن."
                AiSuggestionMode.EXPAND_CONTENT ->
                    "كل فكرة من هذه الأفكار تفتح باباً نحو فضاء أرحب من التأمل؛ حيث يلتقي عمق المحيط بهدوء السماء المرصعة بالنجوم. فإذا نظرنا إلى ما وراء السطور، وجدنا رغبة صادقة في البحث عن المعنى والسكينة، متحررين من عجلة الحياة المعاصرة لننصت إلى صوت الحكمة الداخلية."
                AiSuggestionMode.KEY_IDEAS ->
                    "• استكشاف العلاقة بين السكون الداخلي وتدفق الأفكار الإبداعية.\n• كتابة حوار بين الهدوء في أعماق المحيط واتساع المجرات البعيدة.\n• تأمل اللحظة الحاضرة وكيف تصبح نقطة ارتكاز لكل ما هو آتٍ.\n• تحويل هذه الفكرة إلى قصيدة أو نص نثري يعبر عن الطمأنينة."
                AiSuggestionMode.CUSTOM_PROMPT ->
                    "ومع تدفق الكلمات برقة، اتسعت الرؤية لتكشف عن معانٍ جديدة كانت تختبئ خلف الصمت، كأن النجوم نفسها قد أضاءت هذا المسار ببريقها الهادئ."
            }
            com.lampo.note.ui.AppLanguage.JAPANESE -> when (mode) {
                AiSuggestionMode.FINISH_NOTE ->
                    "こうして思考は深海の静寂へと静かに錨を下ろします。ここに記された言葉は一過性の思いつきではなく、記憶の空に刻まれた星座のようなもの。真の安らぎとは急ぐことではなく、この瞬間に身を委ねることで見出されるのです。"
                AiSuggestionMode.EXPAND_CONTENT ->
                    "行間にはまだ語り尽くせぬ豊かな深みが秘められています。宇宙の静けさと波の満ち引きが重なり合う場所で、どんな迷いの中にも見えざる確信が宿っています。判断を手放し、自らの内なる直感が照らし出す地平線へ歩みを進めましょう。"
                AiSuggestionMode.KEY_IDEAS ->
                    "• 静寂を新たな発想の源泉として掘り下げる。\n• 深海の底知れぬ静けさと、折れない内面の強さを結びつける。\n• 慌ただしい日常の喧騒と、悠久の宇宙の時間スケールを対比させる。\n• この着想を日々の心を整える言葉として位置付ける。"
                AiSuggestionMode.CUSTOM_PROMPT ->
                    "この静かなサンクチュアリの中で、思考は星雲のようにやわらかく広がり、言葉となって形作られるのを待っています。"
            }
            com.lampo.note.ui.AppLanguage.GERMAN -> when (mode) {
                AiSuggestionMode.FINISH_NOTE ->
                    "Und so kommen die Gedanken sanft zur Ruhe wie ein Anker im tiefen Ozean. Was hier geschrieben steht, ist keine flüchtige Regung mehr, sondern ein bleibendes Sternbild der Erinnerung – ein Beweis dafür, dass innerer Friede im Innehalten liegt."
                AiSuggestionMode.EXPAND_CONTENT ->
                    "Unter jeder Zeile verbirgt sich eine tiefere Schicht, wo die Einsamkeit des Weltraums auf den ruhigen Rhythmus der Wellen trifft. Mit jedem geschriebenen Gedanken wird deutlich: Wahre Klarheit verlangt keine Eile, sondern achtsames Beobachten und Vertrauen in die innere Stimme."
                AiSuggestionMode.KEY_IDEAS ->
                    "• Die Stille als Fundament für kreative Durchbrüche erforschen.\n• Die Tiefe des Ozeans mit innerer emotionaler Widerstandskraft verbinden.\n• Die Flüchtigkeit des Alltags der zeitlosen Geduld des Kosmos gegenüberstellen.\n• Den Kern dieser Notiz als stärkenden Leitsatz für den Alltag formulieren."
                AiSuggestionMode.CUSTOM_PROMPT ->
                    "In dieser stillen Zuflucht entfalten sich Gedanken wie leuchtende Nebel im Kosmos – offen für Ihre nächsten inspirierenden Worte."
            }
            else -> when (mode) {
                AiSuggestionMode.FINISH_NOTE ->
                    "And so the thoughts come to rest like an anchor settling gently into the deep ocean floor. What was written here is no longer a fleeting impulse, but a quiet constellation etched across memory—a gentle reminder that peace is not found by rushing forward, but by resting fully in what is."
                AiSuggestionMode.EXPAND_CONTENT ->
                    "Beneath every line lies a deeper layer waiting to be explored, where the quiet solitude of deep space meets the rhythm of ocean tides. As we trace this idea further, it becomes evident that every challenge carries an unseen clarity, asking us only to breathe, observe without judgment, and allow our intuition to illuminate the uncharted horizon."
                AiSuggestionMode.KEY_IDEAS ->
                    "• Explore how quiet stillness acts as the foundation for breakthrough creative discoveries.\n• Trace the connection between oceanic depth and inner emotional resilience.\n• Contrast the ephemeral noise of everyday life with the timeless scale of cosmic patience.\n• Frame this core idea as a daily grounding ritual or personal mantra."
                AiSuggestionMode.CUSTOM_PROMPT ->
                    "In this quiet sanctuary, thoughts expand like celestial nebulae—soft, luminous, and rich with limitless possibilities waiting to be shaped by your words."
            }
        }
    }

    suspend fun suggestWritingPrompt(
        userFocus: String,
        lang: com.lampo.note.ui.AppLanguage = com.lampo.note.ui.LocaleManager.currentLanguage.value
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            val fallback = OfflinePrompts.getRandomPrompt()
            return@withContext "${fallback.promptText}\n\nStarter: \"${fallback.starterSentence}\""
        }

        try {
            val langInstruction = when (lang) {
                com.lampo.note.ui.AppLanguage.ARABIC -> "Respond strictly in rich, eloquent Arabic (العربية). Do not use English."
                com.lampo.note.ui.AppLanguage.JAPANESE -> "Respond strictly in beautiful, natural Japanese (日本語) with kanji/kana and Japanese punctuation. Do not use English."
                com.lampo.note.ui.AppLanguage.GERMAN -> "Respond strictly in eloquent German (Deutsch) with correct capitalization. Do not use English."
                else -> "Respond in rich, poetic English."
            }

            val prompt = """
                You are a poetic cosmic & deep ocean muse inside a relaxing celestial journal.
                $langInstruction
                Suggest an inspiring, deeply peaceful writing prompt with extensive vocabulary for someone writing about:
                "$userFocus".
                Keep it poetic, relaxing and thought-provoking. Include a starter sentence and 5-6 evocative words.
            """.trimIndent()

            val responseText = callGemini(apiKey, prompt)
            responseText.ifBlank {
                val fallback = OfflinePrompts.getRandomPrompt()
                "${fallback.promptText}\n\nStarter: \"${fallback.starterSentence}\""
            }
        } catch (e: Exception) {
            val fallback = OfflinePrompts.getRandomPrompt()
            "${fallback.promptText}\n\nStarter: \"${fallback.starterSentence}\""
        }
    }

    suspend fun continueWriting(
        currentTitle: String,
        currentContent: String,
        lang: com.lampo.note.ui.AppLanguage = com.lampo.note.ui.LocaleManager.currentLanguage.value
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        val offlineOptionsEn = listOf(
            """And as the silence settled like deep oceanic waters, the next thought took shape: what lay ahead was vast, uncharted, and illuminated by our own inner starlight. We breathed slowly, letting the celestial weightlessness carry away all haste, knowing that each word written in the dark becomes an indelible beacon of peace across the quiet night.""",
            """The quiet drifted forward in slow shimmering arcs, carrying the realization that stillness was not the absence of sound, but the presence of deep, sovereign peace. In this stillness, thoughts unspooled like silk threads through a calm ocean current, undisturbed by the tempest of the waking world.""",
            """The thoughts flowed onward like gentle luminous waves under an endless canopy of stars. Memory relaxed its grip, allowing the present moment to expand into infinite space, where every breath was a renewal and every sentence an anchor of clarity.""",
            """Beneath the surface of memory, there was a steady anchor holding every fragment of truth together in luminous harmony. Even in the deepest trenches of uncertainty, a quiet bioluminescence showed the way forward without hurry or fear.""",
            """Every breath invited a deeper clarity, as though the horizon itself had come to rest in this singular sanctuary. We observed our wandering ideas with gentle kindness, watching them crystallize into profound insights like constellations across the velvet sky."""
        )

        val offlineOptionsAr = listOf(
            """ومع هدوء السكون مثل مياه المحيط العميقة، تشكلت الفكرة التالية: ما يكمن أمامنا شاسع، ومضاء بنور نجومنا الداخلية. تنفسنا بهدوء عميق، تاركين خفة الفضاء الكوني تحمل عنا كل عناء وتسرع، موقنين بأن كل كلمة نخطها في هذا الهدوء تصبح منارة سلام أبدية عبر سماء الليل الهادئة.""",
            """انساب الهدوء إلى الأمام في أمواج مضيئة وادعة، حاملاً معه الإدراك بأن السكينة ليست غياب الصوت، بل هي حضور السلام والصفاء الخالص. في هذا السكون، تنبسط الأفكار كخيوط من حرير عبر تيار المحيط الهادئ، بعيداً عن صخب العالم وضجيجه.""",
            """تدفقت الأفكار كأمواج نورانية رقيقة تحت قبة لا متناهية من النجوم المتلألئة. تحررت الروح من أثقالها، مفسحة المجال للحظة الحاضرة لتتسع كفضاء رحب لا يعرف الحدود، حيث كل فكرة غيث من الطمأنينة.""",
            """تحت سطح الذاكرة، كان هناك مرساة ثابتة تمسك بكل لحظة صدق وهدوء في وئام بهيج. حتى في أعمق خنادق الحيرة، يشع نور داخلي ينير الدرب دونما عجل، ويهدي الخطى بسلام تام.""",
            """كل لحظة تأمل تدعو إلى وضوح أعمق ورؤية أكثر نقاءً، كأن الأفق بأسره قد استقر في هذا البوح الدافئ. نراقب أفكارنا بلطف ورقة، لنراها تتلألأ في سماء الخيال كالشهب الساحرة في ليلة صافية."""
        )

        val offlineOptionsJa = listOf(
            """深海の水のように静寂が満ちていく中、次の思考が形を成し始めました。目の前に広がる世界はどこまでも広大で、自らの内なる光に優しく照らされています。焦りを手放し、星々の重力に身を任せるように息を整えながら、静寂の中に紡がれる一文字一文字が確かな導きとなっていくのを感じました。""",
            """穏やかな波が光の弧を描いて進むように、静けさとは音の消失ではなく、満ち足りた安らぎの存在なのだという確信が広がります。この凪いだ海流の中で、解き放たれた想いは絹の糸のように滑らかにほどけ、心を満たしていきます。""",
            """果てしない星空の下、思考は清らかな波のように淀みなく流れていきます。過去へのこだわりは薄れ、今という瞬間がどこまでも広がり、一呼吸ごとに新たな活力が心に宿ります。""",
            """深い不確かさの淵にあっても、内側から湧き出る光が歩むべき道を穏やかに照らし出しています。焦ることなく、恐れることなく、確かな足取りで進んでいく静かな強さがここにあります。"""
        )

        val offlineOptionsDe = listOf(
            """Und während sich die Stille wie die Tiefen des Ozeans ausbreitete, nahm der nächste Gedanke Gestalt an: Was vor uns lag, war weit, unberührt und vom eigenen inneren Sternenlicht erleuchtet. Mit jedem ruhigen Atemzug verflog jede Hast, getragen von der Gewissheit, dass jedes geschriebene Wort zu einem Anker des Friedens wird.""",
            """Die Ruhe glitt in sanften, schimmernden Wellen dahin, begleitet von der Erkenntnis, dass Stille nicht die Abwesenheit von Klang ist, sondern die Gegenwart tiefen, unerschütterlichen Friedens. In dieser Gelassenheit flossen die Gedanken ungestört dahin.""",
            """Unter einem endlosen Sternenhimmel entfalteten sich die Ideen wie klare Wasserläufe. Die Gegenwart dehnte sich in einen unbegrenzten Raum aus, in dem jeder Satz neue Zuversicht und Klarheit schenkt."""
        )

        val selectedOfflineList = when (lang) {
            com.lampo.note.ui.AppLanguage.ARABIC -> offlineOptionsAr
            com.lampo.note.ui.AppLanguage.JAPANESE -> offlineOptionsJa
            com.lampo.note.ui.AppLanguage.GERMAN -> offlineOptionsDe
            else -> offlineOptionsEn
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext selectedOfflineList.random()
        }

        try {
            val langInstruction = when (lang) {
                com.lampo.note.ui.AppLanguage.ARABIC ->
                    "Respond strictly in rich, poetic, eloquent modern standard Arabic (العربية). Write a substantial, descriptive paragraph of 4 to 6 sentences filled with abundant inspiring words. Do not use English."
                com.lampo.note.ui.AppLanguage.JAPANESE ->
                    "Respond strictly in rich, poetic, natural Japanese (日本語). Write a substantial, descriptive paragraph of 4 to 6 sentences using proper kanji, kana and punctuation (。、「」). Do not use English."
                com.lampo.note.ui.AppLanguage.GERMAN ->
                    "Respond strictly in rich, poetic, eloquent German (Deutsch). Write a substantial, descriptive paragraph of 4 to 6 sentences with correct capitalization and grammar. Do not use English."
                else ->
                    "Respond in English. Write a generous, descriptive, deeply poetic continuation of 4 to 6 sentences (around 70-100 words) rich in celestial and oceanic imagery."
            }

            val prompt = """
                You are a tranquil, poetic co-writer inside a deep space ocean notebook.
                $langInstruction
                The writer has written:
                Title: $currentTitle
                Content so far:
                ${currentContent.takeLast(1200)}

                Generate a rich, beautifully extended continuation paragraph that provides a wealth of thoughtful words, relaxing metaphors, and serene imagery to keep their creative flow thriving.
            """.trimIndent()

            val responseText = callGemini(apiKey, prompt)
            responseText.ifBlank {
                selectedOfflineList.random()
            }
        } catch (e: Exception) {
            selectedOfflineList.random()
        }
    }

    private suspend fun callGemini(apiKey: String, promptText: String): String = withContext(Dispatchers.IO) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val jsonBody = JSONObject().apply {
            val contents = JSONArray().apply {
                put(JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().put("text", promptText))
                    }
                    put("parts", parts)
                })
            }
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.75)
                put("maxOutputTokens", 500)
            })
        }

        val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()
        val bodyString = response.body?.string() ?: ""

        if (!response.isSuccessful) {
            return@withContext ""
        }

        val responseJson = JSONObject(bodyString)
        val candidates = responseJson.optJSONArray("candidates")
        if (candidates != null && candidates.length() > 0) {
            val candidate = candidates.getJSONObject(0)
            val content = candidate.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            if (parts != null && parts.length() > 0) {
                return@withContext parts.getJSONObject(0).optString("text", "").trim()
            }
        }

        ""
    }
}
