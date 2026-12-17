/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.engine

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * WordSuggestionEngine provides unlimited, instantaneous, offline word completion
 * and predictive suggestions while writing notes, journals, stories, and poems.
 *
 * Supports both English and Arabic, incorporates personal user vocabulary learning,
 * and maintains casing automatically.
 */
object WordSuggestionEngine {

    private const val PREFS_NAME = "lampo_settings_prefs"
    private const val KEY_SUGGESTIONS_ENABLED = "key_word_suggestions_enabled"
    private const val MAX_LEARNED_WORDS = 2000

    private val _isSuggestionsEnabled = MutableStateFlow(true)
    val isSuggestionsEnabled: StateFlow<Boolean> = _isSuggestionsEnabled.asStateFlow()

    private var prefs: SharedPreferences? = null

    // Thread-safe bounded user-learned vocabulary
    private val learnedWords = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    fun init(context: Context) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        _isSuggestionsEnabled.value = sp.getBoolean(KEY_SUGGESTIONS_ENABLED, true)
    }

    fun setSuggestionsEnabled(enabled: Boolean) {
        _isSuggestionsEnabled.value = enabled
        prefs?.edit()?.putBoolean(KEY_SUGGESTIONS_ENABLED, enabled)?.apply()
    }

    private val TOKEN_REGEX = Regex("[\\s\\p{Punct}]+")

    /**
     * Feed user note text into the engine safely so it learns custom personal vocabulary without leaking memory.
     */
    fun learnFromText(text: String) {
        if (text.isBlank() || text.length > 30000) return
        try {
            if (learnedWords.size > MAX_LEARNED_WORDS) {
                // Keep set bounded to prevent memory bloat
                val iterator = learnedWords.iterator()
                var removed = 0
                while (iterator.hasNext() && removed < 500) {
                    iterator.next()
                    iterator.remove()
                    removed++
                }
            }
            val tokens = text.split(TOKEN_REGEX)
            for (token in tokens) {
                val clean = token.trim()
                if (clean.length in 2..30 && clean.none { it.isDigit() }) {
                    learnedWords.add(clean)
                }
            }
        } catch (_: Exception) {
            // Never crash
        }
    }

    /**
     * Extracts the active word prefix currently under or right before the cursor.
     */
    fun extractActivePrefix(text: String, cursorPosition: Int): String {
        if (text.isEmpty() || cursorPosition <= 0) return ""
        try {
            val safeCursor = cursorPosition.coerceIn(0, text.length)
            if (safeCursor == 0) return ""
            val textBeforeCursor = text.substring(0, safeCursor)
            val lastDelim = textBeforeCursor.indexOfLast { it.isWhitespace() || it in ".,;:!?'\"()[]{}<>/\\|~`#@$%^&*+-=" }
            return if (lastDelim == -1) {
                textBeforeCursor
            } else {
                textBeforeCursor.substring(lastDelim + 1)
            }
        } catch (_: Exception) {
            return ""
        }
    }

    /**
     * Returns an unlimited list of matched suggestions for the current prefix safely without throwing.
     */
    fun getSuggestions(prefix: String, maxResults: Int = 30): List<String> {
        try {
            val cleanPrefix = prefix.trim()
            if (cleanPrefix.isEmpty() || cleanPrefix.length > 30) return emptyList()

            val isArabic = cleanPrefix.any { it in '\u0600'..'\u06FF' }
            val firstChar = cleanPrefix.firstOrNull() ?: return emptyList()
            val isFirstUpper = firstChar.isUpperCase()
            val isAllUpper = cleanPrefix.length > 1 && cleanPrefix.all { it.isUpperCase() }
            val lowerPrefix = cleanPrefix.lowercase(Locale.ROOT)

            val results = LinkedHashSet<String>()

            // 1. High-priority learned user vocabulary
            for (word in learnedWords) {
                if (word.startsWith(cleanPrefix, ignoreCase = true) && !word.equals(cleanPrefix, ignoreCase = true)) {
                    results.add(formatCasing(word, isFirstUpper, isAllUpper))
                    if (results.size >= maxResults) return results.toList()
                }
            }

            // 2. Base dictionary search (starts-with exact matches)
            val sourceList = if (isArabic) ARABIC_DICTIONARY else ENGLISH_DICTIONARY
            for (word in sourceList) {
                if (word.startsWith(lowerPrefix) && word != lowerPrefix) {
                    results.add(formatCasing(word, isFirstUpper, isAllUpper))
                    if (results.size >= maxResults) return results.toList()
                }
            }

            // 3. Substring / contains matches if still sparse
            if (results.size < 15) {
                for (word in sourceList) {
                    if (word.contains(lowerPrefix) && !word.startsWith(lowerPrefix)) {
                        results.add(formatCasing(word, isFirstUpper, isAllUpper))
                        if (results.size >= maxResults) return results.toList()
                    }
                }
            }

            return results.toList()
        } catch (_: Exception) {
            return emptyList()
        }
    }

    private fun formatCasing(word: String, isFirstUpper: Boolean, isAllUpper: Boolean): String {
        return try {
            when {
                isAllUpper -> word.uppercase(Locale.ROOT)
                isFirstUpper -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                else -> word
            }
        } catch (_: Exception) {
            word
        }
    }

    // Comprehensive offline English vocabulary
    private val ENGLISH_DICTIONARY: List<String> = listOf(
        // Words starting with G (user requested: Good, Goon, God, Google, etc.)
        "good", "goon", "god", "google", "great", "going", "give", "go", "girl", "game", "get", "group", "grow",
        "green", "glow", "grace", "guide", "gentle", "grateful", "goal", "gather", "glimpse", "golden", "generate",
        "galaxy", "gaze", "gift", "glad", "glory", "grand", "ground", "guard", "guess", "genuine", "gleam", "genius",
        "gourmet", "guardian", "generous", "gravity", "gardener", "gateway", "gentleman", "glamour", "glider", "globe",
        "glorious", "glowworm", "godfather", "godmother", "godsend", "goldfish", "gondola", "goodbye", "goodness",
        "goodwill", "gorgeous", "governance", "government", "governor", "gracious", "gradual", "graduate", "graffiti",
        "grammar", "granite", "graphics", "gratitude", "greatness", "greenhouse", "greeting", "grenade", "gridlock",
        "grief", "gripping", "grocer", "groove", "groundwork", "growth", "guarantee", "guidance", "guideline", "guilt",
        "guitar", "gusto", "gymnast", "gains", "galore", "gambit", "garrison", "gasoline", "gauze", "gearshift",

        // Words starting with A
        "about", "above", "accept", "achieve", "action", "active", "actually", "address", "admire", "adventure",
        "aesthetic", "after", "again", "against", "ageless", "agreement", "ahead", "alchemy", "alive", "allow",
        "almost", "alone", "along", "already", "always", "amazing", "ambition", "ancient", "angel", "animation",
        "answer", "anticipation", "anyway", "apology", "appear", "appreciation", "approach", "archive", "ardent",
        "arena", "arise", "around", "arrival", "artist", "ascend", "aspect", "aspiration", "atmosphere", "attempt",
        "attitude", "attract", "authentic", "author", "autumn", "awakening", "awareness", "awesome", "azure",

        // Words starting with B
        "balance", "banner", "barely", "beauty", "become", "before", "begin", "behold", "belief", "belong",
        "beloved", "beneath", "benefit", "beside", "beyond", "billion", "biography", "bizarre", "blessing", "bliss",
        "blossom", "blueprint", "boldness", "bounty", "boundary", "bravery", "breathe", "breeze", "bright", "brilliant",
        "brother", "bubble", "building", "burden", "butterfly",

        // Words starting with C
        "calm", "camera", "canvas", "capture", "careful", "cascade", "catalyst", "celebrate", "celestial", "center",
        "century", "certain", "challenge", "champion", "chapter", "character", "charm", "cherish", "childhood", "choice",
        "chronicle", "cinema", "circle", "clarity", "classic", "clean", "clear", "clever", "climate", "climb", "clock",
        "clouds", "coastal", "coffee", "cognition", "coherence", "collect", "colour", "comfort", "command", "community",
        "compassion", "complete", "compose", "concept", "conclusion", "confidence", "connection", "conscious", "constant",
        "contemplate", "continue", "courage", "cozy", "create", "creativity", "crescent", "crystal", "culture", "curiosity",

        // Words starting with D
        "daily", "dance", "danger", "daring", "darkness", "daylight", "dazzle", "deadline", "decide", "decision",
        "declaration", "deep", "delicate", "delight", "deliver", "depth", "describe", "design", "desire", "destiny",
        "detail", "determination", "develop", "devotion", "dialogue", "diamond", "diary", "difference", "dimension",
        "direction", "discover", "discovery", "distinct", "diversity", "divine", "document", "domain", "dream", "dynamic",

        // Words starting with E
        "eager", "early", "earth", "echo", "eclipse", "ecstasy", "editor", "educate", "effervescent", "effort",
        "elegance", "element", "elevation", "eloquent", "embrace", "emerald", "emotion", "empathy", "empire",
        "empower", "enchant", "encourage", "endless", "energy", "engage", "enhance", "enjoy", "enlighten", "enough",
        "enterprise", "enthusiasm", "epic", "epiphany", "equality", "equator", "essence", "essential", "eternal",
        "ethereal", "evaluate", "evening", "everyday", "evolution", "exceed", "excellent", "exclusive", "expand",
        "expect", "experience", "explore", "expression", "exquisite",

        // Words starting with F
        "fabulous", "faithful", "family", "famous", "fantastic", "fascinate", "father", "favorite", "fearless",
        "feather", "feeling", "felicity", "fellowship", "fiction", "fidelity", "fiery", "figure", "filter", "finally",
        "finite", "firelight", "first", "flame", "flavor", "flicker", "flight", "flourish", "flower", "fluent",
        "flying", "focus", "folklore", "follow", "fondness", "forever", "forgive", "formula", "fortune", "forward",
        "foundation", "fragile", "fragrance", "freedom", "frequency", "friend", "friendship", "frontier", "fruitful",
        "fulfillment", "fundamental", "future",

        // Words starting with H
        "habit", "harmony", "harvest", "haven", "healing", "heart", "heaven", "height", "hero", "hidden",
        "highlight", "historic", "holiday", "holistic", "honest", "honor", "horizon", "hospitality", "humanity",
        "humble", "humor", "hurricane", "hypnotic",

        // Words starting with I
        "idea", "ideal", "identify", "identity", "illumination", "illustrate", "imagination", "immense", "impact",
        "imperative", "impress", "improve", "incentive", "include", "independent", "infinite", "influence", "inform",
        "ingenious", "inherent", "initiate", "innocence", "innovation", "insight", "inspire", "inspiration", "instant",
        "intellect", "intensity", "intention", "interest", "internal", "intimate", "intrigue", "intuition", "invent",
        "invincible", "invisible", "invitation", "island", "iteration",

        // Words starting with J
        "journey", "joyful", "jubilant", "judgment", "juice", "jump", "jungle", "jurisdiction", "justice", "justify",

        // Words starting with K
        "keen", "keeper", "kernel", "keyboard", "kindle", "kindness", "kinetic", "kingdom", "kiss", "kitchen",
        "knight", "knowledge", "known",

        // Words starting with L
        "labyrinth", "language", "lantern", "laughter", "launch", "lavender", "layout", "leader", "learning",
        "legacy", "legend", "leisure", "lesson", "letter", "liberty", "library", "lifestyle", "light", "lightning",
        "limitless", "linger", "listening", "literature", "lively", "logic", "longevity", "lullaby", "luminous",
        "luxury", "lyrical",

        // Words starting with M
        "magic", "magnificent", "majestic", "majority", "manuscript", "marvel", "masterpiece", "material", "meaning",
        "measure", "meditation", "melody", "memory", "mental", "mentor", "message", "metaphor", "midnight", "mindful",
        "miracle", "mission", "modern", "moment", "monument", "morning", "mother", "motion", "motivate", "mountain",
        "movement", "multiverse", "music", "mystery", "mystical", "mythology",

        // Words starting with N
        "narrative", "natural", "nature", "navigate", "nebula", "necessary", "nectar", "network", "neutral", "newborn",
        "nightfall", "nimble", "nirvana", "noble", "nocturnal", "normal", "nostalgia", "notable", "notice", "novel",
        "nuance", "nurture",

        // Words starting with O
        "oasis", "objective", "observation", "observe", "obtain", "obvious", "ocean", "offering", "omnipresent",
        "ongoing", "openness", "opinion", "opportunity", "optimism", "opulent", "oracle", "orbital", "orchestra",
        "order", "organic", "origin", "original", "outcomes", "outline", "outlook", "outstanding", "overcome",

        // Words starting with P
        "pacific", "painting", "palace", "panoramic", "paradise", "paradox", "parallel", "passion", "patience",
        "peaceful", "penmanship", "perception", "perfect", "perform", "permanent", "perspective", "phantom",
        "philosophy", "photograph", "phrase", "picture", "pioneer", "planet", "playful", "pleasant", "poetic",
        "poetry", "polar", "polish", "positive", "potential", "powerful", "practice", "praise", "precious",
        "predict", "premier", "presence", "preserve", "prestige", "primary", "pristine", "progress", "prolific",
        "promise", "prophecy", "prosper", "protect", "proverb", "psychology", "publish", "pure", "purpose", "puzzle",

        // Words starting with Q
        "quaint", "qualification", "quality", "quantum", "quarry", "quartz", "queen", "quench", "query", "quest",
        "question", "quickness", "quiet", "quintessential", "quiver", "quotation",

        // Words starting with R
        "radiance", "radiant", "rainbow", "random", "rapture", "rare", "reaction", "reader", "reading", "reality",
        "realm", "reason", "receptive", "recognize", "recollection", "record", "recovery", "refine", "reflect",
        "reflection", "refresh", "refuge", "regal", "regenerate", "rejoice", "relate", "relationship", "relax",
        "release", "reliable", "relief", "remarkable", "remember", "reminisce", "renaissance", "renewal", "resilience",
        "resonance", "respect", "restore", "reveal", "reverie", "reward", "rhapsody", "rhythm", "richness", "ripple",
        "rising", "ritual", "romance", "romantic", "rooted", "royalty", "rubies",

        // Words starting with S
        "sacred", "sanctuary", "sapphire", "satisfy", "scenery", "scenic", "scholar", "science", "screenplay",
        "script", "sculpture", "season", "seclusion", "secret", "security", "seeking", "serenade", "serene",
        "serenity", "shadow", "shimmer", "shining", "silence", "silent", "silver", "simplicity", "sincere",
        "sincerity", "sketch", "skies", "solace", "solar", "solitude", "soul", "source", "space", "sparkle",
        "special", "spectrum", "spirit", "spiritual", "splendor", "spontaneous", "starlight", "statement", "story",
        "strength", "structure", "success", "sunlight", "sunrise", "sunset", "superb", "supreme", "surface",
        "surpass", "surprise", "surrender", "sweetness", "symbol", "symphony",

        // Words starting with T
        "talent", "tangible", "tapestry", "tasteful", "teacher", "teamwork", "temple", "tender", "tenacity",
        "thankful", "theater", "theme", "theory", "thinking", "thought", "thrive", "timeless", "together", "tranquil",
        "tranquility", "transcend", "transform", "treasure", "triumph", "true", "trust", "twilight",

        // Words starting with U
        "ultimate", "unbroken", "unconditional", "uncover", "understand", "understanding", "undivided", "unfurl",
        "unify", "unique", "unity", "universal", "universe", "unlimited", "unravel", "unseen", "unveil", "uplift",
        "urban", "urgent", "useful", "utopia",

        // Words starting with V
        "valiant", "valid", "valley", "valuable", "vanish", "vapor", "variety", "vault", "vector", "veil", "velocity",
        "velvet", "venerable", "venture", "veracity", "veranda", "verdant", "verdict", "verify", "verity", "verse",
        "version", "vessel", "veteran", "vibrant", "vibrate", "vibration", "vicinity", "victory", "video", "vigil",
        "vigor", "vintage", "violet", "violin", "virtue", "virtuous", "vision", "visionary", "visit", "visual",
        "vital", "vitality", "vivid", "vocal", "vogue", "voice", "volcano", "volume", "voluntary", "voyage",

        // Words starting with W
        "wander", "warmth", "warrior", "watchful", "waterfall", "wavelength", "wealth", "welcome", "whisper",
        "wholesome", "wilderness", "wind", "wisdom", "wish", "wonder", "wonderful", "words", "world", "worship",
        "worthwhile", "writer", "writing",

        // Words starting with X, Y, Z
        "xenon", "xylophone", "yearning", "yesterday", "yielding", "youth", "zenith", "zephyr", "zero", "zest", "zodiac"
    )

    // Comprehensive offline Arabic vocabulary
    private val ARABIC_DICTIONARY: List<String> = listOf(
        "أمل", "إلهام", "إبداع", "إحساس", "إشراق", "إيمان", "اتزان", "ابتسامة", "ابتهال", "احتضان",
        "احترام", "اختيار", "استرخاء", "استقرار", "استكشاف", "اطمئنان", "اعتزاز", "افتتان", "افكار",
        "التقاء", "انتماء", "انسجام", "انشراح", "انطلاق", "انعكاس", "انفتاح", "انهمار", "ايام", "ايجابية",
        "بحر", "بداية", "بدر", "براءة", "بريق", "بساطة", "بسمة", "بصيرة", "بهجة", "بيان",
        "تأمل", "تاريخ", "تجدد", "تحفيز", "تسامح", "تسبيح", "تطوير", "تعاون", "تفاؤل", "تفرد",
        "تفوق", "تفكير", "تكامل", "تناغم", "توازن", "توكل", "تيسير",
        "ثبات", "ثقة", "ثقافة", "ثناء", "ثوابت",
        "جمال", "جنة", "جهد", "جوهر", "جود", "جديد", "جسور", "جاذبية",
        "حب", "حياة", "حكمة", "حلم", "حرية", "حضور", "حنان", "حوار", "حقيقة",
        "خير", "خيال", "خواطر", "خلود", "خشوع", "خطوة", "خريطة",
        "دعاء", "دفء", "دروب", "دوام", "دقة", "دليل", "دهشة",
        "ذكرى", "ذكاء", "ذوق", "ذهبي",
        "روح", "رحمة", "رحلة", "رؤية", "رقة", "رقي", "راحة", "رجاء", "رضا", "رنين",
        "زهور", "زمان", "زيادة", "زاهي",
        "سلام", "سكينة", "سعادة", "سماء", "سحر", "سرور", "سطور", "سكون", "سفر", "سعي",
        "شمس", "شوق", "شغف", "شعور", "شعر", "شكرا", "شجاعة", "شروق", "شفافية",
        "صباح", "صبر", "صفاء", "صدق", "صمت", "صداقة", "صعود", "صوت",
        "ضوء", "ضمير", "ضياء",
        "طبيعة", "طاقة", "طمأنينة", "طموح", "طريق", "طيبة", "طهارة",
        "ظلال", "ظهور",
        "عطاء", "عزيمة", "عالم", "عقل", "عين", "عبير", "عهد", "عناق", "عاطفة", "عمق",
        "غيم", "غناء", "غربة", "غفران", "غاية",
        "فكر", "فكرة", "فضاء", "فرح", "فجر", "فن", "فهم", "فريد", "فلسفة", "فيض",
        "قلب", "قلم", "قمر", "قصيدة", "قصة", "قوة", "قيمة", "قراءة", "قدرة",
        "كتاب", "كلمة", "كان", "كبير", "كل", "كون", "كيف", "كريم", "كثير", "كلام", "كتابة", "كوكب",
        "لطف", "لحظة", "لقاء", "لمسة", "لوحة", "لغات", "لمعان",
        "محبة", "معرفة", "موسيقى", "مستقبل", "مجد", "مشاعر", "معنى", "مسار", "مطر", "منارة", "مودة",
        "نور", "نجاح", "نغم", "نقاء", "نسمة", "نبض", "نجم", "نهضة", "نصيحة",
        "هدوء", "همس", "هداية", "همة", "هبة", "هناء",
        "ورد", "وفاء", "وطن", "وضوح", "وعي", "وجد", "وداد", "وئام",
        "يقين", "يوم", "ينبوع", "يسر"
    )
}
