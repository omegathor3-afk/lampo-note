package com.example.ui.screens

import com.example.ui.AppStrings
import android.widget.Toast
import com.example.ui.strings
import com.example.ui.LocalAppLanguage
import com.example.ui.i18n.Digits
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.model.BookChapter
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CosmicAudioEngine
import com.example.book.BookPageThemeData
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.data.model.HighlightEntity
import com.example.data.repository.NoteRepository
import com.example.reader.PronunciationRule
import com.example.reader.ReaderSpeakerEngine
import com.example.reader.ReadingStyle
import com.example.reader.SmartTextPreparer
import com.example.ui.components.BookPageSurface
import com.example.ui.components.DeepSpaceOceanBackground
import com.example.ui.dialogs.VoiceSettingsSheet
import com.example.ui.dialogs.VoiceSheetTab
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    noteId: Long,
    repository: NoteRepository,
    audioEngine: CosmicAudioEngine,
    readerSpeaker: ReaderSpeakerEngine,
    onBack: () -> Unit
) {
    val currentTheme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // Read once here: the save toast below fires from a click handler.
    val lang = LocalAppLanguage.current

    val noteState by repository.observeNoteById(noteId).collectAsState(initial = null)
    val highlights by repository.getHighlightsForNote(noteId).collectAsState(initial = emptyList())

    val note = noteState ?: return

    // Derive Book Page Theme & Appearance from the note's saved state
    val pageTheme: BookPageThemeData = remember(note.pageThemeId) {
        BookPageThemeRegistry.getTheme(note.pageThemeId)
    }
    val pageAppearance: PageCustomAppearance = remember(note.pageAppearanceJson) {
        PageCustomAppearance.fromJson(note.pageAppearanceJson)
    }
    val stickers: List<BookSticker> = remember(note.stickersJson) {
        BookSticker.parseList(note.stickersJson)
    }

    val resolvedFontFamily = remember(pageAppearance.fontType, pageTheme.fontFamily) {
        when (pageAppearance.fontType) {
            "Serif" -> FontFamily.Serif
            "Sans" -> FontFamily.SansSerif
            "Monospace" -> FontFamily.Monospace
            "Cursive" -> FontFamily.Cursive
            else -> pageTheme.fontFamily
        }
    }

    // Chapters
    val chapters = remember(note.chaptersJson) {
        BookChapter.parseList(note.chaptersJson)
    }
    var selectedChapterIndex by remember { mutableIntStateOf(0) }
    val activeChapter = remember(note.hasChapters, chapters, selectedChapterIndex) {
        if (note.hasChapters && chapters.isNotEmpty()) {
            chapters.getOrNull(selectedChapterIndex) ?: chapters.first()
        } else {
            null
        }
    }

    // Paragraphs
    val paragraphs = remember(note.content, note.title, activeChapter) {
        val textToSplit = if (activeChapter != null) activeChapter.content else note.content
        val list = textToSplit.split("\n\n").filter { it.isNotBlank() }
        if (list.isEmpty() && note.title.isNotBlank()) listOf(note.title) else list
    }

    val isEntireNoteArabic = remember(note.title, note.content) {
        SmartTextPreparer.isArabicText("${note.title}\n${note.content}")
    }

    // Load saved per-book pronunciations
    val savedPronunciations = remember(note.pageAppearanceJson) {
        try {
            val json = JSONObject(note.pageAppearanceJson)
            val pronStr = json.optString("pronunciations", "[]")
            PronunciationRule.parseList(pronStr)
        } catch (_: Exception) {
            emptyList()
        }
    }

    LaunchedEffect(savedPronunciations) {
        if (savedPronunciations.isNotEmpty()) {
            readerSpeaker.loadPronunciationRules(savedPronunciations)
        }
    }

    // Voice Speaker states
    val isSpeaking by readerSpeaker.isSpeaking.collectAsState()
    val isSpeakerPaused by readerSpeaker.isPaused.collectAsState()
    val activeSegmentIndex by readerSpeaker.currentSegmentIndex.collectAsState()
    val totalSegments by readerSpeaker.totalSegments.collectAsState()
    val currentChapterTitle by readerSpeaker.currentChapterTitle.collectAsState()
    val currentVoice by readerSpeaker.selectedVoice.collectAsState()
    val currentStyle by readerSpeaker.readingStyle.collectAsState()
    val speechRate by readerSpeaker.speechRate.collectAsState()

    // Local UI states
    var isVoicePlayerExplicitlyOpen by remember { mutableStateOf(false) }
    val showVoicePlayer = isVoicePlayerExplicitlyOpen || isSpeaking || isSpeakerPaused

    var showVoiceSheet by remember { mutableStateOf(false) }
    var voiceSheetInitialTab by remember { mutableStateOf(VoiceSheetTab.VOICES) }

    var showAnnotationsSheet by remember { mutableStateOf(false) }
    var selectedParagraphForAnnotation by remember { mutableStateOf<String?>(null) }
    var annotationInput by remember { mutableStateOf("") }
    var highlightColorHex by remember { mutableStateOf("#00F2FE") }

    // Reading progress & list scrolling
    var readingProgress by remember { mutableFloatStateOf(note.readingProgress) }
    val listState = rememberLazyListState()

    // Auto-scroll when speaker advances segment
    LaunchedEffect(activeSegmentIndex) {
        if (activeSegmentIndex in paragraphs.indices) {
            listState.animateScrollToItem((activeSegmentIndex + 1).coerceIn(0, paragraphs.size))
            readingProgress = (activeSegmentIndex.toFloat() / paragraphs.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        }
    }

    DeepSpaceOceanBackground(lowPowerMode = false) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // Calm, uncluttered top bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Exit back
                        IconButton(
                            onClick = {
                                scope.launch {
                                    repository.insertOrUpdateNote(
                                        note.copy(readingProgress = readingProgress)
                                    )
                                    onBack()
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_reader_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = AppStrings.cdExitReader(),
                                tint = currentTheme.textPrimaryColor
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Read Aloud Primary Pill Toggle
                        Surface(
                            onClick = {
                                if (isSpeaking) {
                                    readerSpeaker.pause()
                                } else if (isSpeakerPaused) {
                                    readerSpeaker.resume()
                                } else {
                                    isVoicePlayerExplicitlyOpen = true
                                    readerSpeaker.startReading(note.title, paragraphs, 0, note.id)
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSpeaking) currentTheme.primaryColor.copy(alpha = 0.2f) else currentTheme.surfaceColor,
                            border = BorderStroke(
                                1.dp,
                                if (isSpeaking) currentTheme.primaryColor else currentTheme.cardBorderColor.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("btn_read_aloud_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = AppStrings.cdReadAloud(),
                                    tint = currentTheme.primaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        isSpeaking -> "Reading..."
                                        isSpeakerPaused -> "Paused"
                                        else -> "Read Aloud"
                                    },
                                    color = currentTheme.textPrimaryColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Annotations icon
                        IconButton(
                            onClick = { showAnnotationsSheet = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_view_annotations")
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = AppStrings.cdAnnotations(),
                                    tint = if (highlights.isNotEmpty()) currentTheme.primaryColor else currentTheme.textMutedColor
                                )
                                if (highlights.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(currentTheme.accentColor)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    }

                    // Reading progress line
                    LinearProgressIndicator(
                        progress = { readingProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp)),
                        color = currentTheme.primaryColor,
                        trackColor = currentTheme.cardBorderColor.copy(alpha = 0.2f),
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // BOOK PAGE CANVAS
                BookPageSurface(
                    theme = pageTheme,
                    customAppearance = pageAppearance,
                    stickers = stickers,
                    selectedStickerId = null,
                    onSelectSticker = {},
                    onUpdateSticker = {},
                    onDeleteSticker = {},
                    onDuplicateSticker = {},
                    isEditable = false
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Book Title
                        item {
                            Spacer(modifier = Modifier.height(18.dp))
                            val isTitleArabic = SmartTextPreparer.isArabicText(note.title)
                            CompositionLocalProvider(
                                LocalLayoutDirection provides (if (isTitleArabic) LayoutDirection.Rtl else LayoutDirection.Ltr)
                            ) {
                                Text(
                                    text = if (note.title.isBlank()) LocalAppLanguage.current.strings().untitledBookNote()
                                        else com.example.data.model.localizedNoteTitle(
                                            note.title,
                                            com.example.data.model.WritingType.fromId(note.writingType),
                                            LocalAppLanguage.current
                                        ),
                                    color = pageTheme.titleColor,
                                    fontSize = (pageAppearance.fontSizeSp + 6).sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = resolvedFontFamily,
                                    letterSpacing = 0.4.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = if (note.hasChapters && chapters.size > 1) 8.dp else 18.dp)
                                        .testTag("reader_book_title")
                                )
                            }
                        }

                        // Chapters navigation chips if multi-chapter story
                        if (note.hasChapters && chapters.size > 1) {
                            item {
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    itemsIndexed(chapters) { idx, ch ->
                                        val isSel = idx == selectedChapterIndex
                                        Surface(
                                            onClick = {
                                                selectedChapterIndex = idx
                                                if (isSpeaking) readerSpeaker.stop()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSel) pageTheme.accentColor.copy(alpha = 0.25f) else pageTheme.paperColor.copy(alpha = 0.5f),
                                            border = BorderStroke(1.dp, if (isSel) pageTheme.accentColor else pageTheme.textColor.copy(alpha = 0.2f))
                                        ) {
                                            Text(
                                                text = AppStrings.chapterHeading(lang, ch.number, ch.title),
                                                color = pageTheme.textColor,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Paragraphs
                        itemsIndexed(paragraphs) { index, paragraph ->
                            val isCurrentReading = (isSpeaking || isSpeakerPaused) && activeSegmentIndex == index
                            val hasHighlight = highlights.any { it.textSnippet in paragraph || paragraph in it.textSnippet }
                            val isParaArabic = SmartTextPreparer.isArabicText(paragraph)

                            CompositionLocalProvider(
                                LocalLayoutDirection provides (if (isParaArabic) LayoutDirection.Rtl else LayoutDirection.Ltr)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isCurrentReading -> pageTheme.accentColor.copy(alpha = 0.16f)
                                                hasHighlight -> pageTheme.accentColor.copy(alpha = 0.10f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .border(
                                            width = if (isCurrentReading) 1.5.dp else 0.dp,
                                            color = if (isCurrentReading) pageTheme.accentColor.copy(alpha = 0.7f) else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            selectedParagraphForAnnotation = paragraph
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Column {
                                        if (isCurrentReading) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = null,
                                                    tint = pageTheme.accentColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "\u200E¶ ${Digits.of(index + 1, lang)}/${Digits.of(paragraphs.size, lang)}\u200E",
                                                    color = pageTheme.accentColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Text(
                                            text = paragraph,
                                            color = pageTheme.textColor,
                                            fontSize = pageAppearance.fontSizeSp.sp,
                                            lineHeight = (pageAppearance.fontSizeSp * pageAppearance.lineSpacingMultiplier).sp,
                                            fontFamily = resolvedFontFamily,
                                            letterSpacing = 0.2.sp
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            // Extra clearance for bottom player
                            Spacer(modifier = Modifier.height(130.dp))
                        }
                    }
                }

                // COMPACT VOICE READER BOTTOM PLAYER
                AnimatedVisibility(
                    visible = showVoicePlayer,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = currentTheme.cardColor.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, currentTheme.cardBorderColor),
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            // Row 1: Chapter info & Pill buttons (Voice, Style, Speed)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (currentChapterTitle.isNotBlank()) currentChapterTitle else "\u200E¶ ${Digits.of(activeSegmentIndex + 1, lang)}/${Digits.of(totalSegments.coerceAtLeast(1), lang)}\u200E",
                                    color = currentTheme.textMutedColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Voice pill
                                    Surface(
                                        onClick = {
                                            voiceSheetInitialTab = VoiceSheetTab.VOICES
                                            showVoiceSheet = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = currentTheme.surfaceColor,
                                        border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = currentVoice?.language?.flag ?: "🌐",
                                                fontSize = 11.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = currentVoice?.displayName?.take(18) ?: "Voice",
                                                color = currentTheme.textPrimaryColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    // Style pill
                                    Surface(
                                        onClick = {
                                            voiceSheetInitialTab = VoiceSheetTab.STYLES
                                            showVoiceSheet = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = currentTheme.surfaceColor,
                                        border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = currentStyle.displayName,
                                            color = currentTheme.primaryColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    // Speed pill
                                    Surface(
                                        onClick = {
                                            voiceSheetInitialTab = VoiceSheetTab.SPEED_OPTIONS
                                            showVoiceSheet = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = currentTheme.surfaceColor,
                                        border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "${"%.2f".format(speechRate)}x",
                                            color = currentTheme.textPrimaryColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Row 2: Playback Controls (Prev, Play/Pause, Next, Progress, Stop)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Previous
                                IconButton(
                                    onClick = { readerSpeaker.previousSegment() },
                                    modifier = Modifier.size(32.dp),
                                    enabled = totalSegments > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipPrevious,
                                        contentDescription = AppStrings.cdPreviousSegment(),
                                        tint = currentTheme.primaryColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Play / Pause
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) {
                                            readerSpeaker.pause()
                                        } else if (isSpeakerPaused) {
                                            readerSpeaker.resume()
                                        } else {
                                            readerSpeaker.startReading(note.title, paragraphs, activeSegmentIndex, note.id)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(currentTheme.primaryColor)
                                        .testTag("btn_bottom_player_play_pause")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isSpeaking) "Pause" else "Play",
                                        tint = if (currentTheme.isLight) Color.White else currentTheme.backgroundColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Next
                                IconButton(
                                    onClick = { readerSpeaker.nextSegment() },
                                    modifier = Modifier.size(32.dp),
                                    enabled = totalSegments > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = AppStrings.cdNextSegment(),
                                        tint = currentTheme.primaryColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                // Progress Slider
                                val currentSegmentFloat = activeSegmentIndex.toFloat()
                                val maxSegmentFloat = (totalSegments - 1).coerceAtLeast(0).toFloat()

                                Slider(
                                    value = if (maxSegmentFloat > 0f) currentSegmentFloat else 0f,
                                    onValueChange = { newVal ->
                                        readerSpeaker.jumpToSegment(newVal.toInt())
                                    },
                                    valueRange = 0f..maxSegmentFloat.coerceAtLeast(1f),
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = currentTheme.primaryColor,
                                        activeTrackColor = currentTheme.primaryColor,
                                        inactiveTrackColor = currentTheme.cardBorderColor.copy(alpha = 0.3f)
                                    )
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                // Stop / Close player
                                IconButton(
                                    onClick = {
                                        readerSpeaker.stop()
                                        isVoicePlayerExplicitlyOpen = false
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = AppStrings.cdStop(),
                                        tint = currentTheme.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Voice Settings & Reading Styles Sheet
    if (showVoiceSheet) {
        VoiceSettingsSheet(
            readerSpeaker = readerSpeaker,
            initialTab = voiceSheetInitialTab,
            onSavePronunciations = { newRules ->
                try {
                    val currentObj = try {
                        JSONObject(note.pageAppearanceJson)
                    } catch (_: Exception) {
                        JSONObject()
                    }
                    currentObj.put("pronunciations", PronunciationRule.serializeList(newRules))
                    scope.launch {
                        repository.insertOrUpdateNote(note.copy(pageAppearanceJson = currentObj.toString()))
                    }
                } catch (_: Exception) {
                }
            },
            onDismiss = { showVoiceSheet = false }
        )
    }

    // Paragraph Highlight & Annotation Dialog
    selectedParagraphForAnnotation?.let { paragraphText ->
        val existingHighlight = highlights.find { it.textSnippet in paragraphText || paragraphText in it.textSnippet }

        AlertDialog(
            onDismissRequest = { selectedParagraphForAnnotation = null },
            title = {
                Text(
                    text = if (existingHighlight != null) "Edit Annotation" else "Passage Options",
                    color = currentTheme.textPrimaryColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "\"${paragraphText.take(120)}${if (paragraphText.length > 120) "..." else ""}\"",
                        color = currentTheme.textMutedColor,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Start reading from here option
                    Button(
                        onClick = {
                            val pIndex = paragraphs.indexOf(paragraphText).coerceAtLeast(0)
                            isVoicePlayerExplicitlyOpen = true
                            readerSpeaker.startReading(note.title, paragraphs, pIndex, note.id)
                            selectedParagraphForAnnotation = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryColor.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = currentTheme.primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = LocalAppLanguage.current.strings().rdReadFromHere(),
                            color = currentTheme.primaryColor,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedTextField(
                        value = annotationInput,
                        onValueChange = { annotationInput = it },
                        label = { Text(LocalAppLanguage.current.strings().addReflectionLabel()) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primaryColor,
                            unfocusedBorderColor = currentTheme.cardBorderColor
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pIndex = paragraphs.indexOf(paragraphText).coerceAtLeast(0)
                        scope.launch {
                            repository.addHighlight(
                                HighlightEntity(
                                    noteId = noteId,
                                    textSnippet = paragraphText.take(160),
                                    colorHex = highlightColorHex,
                                    annotationText = annotationInput,
                                    startIndex = pIndex,
                                    endIndex = pIndex + 1
                                )
                            )
                            selectedParagraphForAnnotation = null
                            annotationInput = ""
                            Toast.makeText(context, AppStrings.toastPassageSaved(lang), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryColor)
                ) {
                    Text(LocalAppLanguage.current.strings().save(), color = if (currentTheme.isLight) Color.White else currentTheme.backgroundColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedParagraphForAnnotation = null }) {
                    Text(LocalAppLanguage.current.strings().close(), color = currentTheme.textMutedColor)
                }
            }
        )
    }

    // Annotations List Sheet
    if (showAnnotationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAnnotationsSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = currentTheme.cardColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = LocalAppLanguage.current.strings().rdSavedAnnotations(highlights.size.toString()),
                    color = currentTheme.textPrimaryColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (highlights.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = LocalAppLanguage.current.strings().rdNoAnnotations(),
                            color = currentTheme.textMutedColor,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(highlights) { _, hl ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = currentTheme.surfaceColor),
                                border = BorderStroke(1.dp, currentTheme.cardBorderColor.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "\"${hl.textSnippet}\"",
                                            color = currentTheme.textPrimaryColor,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic
                                        )
                                        if (hl.annotationText.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = LocalAppLanguage.current.strings().rdNotePrefix("${hl.annotationText}"),
                                                color = currentTheme.primaryColor,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                repository.deleteHighlight(hl.id)
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = AppStrings.cdDeleteHighlight(),
                                            tint = currentTheme.accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
