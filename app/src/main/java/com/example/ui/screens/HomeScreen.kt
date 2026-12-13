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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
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
import com.example.BuildConfig
import com.example.monetization.LampoBannerAd
import com.example.monetization.Update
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
import com.example.ui.i18n.Digits
import com.example.ui.LocalAppLanguage
import com.example.ui.LocaleManager
import com.example.ui.strings
import com.example.reader.ReaderSpeakerEngine
import com.example.ui.components.AmbientMusicPlayerBar
import com.example.ui.components.LampoRestingLamp
import com.example.ui.components.LampoButterfly
import com.example.encourage.ButterflyState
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
import com.example.ui.theme.titleFor
import com.example.ui.theme.subtitleFor
import com.example.ui.theme.descriptionFor
import com.example.community.CommunityApi
import com.example.ui.i18n.CommunityText
import com.example.ui.components.FocusRibbonBar
import com.example.ui.components.ChromeAction
import com.example.ui.components.FilterBarButton
import com.example.ui.components.FilterSortSheet
import com.example.ui.components.HomeHeaderRow
import com.example.ui.components.HomeTabs
import com.example.ui.components.MoreSheet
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
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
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
    // 0 is the reduced home: a greeting, the line of the day, the lamp and one
    // button. 1 is the full notebook with its lists, filters and cards. The full
    // one is not gone, it is one tap down the menu, and nothing in it was cut.
    var homeMode by rememberSaveable { mutableStateOf(0) }
    var searchOpen by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    // The butterfly is absent while nothing is happening; events set it.
    var butterfly by remember { mutableStateOf(ButterflyState.NONE) }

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

    // The app speaks the phone's language from the first frame, so there is no
    // chooser to sit in front of the guide. The switch in settings is the way to
    // change it.
    LaunchedEffect(Unit) {
        if (!TutorialState.isSeen(context)) showTutorial = true
    }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showTranslatorSheet by remember { mutableStateOf(false) }
    var showMonetizationSheet by remember { mutableStateOf(false) }
    var showPomodoroSheet by remember { mutableStateOf(false) }
    var showWisdomHouse by remember { mutableStateOf(false) }
    var noteToUnlock by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToMove by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToEditTags by remember { mutableStateOf<NoteEntity?>(null) }
    // Note waiting to be published to the community.
    var noteToShare by remember { mutableStateOf<NoteEntity?>(null) }
    val communityApi = remember { CommunityApi(context) }

    // Filter notes with multi-criteria: Folder/List, Tag, and Text/Tag Search
    var sortMode by remember { mutableStateOf(0) }
    // The reduced home is the first screen, unless a search or the music tab has
    // taken over. Everything it hides stays reachable through the menu.
    val simpleHome = homeMode == 0 && selectedTab == 0 && searchQuery.isBlank() && !searchOpen
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val daysWritten = remember(notes) {
        notes.map { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it.createdAt)) }.toSet()
    }
    val wroteToday = todayKey in daysWritten
    // How many notes were written today, for the third card. It is a count, not
    // a yes/no, so all three cards on the home read the same way.
    val notesToday = remember(notes, todayKey) {
        notes.count { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it.createdAt)) == todayKey }
    }
    // A streak still counts while today is open, so a day that has not been
    // written yet does not read as a broken one until it is over.
    val streakDays = remember(daysWritten, todayKey) {
        var n = 0
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        if (todayKey !in daysWritten) cal.add(Calendar.DAY_OF_YEAR, -1)
        while (fmt.format(cal.time) in daysWritten) {
            n++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        n
    }

    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    // Coming back from the permission screen counts as a fresh look, so a person
    // who allowed installs can press update again without restarting the app.
    var updateTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) updateTick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // The new-version prompt is drawn in the layout (see the bottomBar below), not as a snackbar.
    // A snackbar floats over whatever sits at the bottom of the screen, and the simple home puts
    // a tappable "turn on a daily reminder" link there; the prompt stayed until it was dismissed,
    // so it covered that link for as long as the app was open.
    var pendingUpdate by remember { mutableStateOf<com.shared.updatecheck.AppUpdate.Info?>(null) }
    var updateBarVisible by remember { mutableStateOf(false) }
    // One quiet update check per app open, once the app is usable. Any failure says nothing at all.
    LaunchedEffect(updateTick) {
        if (Update.snoozed(context)) return@LaunchedEffect
        val found = if (BuildConfig.FORCE_UPDATE_PROMPT) {
            // Proof builds only (see build.gradle.kts): the prompt has to appear even where the
            // device cannot reach GitHub, so the bar's place on the screen can be photographed.
            com.shared.updatecheck.AppUpdate.Info(
                BuildConfig.VERSION_CODE + 2,
                "9.9.9",
                "https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/lampo-note.apk",
                "",
                ""
            )
        } else {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { Update.check(BuildConfig.VERSION_CODE) }.getOrNull() } ?: return@LaunchedEffect
        }
        pendingUpdate = found
        updateBarVisible = true
        // It steps aside on its own after a short look. This is not a snooze: a prompt nobody
        // dismissed comes back the next time the app opens, and only the close button keeps it
        // quiet for a day.
        kotlinx.coroutines.delay(15_000L)
        updateBarVisible = false
    }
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

    // What the achievements are earned from. Notes and days are read from the
    // typing ledger, not from the notebook: a note that arrived by paste is a
    // note in the list, but it is not writing, and it must not move a milestone.
    val handTypedNotes = com.example.encourage.TypingStore.paidNotes(context)
    val handTypedDays = com.example.encourage.TypingStore.paidDays(context)
    val grantsToday = com.example.encourage.TypingStore.readDay(
        context,
        System.currentTimeMillis() / 86_400_000L
    ).grants
    val rewardCounts = remember(notes.size, focusSessions.size, handTypedNotes, handTypedDays, grantsToday) {
        val stickerCount = notes.count { note ->
            val raw = note.stickersJson.trim()
            raw.isNotEmpty() && raw != "[]"
        }
        com.example.encourage.Rewards.Counts(
            notes = handTypedNotes,
            stickers = stickerCount,
            focusSessions = focusSessions.size,
            daysWritten = handTypedDays,
            grantsToday = grantsToday
        )
    }

    DeepSpaceOceanBackground(lowPowerMode = lowPowerMode) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
            topBar = {
                val sTop = LocalAppLanguage.current.strings()
                val sortLabelsTop = listOf(
                    sTop.sortNewest(),
                    sTop.sortOldest(),
                    sTop.sortAz(),
                    sTop.sortLongest()
                )
                val activeList = lists.firstOrNull { it.id == selectedListId }
                val listLabel = if (activeList == null) {
                    "${AppStrings.allNotes(currentLang)} (${Digits.of(notes.size, currentLang)})"
                } else {
                    ListIconHelper.getLocalizedListName(activeList.name, currentLang)
                }
                val filterSummary = buildString {
                    append(listLabel)
                    selectedTagName?.let { append(" \u00B7 #").append(it) }
                    append(" \u00B7 ")
                    append(sortLabelsTop.getOrElse(sortMode) { sortLabelsTop.first() })
                }
                val filterActive = selectedListId != -1L || selectedTagName != null || sortMode != 0

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(appTheme.surfaceColor.copy(alpha = 0.95f))
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    if (simpleHome) {
                        SimpleHomeHeader(
                            title = AppStrings.appName(currentLang),
                            onOpenMore = { showMoreSheet = true }
                        )
                    } else {
                    if (homeMode == 1) {
                        // The full notebook is one tap below the reduced home, and
                        // this is the way back up. Nothing was deleted to get here.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { homeMode = 0 }
                                .padding(vertical = 2.dp)
                                .testTag("btn_home_back"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = sTop.cdBack(),
                                tint = appTheme.textMutedColor,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = sTop.back(),
                                color = appTheme.textMutedColor,
                                fontSize = 12.sp
                            )
                        }
                    }
                    HomeHeaderRow(
                        title = AppStrings.appName(currentLang),
                        subtitle = AppStrings.appSubtitle(currentLang),
                        searchOpen = searchOpen,
                        onToggleSearch = {
                            searchOpen = !searchOpen
                            if (!searchOpen) searchQuery = ""
                        },
                        onOpenMore = { showMoreSheet = true }
                    )

                    if (searchOpen) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    AppStrings.searchPlaceholder(currentLang),
                                    color = appTheme.textMutedColor,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = sTop.cdSearch(),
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
                                .heightIn(min = 48.dp)
                                .testTag("input_search_notes")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    HomeTabs(
                        selectedTab = selectedTab,
                        notesLabel = AppStrings.notesTab(currentLang),
                        musicLabel = AppStrings.musicPlaylistsTab(currentLang),
                        communityLabel = CommunityText.tab(currentLang),
                        onSelect = { selectedTab = it }
                    )

                    if (selectedTab == 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FilterBarButton(
                            summary = filterSummary,
                            active = filterActive,
                            onClick = { showFilterSheet = true }
                        )
                    }

                    if (selectedTab == 0 && searchQuery.isBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        com.example.ui.components.OceanDepthCard()
                    }
                    }

                    if (!simpleHome) {
                        FocusRibbonBar(
                            audioEngine = audioEngine,
                            onExpandFocusSheet = { showPomodoroSheet = true }
                        )
                    }

                    if (showMoreSheet) {
                        MoreSheet(
                            title = AppStrings.appName(currentLang),
                            actions = listOf(
                                // Everything the reduced home no longer shows is
                                // reached from here, in the order a writer needs it.
                                ChromeAction(
                                    label = "${AppStrings.notesTab(currentLang)} (${Digits.of(notes.size, currentLang)})",
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    testTag = "btn_more_notes",
                                    onClick = { homeMode = 1; showMoreSheet = false }
                                ),
                                ChromeAction(
                                    label = AppStrings.musicPlaylistsTab(currentLang),
                                    icon = Icons.Default.MusicNote,
                                    testTag = "btn_more_music",
                                    onClick = {
                                        homeMode = 1
                                        selectedTab = 1
                                        showMoreSheet = false
                                    }
                                ),
                                ChromeAction(
                                    label = AppStrings.languagePickerTitle(currentLang),
                                    icon = Icons.Default.Translate,
                                    testTag = "btn_toggle_language",
                                    onClick = { showLanguageDialog = true }
                                ),
                                ChromeAction(
                                    label = tutorialGuideLabel(currentLang),
                                    icon = Icons.Default.Help,
                                    testTag = "btn_home_tutorial",
                                    onClick = { showTutorial = true }
                                ),
                                ChromeAction(
                                    label = AppStrings.pomodoroTitle(currentLang),
                                    icon = Icons.Default.Timer,
                                    testTag = "btn_home_pomodoro",
                                    onClick = { showPomodoroSheet = true }
                                ),
                                ChromeAction(
                                    label = AppStrings.themesAndAnimationsTitle(currentLang),
                                    icon = Icons.Default.Palette,
                                    testTag = "btn_themes_animations",
                                    onClick = { showThemesDialog = true }
                                ),
                                ChromeAction(
                                    label = AppStrings.offlineTranslatorTitle(currentLang),
                                    icon = Icons.Default.GTranslate,
                                    testTag = "btn_offline_translator",
                                    onClick = { showTranslatorSheet = true }
                                ),
                                ChromeAction(
                                    label = AppStrings.backupTitle(currentLang),
                                    icon = Icons.Default.CloudSync,
                                    testTag = "btn_sync_backup",
                                    onClick = { showBackupDialog = true }
                                ),
                                ChromeAction(
                                    label = sTop.cdPremium(),
                                    icon = Icons.Default.WorkspacePremium,
                                    testTag = "btn_monetization_hub",
                                    onClick = { showMonetizationSheet = true }
                                ),
                                ChromeAction(
                                    label = AppStrings.settingsTitle(currentLang),
                                    icon = Icons.Default.Settings,
                                    testTag = "btn_settings",
                                    onClick = { showSettingsDialog = true }
                                )
                            ),
                            onDismiss = { showMoreSheet = false }
                        )
                    }

                    if (showFilterSheet) {
                        FilterSortSheet(
                            title = filterSummary,
                            listsTitle = AppStrings.notesTab(currentLang),
                            tagsTitle = AppStrings.allTags(currentLang),
                            sortTitle = "",
                            allLabel = "${AppStrings.allNotes(currentLang)} (${Digits.of(notes.size, currentLang)})",
                            allTagsLabel = AppStrings.allTags(currentLang),
                            addListLabel = AppStrings.newList(currentLang),
                            manageFoldersLabel = AppStrings.foldersLabel(currentLang),
                            lists = lists.map { it.id to ListIconHelper.getLocalizedListName(it.name, currentLang) },
                            selectedListId = selectedListId,
                            onSelectList = { selectedListId = it },
                            tags = tags.map { it.name },
                            selectedTagName = selectedTagName,
                            onSelectTag = { selectedTagName = it },
                            sortLabels = sortLabelsTop,
                            sortMode = sortMode,
                            onSelectSort = { sortMode = it },
                            onAddList = {
                                editingFolder = null
                                showCreateListDialog = true
                            },
                            onManageFolders = { showManageFoldersDialog = true },
                            onDismiss = { showFilterSheet = false }
                        )
                    }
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
                    val offeredUpdate = pendingUpdate
                    if (updateBarVisible && offeredUpdate != null) {
                        UpdateBar(
                            versionName = offeredUpdate.versionName,
                            language = currentLang,
                            onUpdate = {
                                updateBarVisible = false
                                // The browser downloads the APK and the system installs it. The app
                                // never asks for the install-packages permission.
                                Update.open(context, offeredUpdate)
                            },
                            onDismiss = {
                                updateBarVisible = false
                                Update.snooze(context)
                            }
                        )
                    }
                    if (readerSpeaker != null) {
                        VoiceReaderMiniPlayer(
                            readerSpeaker = readerSpeaker,
                            onOpenReader = onOpenReader
                        )
                    }
                    if (!simpleHome) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            LampoRestingLamp(size = 60.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            LampoButterfly(state = butterfly, size = 44.dp)
                        }
                    }
                    AmbientMusicPlayerBar(audioEngine = audioEngine)
                    LampoBannerAd()
                }
            },
            // Omega asked for the button on the right of the screen. In an
            // He pointed at the bottom-right corner, so the button sits on the
            // right edge in every language: leading edge in Arabic, trailing in
            // English and the rest.
            floatingActionButtonPosition = if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                androidx.compose.material3.FabPosition.Start
            } else {
                androidx.compose.material3.FabPosition.End
            },
            floatingActionButton = {
                // Writing is what this screen is for, so the create button floats
                // above the list where it covers nothing.
                // The simple home has its own Start Writing button; a second one
                // floating over it overlapped it in the merged build.
                if (selectedTab == 0 && !simpleHome) {
                    FloatingActionButton(
                        onClick = { showWritingTypeSelector = true },
                        containerColor = appTheme.primaryColor,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("btn_new_note_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = AppStrings.startWriting(),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (simpleHome) {
                LampoSimpleHome(
                    languageCode = currentLang.code,
                    wroteToday = wroteToday,
                    streakDays = streakDays,
                    notesCount = notes.size,
                    notesToday = notesToday,
                    handTypedNotes = handTypedNotes,
                    rewardCounts = rewardCounts,
                    onStartWriting = { showWritingTypeSelector = true },
                    onOpenHouse = { showWisdomHouse = true },
                    onEnableReminder = { showBasicSettingsDialog = true },
                    modifier = Modifier.padding(innerPadding)
                )
            } else if (selectedTab == 2) {
                CommunityScreen(
                    api = communityApi,
                    onToast = { message ->
                        scope.launch { snackbarHostState.showSnackbar(message) }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else if (selectedTab == 1) {
                // Dedicated Music Playlists View
                MusicPlaylistsView(
                    audioEngine = audioEngine,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else if (filteredNotes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // A brand new notebook still gets the line of the day. The card
                    // used to exist only in the list branch, so the one reader it was
                    // written for, someone with nothing written yet, never saw it.
                    if (searchQuery.isBlank()) {
                        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                            com.example.ui.components.RewardHost(
                                languageCode = currentLang.code,
                                counts = rewardCounts
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            com.example.ui.components.WisdomCard(
                                languageCode = currentLang.code,
                                onOpenHouse = { showWisdomHouse = true }
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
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
                            if (searchQuery.isBlank()) {
                                com.example.ui.components.RewardHost(
                                    languageCode = currentLang.code,
                                    counts = rewardCounts
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            // One line a day, above everything else on the home screen.
                            if (searchQuery.isBlank()) {
                                com.example.ui.components.WisdomCard(
                                    languageCode = currentLang.code,
                                    onOpenHouse = { showWisdomHouse = true }
                                )
                            }
                        if (notes.isNotEmpty() && searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))

                            }
    
                            if (notes.isNotEmpty() && searchQuery.isBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                com.example.ui.components.RevisitNoteCard(
                                    notes = notes,
                                    onOpen = { n -> onOpenNote(n.id, n.listId) }
                                )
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
                                                    text = { Text(CommunityText.shareTitle(currentLang), color = appTheme.textPrimaryColor) },
                                                    leadingIcon = {
                                                        Icon(Icons.Default.Public, contentDescription = null, tint = appTheme.primaryColor)
                                                    },
                                                    onClick = {
                                                        showCardMenu = false
                                                        noteToShare = note
                                                    }
                                                )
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

                                Spacer(modifier = Modifier.height(12.dp))

                                // Type, list and mood get a line of their own, and the
                                // date gets the line under them. Chips can wrap without
                                // ever sitting on the text above or on each other.
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    run {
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
                                }

                                Spacer(modifier = Modifier.height(6.dp))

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
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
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

    noteToShare?.let { shared ->
        CommunityShareDialog(
            api = communityApi,
            noteTitle = shared.title,
            noteBody = shared.content,
            onToast = { message ->
                scope.launch { snackbarHostState.showSnackbar(message) }
            },
            onDismiss = { noteToShare = null }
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
                    Toast.makeText(context, AppStrings.toastListCreated(currentLang, name), Toast.LENGTH_SHORT).show()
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
                            text = AppStrings.themeVibesList(count = Digits.of(AppTheme.values().size, currentLang)),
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
                                text = AppStrings.vibesCount(count = Digits.of(AppTheme.values().size, currentLang)),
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
                            val themeTitle = theme.titleFor(currentLang)
                            val themeSubtitle = theme.subtitleFor(currentLang)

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
                            val title = anim.titleFor(currentLang)
                            val desc = anim.descriptionFor(currentLang)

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
                            text = "${activeTheme.vibeEmoji} ${activeTheme.titleFor(currentLang)}",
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
                                    text = "${activeTheme.vibeEmoji} ${activeTheme.titleFor(currentLang)}",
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
            // The last page's button is the first action a new person takes, so
            // it opens the writing-type sheet on a ready page instead of closing
            // the guide onto an empty home.
            onFinished = {
                TutorialState.markSeen(context)
                showTutorial = false
                showWritingTypeSelector = true
            },
            onSkip = {
                TutorialState.markSeen(context)
                showTutorial = false
            }
        )
    }

    if (showChangePinDialog) {
        SecurityVaultDialog(
            securityManager = securityManager,
            isSettingNewPin = true,
            onDismiss = { showChangePinDialog = false },
            onSuccess = {
                showChangePinDialog = false
                Toast.makeText(context, AppStrings.toastVaultPinSaved(currentLang), Toast.LENGTH_SHORT).show()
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

                    val lampVisible by com.example.encourage.LampPreferences.isVisible.collectAsState()
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (currentLang == AppLanguage.ARABIC) "إظهار الفانوس" else "Show the lamp",
                            color = appTheme.textPrimaryColor, modifier = Modifier.weight(1f))
                        Switch(checked = lampVisible,
                            onCheckedChange = { com.example.encourage.LampPreferences.setVisible(context, it) },
                            modifier = Modifier.testTag("switch_show_lamp"))
                    }

                    // Daily reminder: off until the writer asks for it. One local
                    // notification a day, no server and no internet.
                    val reminderOn by com.example.reminder.DailyReminder.enabled.collectAsState()
                    val notifPermission = androidx.activity.compose.rememberLauncherForActivityResult(
                        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) com.example.reminder.DailyReminder.setEnabled(context, true)
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (currentLang == AppLanguage.ARABIC) "تذكير يومي" else "Daily reminder",
                                color = appTheme.textPrimaryColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (currentLang == AppLanguage.ARABIC)
                                    "إشعار واحد في اليوم، في الساعة التي تختارها"
                                else "One nudge a day, at the time you choose",
                                color = appTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = reminderOn,
                            onCheckedChange = { on ->
                                val needsPermission = android.os.Build.VERSION.SDK_INT >= 33 &&
                                    androidx.core.content.ContextCompat.checkSelfPermission(
                                        context, android.Manifest.permission.POST_NOTIFICATIONS
                                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                if (on && needsPermission) {
                                    notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    com.example.reminder.DailyReminder.setEnabled(context, on)
                                }
                            },
                            modifier = Modifier.testTag("switch_daily_reminder")
                        )
                    }
                    if (reminderOn) {
                        val reminderHour = com.example.reminder.DailyReminder.hour(context)
                        val reminderMinute = com.example.reminder.DailyReminder.minute(context)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, hh, mm -> com.example.reminder.DailyReminder.setTime(context, hh, mm) },
                                        reminderHour,
                                        reminderMinute,
                                        true
                                    ).show()
                                }
                                .testTag("row_reminder_time"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (currentLang == AppLanguage.ARABIC) "وقت التذكير" else "Reminder time",
                                color = appTheme.textPrimaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                java.lang.String.format(java.util.Locale.US, "%02d:%02d", reminderHour, reminderMinute).let { Digits.arText(it) },
                                color = appTheme.primaryColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    // The real alarm path, one minute out: proof the
                                    // notification arrives instead of trust in a switch.
                                    val granted = android.os.Build.VERSION.SDK_INT < 33 ||
                                        androidx.core.content.ContextCompat.checkSelfPermission(
                                            context, android.Manifest.permission.POST_NOTIFICATIONS
                                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        com.example.reminder.DailyReminder.scheduleTest(context)
                                    } else {
                                        notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                .testTag("row_reminder_try"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (currentLang == AppLanguage.ARABIC) "جرّب الإشعار الآن" else "Try the reminder now",
                                color = appTheme.primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (currentLang == AppLanguage.ARABIC) "بعد دقيقة" else "in a minute",
                                color = appTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }
                    }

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
                        // Same look as every other switch in this dialog: the custom colours
                        // left the track dark while the thumb turned teal, so an "on" switch
                        // read like a half-drawn one next to the switches around it.
                        Switch(
                            checked = wordSuggestionsEnabled,
                            onCheckedChange = { WordSuggestionEngine.setSuggestionsEnabled(it) },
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

    if (showWisdomHouse) {
        com.example.ui.components.WisdomHouseDialog(
            languageCode = currentLang.code,
            onDismiss = { showWisdomHouse = false }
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
                                        text = "$categoryName • #${Digits.of(index + 1, currentLang)}",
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


/**
 * The new-version bar.
 *
 * It sits in the layout, above the music bar, instead of floating over the screen: a bar drawn on
 * top of the content covered the simple home's "turn on a daily reminder" link, which is the only
 * way in to the daily reminder from that screen. Because it is part of the layout it cannot cover
 * anything, and because it hides itself after a few seconds it does not sit there forever either.
 */
@Composable
private fun UpdateBar(
    versionName: String,
    language: AppLanguage,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val ar = language == AppLanguage.ARABIC
    val version = Digits.version(versionName, language)
    Surface(
        color = androidx.compose.material3.MaterialTheme.colorScheme.inverseSurface,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.inverseOnSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bar_update_available")
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (ar) "توجد نسخة جديدة $version" else "A new version is here $versionName",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onUpdate,
                modifier = Modifier.testTag("btn_update_now")
            ) {
                Text(
                    text = if (ar) "حدّث" else "Update",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.inversePrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_update_dismiss")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (ar) "إغلاق" else "Close",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
