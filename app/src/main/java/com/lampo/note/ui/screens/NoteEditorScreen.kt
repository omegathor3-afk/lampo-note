/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.screens

import android.content.ClipData
import com.lampo.note.ui.strings
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lampo.note.engine.AutoSaveStatus
import com.lampo.note.engine.NoteAutoSaveEngine
import com.lampo.note.engine.NoteDraftSnapshot
import com.lampo.note.engine.WordSuggestionEngine
import com.lampo.note.ui.dialogs.OfflineTranslatorSheet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tag
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.lampo.note.data.model.TagEntity
import com.lampo.note.data.model.TagHelper
import com.lampo.note.ui.components.ListIconHelper
import com.lampo.note.ui.components.LampoRestingLamp
import com.lampo.note.ui.components.CastMissionCard
import com.lampo.note.ui.components.FocusRibbonBar
import com.lampo.note.ui.dialogs.TagPickerDialog
import com.lampo.note.ui.dialogs.PomodoroFocusSheet
import com.lampo.note.focus.FocusTimerManager
import com.lampo.note.focus.TimerState
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.lampo.note.monetization.AiUnlockDialog
import com.lampo.note.monetization.MonetizationManager
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import com.lampo.note.ui.components.StickerArt
import com.lampo.note.book.StickerLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.foundation.layout.BoxWithConstraints
import kotlin.math.roundToInt
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.ai.GeminiWritingAssistant
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.book.BookPageThemeData
import com.lampo.note.book.BookPageThemeRegistry
import com.lampo.note.book.BookSticker
import com.lampo.note.book.PageCustomAppearance
import com.lampo.note.data.model.BookChapter
import com.lampo.note.data.model.NoteEntity
import com.lampo.note.data.model.WritingMetadata
import com.lampo.note.data.model.WritingType
import com.lampo.note.data.model.WritingTypeGuides
import com.lampo.note.data.repository.NoteRepository
import com.lampo.note.security.SecurityManager
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.AppStrings
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.components.BookPageSurface
import com.lampo.note.ui.components.DeepSpaceOceanBackground
import com.lampo.note.ui.dialogs.AiNoteSuggestionBottomSheet
import com.lampo.note.ui.dialogs.CosmicMuseSheet
import com.lampo.note.ui.dialogs.SecurityVaultDialog
import com.lampo.note.ui.dialogs.WriterToolsSheet
import com.lampo.note.ui.export.ShareExportHelper
import com.lampo.note.ui.theme.LocalAppTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private fun countWordsFast(text: String): Int {
    if (text.isEmpty()) return 0
    var count = 0
    var inWord = false
    for (i in 0 until text.length) {
        if (!text[i].isWhitespace()) {
            if (!inWord) {
                count++
                inWord = true
            }
        } else {
            inWord = false
        }
    }
    return count
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorScreen(
    noteId: Long,
    initialListId: Long = 1L,
    repository: NoteRepository,
    audioEngine: CosmicAudioEngine,
    writingAssistant: GeminiWritingAssistant,
    securityManager: SecurityManager,
    onNavigateToReader: (Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    // مهمة اليوم: شخصية واحدة تظهر لما ٥٠ كلمة تتكتب بالإيد
    var missionJustDone by remember { mutableStateOf(false) }
    // طاقم لامبو: «لمعة» بتطلع أول ١٠ كلمات بإيد النهاردة، و«سكون» عند ٥٠
    var sparkJustDone by remember { mutableStateOf(false) }
    var sparkDoneToday by remember { mutableStateOf(com.lampo.note.encourage.SparkEngine.doneToday(context)) }
    var castWords by remember { mutableStateOf(com.lampo.note.encourage.PasteGuard.typedWordsToday()) }
    val scope = rememberCoroutineScope()
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current

    val allLists by repository.allLists.collectAsState(initial = emptyList())

    // Note state
    var currentNoteId by remember { mutableLongStateOf(noteId) }
    var noteCreatedAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isInitialLoadComplete by remember { mutableStateOf(noteId == 0L) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var contentTextFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var selectedListId by remember { mutableLongStateOf(initialListId) }
    var isLocked by remember { mutableStateOf(false) }
    var noteMood by remember { mutableStateOf("Deep Calm") }
    var noteTags by remember { mutableStateOf<List<String>>(emptyList()) }
    val allTagsFromDb by repository.allTags.collectAsState(initial = emptyList())
    var showTagPickerDialog by remember { mutableStateOf(false) }
    var showFolderPickerDropdown by remember { mutableStateOf(false) }

    // Reactive Debounced Auto-Save Engine for Room Database
    val autoSaveEngine = remember(repository) {
        NoteAutoSaveEngine(
            repository = repository,
            initialNoteId = noteId,
            debounceDelayMs = 550L,
            onNoteIdAssigned = { assignedId ->
                currentNoteId = assignedId
            }
        )
    }
    val autoSaveStatus by autoSaveEngine.status.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Reader Mode State (Distraction-Free Reading and Writing)
    var isReaderMode by remember { mutableStateOf(false) }

    // Writing Types & Chapters State
    var writingType by remember { mutableStateOf(WritingType.NOTE) }
    var hasChapters by remember { mutableStateOf(false) }
    var chapters by remember { mutableStateOf<List<BookChapter>>(emptyList()) }
    var currentChapterIndex by remember { mutableIntStateOf(0) }
    var writingMetadata by remember { mutableStateOf(WritingMetadata()) }

    // Poetry & Mode custom formatting states
    var poetryAlignment by remember { mutableStateOf(TextAlign.Start) }
    var showAddSpeakerDialog by remember { mutableStateOf(false) }
    var newSpeakerInput by remember { mutableStateOf("") }

    // Book Page Theme & Appearance state
    var pageThemeId by remember { mutableStateOf("classic") }
    var pageAppearance by remember { mutableStateOf(PageCustomAppearance()) }
    var stickers by remember { mutableStateOf<List<BookSticker>>(emptyList()) }
    var selectedStickerId by remember { mutableStateOf<String?>(null) }

    // Opening a note puts the caret in the body, not the title: the first thing
    // he does is write, and the caret marker belongs where the typing happens.
    val bodyFocusRequester = remember { FocusRequester() }
    var bodyFocusRequested by remember { mutableStateOf(false) }
    // الصفحة لازم تبدأ من أولها: العنوان فوق، مش آخر القالب.
    val pageScroll = rememberScrollState()
    LaunchedEffect(noteId) {
        runCatching { pageScroll.scrollTo(0) }
        // عدّاد الكلمات المكتوبة بالإيد بيتفتح مع الملاحظة
        com.lampo.note.encourage.PasteGuard.init(context)
        com.lampo.note.encourage.PasteGuard.openNote(noteId)
    }

    // Tools Bottom Sheet & Dialog States
    var showToolsSheet by remember { mutableStateOf(false) }
    val imeDensity = LocalDensity.current
    val keyboardUp = WindowInsets.ime.getBottom(imeDensity) > 0
    // With the keyboard up the page has less room, so the writing area gives up
    // its minimum height instead of pushing the title and chips off the top.
    val bodyMinHeight = if (keyboardUp) 120.dp else 400.dp

    LaunchedEffect(isReaderMode) {
        if (!isReaderMode && !bodyFocusRequested) {
            // One short beat so the page is laid out before the caret lands in it.
            kotlinx.coroutines.delay(180)
            runCatching { bodyFocusRequester.requestFocus() }
            // الفوكس بيسحب الصفحة لآخر النص، فبنرجّعها لأولها عشان العنوان يبان
            kotlinx.coroutines.delay(120)
            runCatching { pageScroll.scrollTo(0) }
            bodyFocusRequested = true
        }
    }
    var showAiSuggestionSheet by remember { mutableStateOf(false) }
    var showAiUnlockDialog by remember { mutableStateOf(false) }
    var showMuseSheet by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showTranslatorSheet by remember { mutableStateOf(false) }
    var showPomodoroSheet by remember { mutableStateOf(false) }

    // Synchronize Focus Timer context
    LaunchedEffect(Unit) {
        FocusTimerManager.setContext(context)
        FocusTimerManager.setRepository(repository)
        FocusTimerManager.setAudioEngine(audioEngine)
    }

    // Active Book Theme Data
    val currentBookTheme: BookPageThemeData = remember(pageThemeId) {
        BookPageThemeRegistry.getTheme(pageThemeId)
    }

    // Resolve Font
    val resolvedFontFamily = remember(pageAppearance.fontType, currentBookTheme.fontFamily) {
        when (pageAppearance.fontType) {
            "Serif" -> FontFamily.Serif
            "Sans" -> FontFamily.SansSerif
            "Monospace" -> FontFamily.Monospace
            "Cursive" -> FontFamily.Cursive
            else -> currentBookTheme.fontFamily
        }
    }

    // Load initial note data
    LaunchedEffect(noteId) {
        if (noteId > 0L) {
            val existing = repository.getNoteById(noteId)
            if (existing != null) {
                noteCreatedAt = existing.createdAt
                if (noteTitle.isEmpty()) {
                    noteTitle = existing.title
                }
                if (noteContent.isEmpty()) {
                    noteContent = existing.content
                }
                selectedListId = existing.listId
                isLocked = existing.isLocked
                noteMood = existing.mood
                pageThemeId = existing.pageThemeId
                stickers = BookSticker.parseList(existing.stickersJson)
                pageAppearance = PageCustomAppearance.fromJson(existing.pageAppearanceJson)
                noteTags = TagHelper.parseTags(existing.tagsJson)
                
                val loadedType = WritingType.fromId(existing.writingType)
                writingType = loadedType
                hasChapters = existing.hasChapters
                val loadedChapters = BookChapter.parseList(existing.chaptersJson)
                chapters = if (hasChapters && loadedChapters.isEmpty()) {
                    listOf(BookChapter(number = 1, title = "Chapter 1", content = existing.content))
                } else {
                    loadedChapters
                }
                writingMetadata = WritingMetadata.fromJson(existing.writingMetadataJson)

                val initialText = if (hasChapters && loadedChapters.isNotEmpty()) {
                    loadedChapters.first().content
                } else {
                    existing.content
                }
                if (contentTextFieldValue.text.isEmpty()) {
                    contentTextFieldValue = TextFieldValue(
                        text = initialText,
                        selection = TextRange(initialText.length)
                    )
                }
                autoSaveEngine.markBaselineLoaded(
                    NoteDraftSnapshot(
                        id = existing.id,
                        title = noteTitle,
                        content = noteContent,
                        listId = selectedListId,
                        isLocked = isLocked,
                        createdAt = noteCreatedAt,
                        mood = noteMood,
                        pageThemeId = pageThemeId,
                        stickersJson = BookSticker.serializeList(stickers),
                        pageAppearanceJson = pageAppearance.toJson(),
                        writingType = writingType.id,
                        hasChapters = hasChapters,
                        chaptersJson = BookChapter.serializeList(chapters),
                        writingMetadataJson = writingMetadata.toJson().toString(),
                        tagsJson = TagHelper.serializeTags(noteTags)
                    )
                )
                WordSuggestionEngine.learnFromText("${existing.title} ${existing.content}")
            }
            isInitialLoadComplete = true
        } else {
            isInitialLoadComplete = true
        }
    }

    var depthBaseline by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(noteContent, isInitialLoadComplete) {
        if (isInitialLoadComplete) {
            val before = depthBaseline
            if (before != null && noteContent != before && noteContent.isNotBlank()) {
                com.lampo.note.encourage.OceanDepthStore.recordWriting(context)
            }
            depthBaseline = noteContent
        }
    }

    fun buildCurrentSnapshot(
        titleToSave: String = noteTitle,
        contentToSave: String = noteContent,
        themeToSave: String = pageThemeId,
        stickersToSave: List<BookSticker> = stickers,
        appearanceToSave: PageCustomAppearance = pageAppearance,
        lockedToSave: Boolean = isLocked,
        listToSave: Long = selectedListId,
        moodToSave: String = noteMood,
        typeToSave: WritingType = writingType,
        hasChaptersToSave: Boolean = hasChapters,
        chaptersToSave: List<BookChapter> = chapters,
        metadataToSave: WritingMetadata = writingMetadata,
        tagsToSave: List<String> = noteTags
    ): NoteDraftSnapshot {
        val resolvedId = if (currentNoteId > 0L) currentNoteId else autoSaveEngine.getResolvedNoteId()
        return NoteDraftSnapshot(
            id = resolvedId,
            title = titleToSave,
            content = contentToSave,
            listId = listToSave,
            isLocked = lockedToSave,
            createdAt = noteCreatedAt,
            mood = moodToSave,
            pageThemeId = themeToSave,
            stickersJson = BookSticker.serializeList(stickersToSave),
            pageAppearanceJson = appearanceToSave.toJson(),
            writingType = typeToSave.id,
            hasChapters = hasChaptersToSave,
            chaptersJson = BookChapter.serializeList(chaptersToSave),
            writingMetadataJson = metadataToSave.toJson().toString(),
            tagsJson = TagHelper.serializeTags(tagsToSave)
        )
    }

    fun saveNote(
        titleToSave: String = noteTitle,
        contentToSave: String = noteContent,
        themeToSave: String = pageThemeId,
        stickersToSave: List<BookSticker> = stickers,
        appearanceToSave: PageCustomAppearance = pageAppearance,
        lockedToSave: Boolean = isLocked,
        listToSave: Long = selectedListId,
        moodToSave: String = noteMood,
        typeToSave: WritingType = writingType,
        hasChaptersToSave: Boolean = hasChapters,
        chaptersToSave: List<BookChapter> = chapters,
        metadataToSave: WritingMetadata = writingMetadata,
        tagsToSave: List<String> = noteTags,
        immediate: Boolean = false
    ) {
        val snapshot = buildCurrentSnapshot(
            titleToSave = titleToSave,
            contentToSave = contentToSave,
            themeToSave = themeToSave,
            stickersToSave = stickersToSave,
            appearanceToSave = appearanceToSave,
            lockedToSave = lockedToSave,
            listToSave = listToSave,
            moodToSave = moodToSave,
            typeToSave = typeToSave,
            hasChaptersToSave = hasChaptersToSave,
            chaptersToSave = chaptersToSave,
            metadataToSave = metadataToSave,
            tagsToSave = tagsToSave
        )
        if (immediate) {
            autoSaveEngine.flushImmediately(snapshot)
        } else {
            autoSaveEngine.scheduleAutoSave(snapshot)
        }
    }

    // Reactive snapshotFlow watcher: automatically schedules debounced Room updates whenever note state changes
    LaunchedEffect(isInitialLoadComplete) {
        if (!isInitialLoadComplete) return@LaunchedEffect
        snapshotFlow {
            buildCurrentSnapshot()
        }.collect { snapshot ->
            autoSaveEngine.scheduleAutoSave(snapshot)
        }
    }

    // Intercept back presses cleanly: exit Reader Mode first, or flush immediately and navigate back
    BackHandler {
        if (isReaderMode) {
            isReaderMode = false
        } else {
            saveNote(immediate = true)
            onBack()
        }
    }

    // Ensure immediate flush on lifecycle pause/stop and when screen unmounts
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                saveNote(immediate = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            saveNote(immediate = true)
        }
    }

    // Active Chapter
    val activeChapter: BookChapter? = remember(hasChapters, chapters, currentChapterIndex) {
        if (hasChapters && chapters.isNotEmpty()) {
            chapters.getOrNull(currentChapterIndex) ?: chapters.first()
        } else {
            null
        }
    }

    val currentContentToDisplay = if (hasChapters && activeChapter != null) {
        activeChapter.content
    } else {
        noteContent
    }

    // Word Suggestions & Text Editing State
    val wordSuggestionsEnabled by WordSuggestionEngine.isSuggestionsEnabled.collectAsState()

    // When chapter index changes, update contentTextFieldValue safely
    LaunchedEffect(currentChapterIndex) {
        if (hasChapters && activeChapter != null) {
            val chapterContent = activeChapter.content
            contentTextFieldValue = TextFieldValue(
                text = chapterContent,
                selection = TextRange(chapterContent.length)
            )
        }
    }

    val activePrefix = remember(contentTextFieldValue.text, contentTextFieldValue.selection, wordSuggestionsEnabled) {
        if (wordSuggestionsEnabled) {
            val cursor = contentTextFieldValue.selection.start
            WordSuggestionEngine.extractActivePrefix(contentTextFieldValue.text, cursor)
        } else ""
    }

    val currentSuggestions = remember(activePrefix, wordSuggestionsEnabled) {
        if (wordSuggestionsEnabled && activePrefix.isNotBlank()) {
            WordSuggestionEngine.getSuggestions(activePrefix, maxResults = 100)
        } else {
            emptyList()
        }
    }

    fun applySuggestion(suggestion: String) {
        try {
            val text = contentTextFieldValue.text
            val cursor = contentTextFieldValue.selection.start.coerceIn(0, text.length)
            val prefix = WordSuggestionEngine.extractActivePrefix(text, cursor)
            val prefixStart = (cursor - prefix.length).coerceIn(0, text.length)
            val prefixEnd = cursor.coerceIn(prefixStart, text.length)
            val replacement = "$suggestion "
            val newText = text.substring(0, prefixStart) + replacement + text.substring(prefixEnd)
            val newCursor = (prefixStart + replacement.length).coerceIn(0, newText.length)
            contentTextFieldValue = TextFieldValue(
                text = newText,
                selection = TextRange(newCursor)
            )
            if (hasChapters && activeChapter != null) {
                val updatedList = chapters.mapIndexed { idx, ch ->
                    if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                }
                chapters = updatedList
                val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                noteContent = aggregated
                saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
            } else {
                noteContent = newText
                saveNote(contentToSave = newText)
            }
        } catch (_: Exception) {
            // Never crash
        }
    }

    // Finish Current Chapter and Start Next
    fun finishCurrentChapter() {
        if (!hasChapters || chapters.isEmpty()) return
        val currentNumber = activeChapter?.number ?: (currentChapterIndex + 1)
        val updated = chapters.mapIndexed { idx, ch ->
            if (idx == currentChapterIndex) ch.copy(isCompleted = true) else ch
        }.toMutableList()

        val nextNumber = updated.size + 1
        val nextChapter = BookChapter(
            id = UUID.randomUUID().toString(),
            number = nextNumber,
            title = "Chapter $nextNumber",
            content = "",
            isCompleted = false
        )
        updated.add(nextChapter)
        chapters = updated
        currentChapterIndex = updated.lastIndex

        val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
        noteContent = aggregated
        saveNote(contentToSave = aggregated, chaptersToSave = updated)
        Toast.makeText(context, "Chapter $currentNumber finished! Chapter $nextNumber started.", Toast.LENGTH_SHORT).show()
    }

    val wordCount = remember(currentContentToDisplay, hasChapters, chapters) {
        val textToCount = if (hasChapters) {
            chapters.joinToString(" ") { it.content }
        } else {
            noteContent
        }
        countWordsFast(textToCount)
    }

    LaunchedEffect(wordCount) {
        FocusTimerManager.updateWordCount(wordCount)
    }

    val currentList = allLists.find { it.id == selectedListId } ?: allLists.firstOrNull()

    DeepSpaceOceanBackground(lowPowerMode = false) {
            Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // Calm top bar with Reader Mode toggle, listen option, and tools
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (isReaderMode) {
                                    isReaderMode = false
                                } else {
                                    saveNote(immediate = true)
                                    onBack()
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("btn_editor_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = AppStrings.saveAndBack(),
                                tint = appTheme.textPrimaryColor
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        if (isReaderMode) {
                            // Serene distraction-free badge
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = appTheme.primaryColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.4f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = AppStrings.readerLabel(),
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = AppStrings.wordCountSuffix(wordCount = "$wordCount"),
                                        color = appTheme.textMutedColor,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Listen Audio button
                                Surface(
                                    onClick = {
                                        saveNote(immediate = true)
                                        if (currentNoteId > 0L) {
                                            onNavigateToReader(currentNoteId)
                                        } else {
                                            scope.launch {
                                                val savedId = repository.insertOrUpdateNote(
                                                    NoteEntity(
                                                        title = noteTitle,
                                                        content = noteContent,
                                                        listId = selectedListId,
                                                        isLocked = isLocked,
                                                        mood = noteMood,
                                                        pageThemeId = pageThemeId,
                                                        stickersJson = BookSticker.serializeList(stickers),
                                                        pageAppearanceJson = pageAppearance.toJson(),
                                                        writingType = writingType.id,
                                                        hasChapters = hasChapters,
                                                        chaptersJson = BookChapter.serializeList(chapters),
                                                        writingMetadataJson = writingMetadata.toJson().toString(),
                                                        tagsJson = TagHelper.serializeTags(noteTags)
                                                    )
                                                )
                                                currentNoteId = savedId
                                                onNavigateToReader(savedId)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = appTheme.cardColor,
                                    border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                    modifier = Modifier.testTag("btn_writer_reader")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = appTheme.primaryColor, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = AppStrings.listenLabel(),
                                            color = appTheme.primaryColor,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                // Exit Reader Mode Toggle Button
                                Surface(
                                    onClick = { isReaderMode = false },
                                    shape = RoundedCornerShape(16.dp),
                                    color = appTheme.primaryColor,
                                    border = BorderStroke(1.dp, appTheme.primaryColor),
                                    modifier = Modifier.testTag("btn_toggle_reader_mode")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = AppStrings.exitLabel(),
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        } else {
                            // Standard Mode Top Status Badge (Full remaining width on Row 1)
                            Surface(
                                onClick = { saveNote(immediate = true) },
                                shape = RoundedCornerShape(12.dp),
                                color = appTheme.surfaceColor.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, appTheme.cardBorderColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("badge_auto_save_status")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (hasChapters && activeChapter != null) {
                                            val chLabel = AppStrings.chapterPrefix()
                                            "$chLabel \u200E${activeChapter.number}/${chapters.size}\u200E"
                                        } else {
                                            writingType.getLocalizedDisplayName(currentLang)
                                        },
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = AppStrings.wordCountSuffix(wordCount = "$wordCount"),
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val statusColor = when (autoSaveStatus) {
                                        AutoSaveStatus.PENDING, AutoSaveStatus.SAVING -> appTheme.accentColor
                                        AutoSaveStatus.SAVED -> appTheme.primaryColor
                                        AutoSaveStatus.ERROR -> Color(0xFFFF5252)
                                        AutoSaveStatus.IDLE -> appTheme.textMutedColor
                                    }
                                    val statusLabel = when (autoSaveStatus) {
                                        AutoSaveStatus.PENDING, AutoSaveStatus.SAVING ->
                                            AppStrings.savingLabel()
                                        AutoSaveStatus.SAVED ->
                                            AppStrings.savedLabel()
                                        AutoSaveStatus.ERROR ->
                                            AppStrings.retrySave()
                                        AutoSaveStatus.IDLE ->
                                            AppStrings.autoLabel()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = statusLabel,
                                        color = statusColor,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // Row 2 in Standard Mode: Scrollable action pills so 360dp phones never overflow or squish
                    if (!isReaderMode) {
                        val focusTimerState by FocusTimerManager.timerState.collectAsState()
                        val focusSecRemaining by FocusTimerManager.secondsRemaining.collectAsState()
                        val isFocusActive = focusTimerState != TimerState.IDLE
                        val fMins = focusSecRemaining / 60
                        val fSecs = focusSecRemaining % 60
                        val formattedFocus = "%02d:%02d".format(fMins, fSecs)

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                // READER MODE TOGGLE BUTTON
                                Surface(
                                    onClick = {
                                        isReaderMode = true
                                        Toast.makeText(context, AppStrings.readerModeEnabled(), Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = appTheme.primaryColor.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("btn_toggle_reader_mode")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = AppStrings.cdReadMode(),
                                            tint = appTheme.primaryColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.readLabel(),
                                            color = appTheme.primaryColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            item {
                                // Tools studio action button
                                Surface(
                                    onClick = { showToolsSheet = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = appTheme.cardColor,
                                    border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                    modifier = Modifier.testTag("btn_writer_tools")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Tune,
                                            contentDescription = AppStrings.cdWriterTools(),
                                            tint = appTheme.textPrimaryColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.toolsLabel(),
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Focus Countdown & Word Tracking Ribbon (lives in the top bar so it never overlaps the note title)
                    FocusRibbonBar(
                        audioEngine = audioEngine,
                        onExpandFocusSheet = { showPomodoroSheet = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        ) { innerPadding ->
            // MAIN IMMERSIVE WRITING AREA: THE BOOK PAGE
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(bottom = if (keyboardUp) 0.dp else 64.dp)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                BookPageSurface(
                    theme = currentBookTheme,
                    customAppearance = pageAppearance,
                    stickers = stickers,
                    selectedStickerId = selectedStickerId,
                    onSelectSticker = { selectedStickerId = it },
                    onUpdateSticker = { updated ->
                        val next = stickers.map { if (it.id == updated.id) updated else it }
                        stickers = next
                        // Snapshot the exact transformed list, not a previous recomposition.
                        saveNote(stickersToSave = next)
                    },
                    onStickerGestureEnd = {},
                    onDeleteSticker = { stickerId ->
                        stickers = stickers.filterNot { it.id == stickerId }
                        selectedStickerId = null
                        saveNote(stickersToSave = stickers)
                    },
                    onDuplicateSticker = { duplicated ->
                        stickers = stickers + duplicated
                        selectedStickerId = duplicated.id
                        saveNote(stickersToSave = stickers)
                    },
                    isEditable = !isReaderMode
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(pageScroll)
                    ) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // 1. Title at the top of the page
                        BasicTextField(
                            value = noteTitle,
                            onValueChange = {
                                noteTitle = it
                                saveNote(titleToSave = it)
                            },
                            textStyle = TextStyle(
                                color = currentBookTheme.titleColor,
                                fontSize = (pageAppearance.fontSizeSp + 6).sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = resolvedFontFamily,
                                letterSpacing = 0.4.sp
                            ),
                            cursorBrush = SolidColor(currentBookTheme.accentColor),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (noteTitle.isEmpty()) {
                                        Text(
                                            text = when (writingType) {
                                                WritingType.STORY -> AppStrings.storyTitleHint()
                                                WritingType.POETRY -> AppStrings.poemTitleHint()
                                                WritingType.CONVERSATION -> AppStrings.conversationTitleHint()
                                                WritingType.SCRIPT -> AppStrings.scriptTitleHint()
                                                WritingType.PLANNING -> AppStrings.planTitleHint()
                                                WritingType.IDEAS -> AppStrings.ideaTitleHint()
                                                WritingType.DIARY -> AppStrings.journalTitleHint()
                                                else -> AppStrings.titlePlaceholder(currentLang)
                                            },
                                            color = currentBookTheme.textColor.copy(alpha = 0.35f),
                                            fontSize = (pageAppearance.fontSizeSp + 6).sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = resolvedFontFamily
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_note_title")
                        )

                        // 1.5 Quick Folder & Tags Categorization Ribbon
                        if (!isReaderMode) {
                            Spacer(modifier = Modifier.height(if (keyboardUp) 10.dp else 22.dp))
                            val currentList = allLists.find { it.id == selectedListId } ?: allLists.firstOrNull()
                            val listColor = currentList?.let { ListIconHelper.parseColor(it.colorHex) } ?: currentBookTheme.accentColor

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Folder Selector Chip
                                Box {
                                    Surface(
                                        onClick = { showFolderPickerDropdown = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = listColor.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, listColor.copy(alpha = 0.5f)),
                                        modifier = Modifier.testTag("btn_editor_folder_picker")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp)
                                        ) {
                                            Icon(
                                                imageVector = ListIconHelper.getIcon(currentList?.iconName ?: "AutoStories"),
                                                contentDescription = null,
                                                tint = listColor,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = ListIconHelper.getLocalizedListName(currentList?.name ?: "Stories", currentLang),
                                                color = currentBookTheme.textColor,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = AppStrings.cdChangeFolder(),
                                                tint = currentBookTheme.textColor.copy(alpha = 0.6f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = showFolderPickerDropdown,
                                        onDismissRequest = { showFolderPickerDropdown = false },
                                        modifier = Modifier.background(appTheme.surfaceColor)
                                    ) {
                                        allLists.forEach { f ->
                                            val isFSelected = f.id == selectedListId
                                            val fColor = ListIconHelper.parseColor(f.colorHex)
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = ListIconHelper.getLocalizedListName(f.name, currentLang),
                                                        color = if (isFSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                                                        fontWeight = if (isFSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = ListIconHelper.getIcon(f.iconName),
                                                        contentDescription = null,
                                                        tint = fColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                onClick = {
                                                    selectedListId = f.id
                                                    saveNote(listToSave = f.id)
                                                    showFolderPickerDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }

                            }

                        }

                        // 2. Mode-Specific Header Ribbons (Hidden in Reader Mode for distraction-free view)
                        if (!isReaderMode) {
                            when (writingType) {
                            WritingType.POETRY -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Alignment selectors for poem
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(
                                            Icons.AutoMirrored.Filled.FormatAlignLeft to TextAlign.Start,
                                            Icons.Default.FormatAlignCenter to TextAlign.Center,
                                            Icons.AutoMirrored.Filled.FormatAlignRight to TextAlign.End
                                        ).forEach { (icon, align) ->
                                            val isSel = poetryAlignment == align
                                            Surface(
                                                onClick = { poetryAlignment = align },
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isSel) currentBookTheme.accentColor.copy(alpha = 0.25f) else Color.Transparent,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = null,
                                                        tint = if (isSel) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.poeticStanzas(),
                                        color = currentBookTheme.textColor.copy(alpha = 0.5f),
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            WritingType.CONVERSATION -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item {
                                        Surface(
                                            onClick = { showAddSpeakerDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f)),
                                            modifier = Modifier.testTag("btn_add_speaker")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = currentBookTheme.accentColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = AppStrings.speakerLabel(),
                                                    color = currentBookTheme.accentColor,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    items(writingMetadata.conversationSpeakers) { speaker ->
                                        Surface(
                                            onClick = {
                                                val prefix = if (currentContentToDisplay.isEmpty() || currentContentToDisplay.endsWith("\n")) "" else "\n"
                                                val newText = currentContentToDisplay + "$prefix$speaker: "
                                                contentTextFieldValue = TextFieldValue(
                                                    text = newText,
                                                    selection = TextRange(newText.length)
                                                )
                                                if (hasChapters && activeChapter != null) {
                                                    val updatedList = chapters.mapIndexed { idx, ch ->
                                                        if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                                                    }
                                                    chapters = updatedList
                                                    val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                                    noteContent = aggregated
                                                    saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                                } else {
                                                    noteContent = newText
                                                    saveNote(contentToSave = newText)
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = currentBookTheme.paperColor.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, currentBookTheme.textColor.copy(alpha = 0.2f)),
                                            modifier = Modifier.testTag("btn_speaker_$speaker")
                                        ) {
                                            Text(
                                                text = speaker,
                                                color = currentBookTheme.textColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            WritingType.SCRIPT -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("INT.", "EXT.", "CHARACTER", "DIALOGUE", "ACTION", "TRANSITION").forEach { tag ->
                                        // أزرار السيناريو بالعربي لما التطبيق عربي — مش إنجليزي جنب عربي
                                        val isArTags = currentLang == AppLanguage.ARABIC
                                        val tagLabel = if (isArTags) when (tag) {
                                            "INT." -> "داخلي"
                                            "EXT." -> "خارجي"
                                            "CHARACTER" -> "شخصية"
                                            "DIALOGUE" -> "حوار"
                                            "ACTION" -> "توجيه"
                                            else -> "انتقال"
                                        } else tag
                                        item {
                                            Surface(
                                                onClick = {
                                                    val addition = if (isArTags) when (tag) {
                                                        "INT." -> "\nداخلي - مشهد - نهار\n"
                                                        "EXT." -> "\nخارجي - موقع - ليل\n"
                                                        "CHARACTER" -> "\n\n        اسم الشخصية\n"
                                                        "DIALOGUE" -> "\n\n        اسم الشخصية\n        الكلام هنا\n"
                                                        "ACTION" -> "\nسطر وصف للأجواء.\n"
                                                        else -> "\n\nقطع إلى:\n"
                                                    } else when (tag) {
                                                        "INT." -> "\nINT. SCENE - DAY\n"
                                                        "EXT." -> "\nEXT. LOCATION - NIGHT\n"
                                                        "CHARACTER" -> "\n\n        CHARACTER NAME\n"
                                                        "DIALOGUE" -> "\n\n        CHARACTER NAME\n        Dialogue goes here\n"
                                                        "ACTION" -> "\nAction line describes the atmosphere.\n"
                                                        "TRANSITION" -> "\n\nCUT TO:\n"
                                                        else -> ""
                                                    }
                                                    val newText = currentContentToDisplay + addition
                                                    contentTextFieldValue = TextFieldValue(
                                                        text = newText,
                                                        selection = TextRange(newText.length)
                                                    )
                                                    if (hasChapters && activeChapter != null) {
                                                        val updatedList = chapters.mapIndexed { idx, ch ->
                                                            if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                                                        }
                                                        chapters = updatedList
                                                        val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                                        noteContent = aggregated
                                                        saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                                    } else {
                                                        noteContent = newText
                                                        saveNote(contentToSave = newText)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = currentBookTheme.accentColor.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.3f))
                                            ) {
                                                Text(
                                                    text = tagLabel,
                                                    color = currentBookTheme.accentColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            WritingType.PLANNING -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    onClick = {
                                        val prefix = if (currentContentToDisplay.isEmpty() || currentContentToDisplay.endsWith("\n")) "" else "\n"
                                        val newText = currentContentToDisplay + "$prefix[ ] "
                                        contentTextFieldValue = TextFieldValue(
                                            text = newText,
                                            selection = TextRange(newText.length)
                                        )
                                        if (hasChapters && activeChapter != null) {
                                            val updatedList = chapters.mapIndexed { idx, ch ->
                                                if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                                            }
                                            chapters = updatedList
                                            val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                            noteContent = aggregated
                                            saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                        } else {
                                            noteContent = newText
                                            saveNote(contentToSave = newText)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.addChecklistItem(),
                                            color = currentBookTheme.accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            WritingType.IDEAS -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = AppStrings.creativeSpark(),
                                            color = currentBookTheme.accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        onClick = {
                                            writingType = WritingType.STORY
                                            hasChapters = true
                                            chapters = listOf(BookChapter(number = 1, title = "Chapter 1", content = noteContent))
                                            saveNote(typeToSave = WritingType.STORY, hasChaptersToSave = true, chaptersToSave = chapters)
                                            Toast.makeText(context, AppStrings.convertedToStory(), Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f))
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = AppStrings.convertToStory(),
                                                color = currentBookTheme.accentColor,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            WritingType.DIARY -> {
                                Spacer(modifier = Modifier.height(6.dp))
                                val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
                                Text(
                                    text = dateFormat.format(Date()),
                                    color = currentBookTheme.textColor.copy(alpha = 0.55f),
                                    fontSize = 11.5.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }

                            else -> { /* Note, no special ribbon */ }
                        }
                    }

                        // 3. Chapter Ribbon for Story Mode with Chapters (Hidden in Reader Mode)
                        if (!isReaderMode && hasChapters && activeChapter != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = currentBookTheme.paperColor.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Previous Chapter button
                                    IconButton(
                                        onClick = {
                                            if (currentChapterIndex > 0) {
                                                currentChapterIndex--
                                            }
                                        },
                                        enabled = currentChapterIndex > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronLeft,
                                            contentDescription = AppStrings.cdPreviousChapter(),
                                            tint = if (currentChapterIndex > 0) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.2f)
                                        )
                                    }

                                    // Chapter title & info
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = "${AppStrings.chapterLabel()} ${activeChapter.number}: ${activeChapter.title}",
                                            color = currentBookTheme.titleColor,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${countWordsFast(activeChapter.content)} ${AppStrings.wordsLabel()} • ${if (activeChapter.isCompleted) (AppStrings.completedLabel()) else (AppStrings.writingLabel())}",
                                            color = currentBookTheme.textColor.copy(alpha = 0.55f),
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Next Chapter button
                                    IconButton(
                                        onClick = {
                                            if (currentChapterIndex < chapters.lastIndex) {
                                                currentChapterIndex++
                                            }
                                        },
                                        enabled = currentChapterIndex < chapters.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = AppStrings.cdNextChapter(),
                                            tint = if (currentChapterIndex < chapters.lastIndex) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.2f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 3.6 Format toolkit: helpers that belong to this writing type
                        // للسيناريو صف أزراره الخاص فوق — الصف التاني بيكرّر نفس الأسماء
                        // («شخصية» و«توجيه» و«انتقال») فبيتلغبط المستخدم. صف واحد بس.
                        if (writingType != WritingType.SCRIPT) run {
                            val guide = WritingTypeGuides.of(writingType)
                            val isAr = currentLang == AppLanguage.ARABIC
                            val commitContent: (String, Int) -> Unit = { newContent, cursor ->
                                contentTextFieldValue = TextFieldValue(
                                    text = newContent,
                                    selection = TextRange(cursor.coerceIn(0, newContent.length))
                                )
                                if (hasChapters && activeChapter != null) {
                                    val updatedList = chapters.mapIndexed { idx, ch ->
                                        if (idx == currentChapterIndex) ch.copy(content = newContent) else ch
                                    }
                                    chapters = updatedList
                                    val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                    noteContent = aggregated
                                    saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                } else {
                                    noteContent = newContent
                                    saveNote(contentToSave = newContent)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(currentBookTheme.accentColor.copy(alpha = 0.22f))
                                                .clickable {
                                                    val snippet = if (isAr) guide.templateAr else guide.templateEn
                                                    if (snippet.isNotEmpty()) {
                                                        val tfv = contentTextFieldValue
                                                        val base = if (tfv.text.isBlank()) "" else tfv.text
                                                        commitContent(base + snippet, (base + snippet).length)
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (isAr) "قالب" else "Template",
                                                color = currentBookTheme.accentColor,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                    }
                                    for (index in guide.inserts.indices) {
                                        val ins = guide.inserts[index]
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(currentBookTheme.textColor.copy(alpha = 0.08f))
                                                .clickable {
                                                    val tfv = contentTextFieldValue
                                                    val start = tfv.selection.start.coerceIn(0, tfv.text.length)
                                                    val end = tfv.selection.end.coerceIn(0, tfv.text.length)
                                                    val from = minOf(start, end)
                                                    val to = maxOf(start, end)
                                                    val newText = tfv.text.substring(0, from) + ins.snippet + tfv.text.substring(to)
                                                    val cursor = (from + ins.snippet.length - ins.cursorBack)
                                                        .coerceIn(0, newText.length)
                                                    commitContent(newText, cursor)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (isAr) ins.labelAr else ins.labelEn,
                                                color = currentBookTheme.textColor.copy(alpha = 0.85f),
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 3.4 طاقم لامبو — لمعة (١٠ كلمات) وسكون (٥٠ كلمة)
                        if (sparkJustDone || !sparkDoneToday) {
                            CastMissionCard(
                                artRes = com.lampo.note.R.drawable.ic_cast_lam3a,
                                name = AppStrings.castLam3aName(),
                                line = if (sparkJustDone) AppStrings.castLam3aDone()
                                       else AppStrings.castLam3aMission(castWords, com.lampo.note.encourage.SparkRule.TARGET_WORDS),
                                accent = currentBookTheme.accentColor,
                                textColor = currentBookTheme.textColor,
                                done = sparkJustDone,
                                onClick = { sparkJustDone = false }
                            )
                        }
                        if (missionJustDone) {
                            CastMissionCard(
                                artRes = com.lampo.note.R.drawable.ic_cast_sukoon,
                                name = AppStrings.castSukoonName(),
                                line = AppStrings.castSukoonDone(),
                                accent = currentBookTheme.accentColor,
                                textColor = currentBookTheme.textColor,
                                done = true,
                                onClick = { missionJustDone = false }
                            )
                        }

                        // 4. Book content directly underneath
                        BasicTextField(
                            value = contentTextFieldValue,
                            onValueChange = { newTfv ->
                                // كشف اللصق: الزيادة الكبيرة في نص واحد = لصق، ومش بتتحسب كتابة
                                com.lampo.note.encourage.PasteGuard.onTextChanged(
                                    contentTextFieldValue.text, newTfv.text
                                )
                                castWords = com.lampo.note.encourage.PasteGuard.typedWordsToday()
                                if (com.lampo.note.encourage.SparkEngine.check(context)) {
                                    sparkJustDone = true
                                    sparkDoneToday = true
                                    android.util.Log.i("LBCON", "SPARK shown words=$castWords")
                                }
                                if (com.lampo.note.encourage.MissionEngine.check(context)) {
                                    missionJustDone = true
                                }
                                contentTextFieldValue = newTfv
                                val newContent = newTfv.text
                                if (hasChapters && activeChapter != null) {
                                    val updatedList = chapters.mapIndexed { idx, ch ->
                                        if (idx == currentChapterIndex) ch.copy(content = newContent) else ch
                                    }
                                    chapters = updatedList
                                    val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                    noteContent = aggregated
                                    saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                } else {
                                    noteContent = newContent
                                    saveNote(contentToSave = newContent)
                                }
                            },
                            textStyle = TextStyle(
                                color = currentBookTheme.textColor,
                                fontSize = pageAppearance.fontSizeSp.sp,
                                lineHeight = (pageAppearance.fontSizeSp * pageAppearance.lineSpacingMultiplier).sp,
                                fontFamily = resolvedFontFamily,
                                letterSpacing = 0.2.sp,
                                textAlign = if (writingType == WritingType.POETRY) poetryAlignment else TextAlign.Start
                            ),
                            cursorBrush = SolidColor(currentBookTheme.accentColor),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = if (keyboardUp) 110.dp else 360.dp)
                                ) {
                                    if (contentTextFieldValue.text.isEmpty()) {
                                        Text(
                                            text = when (writingType) {
                                                // A chapter note asks for chapter one. A plain
                                                // story asks for its first line, nothing more.
                                                WritingType.STORY ->
                                                    if (hasChapters) AppStrings.chapterOnePlaceholder()
                                                    else AppStrings.startWriting()
                                                WritingType.POETRY -> AppStrings.poemPlaceholder()
                                                WritingType.CONVERSATION -> AppStrings.dialoguePlaceholder()
                                                WritingType.SCRIPT -> AppStrings.scenePlaceholder()
                                                WritingType.PLANNING -> AppStrings.planPlaceholder()
                                                WritingType.IDEAS -> AppStrings.ideaPlaceholder()
                                                WritingType.DIARY -> AppStrings.journalPlaceholder()
                                                else -> AppStrings.contentPlaceholder(currentLang)
                                            },
                                            color = currentBookTheme.textColor.copy(alpha = 0.35f),
                                            fontSize = pageAppearance.fontSizeSp.sp,
                                            lineHeight = (pageAppearance.fontSizeSp * pageAppearance.lineSpacingMultiplier).sp,
                                            fontFamily = resolvedFontFamily,
                                            textAlign = if (writingType == WritingType.POETRY) poetryAlignment else TextAlign.Start
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = bodyMinHeight)
                                .focusRequester(bodyFocusRequester)
                                .testTag("input_note_content")
                        )

                        // 5. Story Finish Chapter Action Card (Hidden in Reader Mode)
                        if (!isReaderMode && hasChapters && activeChapter != null) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Surface(
                                onClick = { finishCurrentChapter() },
                                shape = RoundedCornerShape(12.dp),
                                color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_finish_chapter")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = currentBookTheme.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = AppStrings.finishChapterNext(number = "${activeChapter.number}"),
                                        color = currentBookTheme.accentColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }

                // Floating Word Suggestions Bar anchored right above the keyboard without altering Scaffold padding
                AnimatedVisibility(
                    visible = !isReaderMode && wordSuggestionsEnabled && currentSuggestions.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("bar_word_suggestions"),
                        shape = RoundedCornerShape(16.dp),
                        color = appTheme.cardColor.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.45f)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(appTheme.primaryColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${currentSuggestions.size}",
                                    color = appTheme.primaryColor,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                itemsIndexed(
                                    items = currentSuggestions,
                                    key = { index, suggestion -> "$index-$suggestion" }
                                ) { _, suggestion ->
                                    Surface(
                                        onClick = { applySuggestion(suggestion) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = appTheme.primaryColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.5f)),
                                        modifier = Modifier.testTag("chip_suggestion_$suggestion")
                                    ) {
                                        Text(
                                            text = suggestion,
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    
                if (!keyboardUp) {
                    LampoRestingLamp(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 20.dp, bottom = 10.dp),
                        size = 64.dp
                    )
                }
            }}

    // 1. Comprehensive Writer Tools Sheet (Theme, Paper, Stickers, Chapters, AI, Atmosphere, Details, Export)
    if (showToolsSheet) {
        WriterToolsSheet(
            formattingHint = WritingTypeGuides.of(writingType).let {
                if (currentLang == AppLanguage.ARABIC) it.tipAr else it.tipEn
            },
            noteTitle = noteTitle,
            noteContent = noteContent,
            currentThemeId = pageThemeId,
            onSelectTheme = { chosenThemeId ->
                pageThemeId = chosenThemeId.key
                saveNote(themeToSave = chosenThemeId.key)
            },
            customAppearance = pageAppearance,
            onUpdateAppearance = { updatedAppearance ->
                pageAppearance = updatedAppearance
                saveNote(appearanceToSave = updatedAppearance)
            },
            onAddSticker = { newSticker ->
                stickers = stickers + newSticker
                selectedStickerId = null
                saveNote(stickersToSave = stickers)
                (context as? android.app.Activity)?.window?.decorView?.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
            },
            activeStickersCount = stickers.size,
            onClearAllStickers = {
                stickers = emptyList()
                selectedStickerId = null
                saveNote(stickersToSave = emptyList())
                Toast.makeText(context, "Cleared stickers from page", Toast.LENGTH_SHORT).show()
            },
            onTriggerAiExpand = {
                val state = MonetizationManager.state.value
                // Keyless builds ship the offline companion instead of a model;
                // it costs nothing to run, so the ad gate must not block it.
                if (!com.lampo.note.ai.AiAvailability.hasModel || state.canUseAi) {
                    showAiSuggestionSheet = true
                } else if (!state.isAiAccessActive) {
                    showAiUnlockDialog = true
                } else {
                    Toast.makeText(context, AppStrings.dailyAiLimitReached(currentLang), Toast.LENGTH_LONG).show()
                }
            },
            onOpenCosmicMuse = {
                showMuseSheet = true
            },
            audioEngine = audioEngine,
            isLocked = isLocked,
            onToggleLock = {
                if (isLocked) {
                    isLocked = false
                    saveNote(lockedToSave = false)
                    Toast.makeText(context, "Note unlocked", Toast.LENGTH_SHORT).show()
                } else {
                    showSecurityDialog = true
                }
            },
            currentMood = noteMood,
            onSelectMood = { newMood ->
                noteMood = newMood
                saveNote(moodToSave = newMood)
            },
            allLists = allLists,
            selectedListId = selectedListId,
            onSelectList = { newListId ->
                selectedListId = newListId
                saveNote(listToSave = newListId)
            },
            tags = noteTags,
            onOpenTagPicker = { showTagPickerDialog = true },
            // Chapters
            hasChapters = hasChapters,
            chapters = chapters,
            currentChapterIndex = currentChapterIndex,
            onSelectChapter = { idx ->
                currentChapterIndex = idx
            },
            onAddChapter = {
                val nextNum = chapters.size + 1
                val newCh = BookChapter(
                    number = nextNum,
                    title = "Chapter $nextNum",
                    content = "",
                    isCompleted = false
                )
                chapters = chapters + newCh
                currentChapterIndex = chapters.lastIndex
                val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                noteContent = aggregated
                saveNote(contentToSave = aggregated, chaptersToSave = chapters)
            },
            onDeleteChapter = { delId ->
                if (chapters.size > 1) {
                    chapters = chapters.filterNot { it.id == delId }
                    currentChapterIndex = currentChapterIndex.coerceIn(0, chapters.lastIndex)
                    val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = chapters)
                }
            },
            onRenameChapter = { renameId, newTitle ->
                chapters = chapters.map { if (it.id == renameId) it.copy(title = newTitle) else it }
                val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                noteContent = aggregated
                saveNote(contentToSave = aggregated, chaptersToSave = chapters)
            },
            // Mode Adaptations
            writingType = writingType,
            writingMetadata = writingMetadata,
            onUpdateMetadata = { updatedMeta ->
                writingMetadata = updatedMeta
                saveNote(metadataToSave = updatedMeta)
            },
            // Reader & Export
            onOpenReader = {
                saveNote()
                if (currentNoteId > 0L) {
                    onNavigateToReader(currentNoteId)
                } else {
                    scope.launch {
                        val savedId = repository.insertOrUpdateNote(
                            NoteEntity(
                                title = noteTitle,
                                content = noteContent,
                                listId = selectedListId,
                                isLocked = isLocked,
                                mood = noteMood,
                                pageThemeId = pageThemeId,
                                stickersJson = BookSticker.serializeList(stickers),
                                pageAppearanceJson = pageAppearance.toJson(),
                                writingType = writingType.id,
                                hasChapters = hasChapters,
                                chaptersJson = BookChapter.serializeList(chapters),
                                writingMetadataJson = writingMetadata.toJson().toString(),
                                tagsJson = TagHelper.serializeTags(noteTags)
                            )
                        )
                        currentNoteId = savedId
                        onNavigateToReader(savedId)
                    }
                }
            },
            onShareText = {
                ShareExportHelper.shareText(
                    context = context,
                    title = noteTitle,
                    text = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent
                )
            },
            onShareImage = {
                ShareExportHelper.shareAsImage(
                    context = context,
                    title = noteTitle,
                    subtitleOrChapter = if (hasChapters && activeChapter != null) "Chapter ${activeChapter.number}: ${activeChapter.title}" else "",
                    content = if (hasChapters && activeChapter != null) activeChapter.content else noteContent,
                    theme = currentBookTheme,
                    stickers = stickers,
                    writingType = writingType
                )
            },
            onExportPdf = {
                ShareExportHelper.exportAsPdf(
                    context = context,
                    title = noteTitle,
                    content = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent,
                    chapters = chapters,
                    writingType = writingType
                )
            },
            onExportMarkdown = {
                val markdown = repository.exportNoteAsMarkdown(
                    NoteEntity(
                        id = currentNoteId,
                        title = noteTitle,
                        content = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent,
                        listId = selectedListId,
                        mood = noteMood,
                        pageThemeId = pageThemeId,
                        stickersJson = BookSticker.serializeList(stickers),
                        pageAppearanceJson = pageAppearance.toJson(),
                        writingType = writingType.id,
                        hasChapters = hasChapters,
                        chaptersJson = BookChapter.serializeList(chapters),
                        writingMetadataJson = writingMetadata.toJson().toString()
                    ),
                    currentList?.name ?: "Book"
                )
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Markdown Book Note", markdown))
                Toast.makeText(context, "Markdown copied to clipboard!", Toast.LENGTH_SHORT).show()
            },
            onOpenPomodoro = {
                showToolsSheet = false
                showPomodoroSheet = true
            },
            onDismiss = { showToolsSheet = false }
        )
    }

    // 2. Cosmic Muse Writing Suggestions Sheet (adapted to Writing Type!)
    if (showMuseSheet) {
        CosmicMuseSheet(
            assistant = writingAssistant,
            currentNoteTitle = noteTitle,
            currentNoteContent = currentContentToDisplay,
            onDismiss = { showMuseSheet = false },
            onInsertText = { text ->
                if (hasChapters && activeChapter != null) {
                    val newChText = activeChapter.content + text
                    contentTextFieldValue = TextFieldValue(text = newChText, selection = TextRange(newChText.length))
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = newChText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    val newText = noteContent + text
                    noteContent = newText
                    contentTextFieldValue = TextFieldValue(text = newText, selection = TextRange(newText.length))
                    saveNote(contentToSave = noteContent)
                }
            }
        )
    }

    // 3. Gemini AI Suggestion Generator Bottom Sheet (Finish or Expand Note)
    if (showAiSuggestionSheet) {
        AiNoteSuggestionBottomSheet(
            assistant = writingAssistant,
            currentNoteTitle = noteTitle,
            currentNoteContent = currentContentToDisplay,
            onAppendText = { textToAppend ->
                if (hasChapters && activeChapter != null) {
                    val updatedText = if (activeChapter.content.isBlank()) textToAppend else activeChapter.content.trimEnd() + "\n\n" + textToAppend
                    contentTextFieldValue = TextFieldValue(text = updatedText, selection = TextRange(updatedText.length))
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = updatedText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    val updatedText = if (noteContent.isBlank()) {
                        textToAppend
                    } else {
                        noteContent.trimEnd() + "\n\n" + textToAppend
                    }
                    noteContent = updatedText
                    contentTextFieldValue = TextFieldValue(text = updatedText, selection = TextRange(updatedText.length))
                    saveNote(contentToSave = noteContent)
                }
            },
            onReplaceText = { newText ->
                contentTextFieldValue = TextFieldValue(text = newText, selection = TextRange(newText.length))
                if (hasChapters && activeChapter != null) {
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    noteContent = newText
                    saveNote(contentToSave = noteContent)
                }
            },
            onDismiss = { showAiSuggestionSheet = false }
        )
    }

    // AI Co-Writer Unlock Dialog (2 Rewarded Ads for 24h)
    if (showAiUnlockDialog) {
        AiUnlockDialog(
            onDismiss = { showAiUnlockDialog = false },
            onUnlocked = {
                showAiUnlockDialog = false
                showAiSuggestionSheet = true
            }
        )
    }

    // 4. Security Lock Dialog
    if (showSecurityDialog) {
        SecurityVaultDialog(
            securityManager = securityManager,
            isSettingNewPin = false,
            onDismiss = { showSecurityDialog = false },
            onSuccess = {
                isLocked = true
                saveNote(lockedToSave = true)
                showSecurityDialog = false
                Toast.makeText(context, "Note secured in private vault", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 5. Add Conversation Speaker Dialog
    if (showAddSpeakerDialog) {
        AlertDialog(
            onDismissRequest = { showAddSpeakerDialog = false },
            title = { Text(LocalAppLanguage.current.strings().addSpeakerTitle(), color = appTheme.textPrimaryColor) },
            text = {
                OutlinedTextField(
                    value = newSpeakerInput,
                    onValueChange = { newSpeakerInput = it },
                    label = { Text(LocalAppLanguage.current.strings().speakerNameLabel()) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newSpeakerInput.isNotBlank()) {
                        val trimmed = newSpeakerInput.trim()
                        if (!writingMetadata.conversationSpeakers.contains(trimmed)) {
                            val updatedMeta = writingMetadata.copy(conversationSpeakers = writingMetadata.conversationSpeakers + trimmed)
                            writingMetadata = updatedMeta
                            saveNote(metadataToSave = updatedMeta)
                        }
                    }
                    newSpeakerInput = ""
                    showAddSpeakerDialog = false
                }) {
                    Text(LocalAppLanguage.current.strings().add(), color = appTheme.primaryColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSpeakerDialog = false }) {
                    Text(LocalAppLanguage.current.strings().cancel(), color = appTheme.textMutedColor)
                }
            }
        )
    }

    // 100% Offline English <-> Arabic Translator Sheet
    if (showTranslatorSheet) {
        OfflineTranslatorSheet(
            initialText = currentContentToDisplay,
            onDismissRequest = { showTranslatorSheet = false },
            onInsertIntoNote = { translatedText ->
                val addition = if (currentContentToDisplay.isEmpty() || currentContentToDisplay.endsWith("\n")) "" else "\n\n"
                val newContent = currentContentToDisplay + addition + translatedText
                contentTextFieldValue = TextFieldValue(text = newContent, selection = TextRange(newContent.length))
                if (hasChapters && activeChapter != null) {
                    val updatedList = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = newContent) else ch
                    }
                    chapters = updatedList
                    val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                } else {
                    noteContent = newContent
                    saveNote(contentToSave = newContent)
                }
                Toast.makeText(context, AppStrings.translationInserted(), Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Note Tag Picker Dialog
    if (showTagPickerDialog) {
        TagPickerDialog(
            currentTags = noteTags,
            allAvailableTags = allTagsFromDb,
            onUpdateTags = { updatedTags ->
                noteTags = updatedTags
                saveNote(tagsToSave = updatedTags, immediate = true)
            },
            onCreateNewTag = { newTagName, colorHex ->
                scope.launch {
                    repository.insertOrUpdateTag(
                        TagEntity(name = newTagName, colorHex = colorHex)
                    )
                }
            },
            onDeleteTagFromDb = { tagIdToDelete ->
                scope.launch {
                    repository.deleteTag(tagIdToDelete)
                }
            },
            onDismiss = { showTagPickerDialog = false }
        )
    }

    // Pomodoro Focus Sanctuary Bottom Sheet
    if (showPomodoroSheet) {
        PomodoroFocusSheet(
            noteId = currentNoteId,
            noteTitle = noteTitle,
            currentWordCount = wordCount,
            audioEngine = audioEngine,
            repository = repository,
            onDismiss = { showPomodoroSheet = false }
        )
    }
}


/**
 * Stickers, in the text flow at the end of the note.
 *
 * A sticker takes its own space on the page instead of floating over the words,
 * so it can never sit on top of a sentence. It still drags - left and right
 * inside its own band - and it scrolls with the note, so a long note pushes it
 * down rather than burying it.
 */
@Composable
private fun StickerFlowStrip(
    stickers: List<BookSticker>,
    selectedStickerId: String?,
    editable: Boolean,
    onSelect: (String?) -> Unit,
    onUpdate: (BookSticker) -> Unit,
    onGestureEnd: () -> Unit,
    onDelete: (String) -> Unit,
    onDuplicate: (BookSticker) -> Unit
) {
    val density = LocalDensity.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stickers.forEach { sticker ->
            val def = StickerLibrary.findDefinition(sticker.stickerId)
            val isSelected = sticker.id == selectedStickerId
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .testTag("sticker_row_${sticker.id}")
            ) {
                val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val boxPx = with(density) { 64.dp.toPx() }
                val travel = (widthPx - boxPx).coerceAtLeast(1f)
                val latest by rememberUpdatedState(sticker)
                val x = sticker.xPercent.coerceIn(0f, 1f) * travel
                Box(
                    modifier = Modifier
                        .offset { IntOffset(x.roundToInt(), 8.dp.roundToPx()) }
                        .size(64.dp)
                        .pointerInput(sticker.id, editable) {
                            if (!editable) return@pointerInput
                            detectDragGestures(
                                onDragStart = { onSelect(sticker.id) },
                                onDragEnd = { onGestureEnd() },
                                onDragCancel = { onGestureEnd() }
                            ) { change, drag ->
                                change.consume()
                                val cur = latest.xPercent.coerceIn(0f, 1f) * travel
                                val nx = (cur + drag.x).coerceIn(0f, travel)
                                onUpdate(latest.copy(xPercent = nx / travel))
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (editable) onSelect(if (isSelected) null else sticker.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    StickerArt(
                        def = def,
                        sizeDp = (44 * sticker.scale).dp,
                        modifier = Modifier
                            .rotate(sticker.rotation)
                            .alpha(sticker.opacity)
                            .testTag("sticker_${sticker.id}")
                    )
                }
            }
            if (isSelected && editable) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StickerActionButton(Icons.Default.Remove, "Smaller") {
                        onUpdate(sticker.copy(scale = (sticker.scale - 0.2f).coerceAtLeast(0.5f)))
                        onGestureEnd()
                    }
                    StickerActionButton(Icons.Default.Add, "Bigger") {
                        onUpdate(sticker.copy(scale = (sticker.scale + 0.2f).coerceAtMost(2.5f)))
                        onGestureEnd()
                    }
                    StickerActionButton(Icons.AutoMirrored.Filled.RotateRight, "Rotate") {
                        onUpdate(sticker.copy(rotation = (sticker.rotation + 30f) % 360f))
                        onGestureEnd()
                    }
                    StickerActionButton(Icons.Default.ContentCopy, "Duplicate") {
                        onDuplicate(sticker.copy(id = java.util.UUID.randomUUID().toString()))
                    }
                    StickerActionButton(Icons.Default.Delete, "Remove") {
                        onDelete(sticker.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(18.dp)
        )
    }
}
