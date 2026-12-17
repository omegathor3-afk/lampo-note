/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

/**
 * Per-format writing helpers. Each writing type gets a starter template and a set of
 * one-tap inserts so the editor actually helps with that kind of writing instead of
 * showing the same blank page for every format.
 */
data class WritingInsert(
    val labelEn: String,
    val labelAr: String,
    val snippet: String,
    /** Cursor offset from the end of the inserted snippet (negative moves back). */
    val cursorBack: Int = 0
)

data class WritingTypeGuide(
    val templateEn: String,
    val templateAr: String,
    val tipEn: String,
    val tipAr: String,
    val inserts: List<WritingInsert>,
    val centered: Boolean = false
)

object WritingTypeGuides {

    private val sceneHeading = WritingInsert(
        "Scene", "مشهد",
        "\n\nINT. LOCATION - DAY\n\n", 0
    )

    fun of(type: WritingType): WritingTypeGuide = when (type) {
        WritingType.STORY -> WritingTypeGuide(
            templateEn = "Chapter 1\n\n",
            templateAr = "الفصل الأول\n\n",
            tipEn = "Chapters, scene breaks and dialogue on one page.",
            tipAr = "فصول وفواصل مشاهد وحوار في صفحة واحدة.",
            inserts = listOf(
                WritingInsert("Chapter", "فصل", "\n\nChapter 2\n\n"),
                WritingInsert("Scene break", "فاصل مشهد", "\n\n* * *\n\n"),
                WritingInsert("Dialogue", "حوار", "\n\n\"\"", 1),
                WritingInsert("Time skip", "انتقال زمني", "\n\nLater that day...\n\n")
            )
        )

        WritingType.POETRY -> WritingTypeGuide(
            templateEn = "First line...\nSecond line...\n\nSecond stanza...\n",
            templateAr = "البيت الأول...\nالبيت الثاني...\n\nالمقطع الثاني...\n",
            tipEn = "Centered verses, stanza breaks, and your choice of alignment.",
            tipAr = "أبيات في الوسط، فواصل مقاطع، ومحاذاة تختارها.",
            centered = true,
            inserts = listOf(
                WritingInsert("New line", "سطر جديد", "\n"),
                WritingInsert("Stanza", "مقطع", "\n\n"),
                WritingInsert("Refrain", "لازمة", "\n\n— refrain —\n\n"),
                WritingInsert("Dedication", "إهداء", "\n\nfor —\n\n", 3)
            )
        )

        WritingType.CONVERSATION -> WritingTypeGuide(
            templateEn = "Alex: \nMaya: ",
            templateAr = "أحمد: \nسارة: ",
            tipEn = "Speakers, stage directions and beats for interviews or chats.",
            tipAr = "متحدثون وإرشادات مسرحية وإيقاعات للمقابلات أو المحادثات.",
            inserts = listOf(
                WritingInsert("Speaker", "متحدث", "\nSpeaker: "),
                WritingInsert("Stage note", "ملاحظة", "\n[ ]\n", 3),
                WritingInsert("Beat", "وقفة", "\n(beat)\n"),
                WritingInsert("Aside", "تعليق", "\n— aside —\n")
            )
        )

        WritingType.BROADCAST -> WritingTypeGuide(
            templateEn = "[HOST] Welcome to the show...\n\n[GUEST] Thanks for having me.\n\n[SEGMENT 1] \n",
            templateAr = "[المذيع] أهلاً بكم في البرنامج...\n\n[الضيف] شكراً على الاستضافة.\n\n[المقطع ١] \n",
            tipEn = "Host and guest cues, segments and ad breaks for podcast scripts.",
            tipAr = "إشارات المذيع والضيف والمقاطع وفواصل الإعلانات لسكربت البودكاست.",
            inserts = listOf(
                WritingInsert("Segment", "مقطع", "\n\n[SEGMENT 2] \n"),
                WritingInsert("Host line", "جملة المذيع", "\n[HOST] "),
                WritingInsert("Guest line", "جملة الضيف", "\n[GUEST] "),
                WritingInsert("Ad break", "فاصل إعلاني", "\n\n[AD BREAK]\n\n"),
                WritingInsert("Outro", "خاتمة", "\n\n[OUTRO] Thanks for listening.\n")
            )
        )

        WritingType.SCRIPT -> WritingTypeGuide(
            templateEn = "INT. ROOM - NIGHT\n\nA single lamp. Rain on the window.\n\nNAME\n(quietly)\nWe should go.\n",
            templateAr = "داخلي - غرفة - ليل\n\nمصباح واحد. مطر على النافذة.\n\nالاسم\n(بهدوء)\nلازم نمشي.\n",
            tipEn = "Scene headings, character cues, parentheticals and dialogue.",
            tipAr = "عناوين مشاهد وإشارات شخصيات وحوار بإخراج سينمائي.",
            inserts = listOf(
                sceneHeading,
                WritingInsert("Character", "شخصية", "\n\nNAME\n"),
                WritingInsert("Parenthetical", "توجيه", "\n(quietly)\n"),
                WritingInsert("Dialogue", "حوار", "\nDialogue line.\n"),
                WritingInsert("Cut to", "انتقال", "\n\nCUT TO:\n\n")
            )
        )

        WritingType.PLANNING -> WritingTypeGuide(
            templateEn = "Goal:\n\n- [ ] First step\n- [ ] Second step\n\nDeadline: \n",
            templateAr = "الهدف:\n\n- [ ] الخطوة الأولى\n- [ ] الخطوة الثانية\n\nالموعد: \n",
            tipEn = "Checkbox tasks, milestones and deadlines you can tick off.",
            tipAr = "مهام بمربعات اختيار ومراحل ومواعيد نهائية.",
            inserts = listOf(
                WritingInsert("Task", "مهمة", "\n- [ ] "),
                WritingInsert("Done task", "مهمة منجزة", "\n- [x] "),
                WritingInsert("Milestone", "مرحلة", "\n◆ "),
                WritingInsert("Deadline", "موعد", "\n🗓 "),
                WritingInsert("Note", "ملاحظة", "\n  ↳ ")
            )
        )

        WritingType.IDEAS -> WritingTypeGuide(
            templateEn = "- \n- \n- \n",
            templateAr = "- \n- \n- \n",
            tipEn = "Quick bullets so an idea never gets lost mid-thought.",
            tipAr = "نقاط سريعة حتى لا تضيع الفكرة.",
            inserts = listOf(
                WritingInsert("Bullet", "نقطة", "\n- "),
                WritingInsert("Spark", "إلهام", "\n✦ "),
                WritingInsert("Question", "سؤال", "\n? "),
                WritingInsert("Later", "لاحقاً", "\n⏳ ")
            )
        )

        WritingType.DIARY -> WritingTypeGuide(
            templateEn = "Mood: \n\nWhat happened today:\n\n\n\nGrateful for: \n",
            templateAr = "المزاج: \n\nما حدث اليوم:\n\n\n\nممتن لـ: \n",
            tipEn = "Date, mood and gratitude prompts for a daily entry.",
            tipAr = "التاريخ والمزاج والامتنان لتدوينة يومية.",
            inserts = listOf(
                WritingInsert("Date", "التاريخ", "\n\n## Today\n\n"),
                WritingInsert("Mood", "المزاج", "\nMood: "),
                WritingInsert("Grateful", "امتنان", "\nGrateful for: "),
                WritingInsert("Tomorrow", "غداً", "\n\nTomorrow I will: ")
            )
        )

        WritingType.LETTER -> WritingTypeGuide(
            templateEn = "Dear ,\n\n\n\nSincerely,\n",
            templateAr = "عزيزي ،\n\n\n\nمع تحياتي،\n",
            tipEn = "Salutation, closing and postscript blocks for real letters.",
            tipAr = "تحية وخاتمة وملحق رسالة حقيقية.",
            inserts = listOf(
                WritingInsert("Salutation", "تحية", "\nDear ,\n\n", 3),
                WritingInsert("Closing", "خاتمة", "\n\nSincerely,\n"),
                WritingInsert("P.S.", "ملحق", "\n\nP.S. "),
                WritingInsert("Enclosure", "مرفق", "\n\nEncl.: ")
            )
        )

        WritingType.RESEARCH -> WritingTypeGuide(
            templateEn = "Question:\n\nFindings:\n\n- \n\nSources:\n\n- \n",
            templateAr = "السؤال:\n\nالنتائج:\n\n- \n\nالمصادر:\n\n- \n",
            tipEn = "Question, findings, quotes and sources kept apart.",
            tipAr = "السؤال والنتائج والاقتباسات والمصادر منفصلة.",
            inserts = listOf(
                WritingInsert("Question", "سؤال", "\n\n## Question\n"),
                WritingInsert("Finding", "نتيجة", "\n- Finding: "),
                WritingInsert("Quote", "اقتباس", "\n> "),
                WritingInsert("Source", "مصدر", "\n  Source: "),
                WritingInsert("Follow-up", "متابعة", "\n\nNext: ")
            )
        )

        WritingType.LIST -> WritingTypeGuide(
            templateEn = "- \n- \n",
            templateAr = "- \n- \n",
            tipEn = "Bullets or numbers, ticked off as you go.",
            tipAr = "نقاط أو أرقام تُعلَّم عند الإنجاز.",
            inserts = listOf(
                WritingInsert("Bullet", "نقطة", "\n- "),
                WritingInsert("Numbered", "مرقّم", "\n1. "),
                WritingInsert("Checkbox", "مربع", "\n- [ ] ")
            )
        )

        WritingType.FREE_WRITING -> WritingTypeGuide(
            templateEn = "",
            templateAr = "",
            tipEn = "Nothing in the way: just you and the page.",
            tipAr = "لا شيء يعطلك: أنت والصفحة فقط.",
            inserts = listOf(
                WritingInsert("Paragraph", "فقرة", "\n\n"),
                WritingInsert("Divider", "فاصل", "\n\n---\n\n")
            )
        )

        WritingType.CUSTOM -> WritingTypeGuide(
            templateEn = "",
            templateAr = "",
            tipEn = "Your own format with headings, bullets and dividers.",
            tipAr = "صيغتك الخاصة بعناوين ونقاط وفواصل.",
            inserts = listOf(
                WritingInsert("Heading", "عنوان", "\n\n## "),
                WritingInsert("Bullet", "نقطة", "\n- "),
                WritingInsert("Divider", "فاصل", "\n\n---\n\n")
            )
        )

        WritingType.NOTE -> WritingTypeGuide(
            templateEn = "",
            templateAr = "",
            tipEn = "Headings, bullets and dividers for everyday notes.",
            tipAr = "عناوين ونقاط وفواصل للملاحظات اليومية.",
            inserts = listOf(
                WritingInsert("Heading", "عنوان", "\n\n## "),
                WritingInsert("Bullet", "نقطة", "\n- "),
                WritingInsert("Checkbox", "مربع", "\n- [ ] "),
                WritingInsert("Divider", "فاصل", "\n\n---\n\n")
            )
        )
    }
}
