package com.example.ui.screens

import com.example.audio.displayTitle
import com.example.audio.displaySubtitle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.WorkspacePremium
import com.example.engine.WordSuggestionEngine
import com.example.monetization.LampoBannerAd
import com.example.monetization.MonetizationHubSheet
import com.example.ui.dialogs.OfflineTranslatorSheet
import com.example.ui.dialogs.ManageFoldersDialog
import com.example.ui.dialogs.TagPickerDialog
import com.example.data.model.TagEntity
import com.example.data.model.TagHelper
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Tag
import kotlinx.coroutines.launch
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Surface
import com.example.ui.theme.LocalAppTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CosmicAudioEngine
import com.example.audio.AmbientTrack
import com.example.audio.MusicCategory
import com.example.audio.MusicLibraryStore
import com.example.audio.UserMusicPlaylist
import com.example.data.model.NoteEntity
import com.example.data.model.NoteListEntity
import com.example.data.repository.NoteRepository
import com.example.security.SecurityManager
import com.example.ui.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.LocalAppLanguage
import com.example.ui.LocaleManager
import com.example.ui.strings
import com.example.reader.ReaderSpeakerEngine
import com.example.ui.components.AmbientMusicPlayerBar
import com.example.ui.components.VoiceReaderMiniPlayer
import com.example.ui.components.DeepSpaceOceanBackground
import com.example.ui.components.ListIconHelper
import com.example.ui.components.getCategoryIcon
import com.example.ui.components.getTrackIcon
import com.example.ui.components.MusicPlaylistsSection
import com.example.ui.components.MusicPlaylistUi
import com.example.ui.components.PlaylistDetailSheet
import com.example.ui.components.PlaylistDialogState
import com.example.ui.components.PlaylistNameDialog
import com.example.ui.dialogs.BackupExportDialog
import com.example.ui.dialogs.CreateListDialog
import com.example.ui.dialogs.TutorialSheet
import com.example.ui.dialogs.TutorialState
import com.example.ui.dialogs.tutorialGuideDesc
import com.example.ui.dialogs.tutorialGuideLabel
import com.example.ui.dialogs.SecurityVaultDialog
import com.example.ui.dialogs.WritingTypeSelectorSheet
import com.example.data.model.WritingType
import com.example.data.model.localizedNoteTitle
import com.example.ui.theme.BioluminescentCyan
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicCardSurface
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BgAnimationMode
import com.example.ui.theme.ThemeManager
import com.example.ui.settings.AppIconDialog
import com.example.ui.settings.AppIconSettingsRow
import com.example.ui.theme.VibeCategory
import com.example.ui.components.FocusRibbonBar
import com.example.ui.dialogs.PomodoroFocusSheet
import com.example.ui.theme.DeepAbyssDark
import com.example.ui.theme.DeepCoral
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.OceanTrenchSurface
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarWhite
import com.example.ui.theme.StardustMuted
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.StickerLibrary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    repository: NoteRepository,
    audioEngine: CosmicAudioEngine,
    securityManager: SecurityManager,
    highContrast: Boolean,
    onToggleHighContrast: (Boolean) -> Unit,
    lowPowerMode: Boolean,
    onToggleLowPowerMode: (Boolean) -> Unit,
    onOpenNote: (noteId: Long, listId: Long) -> Unit,
    onOpenReader: (noteId: Long) -> Unit,
    readerSpeaker: ReaderSpeakerEngine? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appTheme = LocalAppTheme.current

    val currentLang = LocalAppLanguage.current

    val notes by repository.allNotes.collectAsState(initial = emptyList())
    val lists by repository.allLists.collectAsState(initial = emptyList())
    val tags by repository.allTags.collectAsState(initial = emptyList())
    val focusSessions by repository.allFocusSessions.collectAsState(initial = emptyList())

    var selectedListId by remember { mutableLongStateOf(-1L) } // -1 for All
    var selectedTagName by remember { mutableStateOf<String?>(null) } // null for All Tags
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Notes & Lists, 1: Music Playlists

    // Dialog states
    var showWritingTypeSelector by remember { mutableStateOf(false) }
    var showThemesDialog by remember { mutableStateOf(false) }
    var showBasicSettingsDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showManageFoldersDialog by remember { mutableStateOf(false) }
    var editingFolder by remember { mutableStateOf<NoteListEntity?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAppIconDialog by remember { mutableStateOf(false) }
    // The guide opens on a launch that has not seen it yet. It is held in
    // rememberSaveable so a rotation keeps it on screen, but the seen flag is
    // re-checked once per screen so a restored state cannot reopen a guide the
    // user already skipped.
    var showTutorial by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!TutorialState.isSeen(context)) showTutorial = true
    }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showTranslatorSheet by remember { mutableStateOf(false) }
    var showMonetizationSheet by remember { mutableStateOf(false) }
    var showPomodoroSheet by remember { mutableStateOf(false) }
    var noteToUnlock by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToMove by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToEditTags by remember { mutableStateOf<NoteEntity?>(null) }

    // Filter notes with multi-criteria: Folder/List, Tag, and Text/Tag Search
    var sortMode by remember { mutableStateOf(0) }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val filteredNotes = notes.filter { note ->
        val matchesList = if (selectedListId == -1L) true else note.listId == selectedListId
        val noteTagsList = TagHelper.parseTags(note.tagsJson)
        val matchesTag = if (selectedTagName == null) true else {
            noteTagsList.any { it.equals(selectedTagName, ignoreCase = true) }
        }
        val cleanSearch = searchQuery.trim().removePrefix("#")
        val matchesSearch = if (cleanSearch.isBlank()) true else {
            note.title.contains(cleanSearch, ignoreCase = true) ||
            note.content.contains(cleanSearch, ignoreCase = true) ||
            noteTagsList.any { it.contains(cleanSearch, ignoreCase = true) }
        }
        matchesList && matchesTag && matchesSearch
    }.let { list ->
        when (sortMode) {
            1 -> list.sortedBy { it.updatedAt }
            2 -> list.sortedBy { it.title.lowercase() }
            3 -> list.sortedByDescending { it.content.length }
            else -> list.sortedByDescending { it.updatedAt }
        }
    }

    DeepSpaceOceanBackground(lowPowerMode = lowPowerMode) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(appTheme.surfaceColor.copy(alpha = 0.95f))
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    // Header row (App Title + Primary Language & Settings)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = AppStrings.appName(currentLang),
                                color = appTheme.textPrimaryColor,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = AppStrings.appSubtitle(currentLang),
                                color = appTheme.textMutedColor,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Polished Modern Language Capsule
                            Surface(
                                onClick = { showLanguageDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor.copy(alpha = 0.9f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    appTheme.primaryColor.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("btn_toggle_language")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = LocalAppLanguage.current.strings().cdLanguage(),
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = currentLang.code.uppercase(),
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.4.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showTutorial = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("btn_home_tutorial")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Help,
                                    contentDescription = tutorialGuideLabel(currentLang),
                                    tint = StardustMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = { showSettingsDialog = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("btn_settings")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = LocalAppLanguage.current.strings().cdSettings(),
                                    tint = StardustMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Secondary Quick Studio Tools Strip (Prevents cramping on 360dp phones)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pomodoro Focus Sanctuary Trigger
                        Surface(
                            onClick = { showPomodoroSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.cardColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("btn_home_pomodoro")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = LocalAppLanguage.current.strings().cdPomodoro(),
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Themes & Animations Dialog Trigger
                        Surface(
                            onClick = { showThemesDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.cardColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("btn_themes_animations")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = LocalAppLanguage.current.strings().cdThemes(),
                                    tint = appTheme.accentColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Offline Translator (English <-> Arabic)
                        Surface(
                            onClick = { showTranslatorSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.cardColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("btn_offline_translator")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.GTranslate,
                                    contentDescription = LocalAppLanguage.current.strings().cdTranslator(),
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Sync & Backup
                        Surface(
                            onClick = { showBackupDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.cardColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("btn_sync_backup")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = LocalAppLanguage.current.strings().cdSync(),
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Monetization / Premium & AI Access Hub
                        Surface(
                            onClick = { showMonetizationSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            color = appTheme.cardColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("btn_monetization_hub")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = LocalAppLanguage.current.strings().cdPremium(),
                                    tint = appTheme.accentColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Segmented Tab Switcher: Notes & Lists vs Music Playlists
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(appTheme.cardColor)
                            .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(12.dp))
                            .padding(3.dp)
                    ) {
                        // Notes & Lists Tab
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selectedTab == 0) appTheme.primaryColor.copy(alpha = 0.22f)
                                    else Color.Transparent
                                )
                                .clickable { selectedTab = 0 }
                                .padding(horizontal = 6.dp, vertical = 7.dp)
                                .testTag("tab_notes_and_lists")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = if (selectedTab == 0) appTheme.primaryColor else appTheme.textMutedColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.notesTab(currentLang),
                                color = if (selectedTab == 0) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Music Playlists Tab
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selectedTab == 1) appTheme.primaryColor.copy(alpha = 0.22f)
                                    else Color.Transparent
                                )
                                .clickable { selectedTab = 1 }
                                .padding(horizontal = 6.dp, vertical = 7.dp)
                                .testTag("tab_music_playlists")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (selectedTab == 1) appTheme.primaryColor else appTheme.textMutedColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.musicPlaylistsTab(currentLang),
                                color = if (selectedTab == 1) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (selectedTab == 0) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Search input
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(AppStrings.searchPlaceholder(currentLang), color = appTheme.textMutedColor, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = LocalAppLanguage.current.strings().cdSearch(),
                                    tint = appTheme.textMutedColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = appTheme.textPrimaryColor,
                                unfocusedTextColor = appTheme.textPrimaryColor,
                                focusedBorderColor = appTheme.primaryColor,
                                unfocusedBorderColor = appTheme.cardBorderColor,
                                focusedContainerColor = appTheme.cardColor,
                                unfocusedContainerColor = appTheme.cardColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("input_search_notes")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Organized Lists Filter Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // "All Notes" chip
                            item {
                                val isSelected = selectedListId == -1L
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) appTheme.primaryColor.copy(alpha = 0.22f)
                                            else appTheme.cardColor
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { selectedListId = -1L }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("chip_list_all")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AllInclusive,
                                        contentDescription = LocalAppLanguage.current.strings().cdAllNotes(),
                                        tint = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${AppStrings.allNotes(currentLang)} (${notes.size})",
                                        color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }

                            // User created lists
                            items(lists) { list ->
                                val isSelected = selectedListId == list.id
                                val listIcon = ListIconHelper.getIcon(list.iconName)
                                val listColor = ListIconHelper.parseColor(list.colorHex)
                                val noteCountInList = notes.count { it.listId == list.id }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) listColor.copy(alpha = 0.22f)
                                            else appTheme.cardColor
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) listColor else appTheme.cardBorderColor,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { selectedListId = list.id }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("chip_list_${list.id}")
                                ) {
                                    Icon(
                                        imageVector = listIcon,
                                        contentDescription = list.name,
                                        tint = listColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${ListIconHelper.getLocalizedListName(list.name, currentLang)} ($noteCountInList)",
                                        color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }

                            // "+ Add List" button
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(appTheme.cardColor)
                                        .border(1.dp, appTheme.accentColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                                        .clickable { 
                                            editingFolder = null
                                            showCreateListDialog = true 
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("btn_add_new_list")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = LocalAppLanguage.current.strings().cdCreateList(),
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.newList(currentLang),
                                        color = appTheme.accentColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // "Manage Folders" button
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(appTheme.cardColor)
                                        .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(20.dp))
                                        .clickable { showManageFoldersDialog = true }
                                        .padding(horizontal = 11.dp, vertical = 7.dp)
                                        .testTag("btn_manage_folders")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = LocalAppLanguage.current.strings().cdManageFolders(),
                                        tint = appTheme.textMutedColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.foldersLabel(),
                                        color = appTheme.textMutedColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Interactive Tags Filter Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // "All Tags" pill
                            item {
                                val isAllSelected = selectedTagName == null
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isAllSelected) appTheme.accentColor.copy(alpha = 0.22f)
                                            else appTheme.cardColor
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isAllSelected) appTheme.accentColor else appTheme.cardBorderColor,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { selectedTagName = null }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("chip_tag_all")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tag,
                                        contentDescription = null,
                                        tint = if (isAllSelected) appTheme.accentColor else appTheme.textMutedColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = AppStrings.allTags(),
                                        color = if (isAllSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }

                            // Dynamic tags from Room database
                            items(tags) { tagEntity ->
                                val isTagSelected = selectedTagName?.equals(tagEntity.name, ignoreCase = true) == true
                                val tagColor = ListIconHelper.parseColor(tagEntity.colorHex)
                                val noteCountWithTag = notes.count {
                                    TagHelper.parseTags(it.tagsJson).any { t -> t.equals(tagEntity.name, ignoreCase = true) }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isTagSelected) tagColor.copy(alpha = 0.26f)
                                            else appTheme.cardColor
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isTagSelected) tagColor else appTheme.cardBorderColor,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            selectedTagName = if (isTagSelected) null else tagEntity.name
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                        .testTag("chip_tag_${tagEntity.name}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(tagColor)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "#${tagEntity.name} ($noteCountWithTag)",
                                        color = if (isTagSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isTagSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Active Pomodoro Focus Ribbon Bar
                    FocusRibbonBar(
                        audioEngine = audioEngine,
                        onExpandFocusSheet = { showPomodoroSheet = true }
                    )
                }
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (readerSpeaker != null) {
                        VoiceReaderMiniPlayer(
                            readerSpeaker = readerSpeaker,
                            onOpenReader = onOpenReader
                        )
                    }
                    AmbientMusicPlayerBar(audioEngine = audioEngine)
                    LampoBannerAd()
                }
            },
            floatingActionButton = {
                if (selectedTab == 0) {
                    FloatingActionButton(
                        onClick = {
                            showWritingTypeSelector = true
                        },
                        containerColor = appTheme.primaryColor,
                        contentColor = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(bottom = 70.dp)
                            .testTag("fab_new_note")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = LocalAppLanguage.current.strings().cdCreateWriting(),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (selectedTab == 1) {
                // Dedicated Music Playlists View
                MusicPlaylistsView(
                    audioEngine = audioEngine,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else if (filteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = appTheme.primaryColor.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = AppStrings.emptyTitle(currentLang),
                            color = appTheme.textPrimaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.emptySubtitle(currentLang),
                            color = appTheme.textMutedColor,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Surface(
                            onClick = { showWritingTypeSelector = true },
                            shape = RoundedCornerShape(14.dp),
                            color = appTheme.primaryColor,
                            modifier = Modifier.testTag("btn_empty_new_writing")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppStrings.startWriting(),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    item(key = "home_header_cards") {
                        Column {
                        if (notes.isNotEmpty() && searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                com.example.ui.components.WritingPulseCard(notes = notes)
                            }
    
                            if (notes.isNotEmpty() && searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                com.example.ui.components.RevisitNoteCard(
                                    notes = notes,
                                    onOpen = { n -> onOpenNote(n.id, n.listId) }
                                )
                            }
    
                            if (notes.size > 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val sortStrings = LocalAppLanguage.current.strings()
                                val sortLabels = listOf(sortStrings.sortNewest(), sortStrings.sortOldest(), sortStrings.sortAz(), sortStrings.sortLongest())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    sortLabels.forEachIndexed { idx, label ->
                                        val selectedSort = sortMode == idx
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (selectedSort) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.cardColor)
                                                .clickable { sortMode = idx }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (selectedSort) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedSort) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    items(filteredNotes, key = { it.id }) { note ->
                        val noteList = lists.find { it.id == note.listId }
                        var showCardMenu by remember { mutableStateOf(false) }

                        val formattedDate = remember(note.updatedAt) {
                            SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date(note.updatedAt))
                        }

                        val listColor = noteList?.let { ListIconHelper.parseColor(it.colorHex) } ?: appTheme.primaryColor

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = appTheme.cardColor.copy(alpha = 0.94f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    brush = Brush.horizontalGradient(
                                        colors = if (note.isLocked) {
                                            listOf(appTheme.accentColor.copy(alpha = 0.6f), appTheme.cardBorderColor)
                                        } else {
                                            listOf(listColor.copy(alpha = 0.5f), appTheme.cardBorderColor, appTheme.cardBorderColor.copy(alpha = 0.3f))
                                        }
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (note.isLocked) {
                                        noteToUnlock = note
                                    } else {
                                        onOpenNote(note.id, note.listId)
                                    }
                                }
                                .testTag("note_card_${note.id}")
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                val bookTheme = remember(note.pageThemeId) {
                                    BookPageThemeRegistry.getTheme(note.pageThemeId)
                                }
                                val cardStickers = remember(note.stickersJson) {
                                    BookSticker.parseList(note.stickersJson)
                                }

                                // Title & action row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Mini book paper spine swatch
                                        Box(
                                            modifier = Modifier
                                                .size(width = 8.dp, height = 22.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(bookTheme.paperColor)
                                                .border(0.6.dp, bookTheme.borderColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))

                                        if (note.isLocked) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = LocalAppLanguage.current.strings().cdLocked(),
                                                tint = appTheme.accentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }

                                         Text(
                                             text = if (note.isLocked) {
                                                 AppStrings.lockedWithPin(currentLang)
                                             } else if (note.title.isBlank()) {
                                                 AppStrings.untitledBookNote()
                                             } else if (currentLang == AppLanguage.ARABIC && note.title == "The Deep Ocean of Stars") {
                                                 "محيط النجوم العميق"
                                             } else if (currentLang == AppLanguage.ARABIC && note.title == "Cosmic Vision & Ideas") {
                                                 "رؤية وأفكار كونية"
                                             } else {
                                                 localizedNoteTitle(note.title, WritingType.fromId(note.writingType), currentLang)
                                             },
                                             color = appTheme.textPrimaryColor,
                                             fontSize = 17.sp,
                                             fontWeight = FontWeight.SemiBold,
                                             maxLines = 1,
                                             overflow = TextOverflow.Ellipsis,
                                             modifier = Modifier.weight(1f, fill = false)
                                         )

                                         if (cardStickers.isNotEmpty() && !note.isLocked) {
                                             Spacer(modifier = Modifier.width(6.dp))
                                             Text(
                                                 text = cardStickers.take(3).mapNotNull { s ->
                                                     StickerLibrary.findDefinition(s.stickerId).glyph
                                                 }.joinToString(""),
                                                 fontSize = 13.sp,
                                                 maxLines = 1,
                                                 softWrap = false
                                             )
                                         }
                                     }

                                    Box {
                                        IconButton(
                                            onClick = { showCardMenu = true },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = LocalAppLanguage.current.strings().cdOptions(),
                                                tint = appTheme.textMutedColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = showCardMenu,
                                            onDismissRequest = { showCardMenu = false },
                                            modifier = Modifier.background(appTheme.surfaceColor)
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(AppStrings.openInReader(currentLang), color = appTheme.textPrimaryColor) },
                                                leadingIcon = {
                                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = appTheme.primaryColor)
                                                },
                                                onClick = {
                                                    showCardMenu = false
                                                    if (note.isLocked) {
                                                        noteToUnlock = note
                                                    } else {
                                                        onOpenReader(note.id)
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(AppStrings.editTags(), color = appTheme.textPrimaryColor) },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Tag, contentDescription = null, tint = appTheme.primaryColor)
                                                },
                                                onClick = {
                                                    showCardMenu = false
                                                    noteToEditTags = note
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(AppStrings.moveToFolder(), color = appTheme.textPrimaryColor) },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Folder, contentDescription = null, tint = appTheme.accentColor)
                                                },
                                                onClick = {
                                                    showCardMenu = false
                                                    noteToMove = note
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(AppStrings.copyMarkdown(currentLang), color = appTheme.textPrimaryColor) },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Share, contentDescription = null, tint = appTheme.textMutedColor)
                                                },
                                                onClick = {
                                                    showCardMenu = false
                                                    val md = repository.exportNoteAsMarkdown(note, noteList?.name ?: "General")
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText(note.title, md))
                                                    Toast.makeText(context, AppStrings.markdownCopied(), Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                            if (!note.isLocked) {
                                                DropdownMenuItem(
                                                    text = { Text(LocalAppLanguage.current.strings().menuShare(), color = appTheme.textPrimaryColor) },
                                                    leadingIcon = {
                                                        Icon(Icons.Default.Share, contentDescription = null, tint = appTheme.primaryColor)
                                                    },
                                                    onClick = {
                                                        showCardMenu = false
                                                        com.example.ui.export.ShareExportHelper.shareText(context, note.title, note.content)
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text(LocalAppLanguage.current.strings().menuDuplicate(), color = appTheme.textPrimaryColor) },
                                                    leadingIcon = {
                                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = appTheme.accentColor)
                                                    },
                                                    onClick = {
                                                        showCardMenu = false
                                                        scope.launch {
                                                            val now = System.currentTimeMillis()
                                                            repository.insertOrUpdateNote(
                                                                note.copy(
                                                                    id = 0,
                                                                    title = note.title + " (2)",
                                                                    createdAt = now,
                                                                    updatedAt = now
                                                                )
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = { Text(AppStrings.deleteNote(currentLang), color = DeepCoral) },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = DeepCoral)
                                                },
                                                onClick = {
                                                    showCardMenu = false
                                                    val deletedStrings = currentLang.strings()
                                                    scope.launch {
                                                        repository.deleteNote(note.id)
                                                        val res = snackbarHostState.showSnackbar(
                                                            message = deletedStrings.noteDeletedMsg(),
                                                            actionLabel = deletedStrings.undoLabel(),
                                                            duration = androidx.compose.material3.SnackbarDuration.Long
                                                        )
                                                        if (res == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                                            repository.insertOrUpdateNote(note.copy(id = 0))
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Content preview
                                Text(
                                    text = if (note.isLocked) AppStrings.lockedWithPin(currentLang) else note.content,
                                    color = appTheme.textMutedColor,
                                    fontSize = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 20.sp
                                )

                                // Note Card Tags
                                val cardTags = remember(note.tagsJson) { TagHelper.parseTags(note.tagsJson) }
                                if (cardTags.isNotEmpty() && !note.isLocked) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        cardTags.forEach { t ->
                                            val matchingTag = tags.find { it.name.equals(t, ignoreCase = true) }
                                            val tColor = matchingTag?.let { ListIconHelper.parseColor(it.colorHex) } ?: appTheme.primaryColor
                                            val isTagFilterActive = selectedTagName?.equals(t, ignoreCase = true) == true

                                            Surface(
                                                onClick = {
                                                    selectedTagName = if (isTagFilterActive) null else t
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isTagFilterActive) tColor.copy(alpha = 0.28f) else tColor.copy(alpha = 0.12f),
                                                border = BorderStroke(0.8.dp, if (isTagFilterActive) tColor else tColor.copy(alpha = 0.45f)),
                                                modifier = Modifier.testTag("note_tag_chip_${note.id}_$t")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                                ) {
                                                    Text(
                                                        text = "#$t",
                                                        color = if (isTagFilterActive) appTheme.textPrimaryColor else tColor,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isTagFilterActive) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Footer: List badge, mood, date (wraps cleanly on 360dp phones)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    FlowRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val cardWritingType = remember(note.writingType) {
                                            WritingType.fromId(note.writingType)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = appTheme.primaryColor.copy(alpha = 0.14f),
                                            border = androidx.compose.foundation.BorderStroke(0.8.dp, appTheme.primaryColor.copy(alpha = 0.4f))
                                        ) {
                                            Text(
                                                text = if (cardWritingType == WritingType.STORY && note.hasChapters) (AppStrings.storyChaptersTab()) else cardWritingType.getLocalizedDisplayName(currentLang),
                                                color = appTheme.primaryColor,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            )
                                        }

                                        if (noteList != null) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(listColor.copy(alpha = 0.18f))
                                                    .border(0.8.dp, listColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = ListIconHelper.getIcon(noteList.iconName),
                                                    contentDescription = null,
                                                    tint = listColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = ListIconHelper.getLocalizedListName(noteList.name, currentLang),
                                                    color = listColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        val localizedMood = if (currentLang == AppLanguage.ARABIC) {
                                            when (note.mood) {
                                                "Deep Calm" -> "هدوء عميق"
                                                "Inspired" -> "مُلهم"
                                                "Reflective" -> "تأملي"
                                                "Dreamy" -> "حالم"
                                                "Cosmic" -> "كوني"
                                                "Focused" -> "تركيز"
                                                else -> note.mood
                                            }
                                        } else note.mood
                                        Text(
                                            text = localizedMood,
                                            color = appTheme.accentColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    val readMins = remember(note.content, note.isLocked) {
                                        if (note.isLocked) 0 else {
                                            val w = note.content.trim().let { if (it.isEmpty()) 0 else it.split(Regex("\\s+")).size }
                                            if (w == 0) 0 else maxOf(1, (w + 199) / 200)
                                        }
                                    }
                                    Text(
                                        text = if (readMins > 0) LocalAppLanguage.current.strings().readMinutes(readMins) + " \u2022 " + formattedDate else formattedDate,
                                        color = appTheme.textMutedColor.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Writing Type Selector Sheet (Mandatory creation flow)
    if (showWritingTypeSelector) {
        WritingTypeSelectorSheet(
            onDismiss = { showWritingTypeSelector = false },
            onSelectType = { type, hasChapters ->
                showWritingTypeSelector = false
                scope.launch {
                    val initialList = if (selectedListId != -1L) selectedListId else (lists.firstOrNull()?.id ?: 1L)
                    val newId = repository.createWriting(
                        type = type,
                        hasChapters = hasChapters,
                        initialListId = initialList
                    )
                    onOpenNote(newId, initialList)
                }
            }
        )
    }

    // Create List Dialog
    if (showCreateListDialog) {
        CreateListDialog(
            onDismiss = { showCreateListDialog = false },
            onSave = { name, iconName, colorHex ->
                scope.launch {
                    val newListId = repository.insertOrUpdateList(
                        NoteListEntity(name = name, iconName = iconName, colorHex = colorHex)
                    )
                    selectedListId = newListId
                    showCreateListDialog = false
                    Toast.makeText(context, "List '$name' created", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Move note to list dialog
    if (noteToMove != null) {
        AlertDialog(
            onDismissRequest = { noteToMove = null },
            containerColor = appTheme.surfaceColor,
            title = { Text(AppStrings.moveToListAction(), color = appTheme.textPrimaryColor, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    lists.forEach { l ->
                        val isCurrent = noteToMove!!.listId == l.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) appTheme.cardColor else Color.Transparent)
                            .clickable {
                                scope.launch {
                                    repository.insertOrUpdateNote(noteToMove!!.copy(listId = l.id))
                                    noteToMove = null
                                }
                            }
                            .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = ListIconHelper.getIcon(l.iconName),
                                contentDescription = null,
                                tint = ListIconHelper.parseColor(l.colorHex),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(ListIconHelper.getLocalizedListName(l.name, currentLang), color = appTheme.textPrimaryColor, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { noteToMove = null }) {
                    Text(AppStrings.cancel(currentLang), color = appTheme.textMutedColor)
                }
            }
        )
    }

    // Unlock Note Security Dialog
    if (noteToUnlock != null) {
        SecurityVaultDialog(
            securityManager = securityManager,
            isSettingNewPin = false,
            onDismiss = { noteToUnlock = null },
            onSuccess = {
                val targetNote = noteToUnlock!!
                noteToUnlock = null
                onOpenNote(targetNote.id, targetNote.listId)
            }
        )
    }

    // Language Picker Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = appTheme.surfaceColor,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.languagePickerTitle(currentLang),
                        color = appTheme.textPrimaryColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.languagePickerDesc(currentLang),
                        color = appTheme.textMutedColor,
                        fontSize = 12.sp
                    )

                    AppLanguage.values().forEach { lang ->
                        val isSelected = currentLang == lang
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) appTheme.primaryColor.copy(alpha = 0.15f) else appTheme.cardColor
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    LocaleManager.setLanguage(lang, context)
                                    showLanguageDialog = false
                                }
                                .testTag("btn_select_lang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            LocaleManager.setLanguage(lang, context)
                                            showLanguageDialog = false
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = appTheme.primaryColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = lang.flag,
                                        fontSize = 20.sp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lang.nativeName,
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 15.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = lang.displayName,
                                            color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = LocalAppLanguage.current.strings().cdSelected(),
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showLanguageDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = appTheme.primaryColor)
                ) {
                    Text(AppStrings.close(currentLang))
                }
            }
        )
    }

    // Themes & Animations Dialog
    if (showThemesDialog) {
        var selectedTab by remember { mutableStateOf(0) }
        var selectedVibeCategory by remember { mutableStateOf(VibeCategory.ALL) }
        val activeTheme by ThemeManager.currentTheme.collectAsState()
        val activeAnim by ThemeManager.currentAnimation.collectAsState()

        val filteredThemes = remember(selectedVibeCategory) {
            if (selectedVibeCategory == VibeCategory.ALL) {
                AppTheme.values().toList()
            } else {
                AppTheme.values().filter { it.vibeCategory == selectedVibeCategory }
            }
        }

        AlertDialog(
            onDismissRequest = { showThemesDialog = false },
            containerColor = appTheme.surfaceColor,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = appTheme.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.cartoonThemesTitle(),
                            color = appTheme.textPrimaryColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.themeVibesList(count = "${AppTheme.values().size}"),
                            color = appTheme.textMutedColor,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Tab Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(appTheme.cardColor)
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == 0) appTheme.primaryColor.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { selectedTab = 0 }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.vibesCount(count = "${AppTheme.values().size}"),
                                color = if (selectedTab == 0) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == 1) appTheme.primaryColor.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { selectedTab = 1 }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.animationsTab(currentLang),
                                color = if (selectedTab == 1) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (selectedTab == 0) {
                        // Vibe Category Filter Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(VibeCategory.values().toList()) { cat ->
                                val isCatSelected = selectedVibeCategory == cat
                                val catTitle = cat.titleFor(currentLang)
                                Surface(
                                    onClick = { selectedVibeCategory = cat },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isCatSelected) appTheme.primaryColor.copy(alpha = 0.22f) else appTheme.cardColor,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCatSelected) appTheme.primaryColor else appTheme.cardBorderColor
                                    ),
                                    modifier = Modifier.testTag("chip_vibe_cat_${cat.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = cat.emoji, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = catTitle,
                                            color = if (isCatSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Themes / Vibes List
                        filteredThemes.forEach { theme ->
                            val isSelected = theme == activeTheme
                            val themeTitle = if (currentLang == AppLanguage.ARABIC) theme.titleAr else theme.titleEn
                            val themeSubtitle = if (currentLang == AppLanguage.ARABIC) theme.subtitleAr else theme.subtitleEn

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) theme.primaryColor.copy(alpha = 0.16f) else appTheme.cardColor
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) theme.primaryColor else appTheme.cardBorderColor,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        ThemeManager.setTheme(theme, context)
                                    }
                                    .testTag("btn_select_theme_${theme.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Vibe Emoji + Swatch preview
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(theme.backgroundColor)
                                                    .border(1.dp, theme.primaryColor.copy(alpha = 0.7f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = theme.vibeEmoji, fontSize = 16.sp)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(theme.backgroundColor)
                                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(theme.primaryColor))
                                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(theme.secondaryColor))
                                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(theme.accentColor))
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = themeTitle,
                                                color = appTheme.textPrimaryColor,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                            )
                                            Text(
                                                text = themeSubtitle,
                                                color = appTheme.textMutedColor,
                                                fontSize = 11.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = LocalAppLanguage.current.strings().cdSelected(),
                                            tint = theme.primaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Background Animations List
                        BgAnimationMode.values().forEach { anim ->
                            val isSelected = anim == activeAnim
                            val title = if (currentLang == AppLanguage.ARABIC) anim.titleAr else anim.titleEn
                            val desc = if (currentLang == AppLanguage.ARABIC) anim.descriptionAr else anim.descriptionEn

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) appTheme.primaryColor.copy(alpha = 0.15f) else appTheme.cardColor
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        ThemeManager.setAnimation(anim, context)
                                    }
                                    .testTag("btn_select_anim_${anim.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = title,
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = desc,
                                            color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                            fontSize = 11.sp
                                        )
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = LocalAppLanguage.current.strings().cdSelected(),
                                            tint = appTheme.primaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showThemesDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = appTheme.primaryColor)
                ) {
                    Text(AppStrings.close(currentLang))
                }
            }
        )
    }

    // Sync & Backup Dialog
    if (showBackupDialog) {
        BackupExportDialog(
            repository = repository,
            onDismiss = { showBackupDialog = false }
        )
    }

    // Settings Dialog (Includes Interactive Vibes & 2D Themes List Picker + Room DB Status)
    if (showAppIconDialog) {
        AppIconDialog(onDismiss = { showAppIconDialog = false })
    }

    if (showSettingsDialog) {
        val activeTheme by ThemeManager.currentTheme.collectAsState()

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = appTheme.surfaceColor,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.settingsTitle(currentLang),
                        color = appTheme.textPrimaryColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        onClick = {
                            showThemesDialog = true
                            showSettingsDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = activeTheme.primaryColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, activeTheme.primaryColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${activeTheme.vibeEmoji} ${if (currentLang == AppLanguage.ARABIC) activeTheme.titleAr else activeTheme.titleEn}",
                            color = appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Dialog content lives in its own window; opt in so the
                        // tour can address the settings rows by test tag.
                        .semantics { testTagsAsResourceId = true }
                        .verticalScroll(rememberScrollState())
                ) {
                    AppIconSettingsRow(onOpen = { showAppIconDialog = true })
                    Spacer(modifier = Modifier.height(8.dp))
                    // Vibes & themes open in the full studio - same compact row style as every other section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showThemesDialog = true
                                showSettingsDialog = false
                            }
                            .testTag("card_settings_vibes_picker")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = appTheme.accentColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.settingsVibesRow(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeTheme.vibeEmoji} ${if (currentLang == AppLanguage.ARABIC) activeTheme.titleAr else activeTheme.titleEn}",
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = appTheme.textMutedColor, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Basic settings (language, backup, translator, monetization, security) open in their own screen
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showBasicSettingsDialog = true
                                showSettingsDialog = false
                            }
                            .testTag("card_settings_basic_settings")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = appTheme.primaryColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.settingsBasicSection(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = AppStrings.settingsBasicSectionDesc(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = appTheme.textMutedColor, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // App guide: reopen the first-launch tutorial any time
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showTutorial = true
                                showSettingsDialog = false
                            }
                            .testTag("card_settings_tutorial")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Help, contentDescription = null, tint = appTheme.accentColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tutorialGuideLabel(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tutorialGuideDesc(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = appTheme.textMutedColor, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = appTheme.primaryColor)
                ) {
                    Text(AppStrings.close(currentLang))
                }
            }
        )

    }

    // First-launch / reopenable app guide
    if (showTutorial) {
        TutorialSheet(
            onFinished = {
                TutorialState.markSeen(context)
                showTutorial = false
            },
            // A rotation destroys the dialog window and fires dismiss; that is
            // not the user skipping, so the guide reappears on the next launch.
            onDismiss = { showTutorial = false }
        )
    }

    if (showChangePinDialog) {
        SecurityVaultDialog(
            securityManager = securityManager,
            isSettingNewPin = true,
            onDismiss = { showChangePinDialog = false },
            onSuccess = {
                showChangePinDialog = false
                Toast.makeText(context, "New vault PIN saved", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Basic Settings: language, backup, monetization, translator and security in their own screen
    if (showBasicSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showBasicSettingsDialog = false },
            containerColor = appTheme.surfaceColor,
            title = {
                Text(
                    text = AppStrings.settingsBasicSection(currentLang),
                    color = appTheme.textPrimaryColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // =========================================================================
                    // 2. LOCAL ROOM DATABASE PERSISTENCE STATUS CARD
                    // =========================================================================
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable {
                                showBackupDialog = true
                                showBasicSettingsDialog = false
                            }
                            .testTag("card_settings_room_db_status")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.localStorageRow(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = AppStrings.localStorageStats(currentLang, notes.size, lists.size, tags.size, focusSessions.size),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // App Language Button
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showLanguageDialog = true
                                showBasicSettingsDialog = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = appTheme.primaryColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.languageSection(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${currentLang.flag} ${currentLang.nativeName} (${currentLang.displayName})",
                                    color = appTheme.primaryColor,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Monetization & Access Hub Button in Settings
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showMonetizationSheet = true
                                showBasicSettingsDialog = false
                            }
                            .testTag("btn_settings_monetization")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = appTheme.accentColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.monetizationTitle(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = AppStrings.monetizationRowDesc(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Offline Translator Card in Settings
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                showTranslatorSheet = true
                                showBasicSettingsDialog = false
                            }
                            .testTag("btn_settings_offline_translator")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.GTranslate, contentDescription = null, tint = appTheme.primaryColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.translatorRow(currentLang),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = AppStrings.translatorRowDesc(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Word Suggestions Option in Settings
                    val wordSuggestionsEnabled by WordSuggestionEngine.isSuggestionsEnabled.collectAsState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.wordSuggestionsRow(currentLang),
                                color = appTheme.textPrimaryColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = AppStrings.wordSuggestionsRowDesc(currentLang),
                                color = appTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = wordSuggestionsEnabled,
                            onCheckedChange = { WordSuggestionEngine.setSuggestionsEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = appTheme.primaryColor,
                                checkedTrackColor = appTheme.cardColor
                            ),
                            modifier = Modifier.testTag("switch_word_suggestions")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // High-contrast Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.highContrast(currentLang), color = appTheme.textPrimaryColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(AppStrings.highContrastDesc(currentLang), color = appTheme.textMutedColor, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = highContrast,
                            onCheckedChange = onToggleHighContrast,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = appTheme.primaryColor,
                                checkedTrackColor = appTheme.cardColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Low Power / Older Device Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.lowPower(currentLang), color = appTheme.textPrimaryColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(AppStrings.lowPowerDesc(currentLang), color = appTheme.textMutedColor, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = lowPowerMode,
                            onCheckedChange = onToggleLowPowerMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = appTheme.accentColor,
                                checkedTrackColor = appTheme.cardColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Change Vault PIN
                    Card(
                        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(10.dp))
                            .clickable { showChangePinDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = appTheme.accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(AppStrings.vaultPin(currentLang), color = appTheme.textPrimaryColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(AppStrings.vaultPinDefault(currentLang), color = appTheme.textMutedColor, fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showBasicSettingsDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = appTheme.primaryColor)
                ) {
                    Text(AppStrings.close(currentLang))
                }
            }
        )
    }

    // Central Monetization & Access Hub Bottom Sheet
    if (showMonetizationSheet) {
        MonetizationHubSheet(
            onDismiss = { showMonetizationSheet = false }
        )
    }

    // 100% Offline English <-> Arabic Translator Sheet
    if (showTranslatorSheet) {
        OfflineTranslatorSheet(
            onDismissRequest = { showTranslatorSheet = false },
            onInsertIntoNote = { translatedText ->
                scope.launch {
                    val targetListId = if (selectedListId > 0L) selectedListId else 1L
                    val newNoteId = repository.insertOrUpdateNote(
                        NoteEntity(
                            title = AppStrings.translatedNote(),
                            content = translatedText,
                            listId = targetListId,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    showTranslatorSheet = false
                    onOpenNote(newNoteId, targetListId)
                }
            }
        )
    }

    // Pomodoro Focus Sanctuary Bottom Sheet on Home Screen
    if (showPomodoroSheet) {
        PomodoroFocusSheet(
            audioEngine = audioEngine,
            repository = repository,
            onDismiss = { showPomodoroSheet = false }
        )
    }
}

@Composable
fun MusicPlaylistsView(
    audioEngine: CosmicAudioEngine,
    modifier: Modifier = Modifier
) {
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val currentTrack by audioEngine.currentTrack.collectAsState()
    val isPlaying by audioEngine.isPlaying.collectAsState()
    val volume by audioEngine.volume.collectAsState()
    val boostEnabled by audioEngine.boostEnabled.collectAsState()
    val allCategories = remember { MusicCategory.values() }
    val userPlaylists by MusicLibraryStore.playlistsFlow.collectAsState()
    var openPlaylist by remember { mutableStateOf<MusicPlaylistUi?>(null) }
    var playlistDialog by remember { mutableStateOf<PlaylistDialogState?>(null) }

    fun persist(updated: List<UserMusicPlaylist>) = MusicLibraryStore.setPlaylists(updated)

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
    ) {
        item {
            MusicPlaylistsSection(
                audioEngine = audioEngine,
                userPlaylists = userPlaylists,
                onOpenPlaylist = { openPlaylist = it },
                onCreatePlaylist = { playlistDialog = PlaylistDialogState.Create }
            )
        }

        // Master Soundscape Controls Card on Main Interface
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = appTheme.cardColor.copy(alpha = 0.95f)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(appTheme.primaryColor.copy(alpha = 0.65f), appTheme.accentColor.copy(alpha = 0.65f))
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .testTag("card_master_audio_controls")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentLang.strings().ambientSoundscapes(),
                                color = appTheme.textPrimaryColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentLang.strings().ambientDesc(),
                                color = appTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }

                        // Play/Pause button
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) appTheme.primaryColor else appTheme.surfaceColor)
                                .border(1.dp, appTheme.primaryColor, CircleShape)
                                .clickable { audioEngine.togglePlayPause() }
                                .testTag("btn_master_play_pause"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) currentLang.strings().actionPause() else currentLang.strings().actionPlay(),
                                tint = if (isPlaying) (if (appTheme.isLight) Color.White else appTheme.backgroundColor) else appTheme.textPrimaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Volume Control Slider with Mute, Percent & Boost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (volume > 0.05f) audioEngine.setVolume(0f) else audioEngine.setVolume(0.85f)
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("btn_master_mute_unmute")
                        ) {
                            Icon(
                                imageVector = when {
                                    volume <= 0.01f -> Icons.AutoMirrored.Filled.VolumeMute
                                    volume < 0.5f -> Icons.AutoMirrored.Filled.VolumeDown
                                    else -> Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = currentLang.strings().cdVolume(),
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Slider(
                            value = volume,
                            onValueChange = { audioEngine.setVolume(it) },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("slider_master_ambient_volume")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = currentLang.strings().volumePercent((volume * 100).toInt()),
                            color = appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (boostEnabled) appTheme.accentColor.copy(alpha = 0.25f) else appTheme.cardColor)
                                .border(1.dp, if (boostEnabled) appTheme.accentColor else appTheme.cardBorderColor, RoundedCornerShape(10.dp))
                                .clickable { audioEngine.toggleBoost() }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("btn_master_speaker_boost")
                        ) {
                            Text(
                                text = if (boostEnabled) "+6dB" else "Boost",
                                color = if (boostEnabled) appTheme.accentColor else appTheme.textMutedColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        items(allCategories) { category ->
            MusicCategoryCard(
                category = category,
                audioEngine = audioEngine,
                currentTrack = currentTrack,
                isPlaying = isPlaying
            )
        }
    }

    openPlaylist?.let { playlist ->
        PlaylistDetailSheet(
            playlist = playlist,
            audioEngine = audioEngine,
            userPlaylists = userPlaylists,
            onAddTrack = { track, playlistId ->
                persist(
                    userPlaylists.map { item ->
                        if (item.id == playlistId && !item.trackNames.contains(track.name)) {
                            item.copy(trackNames = item.trackNames + track.name)
                        } else {
                            item
                        }
                    }
                )
            },
            onRemoveTrack = { target, track ->
                persist(
                    userPlaylists.map { item ->
                        if (item.id == target.id) {
                            item.copy(trackNames = item.trackNames.filter { it != track.name })
                        } else {
                            item
                        }
                    }
                )
                openPlaylist = playlist.copy(tracks = playlist.tracks.filter { it != track })
            },
            onRename = { target -> playlistDialog = PlaylistDialogState.Rename(target) },
            onDelete = { target ->
                persist(userPlaylists.filter { it.id != target.id })
                openPlaylist = null
            },
            onOpenLibrary = { openPlaylist = null },
            onDismiss = { openPlaylist = null }
        )
    }

    when (val dialog = playlistDialog) {
        PlaylistDialogState.Create -> PlaylistNameDialog(
            initialName = "",
            onConfirm = { name ->
                if (name.isNotEmpty()) {
                    val created = UserMusicPlaylist(
                        id = "pl_" + System.currentTimeMillis(),
                        name = name,
                        trackNames = emptyList()
                    )
                    persist(userPlaylists + created)
                    openPlaylist = MusicPlaylistUi(
                        id = created.id,
                        title = created.name,
                        subtitle = currentLang.strings().tracksInList(0),
                        icon = "MusicNote",
                        tracks = emptyList(),
                        isUser = true,
                        accent = androidx.compose.ui.graphics.Color(0xFF7ED957)
                    )
                }
                playlistDialog = null
            },
            onDismiss = { playlistDialog = null }
        )
        is PlaylistDialogState.Rename -> PlaylistNameDialog(
            initialName = dialog.playlist.title,
            onConfirm = { name ->
                if (name.isNotEmpty()) {
                    persist(
                        userPlaylists.map { item ->
                            if (item.id == dialog.playlist.id) item.copy(name = name) else item
                        }
                    )
                    openPlaylist = openPlaylist?.takeIf { it.id == dialog.playlist.id }?.copy(title = name)
                }
                playlistDialog = null
            },
            onDismiss = { playlistDialog = null }
        )
        null -> {}
    }
}

@Composable
fun MusicCategoryCard(
    category: MusicCategory,
    audioEngine: CosmicAudioEngine,
    currentTrack: AmbientTrack,
    isPlaying: Boolean
) {
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    var expanded by remember { mutableStateOf(false) }
    val isCurrentCategoryPlaying = currentTrack.category == category && isPlaying
    val categoryIcon = remember(category) { getCategoryIcon(category) }
    val categoryName = category.titleFor(currentLang)
    val tracks = remember(category) { AmbientTrack.values().filter { it.category == category } }
    val categoryColor = remember(category) {
        when (category) {
            MusicCategory.SPACE -> BioluminescentCyan
            MusicCategory.DEEP_OCEAN -> OceanTeal
            MusicCategory.LOFI_CHILL -> SolarGold
            MusicCategory.MEDITATION_FOCUS -> NebulaViolet
            MusicCategory.CELESTIAL_NIGHT -> StarWhite
            MusicCategory.COSMIC_NATURE -> DeepCoral
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = appTheme.cardColor.copy(alpha = 0.95f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = if (isCurrentCategoryPlaying) {
                        listOf(categoryColor.copy(alpha = 0.65f), categoryColor.copy(alpha = 0.25f), appTheme.cardBorderColor)
                    } else {
                        listOf(categoryColor.copy(alpha = 0.35f), appTheme.cardBorderColor)
                    }
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("category_card_${category.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Category Icon, Name, Track count, Play/Pause quick button, Expand/collapse toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(categoryColor.copy(alpha = 0.16f))
                            .border(1.dp, categoryColor.copy(alpha = 0.45f), CircleShape)
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = categoryName,
                            tint = categoryColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = categoryName,
                                color = appTheme.textPrimaryColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isCurrentCategoryPlaying) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = LocalAppLanguage.current.strings().cdPlaying(),
                                    tint = categoryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = AppStrings.tracksCount(count = "${tracks.size}"),
                            color = appTheme.textMutedColor,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quick Play/Pause button for first track or current track
                IconButton(
                    onClick = {
                        if (isCurrentCategoryPlaying) {
                            audioEngine.pause()
                        } else {
                            val trackToPlay = if (currentTrack.category == category) currentTrack else (tracks.firstOrNull() ?: currentTrack)
                            audioEngine.setTrack(trackToPlay)
                            audioEngine.play()
                        }
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isCurrentCategoryPlaying) categoryColor else appTheme.cardColor)
                        .border(1.dp, categoryColor.copy(alpha = 0.5f), CircleShape)
                        .testTag("btn_quick_play_${category.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isCurrentCategoryPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isCurrentCategoryPlaying) "Pause" else "Play",
                        tint = if (isCurrentCategoryPlaying) appTheme.backgroundColor else categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expanded: List of tracks with their respective individual icons and play triggers
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tracks.forEachIndexed { index, track ->
                        val isThisTrackPlaying = currentTrack == track && isPlaying
                        val trackIcon = getTrackIcon(track)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isThisTrackPlaying) categoryColor.copy(alpha = 0.2f)
                                    else appTheme.cardColor.copy(alpha = 0.6f)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = if (isThisTrackPlaying) categoryColor.copy(alpha = 0.7f) else appTheme.cardBorderColor.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (isThisTrackPlaying) {
                                        audioEngine.pause()
                                    } else {
                                        audioEngine.setTrack(track)
                                        audioEngine.play()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("track_item_${track.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isThisTrackPlaying) categoryColor.copy(alpha = 0.25f)
                                            else appTheme.cardBorderColor.copy(alpha = 0.3f)
                                        )
                                ) {
                                    Icon(
                                        imageVector = trackIcon,
                                        contentDescription = track.displayTitle(),
                                        tint = if (isThisTrackPlaying) categoryColor else appTheme.textMutedColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.displayTitle(),
                                        color = if (isThisTrackPlaying) appTheme.textPrimaryColor else appTheme.textPrimaryColor.copy(alpha = 0.88f),
                                        fontSize = 13.sp,
                                        fontWeight = if (isThisTrackPlaying) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$categoryName • #${index + 1}",
                                        color = appTheme.textMutedColor.copy(alpha = 0.8f),
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Icon(
                                imageVector = if (isThisTrackPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isThisTrackPlaying) "Pause" else "Play",
                                tint = if (isThisTrackPlaying) categoryColor else appTheme.textMutedColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
