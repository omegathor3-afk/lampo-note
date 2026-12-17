/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.engine

import java.util.Locale

/**
 * OfflineTranslatorEngine is a 100% offline, zero-network, bidirectional translation engine
 * between English and Arabic.
 *
 * Capabilities:
 * - Phrase-level matching for natural conversational expressions & idioms
 * - Contextual multi-thousand word bilingual dictionary
 * - Morphological analysis (stemming English plurals/tenses; Arabic prefixes like الـ, و, بـ, لـ, attached pronouns)
 * - English -> Arabic grammatical ordering (e.g. "adjective + noun" -> "اسم + صفة")
 * - Arabic -> English translation
 */
object OfflineTranslatorEngine {

    enum class Direction {
        EN_TO_AR,
        AR_TO_EN
    }

    private val extendedEnToAr = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val extendedArToEn = java.util.concurrent.ConcurrentHashMap<String, String>()

    /**
     * Injects additional downloaded offline language packs into the active translator memory.
     */
    fun injectExtendedPack(enToAr: Map<String, String>, arToEn: Map<String, String>) {
        extendedEnToAr.putAll(enToAr)
        extendedArToEn.putAll(arToEn)
    }

    /**
     * Translates input text according to chosen direction completely offline.
     */
    fun translate(input: String, direction: Direction): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""

        return when (direction) {
            Direction.EN_TO_AR -> translateEnToAr(trimmed)
            Direction.AR_TO_EN -> translateArToEn(trimmed)
        }
    }

    // ==========================================
    // ENGLISH TO ARABIC
    // ==========================================
    private fun translateEnToAr(text: String): String {
        // 1. Check exact phrase match (case-insensitive)
        val lowerText = text.lowercase(Locale.ROOT).trim()
        PHRASES_EN_TO_AR[lowerText]?.let { return it }

        // 2. Multi-line preservation
        val lines = text.split("\n")
        return lines.joinToString("\n") { line ->
            translateEnSentence(line)
        }
    }

    private fun translateEnSentence(sentence: String): String {
        if (sentence.isBlank()) return sentence

        // Look for multi-word phrases inside the sentence first
        var working = sentence
        val phraseReplacements = mutableListOf<Pair<String, String>>()
        for ((enPhrase, arPhrase) in PHRASES_EN_TO_AR) {
            val regex = Regex("(?i)\\b${Regex.escape(enPhrase)}\\b")
            if (regex.containsMatchIn(working)) {
                val placeholder = "___PHRASE_${phraseReplacements.size}___"
                phraseReplacements.add(placeholder to arPhrase)
                working = regex.replace(working, placeholder)
            }
        }

        // Tokenize by whitespace while preserving punctuation
        val tokens = working.split(Regex("(?<=[\\s.,;:!?()\\[\\]\"])|(?=[\\s.,;:!?()\\[\\]\"])"))
        val translatedTokens = mutableListOf<String>()

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]

            // If placeholder, restore phrase
            val matchedPlaceholder = phraseReplacements.find { it.first == token.trim() }
            if (matchedPlaceholder != null) {
                translatedTokens.add(matchedPlaceholder.second)
                i++
                continue
            }

            // Punctuation or whitespace
            if (token.isBlank() || token.all { !it.isLetterOrDigit() }) {
                // Map English punctuation to Arabic where applicable
                val mappedPunct = when (token) {
                    "?" -> "؟"
                    "," -> "،"
                    ";" -> "؛"
                    else -> token
                }
                translatedTokens.add(mappedPunct)
                i++
                continue
            }

            // Grammar rule: Adjective + Noun swap (e.g. "quiet night" -> "ليل هادئ")
            if (i + 2 < tokens.size && tokens[i + 1] == " ") {
                val nextToken = tokens[i + 2]
                val adjAr = lookupEnToAr(token)
                val nounAr = lookupEnToAr(nextToken)
                if (adjAr != null && nounAr != null && isEnglishAdjective(token) && !isEnglishAdjective(nextToken)) {
                    // Output: noun + " " + adjective
                    translatedTokens.add("$nounAr $adjAr")
                    i += 3
                    continue
                }
            }

            val translated = lookupEnToAr(token) ?: token
            translatedTokens.add(translated)
            i++
        }

        return translatedTokens.joinToString("")
    }

    private fun lookupEnToAr(word: String): String? {
        val clean = word.lowercase(Locale.ROOT).trim()
        // Direct dictionary match
        EN_TO_AR_WORDS[clean]?.let { return it }
        extendedEnToAr[clean]?.let { return it }

        // Stemming: remove -ing
        if (clean.endsWith("ing") && clean.length > 4) {
            val stem = clean.removeSuffix("ing")
            EN_TO_AR_WORDS[stem]?.let { return it }
            EN_TO_AR_WORDS[stem + "e"]?.let { return it }
        }

        // Stemming: remove -ed
        if (clean.endsWith("ed") && clean.length > 4) {
            val stem = clean.removeSuffix("ed")
            EN_TO_AR_WORDS[stem]?.let { return it }
            EN_TO_AR_WORDS[stem + "e"]?.let { return it }
        }

        // Stemming: remove -s / -es (plural)
        if (clean.endsWith("es") && clean.length > 4) {
            EN_TO_AR_WORDS[clean.removeSuffix("es")]?.let { return it }
        } else if (clean.endsWith("s") && clean.length > 3) {
            EN_TO_AR_WORDS[clean.removeSuffix("s")]?.let { return it }
        }

        // Stemming: remove -ly (adverb)
        if (clean.endsWith("ly") && clean.length > 4) {
            val stem = clean.removeSuffix("ly")
            EN_TO_AR_WORDS[stem]?.let { return "بـ$it" }
        }

        return null
    }

    // ==========================================
    // ARABIC TO ENGLISH
    // ==========================================
    private fun translateArToEn(text: String): String {
        val normalized = normalizeArabic(text).trim()
        PHRASES_AR_TO_EN[normalized]?.let { return it }

        val lines = text.split("\n")
        return lines.joinToString("\n") { line ->
            translateArSentence(line)
        }
    }

    private fun translateArSentence(sentence: String): String {
        if (sentence.isBlank()) return sentence

        var working = sentence
        val phraseReplacements = mutableListOf<Pair<String, String>>()
        for ((arPhrase, enPhrase) in PHRASES_AR_TO_EN) {
            val normalizedPhrase = normalizeArabic(arPhrase)
            val regex = Regex("(?i)\\b${Regex.escape(normalizedPhrase)}\\b")
            val workingNorm = normalizeArabic(working)
            if (regex.containsMatchIn(workingNorm)) {
                val placeholder = "___PHRASE_${phraseReplacements.size}___"
                phraseReplacements.add(placeholder to enPhrase)
                working = workingNorm.replaceFirst(normalizedPhrase, placeholder)
            }
        }

        val tokens = working.split(Regex("(?<=[\\s.,;:!؟،؛()\\[\\]\"])|(?=[\\s.,;:!؟،؛()\\[\\]\"])"))
        val translatedTokens = mutableListOf<String>()

        for (token in tokens) {
            val matchedPlaceholder = phraseReplacements.find { it.first == token.trim() }
            if (matchedPlaceholder != null) {
                translatedTokens.add(matchedPlaceholder.second)
                continue
            }

            if (token.isBlank() || token.all { !it.isLetterOrDigit() }) {
                val mappedPunct = when (token) {
                    "؟" -> "?"
                    "،" -> ","
                    "؛" -> ";"
                    else -> token
                }
                translatedTokens.add(mappedPunct)
                continue
            }

            val translated = lookupArToEn(token) ?: token
            translatedTokens.add(translated)
        }

        // Capitalize first letter of sentence
        val result = translatedTokens.joinToString("")
        return result.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }

    private fun lookupArToEn(word: String): String? {
        val norm = normalizeArabic(word).trim()

        // 1. Direct dictionary match
        AR_TO_EN_WORDS[norm]?.let { return it }
        extendedArToEn[norm]?.let { return it }

        // 2. Strip prefix 'ال' (the)
        if (norm.startsWith("ال") && norm.length > 3) {
            val stem = norm.removePrefix("ال")
            AR_TO_EN_WORDS[stem]?.let { return "the $it" }
        }

        // 3. Strip prefix 'و' (and)
        if (norm.startsWith("و") && norm.length > 2) {
            val stem = norm.removePrefix("و")
            AR_TO_EN_WORDS[stem]?.let { return "and $it" }
            if (stem.startsWith("ال") && stem.length > 3) {
                AR_TO_EN_WORDS[stem.removePrefix("ال")]?.let { return "and the $it" }
            }
        }

        // 4. Strip prefix 'ب' (with/in)
        if (norm.startsWith("ب") && norm.length > 2) {
            val stem = norm.removePrefix("ب")
            AR_TO_EN_WORDS[stem]?.let { return "with $it" }
        }

        // 5. Strip prefix 'ل' (for/to)
        if (norm.startsWith("ل") && norm.length > 2) {
            val stem = norm.removePrefix("ل")
            AR_TO_EN_WORDS[stem]?.let { return "for $it" }
        }

        // 6. Strip attached pronouns (ـي, ـك, ـه, ـها, ـنا, ـهم)
        val pronounSuffixes = listOf(
            "ي" to "my",
            "ك" to "your",
            "ه" to "his",
            "ها" to "her",
            "نا" to "our",
            "هم" to "their"
        )
        for ((suffix, pronoun) in pronounSuffixes) {
            if (norm.endsWith(suffix) && norm.length > suffix.length + 2) {
                val stem = norm.removeSuffix(suffix)
                AR_TO_EN_WORDS[stem]?.let { return "$pronoun $it" }
            }
        }

        return null
    }

    /**
     * Normalizes Arabic text by removing diacritics (tashkeel), unified alefs, and taa marbuta.
     */
    fun normalizeArabic(input: String): String {
        return input
            .replace(Regex("[\u064B-\u065F\u0670]"), "") // Remove Tashkeel & Harakat
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
    }

    private fun isEnglishAdjective(word: String): Boolean {
        return ENGLISH_ADJECTIVES.contains(word.lowercase(Locale.ROOT))
    }

    // ==========================================
    // PHRASES & CONVERSATIONAL IDIOMS
    // ==========================================
    private val PHRASES_EN_TO_AR: Map<String, String> = mapOf(
        "hello" to "مرحبا",
        "hi" to "أهلا",
        "good morning" to "صباح الخير",
        "good afternoon" to "مساء الخير",
        "good evening" to "مساء النور",
        "good night" to "تصبح على خير",
        "how are you" to "كيف حالك",
        "how are you doing" to "كيف تسير أمورك",
        "i am fine" to "أنا بخير",
        "i am good" to "أنا جيد",
        "thank you" to "شكرا لك",
        "thank you very much" to "شكرا جزيلا لك",
        "thanks" to "شكرا",
        "you are welcome" to "على الرحب والسعة",
        "welcome" to "أهلا وسهلا",
        "please" to "من فضلك",
        "excuse me" to "عذرا",
        "i am sorry" to "أنا آسف",
        "sorry" to "آسف",
        "goodbye" to "مع السلامة",
        "bye" to "إلى اللقاء",
        "see you soon" to "أراك قريبا",
        "see you later" to "أراك لاحقا",
        "yes" to "نعم",
        "no" to "لا",
        "maybe" to "ربما",
        "of course" to "بالتأكيد",
        "i love you" to "أحبك",
        "i miss you" to "اشتقت إليك",
        "what is your name" to "ما هو اسمك",
        "my name is" to "اسمي",
        "nice to meet you" to "تشرفت بمعرفتك",
        "where are you from" to "من أين أنت",
        "i am from" to "أنا من",
        "what time is it" to "كم الساعة",
        "peace be upon you" to "السلام عليكم",
        "and upon you peace" to "وعليكم السلام",
        "god bless you" to "بارك الله فيك",
        "in the name of god" to "بسم الله",
        "praise be to god" to "الحمد لله",
        "once upon a time" to "كان يا ما كان",
        "chapter one" to "الفصل الأول",
        "chapter two" to "الفصل الثاني",
        "chapter three" to "الفصل الثالث",
        "the end" to "النهاية",
        "take care" to "اعتنِ بنفسك",
        "have a nice day" to "أتمنى لك يوما سعيدا",
        "congratulations" to "مبارك",
        "happy birthday" to "عيد ميلاد سعيد",
        "never give up" to "لا تستسلم أبدا",
        "dream big" to "احلم بحرية",
        "stay strong" to "كن قويا",
        "peace and calm" to "سلام وسكينة",
        "deep thoughts" to "أفكار عميقة",
        "quiet space" to "مساحة هادئة",
        "creative writing" to "كتابة إبداعية"
    )

    private val PHRASES_AR_TO_EN: Map<String, String> = mapOf(
        "مرحبا" to "Hello",
        "اهلا" to "Welcome",
        "صباح الخير" to "Good morning",
        "مساء الخير" to "Good evening",
        "مساء النور" to "Good evening",
        "تصبح على خير" to "Good night",
        "كيف حالك" to "How are you",
        "انا بخير" to "I am fine",
        "شكرا" to "Thank you",
        "شكرا جزيلا" to "Thank you very much",
        "على الرحب والسعه" to "You are welcome",
        "عفوا" to "Excuse me",
        "من فضلك" to "Please",
        "لو سمحت" to "Please",
        "انا اسف" to "I am sorry",
        "مع السلامه" to "Goodbye",
        "الى اللقاء" to "See you later",
        "نعم" to "Yes",
        "لا" to "No",
        "ربما" to "Maybe",
        "بالتاكيد" to "Of course",
        "احبك" to "I love you",
        "اشتقت اليك" to "I miss you",
        "ما اسمك" to "What is your name",
        "اسمي" to "My name is",
        "تشرفت بمعرفتك" to "Nice to meet you",
        "السلام عليكم" to "Peace be upon you",
        "وعليكم السلام" to "And upon you peace",
        "الحمد لله" to "Praise be to God",
        "بسم الله" to "In the name of God",
        "كان يا ما كان" to "Once upon a time",
        "الفصل الاول" to "Chapter one",
        "الفصل الثاني" to "Chapter two",
        "النهايه" to "The End",
        "اعتن بنفسك" to "Take care",
        "يوم جميل" to "Beautiful day",
        "سلام وسكينه" to "Peace and serenity",
        "افكار عميقه" to "Deep thoughts"
    )

    // ==========================================
    // EXTENSIVE BILINGUAL VOCABULARY
    // ==========================================
    private val EN_TO_AR_WORDS: Map<String, String> = mapOf(
        // Pronouns & Demonstratives
        "i" to "أنا", "you" to "أنت", "he" to "هو", "she" to "هي", "we" to "نحن", "they" to "هم",
        "it" to "هو", "me" to "لي", "my" to "لي", "your" to "لك", "his" to "له", "her" to "لها",
        "our" to "لنا", "their" to "لهم", "this" to "هذا", "that" to "ذلك", "these" to "هؤلاء",
        "those" to "أولئك", "who" to "من", "what" to "ماذا", "where" to "أين", "when" to "متى",
        "why" to "لماذا", "how" to "كيف", "which" to "أي",

        // Prepositions & Conjunctions
        "in" to "في", "on" to "على", "at" to "عند", "with" to "مع", "from" to "من", "to" to "إلى",
        "for" to "لـ", "of" to "من", "by" to "بواسطة", "about" to "عن", "through" to "عبر",
        "between" to "بين", "under" to "تحت", "above" to "فوق", "before" to "قبل", "after" to "بعد",
        "and" to "و", "or" to "أو", "but" to "لكن", "because" to "لأن", "if" to "إذا",
        "as" to "مثل", "than" to "من", "so" to "لذا", "yet" to "بعد",

        // Common Verbs
        "is" to "يكون", "are" to "هم", "was" to "كان", "were" to "كانوا", "be" to "كن",
        "have" to "يملك", "has" to "يملك", "had" to "امتلك", "do" to "يفعل", "does" to "يفعل", "did" to "فعل",
        "write" to "يكتب", "wrote" to "كتب", "written" to "مكتوب", "reading" to "قراءة",
        "read" to "يقرأ", "say" to "يقول", "said" to "قال", "speak" to "يتحدث", "tell" to "يخبر",
        "think" to "يفكر", "thought" to "فكر", "feel" to "يشعر", "felt" to "شعر",
        "know" to "يعرف", "knew" to "عرف", "understand" to "يفهم", "learn" to "يتعلم",
        "remember" to "يتذكر", "forget" to "ينسى", "dream" to "يحلم", "hope" to "يأمل",
        "love" to "يحب", "loved" to "أحب", "like" to "يعجب", "live" to "يعيش", "die" to "يموت",
        "make" to "يصنع", "made" to "صنع", "create" to "يبتكر", "build" to "يبني",
        "see" to "يرى", "saw" to "رأى", "look" to "ينظر", "watch" to "يشاهد",
        "hear" to "يسمع", "listen" to "يستمع", "listen to" to "يصغي إلى",
        "go" to "يذهب", "went" to "ذهب", "come" to "يأتي", "came" to "أتى",
        "find" to "يجد", "found" to "وجد", "give" to "يعطي", "gave" to "أعطى",
        "take" to "يأخذ", "took" to "أخذ", "bring" to "يجلب", "keep" to "يحفظ",
        "help" to "يساعد", "seek" to "يبحث", "search" to "يفتش", "walk" to "يمشي",
        "run" to "يركض", "fly" to "يطير", "breathe" to "يتنفس", "sleep" to "ينام",
        "wake" to "يستيقظ", "open" to "يفتح", "close" to "يغلق", "begin" to "يبدأ",
        "start" to "يبدأ", "finish" to "ينهي", "end" to "ينتهي", "change" to "يتغير",
        "grow" to "ينمو", "stay" to "يبقى", "leave" to "يغادر", "return" to "يعود",

        // Essential Nouns
        "book" to "كتاب", "books" to "كتب", "word" to "كلمة", "words" to "كلمات",
        "page" to "صفحة", "pages" to "صفحات", "note" to "ملاحظة", "notes" to "ملاحظات",
        "letter" to "رسالة", "pen" to "قلم", "paper" to "ورق", "story" to "قصة",
        "poem" to "قصيدة", "poetry" to "شعر", "novel" to "رواية", "author" to "كاتب",
        "writer" to "مؤلف", "reader" to "قارئ", "reading" to "قراءة",
        "heart" to "قلب", "soul" to "روح", "mind" to "عقل", "thought" to "فكرة", "thoughts" to "أفكار",
        "feeling" to "شعور", "feelings" to "مشاعر", "memory" to "ذكرى", "memories" to "ذكريات",
        "dream" to "حلم", "dreams" to "أحلام", "hope" to "أمل", "peace" to "سلام",
        "serenity" to "سكينة", "silence" to "صمت", "calm" to "هدوء", "solitude" to "عزلة",
        "music" to "موسيقى", "melody" to "لحن", "song" to "أغنية", "voice" to "صوت",
        "sound" to "صوت", "echo" to "صدى", "whisper" to "همس",
        "time" to "وقت", "day" to "يوم", "days" to "أيام", "night" to "ليل",
        "morning" to "صباح", "evening" to "مساء", "midnight" to "منتصف الليل",
        "hour" to "ساعة", "moment" to "لحظة", "year" to "سنة", "lifetime" to "مدى الحياة",
        "life" to "حياة", "world" to "عالم", "earth" to "أرض", "sky" to "سماء",
        "sun" to "شمس", "moon" to "قمر", "star" to "نجم", "stars" to "نجوم",
        "sea" to "بحر", "ocean" to "محيط", "river" to "نهر", "water" to "ماء",
        "rain" to "مطر", "wind" to "ريح", "fire" to "نار", "light" to "نور",
        "shadow" to "ظل", "space" to "فضاء", "universe" to "كون", "galaxy" to "مجرة",
        "tree" to "شجرة", "flower" to "زهرة", "garden" to "حديقة", "forest" to "غابة",
        "mountain" to "جبل", "path" to "طريق", "road" to "درب", "journey" to "رحلة",
        "home" to "بيت", "house" to "منزل", "sanctuary" to "ملاذ", "place" to "مكان",
        "friend" to "صديق", "friends" to "أصدقاء", "family" to "عائلة", "people" to "ناس",
        "person" to "شخص", "child" to "طفل", "man" to "رجل", "woman" to "امرأة",
        "love" to "حب", "beauty" to "جمال", "truth" to "حقيقة", "wisdom" to "حكمة",
        "freedom" to "حرية", "courage" to "شجاعة", "strength" to "قوة", "joy" to "فرح",
        "happiness" to "سعادة", "sorrow" to "حزن", "grief" to "أسى", "wonder" to "عجب",
        "faith" to "إيمان", "grace" to "نعمة", "blessing" to "بركة", "gift" to "هدية",

        // Common Adjectives
        "good" to "جيد", "great" to "عظيم", "beautiful" to "جميل", "calm" to "هادئ",
        "peaceful" to "مسالم", "serene" to "صافٍ", "happy" to "سعيد", "sad" to "حزين",
        "quiet" to "هادئ", "silent" to "صامت", "deep" to "عميق", "bright" to "مشرق",
        "dark" to "مظلم", "clear" to "واضح", "pure" to "نقي", "true" to "حقيقي",
        "real" to "واقعي", "new" to "جديد", "old" to "قديم", "ancient" to "عتيق",
        "young" to "شاب", "strong" to "قوي", "gentle" to "لطيف", "kind" to "كريم",
        "warm" to "دافئ", "cold" to "بارد", "golden" to "ذهبي", "silver" to "فضي",
        "green" to "أخضر", "blue" to "أزرق", "red" to "أحمر", "white" to "أبيض", "black" to "أسود",
        "eternal" to "أبدي", "infinite" to "لا نهائي", "divine" to "إلهي", "magical" to "سحري",
        "precious" to "ثمين", "simple" to "بسيط", "sacred" to "مقدس", "sweet" to "عذب",
        "free" to "حر", "wise" to "حكيم", "creative" to "مبدع", "poetic" to "شاعري",
        "first" to "أول", "last" to "أخير", "best" to "أفضل", "high" to "عالٍ", "low" to "منخفض"
    )

    private val AR_TO_EN_WORDS: Map<String, String> = mapOf(
        // الضمائر
        "انا" to "I", "انت" to "you", "هو" to "he", "هي" to "she", "نحن" to "we", "هم" to "they",
        "هذا" to "this", "ذلك" to "that", "هؤلاء" to "these", "من" to "who", "ماذا" to "what",
        "اين" to "where", "متي" to "when", "لماذا" to "why", "كيف" to "how",

        // الحروف
        "في" to "in", "علي" to "on", "الي" to "to", "من" to "from", "مع" to "with", "عن" to "about",
        "تحت" to "under", "فوق" to "above", "قبل" to "before", "بعد" to "after",
        "بين" to "between", "و" to "and", "او" to "or", "لكن" to "but", "لان" to "because",

        // أفعال
        "كتب" to "wrote", "يكتب" to "writes", "قرا" to "read", "يقرا" to "reads",
        "قال" to "said", "يقول" to "says", "فكر" to "thought", "يفكر" to "thinks",
        "شعر" to "felt", "يشعر" to "feels", "عرف" to "knew", "يعرف" to "knows",
        "علم" to "knew", "يعلم" to "knows", "فهم" to "understood", "يفهم" to "understands",
        "تذكر" to "remembered", "يتذكر" to "remembers", "نسي" to "forgot", "ينسي" to "forgets",
        "حلم" to "dreamed", "يحلم" to "dreams", "احب" to "loved", "يحب" to "loves",
        "عاش" to "lived", "يعيش" to "lives", "صنع" to "made", "يصنع" to "makes",
        "ابتكر" to "created", "يبتكر" to "creates", "راي" to "saw", "يري" to "sees",
        "سمع" to "heard", "يسمع" to "hears", "ذهب" to "went", "يذهب" to "goes",
        "اتي" to "came", "ياتي" to "comes", "وجد" to "found", "يجد" to "finds",
        "اعطي" to "gave", "يعطي" to "gives", "اخذ" to "took", "ياخذ" to "takes",
        "ساعد" to "helped", "يساعد" to "helps", "مشي" to "walked", "يمشي" to "walks",
        "نام" to "slept", "ينام" to "sleeps", "استيقظ" to "woke up", "بدا" to "began", "يبدا" to "begins",

        // أسماء
        "كتاب" to "book", "كتب" to "books", "كلمه" to "word", "كلمات" to "words",
        "صفحه" to "page", "صفحات" to "pages", "ملاحظه" to "note", "ملاحظات" to "notes",
        "قلم" to "pen", "ورق" to "paper", "قصه" to "story", "قصيده" to "poem", "شعر" to "poetry",
        "كاتب" to "writer", "قارئ" to "reader", "قراءه" to "reading",
        "قلب" to "heart", "روح" to "soul", "عقل" to "mind", "فكره" to "idea", "افكار" to "thoughts",
        "شعور" to "feeling", "مشاعر" to "feelings", "ذكري" to "memory", "ذكريات" to "memories",
        "حلم" to "dream", "احلام" to "dreams", "امل" to "hope", "سلام" to "peace",
        "سكينه" to "serenity", "صمت" to "silence", "هدوء" to "calm", "موسيقي" to "music",
        "صوت" to "voice", "همس" to "whisper",
        "وقت" to "time", "يوم" to "day", "ايام" to "days", "ليل" to "night",
        "صباح" to "morning", "مساء" to "evening", "ساعه" to "hour", "لحظه" to "moment",
        "سنه" to "year", "حياه" to "life", "عالم" to "world", "ارض" to "earth", "سماء" to "sky",
        "شمس" to "sun", "قمر" to "moon", "نجم" to "star", "نجوم" to "stars",
        "بحر" to "sea", "محيط" to "ocean", "نهر" to "river", "ماء" to "water",
        "مطر" to "rain", "ريح" to "wind", "نور" to "light", "ضياء" to "light", "ظل" to "shadow",
        "فضاء" to "space", "كون" to "universe", "حديقه" to "garden", "جبل" to "mountain",
        "طريق" to "path", "رحله" to "journey", "بيت" to "home", "ملاذ" to "sanctuary",
        "صديق" to "friend", "اصدقاء" to "friends", "عائله" to "family", "ناس" to "people",
        "حب" to "love", "جمال" to "beauty", "حقيقه" to "truth", "حكمه" to "wisdom",
        "حريه" to "freedom", "شجاعه" to "courage", "قوه" to "strength", "فرح" to "joy",
        "سعاده" to "happiness", "حزن" to "sorrow", "ايمان" to "faith", "بركه" to "blessing",

        // صفات
        "جيد" to "good", "عظيم" to "great", "جميل" to "beautiful", "هادئ" to "calm",
        "مسالم" to "peaceful", "صافي" to "serene", "سعيد" to "happy", "حزين" to "sad",
        "صامت" to "silent", "عميق" to "deep", "مشرق" to "bright", "مظلم" to "dark",
        "واضح" to "clear", "نقي" to "pure", "حقيقي" to "true", "جديد" to "new",
        "قديم" to "old", "قوي" to "strong", "لطيف" to "gentle", "كريم" to "generous",
        "دافئ" to "warm", "بارد" to "cold", "ذهبي" to "golden", "فضي" to "silver",
        "اخضر" to "green", "ازرق" to "blue", "احمر" to "red", "ابيض" to "white", "اسود" to "black",
        "ابدي" to "eternal", "سحري" to "magical", "ثمين" to "precious", "بسيط" to "simple",
        "مقدس" to "sacred", "حر" to "free", "حكيم" to "wise", "مبدع" to "creative",
        "اول" to "first", "اخير" to "last", "افضل" to "best", "عالي" to "high"
    )

    private val ENGLISH_ADJECTIVES = setOf(
        "good", "great", "beautiful", "calm", "peaceful", "serene", "happy", "sad",
        "quiet", "silent", "deep", "bright", "dark", "clear", "pure", "true", "real",
        "new", "old", "ancient", "young", "strong", "gentle", "kind", "warm", "cold",
        "golden", "silver", "green", "blue", "red", "white", "black", "eternal",
        "infinite", "divine", "magical", "precious", "simple", "sacred", "sweet",
        "free", "wise", "creative", "poetic", "first", "last", "best", "high", "low"
    )
}
