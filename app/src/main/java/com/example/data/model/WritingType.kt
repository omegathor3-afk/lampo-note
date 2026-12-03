package com.example.data.model

import com.example.ui.AppLanguage

/**
 * Defines the core writing types available in the application.
 * Each writing type fundamentally adapts the writing layout, typography,
 * page theme, formatting, controls, reader presentation, AI assistance,
 * and export styling.
 */
enum class WritingType(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val iconName: String,
    val category: String,
    val defaultPageThemeId: String,
    val placeholderText: String
) {
    STORY(
        id = "STORY",
        displayName = "Story",
        subtitle = "Novels, short stories, fiction & epic tales",
        iconName = "AutoStories",
        category = "Storytelling & Fiction",
        defaultPageThemeId = "classic",
        placeholderText = "Begin your story here. Let the world unfold..."
    ),
    POETRY(
        id = "POETRY",
        displayName = "Poetry",
        subtitle = "Poems, verses, stanzas & lyrical writing",
        iconName = "Favorite",
        category = "Storytelling & Fiction",
        defaultPageThemeId = "vintage",
        placeholderText = "Write your first verse...\nLet the rhythm breathe..."
    ),
    CONVERSATION(
        id = "CONVERSATION",
        displayName = "Conversation",
        subtitle = "Dialogues, character exchanges & interviews",
        iconName = "Forum",
        category = "Dialogue & Spoken",
        defaultPageThemeId = "modern",
        placeholderText = "Alex: Where should we begin?\nMaya: At the very edge of the stars."
    ),
    BROADCAST(
        id = "BROADCAST",
        displayName = "Broadcast",
        subtitle = "Announcements, podcast scripts & spoken content",
        iconName = "Campaign",
        category = "Dialogue & Spoken",
        defaultPageThemeId = "modern",
        placeholderText = "[HOST]: Welcome back to today's broadcast...\n[MAIN]: In tonight's edition..."
    ),
    PLANNING(
        id = "PLANNING",
        displayName = "Planning",
        subtitle = "Goals, milestones, tasks & structured steps",
        iconName = "TaskAlt",
        category = "Organization & Structure",
        defaultPageThemeId = "notebook",
        placeholderText = "Objective: Achieve clear creative focus\n- Step 1: Outline the key milestones\n- Step 2: Set deadlines"
    ),
    IDEAS(
        id = "IDEAS",
        displayName = "Ideas",
        subtitle = "Brainstorming, flashes of inspiration & concept capture",
        iconName = "Lightbulb",
        category = "Organization & Structure",
        defaultPageThemeId = "yellowed",
        placeholderText = "Raw thought: What if an ocean floated between galaxies?\nKey questions:\n- How do ships sail through it?"
    ),
    DIARY(
        id = "DIARY",
        displayName = "Diary / Journal",
        subtitle = "Personal reflections, daily logs & mood entries",
        iconName = "Book",
        category = "Personal & Reflective",
        defaultPageThemeId = "diary",
        placeholderText = "Today the quiet settled early. A moment to reflect on what was learned..."
    ),
    SCRIPT(
        id = "SCRIPT",
        displayName = "Script",
        subtitle = "Screenplays, theatre scenes, actions & transitions",
        iconName = "Theaters",
        category = "Dialogue & Spoken",
        defaultPageThemeId = "modern",
        placeholderText = "EXT. ANCIENT CITADEL - TWILIGHT\n\nA gentle breeze rustles the overgrown ivy.\n\nELENA\nIs someone there?"
    ),
    LETTER(
        id = "LETTER",
        displayName = "Letter",
        subtitle = "Personal missives, formal letters & correspondence",
        iconName = "Mail",
        category = "Personal & Reflective",
        defaultPageThemeId = "vintage",
        placeholderText = "Dear Friend,\n\nI write this to you from the quiet haven of the archives..."
    ),
    NOTE(
        id = "NOTE",
        displayName = "Notes",
        subtitle = "Clean, versatile free-form notes",
        iconName = "EditNote",
        category = "Open & Free",
        defaultPageThemeId = "classic",
        placeholderText = "Capture thoughts freely..."
    ),
    RESEARCH(
        id = "RESEARCH",
        displayName = "Research / Study",
        subtitle = "Academic notes, research hypotheses & study summaries",
        iconName = "School",
        category = "Organization & Structure",
        defaultPageThemeId = "parchment",
        placeholderText = "Topic: Deep sea luminescence\nHypothesis: Photophores synchronize under tidal pressure\nReferences & Findings:"
    ),
    LIST(
        id = "LIST",
        displayName = "List / Checklist",
        subtitle = "Checklists, itemized tasks & inventory",
        iconName = "Checklist",
        category = "Organization & Structure",
        defaultPageThemeId = "notebook",
        placeholderText = "[ ] Chapter 1 outline\n[ ] Character profiles\n[ ] World-building rules"
    ),
    FREE_WRITING(
        id = "FREE_WRITING",
        displayName = "Free Writing",
        subtitle = "Completely unrestricted stream-of-consciousness",
        iconName = "Draw",
        category = "Open & Free",
        defaultPageThemeId = "classic",
        placeholderText = "Write whatever comes to mind without stopping or editing..."
    ),
    CUSTOM(
        id = "CUSTOM",
        displayName = "Custom",
        subtitle = "Flexible custom template for future formats",
        iconName = "DashboardCustomize",
        category = "Open & Free",
        defaultPageThemeId = "modern",
        placeholderText = "Custom layout notes..."
    );

    fun getLocalizedDisplayName(lang: AppLanguage): String {
        if (lang != AppLanguage.ARABIC) return displayName
        return when (this) {
            STORY -> "قصة"
            POETRY -> "شعر"
            CONVERSATION -> "محادثة"
            BROADCAST -> "إذاعة وبودكاست"
            PLANNING -> "تخطيط"
            IDEAS -> "أفكار"
            DIARY -> "مذكرات / يوميات"
            SCRIPT -> "سيناريو"
            LETTER -> "رسالة"
            NOTE -> "ملاحظات"
            RESEARCH -> "بحث / دراسة"
            LIST -> "قائمة / مهام"
            FREE_WRITING -> "كتابة حرة"
            CUSTOM -> "مخصص"
        }
    }

    fun getLocalizedSubtitle(lang: AppLanguage): String {
        if (lang != AppLanguage.ARABIC) return subtitle
        return when (this) {
            STORY -> "روايات، قصص قصيرة، خيال وحكايات ملحمية"
            POETRY -> "قصائد، أبيات، ومقاطع غنائية"
            CONVERSATION -> "حوارات، تبادل الشخصيات ومقابلات"
            BROADCAST -> "إعلانات، نصوص بودكاست ومحتوى منطوق"
            PLANNING -> "أهداف، مراحل رئيسية، مهام وخطوات منظمة"
            IDEAS -> "عصف ذهني، ومضات إلهام وتدوين المفاهيم"
            DIARY -> "تأملات شخصية، سجلات يومية ومشاعر"
            SCRIPT -> "سيناريوهات، مشاهد مسرحية، أحداث وحركات"
            LETTER -> "رسائل شخصية، مراسلات رسمية وخطابات"
            NOTE -> "ملاحظات حرة، بسيطة ومتعددة الاستخدامات"
            RESEARCH -> "ملاحظات أكاديمية، فرضيات وملخصات دراسية"
            LIST -> "قوائم مهام، بنود مفصلة وتفقدية"
            FREE_WRITING -> "تدفق فكري حر وغير مقيد بدون توقف"
            CUSTOM -> "قالب مخصص ومرن لمختلف التنسيقات"
        }
    }

    companion object {
        fun fromId(id: String?): WritingType {
            if (id.isNullOrBlank()) return NOTE
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: NOTE
        }

        fun getLocalizedCategory(cat: String, lang: AppLanguage): String {
            if (lang != AppLanguage.ARABIC) return cat
            return when (cat) {
                "Storytelling & Fiction" -> "السرد والقصص"
                "Dialogue & Spoken" -> "الحوار والمنطوق"
                "Organization & Structure" -> "التنظيم والتخطيط"
                "Personal & Reflective" -> "شخصي وتأملي"
                "Open & Free" -> "حر ومفتوح"
                else -> cat
            }
        }
    }
}

/** Title shown for a note the user has not named yet, in the reader's language. */
fun WritingType.localizedUntitledTitle(lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) "${getLocalizedDisplayName(lang)} بدون عنوان"
    else "Untitled $displayName"

/**
 * Notes created before the app was localized keep an English auto title such as
 * "Untitled Letter". Show the localized version instead so the title and the
 * list the note lives in agree.
 */
fun localizedNoteTitle(rawTitle: String, type: WritingType, lang: AppLanguage): String {
    val trimmed = rawTitle.trim()
    if (trimmed.isEmpty()) return type.localizedUntitledTitle(lang)
    if (lang == AppLanguage.ARABIC && trimmed.startsWith("Untitled ", ignoreCase = true)) {
        return type.localizedUntitledTitle(lang)
    }
    return rawTitle
}
