/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import com.lampo.note.ui.AppStrings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.audio.AmbientTrack
import com.lampo.note.audio.CosmicAudioEngine
import com.lampo.note.audio.RepeatMode as AudioRepeatMode
import com.lampo.note.audio.UserMusicPlaylist
import com.lampo.note.audio.displaySubtitle
import com.lampo.note.audio.displayTitle
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.strings
import com.lampo.note.ui.theme.LocalAppTheme

/** Which playlist naming dialog is open, if any. */
sealed interface PlaylistDialogState {
    object Create : PlaylistDialogState
    data class Rename(val playlist: MusicPlaylistUi) : PlaylistDialogState
}

/** One playlist as the music screens present it, curated or user made. */
data class MusicPlaylistUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val tracks: List<AmbientTrack>,
    val isUser: Boolean,
    val accent: Color
)

private data class CuratedPlaylistDef(
    val id: String,
    val icon: String,
    val accent: Color,
    val titles: Map<AppLanguage, String>,
    val subtitles: Map<AppLanguage, String>,
    val tracks: List<AmbientTrack>
)

private val CURATED_PLAYLISTS: List<CuratedPlaylistDef> = listOf(
    CuratedPlaylistDef(
        id = "curated_deep_focus",
        icon = "Psychology",
        accent = Color(0xFF9C6BFF),
        titles = mapOf(
            AppLanguage.ENGLISH to "Deep Focus",
            AppLanguage.ARABIC to "تركيز عميق",
            AppLanguage.GERMAN to "Tiefer Fokus",
            AppLanguage.SPANISH to "Enfoque profundo",
            AppLanguage.FRENCH to "Concentration profonde",
            AppLanguage.JAPANESE to "深い集中"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "Theta waves and steady drones for long work",
            AppLanguage.ARABIC to "موجات ثيتا وطنين ثابت للعمل الطويل",
            AppLanguage.GERMAN to "Theta-Wellen und ruhige Drones für lange Arbeit",
            AppLanguage.SPANISH to "Ondas theta y drones estables para trabajar mucho rato",
            AppLanguage.FRENCH to "Ondes thêta et nappes stables pour travailler longtemps",
            AppLanguage.JAPANESE to "長時間の作業に向くシータ波と持続音"
        ),
        tracks = listOf(
            AmbientTrack.GAMMA_CONCENTRATION,
            AmbientTrack.THETA_DRONE,
            AmbientTrack.ALPHA_CALM_10HZ,
            AmbientTrack.MOONLIT_STUDY,
            AmbientTrack.SCHUMANN_783,
            AmbientTrack.EVENT_HORIZON,
            AmbientTrack.ORBITAL_STATION,
            AmbientTrack.CRYSTAL_PYRAMID
        )
    ),
    CuratedPlaylistDef(
        id = "curated_sleep_night",
        icon = "Nightlight",
        accent = Color(0xFF6E8BFF),
        titles = mapOf(
            AppLanguage.ENGLISH to "Sleep & Night",
            AppLanguage.ARABIC to "النوم والليل",
            AppLanguage.GERMAN to "Schlaf & Nacht",
            AppLanguage.SPANISH to "Sueño y noche",
            AppLanguage.FRENCH to "Sommeil et nuit",
            AppLanguage.JAPANESE to "睡眠と夜"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "Slow delta waves to fall asleep to",
            AppLanguage.ARABIC to "موجات دلتا بطيئة تساعدك على النوم",
            AppLanguage.GERMAN to "Langsame Delta-Wellen zum Einschlafen",
            AppLanguage.SPANISH to "Ondas delta lentas para dormir",
            AppLanguage.FRENCH to "Ondes delta lentes pour s'endormir",
            AppLanguage.JAPANESE to "眠りに落ちるためのゆっくりしたデルタ波"
        ),
        tracks = listOf(
            AmbientTrack.DELTA_SLEEP_2HZ,
            AmbientTrack.STARDUST_LULLABY,
            AmbientTrack.ZERO_GRAVITY_SLEEP,
            AmbientTrack.MIDNIGHT_OBSIDIAN,
            AmbientTrack.VELVET_COSMIC_SKY,
            AmbientTrack.RAIN_ON_STARSHIP,
            AmbientTrack.ABYSSAL_TRENCH
        )
    ),
    CuratedPlaylistDef(
        id = "curated_rainy_study",
        icon = "LocalCafe",
        accent = Color(0xFFFFB65C),
        titles = mapOf(
            AppLanguage.ENGLISH to "Rainy Study",
            AppLanguage.ARABIC to "دراسة تحت المطر",
            AppLanguage.GERMAN to "Regen & Lernen",
            AppLanguage.SPANISH to "Estudio lluvioso",
            AppLanguage.FRENCH to "Étude sous la pluie",
            AppLanguage.JAPANESE to "雨の勉強部屋"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "Lo-fi chords and rain for reading and writing",
            AppLanguage.ARABIC to "أوتار لو فاي ومطر للقراءة والكتابة",
            AppLanguage.GERMAN to "Lo-Fi-Akkorde und Regen zum Lesen und Schreiben",
            AppLanguage.SPANISH to "Acordes lo-fi y lluvia para leer y escribir",
            AppLanguage.FRENCH to "Accords lo-fi et pluie pour lire et écrire",
            AppLanguage.JAPANESE to "読書と執筆のためのローファイと雨音"
        ),
        tracks = listOf(
            AmbientTrack.RAINY_WINDOW,
            AmbientTrack.NEBULA_LOFI,
            AmbientTrack.STARDUST_DREAMS,
            AmbientTrack.MIDNIGHT_CAFE,
            AmbientTrack.ANALOG_SUNSET,
            AmbientTrack.ROOFTOP_STARGAZING,
            AmbientTrack.RAIN_ON_STARSHIP,
            AmbientTrack.BAMBOO_GROVE_WIND
        )
    ),
    CuratedPlaylistDef(
        id = "curated_cosmic_journey",
        icon = "RocketLaunch",
        accent = Color(0xFF4FD1C5),
        titles = mapOf(
            AppLanguage.ENGLISH to "Cosmic Journey",
            AppLanguage.ARABIC to "رحلة كونية",
            AppLanguage.GERMAN to "Kosmische Reise",
            AppLanguage.SPANISH to "Viaje cósmico",
            AppLanguage.FRENCH to "Voyage cosmique",
            AppLanguage.JAPANESE to "宇宙の旅"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "From launch pad to the edge of a black hole",
            AppLanguage.ARABIC to "من منصة الإطلاق إلى حافة الثقب الأسود",
            AppLanguage.GERMAN to "Vom Startplatz bis zum Rand des schwarzen Lochs",
            AppLanguage.SPANISH to "Del lanzamiento al borde de un agujero negro",
            AppLanguage.FRENCH to "Du pas de tir au bord d'un trou noir",
            AppLanguage.JAPANESE to "発射台からブラックホールの縁まで"
        ),
        tracks = listOf(
            AmbientTrack.INTERSTELLAR_DRIFT,
            AmbientTrack.ORBITAL_STATION,
            AmbientTrack.PULSAR_STARLIGHT,
            AmbientTrack.SATURN_RINGS,
            AmbientTrack.ANDROMEDA_CORE,
            AmbientTrack.VOYAGER_TELEMETRY,
            AmbientTrack.KEPLER_ATMOSPHERE,
            AmbientTrack.SUPERNOVA_AFTERGLOW,
            AmbientTrack.EVENT_HORIZON
        )
    ),
    CuratedPlaylistDef(
        id = "curated_ocean_calm",
        icon = "Waves",
        accent = Color(0xFF4FB3D9),
        titles = mapOf(
            AppLanguage.ENGLISH to "Ocean Calm",
            AppLanguage.ARABIC to "سكون المحيط",
            AppLanguage.GERMAN to "Ozeanische Ruhe",
            AppLanguage.SPANISH to "Calma oceánica",
            AppLanguage.FRENCH to "Calme océanique",
            AppLanguage.JAPANESE to "海の静けさ"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "Tides, whale song and deep water",
            AppLanguage.ARABIC to "مد وجزر وأصوات الحيتان ومياه عميقة",
            AppLanguage.GERMAN to "Gezeiten, Walgesang und tiefes Wasser",
            AppLanguage.SPANISH to "Mareas, canto de ballenas y agua profunda",
            AppLanguage.FRENCH to "Marées, chant des baleines et eaux profondes",
            AppLanguage.JAPANESE to "潮汐、クジラの歌、深い海"
        ),
        tracks = listOf(
            AmbientTrack.OCEAN_SHORE_SURF,
            AmbientTrack.COSMIC_OCEAN,
            AmbientTrack.PELAGIC_DRIFT,
            AmbientTrack.WHALE_FREQUENCY,
            AmbientTrack.BIOLUMINESCENT_REEF,
            AmbientTrack.CORAL_TWILIGHT,
            AmbientTrack.ABYSSAL_CHIMES,
            AmbientTrack.SACRED_SPRING
        )
    ),
    CuratedPlaylistDef(
        id = "curated_morning_light",
        icon = "Spa",
        accent = Color(0xFFFFD166),
        titles = mapOf(
            AppLanguage.ENGLISH to "Morning Light",
            AppLanguage.ARABIC to "ضوء الصباح",
            AppLanguage.GERMAN to "Morgenlicht",
            AppLanguage.SPANISH to "Luz de la mañana",
            AppLanguage.FRENCH to "Lumière du matin",
            AppLanguage.JAPANESE to "朝の光"
        ),
        subtitles = mapOf(
            AppLanguage.ENGLISH to "Gentle harp, bells and forest air to start the day",
            AppLanguage.ARABIC to "قيثارة وأجراس وهواء الغابة لبداية اليوم",
            AppLanguage.GERMAN to "Sanfte Harfe, Glocken und Waldluft für den Start",
            AppLanguage.SPANISH to "Arpa suave, campanas y aire de bosque para empezar",
            AppLanguage.FRENCH to "Harpe douce, cloches et air de forêt pour commencer",
            AppLanguage.JAPANESE to "一日の始まりに優しいハープと森の空気"
        ),
        tracks = listOf(
            AmbientTrack.CONSTELLATION_HARP,
            AmbientTrack.TIBETAN_BELLS,
            AmbientTrack.MOUNTAIN_STREAM,
            AmbientTrack.FOREST_TWILIGHT,
            AmbientTrack.CELESTIAL_AURORA,
            AmbientTrack.SOLFEGGIO_528,
            AmbientTrack.ZEN_MONASTERY
        )
    )
)

private fun CuratedPlaylistDef.titleFor(lang: AppLanguage): String =
    titles[lang] ?: titles[AppLanguage.ENGLISH] ?: id

private fun CuratedPlaylistDef.subtitleFor(lang: AppLanguage): String =
    subtitles[lang] ?: subtitles[AppLanguage.ENGLISH] ?: ""

/** Curated, liked and user playlists in the order the music tab shows them. */
/** Curated playlists that stay free in every build; other curated playlists sit behind the PLAYLISTS premium gate. */
private val FREE_CURATED_PLAYLIST_IDS = setOf("curated_deep_focus", "curated_rainy_study")

val MusicPlaylistUi.isPremiumGated: Boolean
    get() = !isUser && id != "playlist_liked" && id !in FREE_CURATED_PLAYLIST_IDS

fun buildMusicPlaylists(
    lang: AppLanguage,
    favorites: Set<String>,
    userPlaylists: List<UserMusicPlaylist>
): List<MusicPlaylistUi> {
    val liked = AmbientTrack.values().filter { favorites.contains(it.name) }
    val curated = CURATED_PLAYLISTS.map { def ->
        MusicPlaylistUi(
            id = def.id,
            title = def.titleFor(lang),
            subtitle = def.subtitleFor(lang),
            icon = def.icon,
            tracks = def.tracks,
            isUser = false,
            accent = def.accent
        )
    }
    val likedPlaylist = MusicPlaylistUi(
        id = "playlist_liked",
        title = lang.strings().likedTracks(),
        subtitle = lang.strings().tracksInList(liked.size),
        icon = "Favorite",
        tracks = liked,
        isUser = false,
        accent = Color(0xFFFF6B8A)
    )
    val user = userPlaylists.map { playlist ->
        MusicPlaylistUi(
            id = playlist.id,
            title = playlist.name,
            subtitle = lang.strings().tracksInList(playlist.trackNames.size),
            icon = "MusicNote",
            tracks = playlist.tracks(),
            isUser = true,
            accent = Color(0xFF7ED957)
        )
    }
    return listOf(likedPlaylist) + curated + user
}

private fun formatSession(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val minutes = safe / 60
    val rest = safe % 60
    return "%d:%02d".format(minutes, rest)
}

@Composable
fun playlistIcon(name: String): androidx.compose.ui.graphics.vector.ImageVector = when (name) {
    "RocketLaunch" -> Icons.Default.MusicNote
    "Nightlight" -> Icons.Default.MusicNote
    "Waves" -> Icons.Default.MusicNote
    "LocalCafe" -> Icons.Default.MusicNote
    "Psychology" -> Icons.Default.MusicNote
    "Spa" -> Icons.Default.MusicNote
    "Favorite" -> Icons.Default.Favorite
    else -> Icons.Default.MusicNote
}

/**
 * Playlist shelf shown at the top of the music tab: liked tracks, curated
 * mood playlists, the user's own playlists and a create button.
 */
@Composable
fun MusicPlaylistsSection(
    audioEngine: CosmicAudioEngine,
    userPlaylists: List<UserMusicPlaylist>,
    onOpenPlaylist: (MusicPlaylistUi) -> Unit,
    onCreatePlaylist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var gatedPlaylist by remember { mutableStateOf<MusicPlaylistUi?>(null) }
    var playlistsRefresh by remember { mutableStateOf(0) }
    val playlistsUnlocked = remember(playlistsRefresh) {
        com.lampo.note.monetization.PremiumGate.isUnlocked(context, com.lampo.note.monetization.PremiumFeature.PLAYLISTS)
    }
    val favorites by audioEngine.favorites.collectAsState()
    val playlists = remember(lang, favorites, userPlaylists) {
        buildMusicPlaylists(lang, favorites, userPlaylists)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("section_playlists")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = lang.strings().playlistsTitle(),
                color = appTheme.textPrimaryColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${playlists.size}",
                color = appTheme.textMutedColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(playlists, key = { it.id }) { playlist ->
                MusicPlaylistCard(
                    playlist = playlist,
                    locked = playlist.isPremiumGated && !playlistsUnlocked,
                    onClick = {
                        if (playlist.isPremiumGated && !playlistsUnlocked) {
                            gatedPlaylist = playlist
                        } else {
                            onOpenPlaylist(playlist)
                        }
                    }
                )
            }
            item {
                NewPlaylistCard(onClick = onCreatePlaylist)
            }
        }
    }

    gatedPlaylist?.let { pending ->
        com.lampo.note.monetization.PremiumUnlockDialog(
            feature = com.lampo.note.monetization.PremiumFeature.PLAYLISTS,
            onDismiss = { gatedPlaylist = null },
            onUnlocked = {
                gatedPlaylist = null
                playlistsRefresh++
                onOpenPlaylist(pending)
            }
        )
    }
}

@Composable
private fun MusicPlaylistCard(playlist: MusicPlaylistUi, locked: Boolean = false, onClick: () -> Unit) {
    val appTheme = LocalAppTheme.current
    Column(
        modifier = Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        playlist.accent.copy(alpha = 0.22f),
                        appTheme.cardColor.copy(alpha = 0.95f)
                    )
                )
            )
            .border(1.dp, playlist.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("card_playlist_${playlist.id}")
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(playlist.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = playlistIcon(playlist.icon),
                contentDescription = playlist.title,
                tint = playlist.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = playlist.title,
                color = appTheme.textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (locked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = AppStrings.cdPremium(),
                    tint = appTheme.textMutedColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Text(
            text = playlist.subtitle,
            color = appTheme.textMutedColor,
            fontSize = 10.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun NewPlaylistCard(onClick: () -> Unit) {
    val appTheme = LocalAppTheme.current
    val lang = LocalAppLanguage.current
    Column(
        modifier = Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(appTheme.cardColor.copy(alpha = 0.9f))
            .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("card_playlist_new"),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(appTheme.primaryColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = lang.strings().newPlaylist(),
                tint = appTheme.primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lang.strings().newPlaylist(),
            color = appTheme.textPrimaryColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = lang.strings().playlistNameHint(),
            color = appTheme.textMutedColor,
            fontSize = 10.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailSheet(
    playlist: MusicPlaylistUi,
    audioEngine: CosmicAudioEngine,
    userPlaylists: List<UserMusicPlaylist>,
    onAddTrack: (AmbientTrack, String) -> Unit,
    onRemoveTrack: (MusicPlaylistUi, AmbientTrack) -> Unit,
    onRename: (MusicPlaylistUi) -> Unit,
    onDelete: (MusicPlaylistUi) -> Unit,
    onOpenLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val currentTrack by audioEngine.currentTrack.collectAsState()
    val isPlaying by audioEngine.isPlaying.collectAsState()
    val favorites by audioEngine.favorites.collectAsState()
    var addTrackFor by remember { mutableStateOf<AmbientTrack?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = appTheme.surfaceColor,
        scrimColor = Color.Black.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
                .testTag("sheet_playlist_detail")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(playlist.accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = playlistIcon(playlist.icon),
                        contentDescription = playlist.title,
                        tint = playlist.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.title,
                        color = appTheme.textPrimaryColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = playlist.subtitle,
                        color = appTheme.textMutedColor,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (playlist.isUser) {
                    IconButton(onClick = { onRename(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = lang.strings().renamePlaylist(),
                            tint = appTheme.textMutedColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { onDelete(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = lang.strings().deletePlaylist(),
                            tint = appTheme.textMutedColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlaylistActionChip(
                    label = lang.strings().playAll(),
                    icon = Icons.Default.PlayArrow,
                    enabled = playlist.tracks.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_playlist_play_all")
                ) {
                    audioEngine.playPlaylist(playlist.tracks, playlist.title)
                    onDismiss()
                }
                PlaylistActionChip(
                    label = lang.strings().shufflePlay(),
                    icon = Icons.Default.Shuffle,
                    enabled = playlist.tracks.size > 1,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_playlist_shuffle")
                ) {
                    audioEngine.playPlaylist(playlist.tracks, playlist.title, shuffled = true)
                    onDismiss()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (playlist.tracks.isEmpty()) {
                Text(
                    text = lang.strings().emptyPlaylist(),
                    color = appTheme.textMutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                TextButton(onClick = onOpenLibrary) {
                    Text(text = lang.strings().openLibrary(), color = appTheme.primaryColor)
                }
            }

            playlist.tracks.forEach { track ->
                val isSelected = track == currentTrack
                val liked = favorites.contains(track.name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) appTheme.cardColor else Color.Transparent)
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) appTheme.primaryColor else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            audioEngine.playPlaylist(playlist.tracks, playlist.title, startTrack = track)
                            onDismiss()
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSelected && isPlaying) Icons.Default.MusicNote else Icons.Default.PlayArrow,
                        contentDescription = track.displayTitle(),
                        tint = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.displayTitle(),
                            color = if (isSelected) appTheme.textPrimaryColor else appTheme.textMutedColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.displaySubtitle(),
                            color = appTheme.textMutedColor.copy(alpha = 0.75f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { audioEngine.toggleFavorite(track) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = lang.strings().likedTracks(),
                            tint = if (liked) Color(0xFFFF6B8A) else appTheme.textMutedColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (playlist.isUser) {
                        IconButton(
                            onClick = { onRemoveTrack(playlist, track) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = lang.strings().removeFromPlaylist(),
                                tint = appTheme.textMutedColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { addTrackFor = track },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = lang.strings().addToPlaylist(),
                                tint = appTheme.textMutedColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onOpenLibrary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = lang.strings().openLibrary(), color = appTheme.primaryColor, fontSize = 12.sp)
            }
        }
    }

    addTrackFor?.let { track ->
        AddToPlaylistDialog(
            track = track,
            userPlaylists = userPlaylists,
            onPick = { playlistId ->
                onAddTrack(track, playlistId)
                addTrackFor = null
            },
            onDismiss = { addTrackFor = null }
        )
    }
}

@Composable
private fun PlaylistActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val appTheme = LocalAppTheme.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) appTheme.primaryColor.copy(alpha = 0.18f) else appTheme.cardColor.copy(alpha = 0.6f))
            .border(
                1.dp,
                if (enabled) appTheme.primaryColor.copy(alpha = 0.6f) else appTheme.cardBorderColor,
                RoundedCornerShape(14.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) appTheme.primaryColor else appTheme.textMutedColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (enabled) appTheme.textPrimaryColor else appTheme.textMutedColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AddToPlaylistDialog(
    track: AmbientTrack,
    userPlaylists: List<UserMusicPlaylist>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.surfaceColor,
        title = {
            Text(
                text = lang.strings().addToPlaylist(),
                color = appTheme.textPrimaryColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = track.displayTitle(),
                    color = appTheme.primaryColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (userPlaylists.isEmpty()) {
                    Text(
                        text = lang.strings().noPlaylistsYet(),
                        color = appTheme.textMutedColor,
                        fontSize = 12.sp
                    )
                } else {
                    userPlaylists.forEach { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPick(playlist.id) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LibraryMusic,
                                contentDescription = playlist.name,
                                tint = appTheme.primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = playlist.name,
                                color = appTheme.textPrimaryColor,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = lang.strings().cancel(), color = appTheme.textMutedColor)
            }
        }
    )
}

@Composable
fun PlaylistNameDialog(
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    var name by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appTheme.surfaceColor,
        title = {
            Text(
                text = lang.strings().newPlaylist(),
                color = appTheme.textPrimaryColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(text = lang.strings().playlistNameHint(), fontSize = 12.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("field_playlist_name")
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim()) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text(text = lang.strings().save(), color = appTheme.primaryColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = lang.strings().cancel(), color = appTheme.textMutedColor)
            }
        }
    )
}

/** Full now playing sheet: artwork, transport controls, modes, sleep timer and volume. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
    audioEngine: CosmicAudioEngine,
    onOpenLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val currentTrack by audioEngine.currentTrack.collectAsState()
    val isPlaying by audioEngine.isPlaying.collectAsState()
    val volume by audioEngine.volume.collectAsState()
    val favorites by audioEngine.favorites.collectAsState()
    val shuffle by audioEngine.shuffle.collectAsState()
    val repeatMode by audioEngine.repeatMode.collectAsState()
    val sleepSeconds by audioEngine.sleepTimerSeconds.collectAsState()
    val sessionSeconds by audioEngine.sessionSeconds.collectAsState()
    val queueTitle by audioEngine.queueTitle.collectAsState()

    val transition = rememberInfiniteTransition(label = "now_playing_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = appTheme.surfaceColor,
        scrimColor = Color.Black.copy(alpha = 0.78f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 30.dp)
                .verticalScroll(rememberScrollState())
                .testTag("sheet_now_playing"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lang.strings().nowPlayingHeader().uppercase(),
                color = appTheme.textMutedColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(160.dp)
                        .graphicsLayer { scaleX = pulse; scaleY = pulse }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                appTheme.primaryColor.copy(alpha = 0.5f),
                                appTheme.accentColor.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(appTheme.cardColor)
                        .border(1.5.dp, appTheme.primaryColor.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getTrackIcon(currentTrack),
                        contentDescription = currentTrack.displayTitle(),
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = currentTrack.displayTitle(),
                color = appTheme.textPrimaryColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = currentTrack.displaySubtitle(),
                color = appTheme.textMutedColor,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = queueTitle ?: lang.strings().allTracks(),
                color = appTheme.accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = formatSession(sessionSeconds),
                color = appTheme.textMutedColor,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { audioEngine.toggleShuffle() },
                    modifier = Modifier.testTag("btn_now_playing_shuffle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = lang.strings().cdShuffle(),
                        tint = if (shuffle) appTheme.primaryColor else appTheme.textMutedColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = { audioEngine.previousTrack() },
                    modifier = Modifier.testTag("btn_now_playing_previous")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = lang.strings().actionPrevious(),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(appTheme.primaryColor)
                        .clickable { audioEngine.togglePlayPause() }
                        .testTag("btn_now_playing_play"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) lang.strings().actionPause() else lang.strings().actionPlay(),
                        tint = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(
                    onClick = { audioEngine.nextTrack() },
                    modifier = Modifier.testTag("btn_now_playing_next")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = lang.strings().actionNext(),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(
                    onClick = { audioEngine.cycleRepeatMode() },
                    modifier = Modifier.testTag("btn_now_playing_repeat")
                ) {
                    Icon(
                        imageVector = if (repeatMode == AudioRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = lang.strings().cdRepeatMode(),
                        tint = if (repeatMode == AudioRepeatMode.OFF) appTheme.textMutedColor else appTheme.primaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = lang.strings().likedTracks(),
                    tint = if (favorites.contains(currentTrack.name)) Color(0xFFFF6B8A) else appTheme.textMutedColor,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { audioEngine.toggleFavorite(currentTrack) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = lang.strings().likedTracks(),
                    color = appTheme.textMutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { audioEngine.toggleFavorite(currentTrack) }
                )
                Text(
                    text = if (sleepSeconds > 0) formatSession(sleepSeconds) else lang.strings().sleepTimerOff(),
                    color = if (sleepSeconds > 0) appTheme.accentColor else appTheme.textMutedColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SleepChip(
                    label = lang.strings().sleepTimerOff(),
                    selected = sleepSeconds == 0,
                    modifier = Modifier.weight(1f)
                ) { audioEngine.cancelSleepTimer() }
                listOf(15, 30, 60).forEach { minutes ->
                    SleepChip(
                        label = lang.strings().sleepTimerMinutes(minutes),
                        selected = sleepSeconds > 0 && sleepSeconds <= minutes * 60 && sleepSeconds > (minutes - 1) * 60,
                        modifier = Modifier.weight(1f)
                    ) { audioEngine.startSleepTimer(minutes) }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = lang.strings().volumePercent((volume * 100).toInt()),
                    tint = appTheme.primaryColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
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
                        .testTag("slider_now_playing_volume")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.strings().volumePercent((volume * 100).toInt()),
                    color = appTheme.textPrimaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onOpenLibrary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_now_playing_library")
            ) {
                Icon(
                    imageVector = Icons.Default.LibraryMusic,
                    contentDescription = lang.strings().openLibrary(),
                    tint = appTheme.primaryColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.strings().openLibrary(),
                    color = appTheme.primaryColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SleepChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val appTheme = LocalAppTheme.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) appTheme.accentColor.copy(alpha = 0.22f) else appTheme.cardColor)
            .border(
                1.dp,
                if (selected) appTheme.accentColor else appTheme.cardBorderColor,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) appTheme.accentColor else appTheme.textMutedColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
