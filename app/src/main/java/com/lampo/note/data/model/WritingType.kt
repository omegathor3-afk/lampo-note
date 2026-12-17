/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.data.model

import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings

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

    fun getLocalizedDisplayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> displayName
        AppLanguage.ARABIC -> when (this) {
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
        AppLanguage.GERMAN -> when (this) {
            STORY -> "Geschichte"
            POETRY -> "Gedichte"
            CONVERSATION -> "Gespräch"
            BROADCAST -> "Sendung"
            PLANNING -> "Planung"
            IDEAS -> "Ideen"
            DIARY -> "Tagebuch"
            SCRIPT -> "Drehbuch"
            LETTER -> "Brief"
            NOTE -> "Notizen"
            RESEARCH -> "Forschung / Studium"
            LIST -> "Liste / Checkliste"
            FREE_WRITING -> "Freies Schreiben"
            CUSTOM -> "Benutzerdefiniert"
        }
        AppLanguage.SPANISH -> when (this) {
            STORY -> "Historia"
            POETRY -> "Poesía"
            CONVERSATION -> "Conversación"
            BROADCAST -> "Transmisión"
            PLANNING -> "Planificación"
            IDEAS -> "Ideas"
            DIARY -> "Diario"
            SCRIPT -> "Guion"
            LETTER -> "Carta"
            NOTE -> "Notas"
            RESEARCH -> "Investigación / Estudio"
            LIST -> "Lista / Verificación"
            FREE_WRITING -> "Escritura libre"
            CUSTOM -> "Personalizado"
        }
        AppLanguage.FRENCH -> when (this) {
            STORY -> "Histoire"
            POETRY -> "Poésie"
            CONVERSATION -> "Conversation"
            BROADCAST -> "Diffusion"
            PLANNING -> "Planification"
            IDEAS -> "Idées"
            DIARY -> "Journal"
            SCRIPT -> "Scénario"
            LETTER -> "Lettre"
            NOTE -> "Notes"
            RESEARCH -> "Recherche / Études"
            LIST -> "Liste / Contrôle"
            FREE_WRITING -> "Écriture libre"
            CUSTOM -> "Personnalisé"
        }
        AppLanguage.JAPANESE -> when (this) {
            STORY -> "ストーリー"
            POETRY -> "詩"
            CONVERSATION -> "会話"
            BROADCAST -> "放送"
            PLANNING -> "計画"
            IDEAS -> "アイデア"
            DIARY -> "日記"
            SCRIPT -> "脚本"
            LETTER -> "手紙"
            NOTE -> "ノート"
            RESEARCH -> "研究 / 学習"
            LIST -> "リスト / チェックリスト"
            FREE_WRITING -> "自由執筆"
            CUSTOM -> "カスタム"
        }
    }

    fun getLocalizedSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> subtitle
        AppLanguage.ARABIC -> when (this) {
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
        AppLanguage.GERMAN -> when (this) {
            STORY -> "Romane, Kurzgeschichten, Fiktion & epische Erzählungen"
            POETRY -> "Gedichte, Verse, Strophen & lyrisches Schreiben"
            CONVERSATION -> "Dialoge, Figurenwechsel & Interviews"
            BROADCAST -> "Ankündigungen, Podcast-Skripte & gesprochene Inhalte"
            PLANNING -> "Ziele, Meilensteine, Aufgaben & strukturierte Schritte"
            IDEAS -> "Brainstorming, Inspirationsblitze & Konzepterfassung"
            DIARY -> "Persönliche Reflexionen, Tagesprotokolle & Stimmungseinträge"
            SCRIPT -> "Drehbücher, Theaterszenen, Aktionen & Übergänge"
            LETTER -> "Persönliche Mitteilungen, formelle Briefe & Korrespondenz"
            NOTE -> "Klare, vielseitige Freiform-Notizen"
            RESEARCH -> "Akademische Notizen, Forschungshypothesen & Studienzusammenfassungen"
            LIST -> "Checklisten, einzelne Aufgaben & Inventar"
            FREE_WRITING -> "Völlig uneingeschränkter Bewusstseinsstrom"
            CUSTOM -> "Flexible benutzerdefinierte Vorlage für zukünftige Formate"
        }
        AppLanguage.SPANISH -> when (this) {
            STORY -> "Novelas, relatos cortos, ficción e historias épicas"
            POETRY -> "Poemas, versos, estrofas y escritura lírica"
            CONVERSATION -> "Diálogos, intercambios de personajes y entrevistas"
            BROADCAST -> "Anuncios, guiones de pódcast y contenido hablado"
            PLANNING -> "Metas, hitos, tareas y pasos estructurados"
            IDEAS -> "Lluvia de ideas, destellos de inspiración y captura de conceptos"
            DIARY -> "Reflexiones personales, registros diarios y entradas de ánimo"
            SCRIPT -> "Guiones, escenas teatrales, acciones y transiciones"
            LETTER -> "Misivas personales, cartas formales y correspondencia"
            NOTE -> "Notas limpias y versátiles de formato libre"
            RESEARCH -> "Notas académicas, hipótesis de investigación y resúmenes de estudio"
            LIST -> "Listas de verificación, tareas detalladas e inventario"
            FREE_WRITING -> "Flujo de conciencia completamente libre"
            CUSTOM -> "Plantilla personalizada flexible para futuros formatos"
        }
        AppLanguage.FRENCH -> when (this) {
            STORY -> "Romans, nouvelles, fiction et récits épiques"
            POETRY -> "Poèmes, vers, strophes et écriture lyrique"
            CONVERSATION -> "Dialogues, échanges de personnages et interviews"
            BROADCAST -> "Annonces, scripts de podcast et contenu parlé"
            PLANNING -> "Objectifs, étapes clés, tâches et démarches structurées"
            IDEAS -> "Remue-méninges, éclairs d'inspiration et capture de concepts"
            DIARY -> "Réflexions personnelles, journaux quotidiens et notes d'humeur"
            SCRIPT -> "Scénarios, scènes de théâtre, actions et transitions"
            LETTER -> "Missives personnelles, lettres formelles et correspondance"
            NOTE -> "Notes claires et polyvalentes en format libre"
            RESEARCH -> "Notes académiques, hypothèses de recherche et résumés d'études"
            LIST -> "Listes de contrôle, tâches détaillées et inventaire"
            FREE_WRITING -> "Flux de conscience totalement libre"
            CUSTOM -> "Modèle personnalisé flexible pour les formats futurs"
        }
        AppLanguage.JAPANESE -> when (this) {
            STORY -> "小説、短編、フィクション、壮大な物語"
            POETRY -> "詩、韻文、連、叙情的な執筆"
            CONVERSATION -> "対話、キャラクターのやり取り、インタビュー"
            BROADCAST -> "告知、ポッドキャスト台本、音声コンテンツ"
            PLANNING -> "目標、マイルストーン、タスク、構造化されたステップ"
            IDEAS -> "ブレインストーミング、ひらめき、アイデアの記録"
            DIARY -> "個人的な振り返り、日々の記録、気分のエントリー"
            SCRIPT -> "脚本、演劇シーン、アクション、転換"
            LETTER -> "個人的な便り、正式な手紙、通信"
            NOTE -> "すっきりした万能な自由形式ノート"
            RESEARCH -> "学術ノート、研究仮説、学習要約"
            LIST -> "チェックリスト、項目別タスク、在庫"
            FREE_WRITING -> "完全に自由な意識の流れ"
            CUSTOM -> "将来の形式向けの柔軟なカスタムテンプレート"
        }
    }

    companion object {
        fun fromId(id: String?): WritingType {
            if (id.isNullOrBlank()) return NOTE
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: NOTE
        }

        fun getLocalizedCategory(cat: String, lang: AppLanguage): String = when (lang) {
            AppLanguage.ENGLISH -> cat
            AppLanguage.ARABIC -> when (cat) {
                "Storytelling & Fiction" -> "السرد والقصص"
                "Dialogue & Spoken" -> "الحوار والمنطوق"
                "Organization & Structure" -> "التنظيم والتخطيط"
                "Personal & Reflective" -> "شخصي وتأملي"
                "Open & Free" -> "حر ومفتوح"
                else -> cat
            }
            AppLanguage.GERMAN -> when (cat) {
                "Storytelling & Fiction" -> "Erzählungen & Fiktion"
                "Dialogue & Spoken" -> "Dialog & Gesprochenes"
                "Organization & Structure" -> "Organisation & Struktur"
                "Personal & Reflective" -> "Persönlich & Reflektierend"
                "Open & Free" -> "Offen & Frei"
                else -> cat
            }
            AppLanguage.SPANISH -> when (cat) {
                "Storytelling & Fiction" -> "Narrativa y ficción"
                "Dialogue & Spoken" -> "Diálogo y palabra hablada"
                "Organization & Structure" -> "Organización y estructura"
                "Personal & Reflective" -> "Personal y reflexivo"
                "Open & Free" -> "Abierto y libre"
                else -> cat
            }
            AppLanguage.FRENCH -> when (cat) {
                "Storytelling & Fiction" -> "Récit et fiction"
                "Dialogue & Spoken" -> "Dialogue et parole"
                "Organization & Structure" -> "Organisation et structure"
                "Personal & Reflective" -> "Personnel et réflexif"
                "Open & Free" -> "Ouvert et libre"
                else -> cat
            }
            AppLanguage.JAPANESE -> when (cat) {
                "Storytelling & Fiction" -> "ストーリーテリングとフィクション"
                "Dialogue & Spoken" -> "対話とスピーチ"
                "Organization & Structure" -> "整理と構造"
                "Personal & Reflective" -> "個人的で内省的"
                "Open & Free" -> "自由形式"
                else -> cat
            }
        }
    }
}

/** Title shown for a note the user has not named yet, in the reader's language. */
fun WritingType.localizedUntitledTitle(lang: AppLanguage): String =
    AppStrings.untitledFor(lang, getLocalizedDisplayName(lang))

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
