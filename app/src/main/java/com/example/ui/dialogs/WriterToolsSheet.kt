package com.example.ui.dialogs

import com.example.audio.displayTitle
import com.example.audio.displaySubtitle
import android.content.Context
import com.example.ui.strings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AmbientTrack
import com.example.audio.CosmicAudioEngine
import com.example.focus.FocusTimerManager
import com.example.focus.TimerState
import com.example.data.model.FocusMode
import com.example.ui.AppStrings
import com.example.book.BookPageThemeData
import com.example.book.BookPageThemeId
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.book.CustomStickerStore
import com.example.ui.components.StickerArt
import com.example.book.StickerLibrary
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import com.example.data.model.BookChapter
import com.example.data.model.WritingMetadata
import com.example.data.model.WritingType
import com.example.data.model.NoteListEntity
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.components.ListIconHelper
import com.example.ui.theme.LocalAppTheme
import java.util.UUID

enum class ToolsSection(val labelEn: String, val labelAr: String) {
    CHAPTERS("Chapters", "الفصول"),
    THEME("Themes", "السمات"),
    APPEARANCE("Paper & Font", "الورق والخط"),
    FOCUS("Focus Sprint", "جلسة تركيز"),
    VIDEO("Video Story", "فيديو القصة"),
    STICKERS("Stickers", "الملصقات"),
    WRITING("Writing", "الكتابة"),
    AI("AI Muse", "مساعد الذكاء"),
    MUSIC("Atmosphere", "الأجواء"),
    SECURITY("Details", "التفاصيل"),
    EXPORT("Export & Read", "تصدير وقراءة");

    fun getLabel(lang: AppLanguage): String = if (lang == AppLanguage.ARABIC) labelAr else labelEn
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
@OptIn(ExperimentalLayoutApi::class)
fun WriterToolsSheet(
    formattingHint: String = "",
    noteTitle: String = "",
    noteContent: String = "",
    currentThemeId: String,
    onSelectTheme: (BookPageThemeId) -> Unit,
    customAppearance: PageCustomAppearance,
    onUpdateAppearance: (PageCustomAppearance) -> Unit,
    onAddSticker: (BookSticker) -> Unit,
    activeStickersCount: Int,
    onClearAllStickers: () -> Unit,
    // AI triggers
    onTriggerAiExpand: () -> Unit,
    onOpenCosmicMuse: () -> Unit,
    // Audio engine
    audioEngine: CosmicAudioEngine,
    // Details
    isLocked: Boolean,
    onToggleLock: () -> Unit,
    currentMood: String,
    onSelectMood: (String) -> Unit,
    allLists: List<NoteListEntity>,
    selectedListId: Long,
    onSelectList: (Long) -> Unit,
    tags: List<String> = emptyList(),
    onOpenTagPicker: (() -> Unit)? = null,
    // Chapters
    hasChapters: Boolean = false,
    chapters: List<BookChapter> = emptyList(),
    currentChapterIndex: Int = 0,
    onSelectChapter: (Int) -> Unit = {},
    onAddChapter: () -> Unit = {},
    onDeleteChapter: (String) -> Unit = {},
    onRenameChapter: (String, String) -> Unit = { _, _ -> },
    // Mode Adaptations
    writingType: WritingType = WritingType.NOTE,
    writingMetadata: WritingMetadata = WritingMetadata(),
    onUpdateMetadata: (WritingMetadata) -> Unit = {},
    // Reader & Export
    onOpenReader: () -> Unit,
    onShareText: () -> Unit,
    onShareImage: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    onExportMarkdown: () -> Unit,
    // Focus & Pomodoro
    onOpenPomodoro: (() -> Unit)? = null,
    // Dismiss
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val currentLang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val availableSections = remember(hasChapters) {
        if (hasChapters) {
            listOf(
                ToolsSection.CHAPTERS,
                ToolsSection.THEME,
                ToolsSection.APPEARANCE,
                ToolsSection.FOCUS,
                ToolsSection.VIDEO,
                ToolsSection.STICKERS,
                ToolsSection.WRITING,
                ToolsSection.AI,
                ToolsSection.MUSIC,
                ToolsSection.SECURITY,
                ToolsSection.EXPORT
            )
        } else {
            listOf(
                ToolsSection.THEME,
                ToolsSection.APPEARANCE,
                ToolsSection.FOCUS,
                ToolsSection.VIDEO,
                ToolsSection.STICKERS,
                ToolsSection.WRITING,
                ToolsSection.AI,
                ToolsSection.MUSIC,
                ToolsSection.SECURITY,
                ToolsSection.EXPORT
            )
        }
    }

    var currentSection by remember { mutableStateOf(if (hasChapters) ToolsSection.CHAPTERS else ToolsSection.THEME) }
    var selectedStickerCategory by remember { mutableStateOf(StickerLibrary.categoriesWithCustom().first()) }
    var showCreateSticker by remember { mutableStateOf(false) }
    var chapterToRename by remember { mutableStateOf<BookChapter?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var showVideoGeneratorSheet by remember { mutableStateOf(false) }
    var gatedTheme by remember { mutableStateOf<BookPageThemeId?>(null) }
    var premiumThemesRefresh by remember { mutableStateOf(0) }
    var gatedStickerCategory by remember { mutableStateOf<String?>(null) }
    var premiumStickersRefresh by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        tonalElevation = 6.dp,
        modifier = Modifier
            .testTag("writer_tools_sheet")
            .semantics { testTagsAsResourceId = true }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.writerToolsTitle(currentLang),
                        color = appTheme.textPrimaryColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = AppStrings.closeToolsCd(currentLang),
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Category Navigation Tabs
            val tabListState = rememberLazyListState()
            LaunchedEffect(currentSection) {
                val index = availableSections.indexOf(currentSection)
                if (index >= 0) tabListState.animateScrollToItem(index)
            }
            LazyRow(
                state = tabListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(availableSections) { sec ->
                    val isSelected = currentSection == sec
                    Surface(
                        onClick = { currentSection = sec },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) appTheme.primaryColor else appTheme.cardColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                        ),
                        modifier = Modifier.testTag("tab_tools_${sec.name.lowercase()}")
                    ) {
                        Text(
                            text = sec.getLabel(currentLang),
                            color = if (isSelected) (if (appTheme.isLight) Color.White else appTheme.backgroundColor) else appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body content according to selected section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                if (formattingHint.isNotEmpty()) {
                    Text(
                        text = formattingHint,
                        color = appTheme.textMutedColor,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                if (tags.isNotEmpty() || onOpenTagPicker != null) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tags.forEach { t ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = appTheme.primaryColor.copy(alpha = 0.14f),
                                border = BorderStroke(0.8.dp, appTheme.primaryColor.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("chip_sheet_tag_$t")
                            ) {
                                Text(
                                    text = t,
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (onOpenTagPicker != null) {
                            Surface(
                                onClick = onOpenTagPicker,
                                shape = RoundedCornerShape(12.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(0.8.dp, appTheme.cardBorderColor),
                                modifier = Modifier.testTag("btn_sheet_add_tag")
                            ) {
                                Text(
                                    text = AppStrings.tagLabel(),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                when (currentSection) {
                    ToolsSection.CHAPTERS -> {
                        // Story Chapters Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.storyChaptersTitle(),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = AppStrings.chaptersInManuscript(count = "${chapters.size}"),
                                    color = appTheme.textMutedColor,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = {
                                    onAddChapter()
                                    Toast.makeText(context, AppStrings.newChapterAdded(), Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.primaryColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("btn_add_chapter_tools")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.addChapter(),
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chapters.forEachIndexed { index, chapter ->
                                val isCurrent = index == currentChapterIndex
                                val chWords = if (chapter.content.isBlank()) 0 else chapter.content.trim().split(Regex("\\s+")).size

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectChapter(index)
                                            onDismiss()
                                        }
                                        .testTag("chapter_item_$index"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrent) appTheme.primaryColor.copy(alpha = 0.15f) else appTheme.cardColor
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) appTheme.primaryColor else appTheme.cardBorderColor
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val chPrefix = AppStrings.chapterPrefix()
                                                Text(
                                                    text = "$chPrefix ${chapter.number}: ${chapter.title}",
                                                    color = appTheme.textPrimaryColor,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isCurrent) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = appTheme.primaryColor,
                                                    ) {
                                                        Text(
                                                            text = AppStrings.activeLabel(),
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            val wordsLabel = AppStrings.wordsLabel()
                                            val statusLabel = if (chapter.isCompleted) {
                                                AppStrings.completedLabel()
                                            } else {
                                                AppStrings.draftLabel()
                                            }
                                            Text(
                                                text = "$chWords $wordsLabel • $statusLabel",
                                                color = appTheme.textMutedColor,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    chapterToRename = chapter
                                                    renameInput = chapter.title
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = AppStrings.cdRenameChapter(),
                                                    tint = appTheme.textMutedColor,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }

                                            if (chapters.size > 1) {
                                                IconButton(
                                                    onClick = {
                                                        onDeleteChapter(chapter.id)
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = AppStrings.cdDeleteChapter(),
                                                        tint = Color(0xFFFF6B6B),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.THEME -> {
                        // 1. Page Themes Grid
                        Text(
                            text = LocalAppLanguage.current.strings().wtBookPageTheme(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().wtBookPageThemeDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val allThemes = BookPageThemeRegistry.allThemes
                        val paperThemesUnlocked = remember(premiumThemesRefresh) {
                            com.example.monetization.PremiumGate.isUnlocked(context, com.example.monetization.PremiumFeature.PAPER_THEMES)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allThemes.chunked(2).forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowThemes.forEach { themeItem ->
                                        val isCurrent = currentThemeId.equals(themeItem.id.key, ignoreCase = true)
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    if (BookPageThemeId.isPremiumTheme(themeItem.id) && !paperThemesUnlocked) {
                                                        gatedTheme = themeItem.id
                                                    } else {
                                                        onSelectTheme(themeItem.id)
                                                    }
                                                }
                                                .testTag("theme_card_${themeItem.id.key}"),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                                            border = BorderStroke(
                                                if (isCurrent) 2.dp else 1.dp,
                                                if (isCurrent) appTheme.primaryColor else appTheme.cardBorderColor
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Mini paper preview swatch
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            if (themeItem.paperGradientEnd != null) {
                                                                Brush.verticalGradient(
                                                                    listOf(themeItem.paperColor, themeItem.paperGradientEnd)
                                                                )
                                                            } else {
                                                                Brush.linearGradient(listOf(themeItem.paperColor, themeItem.paperColor))
                                                            }
                                                        )
                                                        .border(0.8.dp, themeItem.borderColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                                )

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = com.example.book.ArabicLabels.themeName(themeItem.name, currentLang == AppLanguage.ARABIC),
                                                        color = appTheme.textPrimaryColor,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = com.example.book.ArabicLabels.themeDesc(themeItem.name, currentLang == AppLanguage.ARABIC),
                                                        color = appTheme.textMutedColor,
                                                        fontSize = 10.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (isCurrent) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = AppStrings.cdSelected(),
                                                        tint = appTheme.primaryColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else if (BookPageThemeId.isPremiumTheme(themeItem.id) && !paperThemesUnlocked) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = AppStrings.cdPremium(),
                                                        tint = appTheme.textMutedColor,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (rowThemes.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.APPEARANCE -> {
                        // 2. Paper & Font Appearance
                        Text(
                            text = LocalAppLanguage.current.strings().wtPageAppearance(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().wtPageAppearanceDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Font Type
                        Text(
                            text = LocalAppLanguage.current.strings().wtFontFamily(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Serif", "Sans", "Cursive", "Monospace").forEach { fType ->
                                val isSelected = customAppearance.fontType == fType
                                Surface(
                                    onClick = { onUpdateAppearance(customAppearance.copy(fontType = fType)) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.2f) else appTheme.cardColor,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = fType,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Font Size Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LocalAppLanguage.current.strings().fontSizeTitle(), color = appTheme.textPrimaryColor, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${customAppearance.fontSizeSp.toInt()} sp", color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.fontSizeSp,
                            onValueChange = { onUpdateAppearance(customAppearance.copy(fontSizeSp = it)) },
                            valueRange = 13f..24f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        // Line Spacing
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(AppStrings.lineSpacingLabel(), color = appTheme.textPrimaryColor, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(String.format(java.util.Locale.US, "%.1fx", customAppearance.lineSpacingMultiplier), color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.lineSpacingMultiplier,
                            onValueChange = { onUpdateAppearance(customAppearance.copy(lineSpacingMultiplier = it)) },
                            valueRange = 1.2f..2.2f,
                            steps = 10,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        // Page Margins
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LocalAppLanguage.current.strings().pageMarginTitle(), color = appTheme.textPrimaryColor, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${customAppearance.marginPaddingDp} dp", color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.marginPaddingDp.toFloat(),
                            onValueChange = { onUpdateAppearance(customAppearance.copy(marginPaddingDp = it.toInt())) },
                            valueRange = 12f..36f,
                            steps = 6,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggles: Ruled Lines, Page Borders, Page Number
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                AppStrings.ruledLines(currentLang),
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = customAppearance.showRuledLines,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showRuledLines = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                AppStrings.pageBorder(currentLang),
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = customAppearance.showBorders,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showBorders = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                AppStrings.showPageNumber(currentLang),
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = customAppearance.showPageNumber,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showPageNumber = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }
                    }

                    ToolsSection.FOCUS -> {
                        // Focus & Pomodoro Section
                        val timerState by FocusTimerManager.timerState.collectAsState()
                        val focusMode by FocusTimerManager.focusMode.collectAsState()
                        val secondsRemaining by FocusTimerManager.secondsRemaining.collectAsState()
                        val totalSeconds by FocusTimerManager.totalSeconds.collectAsState()
                        val wordsAdded by FocusTimerManager.wordsAdded.collectAsState()
                        val selectedTrack by FocusTimerManager.selectedTrack.collectAsState()
                        val autoPlaySoundscape by FocusTimerManager.autoPlaySoundscape.collectAsState()
                        val isAudioPlaying by audioEngine.isPlaying.collectAsState()
                        val currentVolume by audioEngine.volume.collectAsState()

                        val modeColor = when (focusMode) {
                            FocusMode.WORK -> Color(0xFFFF5252)
                            FocusMode.SHORT_BREAK -> Color(0xFF00E676)
                            FocusMode.LONG_BREAK -> Color(0xFF00B0FF)
                        }

                        Text(
                            text = AppStrings.pomodoroToolsTitle(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.pomodoroToolsDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Mode Selector Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(appTheme.cardColor)
                                .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(12.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FocusMode.values().forEach { mode ->
                                val isSelected = focusMode == mode
                                val mColor = when (mode) {
                                    FocusMode.WORK -> Color(0xFFFF5252)
                                    FocusMode.SHORT_BREAK -> Color(0xFF00E676)
                                    FocusMode.LONG_BREAK -> Color(0xFF00B0FF)
                                }
                                Surface(
                                    onClick = {
                                        FocusTimerManager.startSession(
                                            mode = mode,
                                            minutes = mode.defaultMinutes,
                                            noteTitle = noteTitle,
                                            audioEngine = audioEngine,
                                            context = context
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) mColor.copy(alpha = 0.22f) else Color.Transparent,
                                    border = if (isSelected) BorderStroke(1.dp, mColor) else null,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = mode.titleFor(currentLang),
                                        color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Timer Display Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.5.dp, modeColor.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val mins = secondsRemaining / 60
                                val secs = secondsRemaining % 60
                                val formatted = "%02d:%02d".format(mins, secs)

                                Text(
                                    text = formatted,
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )

                                val statusLabel = when (timerState) {
                                    TimerState.IDLE -> AppStrings.readyToStart()
                                    TimerState.RUNNING -> AppStrings.flowActiveFocus()
                                    TimerState.PAUSED -> AppStrings.pausedLabel()
                                    TimerState.FINISHED -> AppStrings.sessionCompleted()
                                }

                                Text(
                                    text = statusLabel,
                                    color = modeColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if (focusMode == FocusMode.WORK && wordsAdded > 0) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "+$wordsAdded words written",
                                        color = appTheme.primaryColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Controls
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { FocusTimerManager.stopSession(audioEngine) },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = AppStrings.cdReset(),
                                            tint = appTheme.textMutedColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Button(
                                        onClick = {
                                            when (timerState) {
                                                TimerState.RUNNING -> FocusTimerManager.pauseSession(audioEngine)
                                                TimerState.PAUSED -> FocusTimerManager.resumeSession(audioEngine)
                                                TimerState.IDLE, TimerState.FINISHED -> {
                                                    FocusTimerManager.startSession(
                                                        mode = focusMode,
                                                        minutes = (totalSeconds / 60).coerceAtLeast(1),
                                                        noteTitle = noteTitle,
                                                        audioEngine = audioEngine,
                                                        context = context
                                                    )
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = modeColor),
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (timerState) {
                                                TimerState.RUNNING -> AppStrings.pauseLabel()
                                                TimerState.PAUSED -> AppStrings.resumeLabel()
                                                TimerState.IDLE -> AppStrings.startLabel()
                                                TimerState.FINISHED -> AppStrings.restartLabel()
                                            },
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    if (onOpenPomodoro != null) {
                                        Surface(
                                            onClick = onOpenPomodoro,
                                            shape = RoundedCornerShape(20.dp),
                                            color = appTheme.primaryColor.copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = AppStrings.expandLabel(),
                                                color = appTheme.primaryColor,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Soundscape selection
                        Text(
                            text = AppStrings.ambientSyncTitleShort(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val focusTracks = listOf(
                            AmbientTrack.THETA_DRONE,
                            AmbientTrack.GAMMA_CONCENTRATION,
                            AmbientTrack.SOLFEGGIO_528,
                            AmbientTrack.ALPHA_CALM_10HZ,
                            AmbientTrack.ZEN_MONASTERY,
                            AmbientTrack.RAINY_WINDOW,
                            AmbientTrack.INTERSTELLAR_DRIFT
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(focusTracks) { track ->
                                val isTrackActive = selectedTrack == track
                                Surface(
                                    onClick = {
                                        FocusTimerManager.setTrack(track, audioEngine)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isTrackActive) appTheme.primaryColor.copy(alpha = 0.22f) else appTheme.cardColor,
                                    border = BorderStroke(1.dp, if (isTrackActive) appTheme.primaryColor else appTheme.cardBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = ListIconHelper.getIcon(track.icon),
                                            contentDescription = null,
                                            tint = if (isTrackActive) appTheme.primaryColor else appTheme.textMutedColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = track.displayTitle(),
                                            color = if (isTrackActive) appTheme.primaryColor else appTheme.textPrimaryColor,
                                            fontSize = 11.sp,
                                            fontWeight = if (isTrackActive) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.STICKERS -> {
                        // 3. Stickers Picker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = LocalAppLanguage.current.strings().wtStickersLibrary(),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = LocalAppLanguage.current.strings().wtStickersHint(activeStickersCount.toString()),
                                    color = appTheme.textMutedColor,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (activeStickersCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = onClearAllStickers,
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = LocalAppLanguage.current.strings().wtClearAll(),
                                        color = Color(0xFFFF6B6B),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Row
                        val stickerPacksUnlocked = remember(premiumStickersRefresh) {
                            com.example.monetization.PremiumGate.isUnlocked(context, com.example.monetization.PremiumFeature.STICKER_PACKS)
                        }
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(StickerLibrary.categoriesWithCustom()) { cat ->
                                val isSelected = selectedStickerCategory == cat
                                val isPremiumCat = StickerLibrary.isPremiumCategory(cat)
                                Surface(
                                    onClick = {
                                        if (isPremiumCat && !stickerPacksUnlocked) {
                                            gatedStickerCategory = cat
                                        } else {
                                            selectedStickerCategory = cat
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.cardColor,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = com.example.book.ArabicLabels.category(cat, currentLang == AppLanguage.ARABIC),
                                            color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (isPremiumCat && !stickerPacksUnlocked) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = AppStrings.cdPremium(),
                                                tint = appTheme.textMutedColor,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stickers Grid for chosen category
                        val categoryStickers = StickerLibrary.getByCategory(selectedStickerCategory)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (selectedStickerCategory == CustomStickerStore.CATEGORY) {
                                Surface(
                                    onClick = { showCreateSticker = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = appTheme.accentColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, appTheme.accentColor),
                                    modifier = Modifier.size(54.dp).testTag("btn_create_sticker")
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+", fontSize = 22.sp, color = appTheme.accentColor)
                                    }
                                }
                            }
                            categoryStickers.forEach { stickerDef ->
                                Surface(
                                    onClick = {
                                        val newSticker = BookSticker(
                                            id = UUID.randomUUID().toString(),
                                            stickerId = stickerDef.id,
                                            category = stickerDef.category,
                                            xPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                                            yPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                                            scale = 1.0f,
                                            rotation = 0f
                                        )
                                        onAddSticker(newSticker)
                                        Toast.makeText(context, "Added ${stickerDef.name} to page", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = appTheme.cardColor,
                                    border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StickerArt(stickerDef, 38.dp)
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.WRITING -> {
                        // 4. Writing & Formatting
                        Text(
                            text = LocalAppLanguage.current.strings().wtAssistantStats(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().wtAssistantStatsDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = LocalAppLanguage.current.strings().wtQuickKeys(),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Icons.Default.FormatBold to "Bold",
                                        Icons.Default.FormatItalic to "Italic",
                                        Icons.Default.FormatQuote to "Quote",
                                        Icons.AutoMirrored.Filled.FormatListBulleted to "Bullet"
                                    ).forEach { (icon, label) ->
                                        Surface(
                                            onClick = {
                                                Toast.makeText(context, "$label shortcut ready", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = appTheme.surfaceColor,
                                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = appTheme.primaryColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(label, color = appTheme.textPrimaryColor, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.AI -> {
                        // 5. AI Muse
                        Text(
                            text = if (com.example.ai.AiAvailability.hasModel) LocalAppLanguage.current.strings().wtGeminiMuse() else if (LocalAppLanguage.current == AppLanguage.ARABIC) "أفكار كتابة" else "Writing ideas",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (com.example.ai.AiAvailability.hasModel) LocalAppLanguage.current.strings().wtGeminiMuseDesc() else if (LocalAppLanguage.current == AppLanguage.ARABIC) "أفكار ونهايات مقترحة من التطبيق، بلا نموذج ذكاء اصطناعي" else "Suggested ideas and endings from the app, without an AI model",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Option 1: AI Expand & Finish
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_tools_ai_expand")
                                .clickable {
                                    onDismiss()
                                    onTriggerAiExpand()
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.primaryColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (com.example.ai.AiAvailability.hasModel) "✨ Gemini: Finish & Expand Note" else if (LocalAppLanguage.current == AppLanguage.ARABIC) "✨ أفكار الكتابة: إكمال وتوسيع" else "✨ Writing ideas: finish & expand",
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = LocalAppLanguage.current.strings().wtAnalyzeDesc(),
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Option 2: Cosmic Muse
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onOpenCosmicMuse()
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.secondaryColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.secondaryColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = appTheme.secondaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = LocalAppLanguage.current.strings().wtMuseStarters(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = LocalAppLanguage.current.strings().wtMuseStartersDesc(),
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    ToolsSection.MUSIC -> {
                        // 6. Ambient Atmosphere & Music
                        val isPlaying by audioEngine.isPlaying.collectAsState()
                        val currentTrack by audioEngine.currentTrack.collectAsState()
                        val volume by audioEngine.volume.collectAsState()
                        val boost by audioEngine.boostEnabled.collectAsState()

                        Text(
                            text = LocalAppLanguage.current.strings().wtAmbient(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().wtAmbientDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Master Player Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IconButton(
                                            onClick = { audioEngine.togglePlayPause() },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(appTheme.primaryColor)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isPlaying) "Pause" else "Play",
                                                tint = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = currentTrack.title,
                                                color = appTheme.textPrimaryColor,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isPlaying) "Playing soothing synthesizer" else "Paused",
                                                color = if (isPlaying) appTheme.primaryColor else appTheme.textMutedColor,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Cosmic Bass Boost
                                    Surface(
                                        onClick = { audioEngine.toggleBoost() },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (boost) appTheme.accentColor.copy(alpha = 0.25f) else appTheme.surfaceColor,
                                        border = BorderStroke(1.dp, if (boost) appTheme.accentColor else appTheme.cardBorderColor)
                                    ) {
                                        Text(
                                            text = LocalAppLanguage.current.strings().wtDeepBoost(),
                                            color = if (boost) appTheme.accentColor else appTheme.textMutedColor,
                                            fontSize = 11.sp,
                                            fontWeight = if (boost) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Volume Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = appTheme.textMutedColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Slider(
                                        value = volume,
                                        onValueChange = { audioEngine.setVolume(it) },
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = appTheme.primaryColor,
                                            activeTrackColor = appTheme.primaryColor,
                                            inactiveTrackColor = appTheme.cardBorderColor
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Track selection pills
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AmbientTrack.entries) { track ->
                                        val isTrackSelected = currentTrack == track
                                        Surface(
                                            onClick = { audioEngine.setTrack(track) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isTrackSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.surfaceColor,
                                            border = BorderStroke(1.dp, if (isTrackSelected) appTheme.primaryColor else appTheme.cardBorderColor)
                                        ) {
                                            Text(
                                                text = track.displayTitle(),
                                                color = if (isTrackSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                                                fontSize = 11.sp,
                                                fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.SECURITY -> {
                        // 7. Security, Notebook & Mood
                        Text(
                            text = LocalAppLanguage.current.strings().wtDocProps(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = LocalAppLanguage.current.strings().wtDocPropsDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Lock Toggle
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = if (isLocked) appTheme.accentColor else appTheme.textMutedColor
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isLocked) {
                                                AppStrings.vaultLocked()
                                            } else {
                                                AppStrings.publicPage()
                                            },
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isLocked) {
                                                AppStrings.requiresPin()
                                            } else {
                                                AppStrings.unlockedLabel()
                                            },
                                            color = appTheme.textMutedColor,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Switch(
                                    checked = isLocked,
                                    onCheckedChange = { onToggleLock() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = appTheme.accentColor)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mood selection
                        Text(
                            text = AppStrings.moodTag(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Deep Calm", "Inspired", "Cosmic Wonder", "Flow", "Night Zen").forEach { m ->
                                val isSelected = currentMood == m
                                val moodLabel = if (currentLang == AppLanguage.ARABIC) {
                                    when (m) {
                                        "Deep Calm" -> "هدوء"
                                        "Inspired" -> "إلهام"
                                        "Cosmic Wonder" -> "دهشة"
                                        "Flow" -> "تدفق"
                                        "Night Zen" -> "تأمل"
                                        else -> m
                                    }
                                } else m

                                Surface(
                                    onClick = { onSelectMood(m) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.2f) else appTheme.cardColor,
                                    border = BorderStroke(1.dp, if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor)
                                ) {
                                    Text(
                                        text = moodLabel,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Notebook / List Assignment
                        Text(
                            text = AppStrings.notebookCollection(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        LazyRow(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(allLists) { listEntity ->
                                val isSelected = listEntity.id == selectedListId
                                Surface(
                                    onClick = { onSelectList(listEntity.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.cardColor,
                                    border = BorderStroke(1.dp, if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = ListIconHelper.getIcon(listEntity.iconName),
                                            contentDescription = null,
                                            tint = ListIconHelper.parseColor(listEntity.colorHex),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = ListIconHelper.getLocalizedListName(listEntity.name, currentLang),
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tags & Categorization
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AppStrings.noteTags(),
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (onOpenTagPicker != null) {
                                TextButton(
                                    onClick = onOpenTagPicker,
                                    modifier = Modifier.testTag("btn_sheet_edit_tags")
                                ) {
                                    Text(
                                        text = AppStrings.editTags(),
                                        color = appTheme.primaryColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        if (tags.isEmpty()) {
                            Text(
                                text = AppStrings.noTagsLinked(),
                                color = appTheme.textMutedColor,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(tags) { t ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = appTheme.accentColor.copy(alpha = 0.16f),
                                        border = BorderStroke(0.8.dp, appTheme.accentColor.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "#$t",
                                            color = appTheme.accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.EXPORT -> {
                        // 8. Reader Mode & Export
                        Text(
                            text = AppStrings.readerPublishingTitle(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.readerPublishingDesc(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Reader Mode Button
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenReader()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.openBookReader(),
                                color = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Share Text
                            Surface(
                                onClick = onShareText,
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.shareText(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            // Share Image
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onShareImage()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = null,
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.pageImage(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Export PDF
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onExportPdf()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = Color(0xFFFF6B6B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.exportPdfOption(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            // Export Markdown
                            Surface(
                                onClick = onExportMarkdown,
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = null,
                                        tint = appTheme.secondaryColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.markdownOption(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Video Generator Launcher in Export
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showVideoGeneratorSheet = true }
                                .testTag("btn_export_generate_video"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(appTheme.accentColor.copy(alpha = 0.8f), appTheme.primaryColor.copy(alpha = 0.8f))))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.accentColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MovieCreation,
                                        contentDescription = null,
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppStrings.generateStoryVideo(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = AppStrings.storyVideoDesc(),
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    ToolsSection.VIDEO -> {
                        // Dedicated Video Generator Section
                        Text(
                            text = AppStrings.storyVideoTitle(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = AppStrings.storyVideoSubtitle(),
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Live Manuscript Preview Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showVideoGeneratorSheet = true }
                                .testTag("card_tools_video_generator"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF030712)),
                            border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(appTheme.accentColor, appTheme.primaryColor)))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(appTheme.accentColor.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MovieCreation,
                                                contentDescription = null,
                                                tint = appTheme.accentColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = AppStrings.videoStudioTitle(),
                                                color = Color.White,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = AppStrings.videoStudioDesc(),
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Mini Preview Screen of What was Written
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0A1128),
                                    border = BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        val displayTitle = if (noteTitle.isNotBlank()) noteTitle else {
                                            AppStrings.untitledStory()
                                        }
                                        val displaySample = if (noteContent.isNotBlank()) {
                                            if (noteContent.length > 90) noteContent.take(90) + "..." else noteContent
                                        } else {
                                            AppStrings.calmPageDesc()
                                        }

                                        Text(
                                            text = "🎬 $displayTitle",
                                            color = appTheme.primaryColor,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "$displaySample ▌",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            fontFamily = FontFamily.Serif
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = { showVideoGeneratorSheet = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("btn_open_video_generator")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.generatePreviewNow(),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Premium sticker pack gate
    gatedStickerCategory?.let { pendingCategory ->
        com.example.monetization.PremiumUnlockDialog(
            feature = com.example.monetization.PremiumFeature.STICKER_PACKS,
            onDismiss = { gatedStickerCategory = null },
            onUnlocked = {
                gatedStickerCategory = null
                premiumStickersRefresh++
                selectedStickerCategory = pendingCategory
            }
        )
    }

    // Premium theme gate
    gatedTheme?.let { pendingTheme ->
        com.example.monetization.PremiumUnlockDialog(
            feature = com.example.monetization.PremiumFeature.PAPER_THEMES,
            onDismiss = { gatedTheme = null },
            onUnlocked = {
                gatedTheme = null
                premiumThemesRefresh++
                onSelectTheme(pendingTheme)
            }
        )
    }

    // Video Generator Sheet
    if (showVideoGeneratorSheet) {
        VideoGeneratorSheet(
            noteTitle = noteTitle,
            noteContent = noteContent,
            writingType = writingType,
            chapters = chapters,
            audioEngine = audioEngine,
            onDismiss = { showVideoGeneratorSheet = false }
        )
    }

    if (showCreateSticker) {
        CreateStickerDialog(
            onDismiss = { showCreateSticker = false },
            onCreate = { def ->
                onAddSticker(
                    BookSticker(
                        id = UUID.randomUUID().toString(),
                        stickerId = def.id,
                        category = def.category,
                        xPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                        yPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                        scale = 1.0f,
                        rotation = 0f
                    )
                )
                selectedStickerCategory = CustomStickerStore.CATEGORY
                showCreateSticker = false
            }
        )
    }

    // Rename Chapter Dialog
    if (chapterToRename != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { chapterToRename = null },
            title = {
                Text(
                    text = AppStrings.renameChapterTitle(),
                    color = appTheme.textPrimaryColor
                )
            },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = {
                        Text(AppStrings.chapterTitleLabel())
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val ch = chapterToRename
                    if (ch != null && renameInput.isNotBlank()) {
                        onRenameChapter(ch.id, renameInput)
                    }
                    chapterToRename = null
                }) {
                    Text(
                        text = AppStrings.save(),
                        color = appTheme.primaryColor
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { chapterToRename = null }) {
                    Text(
                        text = AppStrings.cancel(),
                        color = appTheme.textMutedColor
                    )
                }
            }
        )
    }
}
