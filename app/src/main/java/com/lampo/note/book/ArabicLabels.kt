/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.book

/** Arabic display names for book themes and sticker categories. Falls back to the English text. */
object ArabicLabels {
    private val themeNames = mapOf(
        "Classic / New" to "كلاسيكي / جديد",
        "Old Book" to "كتاب قديم",
        "Yellowed Paper" to "ورق مصفرّ",
        "Vintage Linen" to "كتان عتيق",
        "Feminine & Soft" to "ناعم وأنثوي",
        "Romantic" to "رومانسي",
        "Dark Book" to "كتاب داكن",
        "Modern" to "عصري",
        "Digital E-Reader" to "قارئ إلكتروني",
        "Ruled Notebook" to "دفتر مسطّر",
        "Personal Diary" to "مذكرات شخصية",
        "Fantasy Grimoire" to "كتاب السحر الخيالي",
        "Royal Parchment" to "رقّ ملكي",
        "Minimal" to "بسيط",
        "Parchment Scroll" to "لفافة رقّ",
        "Typeset Manuscript" to "مخطوطة مطبوعة",
        "2D Cartoon World" to "عالم الكرتون",
        "DarkWood Forest" to "غابة الخشب الداكن",
        "Fighting Arena" to "حلبة القتال",
        "Cinematic Script" to "سيناريو سينمائي",
        "Girl Magic & Sparkle" to "سحر وبريق",
        "2D Comic Book Pop" to "قصص مصوّرة"
    )
    private val themeDescs = mapOf(
        "Classic / New" to "ورق أبيض دافئ ونظيف للكتابة المركزة",
        "Old Book" to "أوراق كتاب قديم بلمسة عتيقة دافئة",
        "Yellowed Paper" to "ورق دافئ اصفرّ مع الزمن بحنين لطيف",
        "Vintage Linen" to "ورق عتيق بزخارف في الزوايا",
        "Feminine & Soft" to "ورق وردي ناعم بحدود ورد رقيقة",
        "Romantic" to "لون بتلات مخملي بدفء شاعري",
        "Dark Book" to "ورق فحمي عميق لكتابة ليلية هادئة",
        "Modern" to "ورق هندسي بسيط بخط أنيق",
        "Digital E-Reader" to "شاشة حبر إلكتروني عالية التباين بلا وهج",
        "Ruled Notebook" to "دفتر مدرسي بسطور أفقية مريحة",
        "Personal Diary" to "ورقة مذكرات حميمة بإطار باستيل",
        "Fantasy Grimoire" to "صفحة كتاب غامض بلمسات ذهبية ونجوم",
        "Royal Parchment" to "ورق ملكي مذهّب بحدود نبيلة",
        "Minimal" to "صفحة نقية بلا زخارف ولا تشتيت",
        "Parchment Scroll" to "لفافة قديمة بحبر بني غني",
        "Typeset Manuscript" to "مظهر تحريري مستوحى من المجلات الأدبية",
        "2D Cartoon World" to "ورق سماوي مرح بإطار كرتوني",
        "DarkWood Forest" to "صفحة غابة غامضة بحبر عنبري متوهج",
        "Fighting Arena" to "مخطوطة قتال بلون قرمزي وجمر",
        "Cinematic Script" to "صفحة سيناريو بألوان سينمائية",
        "Girl Magic & Sparkle" to "صفحة مذكرات باستيل بأشرطة لطيفة",
        "2D Comic Book Pop" to "لوحة قصص مصوّرة بحبر قوي"
    )
    private val categories = mapOf(
        "Mine" to "ملصقاتي", "Cute" to "لطيف", "Feminine" to "أنثوي", "Vintage" to "عتيق",
        "Fantasy" to "خيال", "Nature" to "طبيعة", "Study" to "دراسة", "Minimal" to "بسيط",
        "Space" to "فضاء", "Ocean" to "محيط", "Music" to "موسيقى", "Food" to "طعام",
        "Travel" to "سفر", "Celebration" to "احتفال", "Weather" to "طقس", "Symbols" to "رموز",
        "Arabic" to "عربي"
    )
    fun themeName(en: String, ar: Boolean) = if (ar) themeNames[en] ?: en else en
    fun themeDesc(en: String, ar: Boolean) = if (ar) themeDescs[en] ?: en else en
    fun category(en: String, ar: Boolean) = if (ar) categories[en] ?: en else en
}
