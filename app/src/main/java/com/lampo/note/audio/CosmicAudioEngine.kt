/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class MusicCategory(val titleEn: String, val titleAr: String, val iconKey: String) {
    SPACE("Space & Cosmos", "الفضاء والكون", "RocketLaunch"),
    DEEP_OCEAN("Deep Ocean", "أعماق المحيط", "Waves"),
    LOFI_CHILL("Lo-Fi & Sanctuary", "لو فاي وسكينة", "MusicNote"),
    MEDITATION_FOCUS("Focus & Theta", "تأمل وتركيز", "SelfImprovement"),
    CELESTIAL_NIGHT("Celestial Night", "الليل الكوني", "Nightlight"),
    COSMIC_NATURE("Cosmic Nature", "الطبيعة الكونية", "WaterDrop");

    fun titleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
        com.lampo.note.ui.AppLanguage.ARABIC -> titleAr
        com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
            SPACE -> "Weltall & Kosmos"
            DEEP_OCEAN -> "Tiefer Ozean"
            LOFI_CHILL -> "Lo-Fi & Rückzug"
            MEDITATION_FOCUS -> "Fokus & Theta"
            CELESTIAL_NIGHT -> "Himmlische Nacht"
            COSMIC_NATURE -> "Kosmische Natur"
        }
        com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
            SPACE -> "Espacio y cosmos"
            DEEP_OCEAN -> "Océano profundo"
            LOFI_CHILL -> "Lo-Fi y refugio"
            MEDITATION_FOCUS -> "Enfoque y theta"
            CELESTIAL_NIGHT -> "Noche celeste"
            COSMIC_NATURE -> "Naturaleza cósmica"
        }
        com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
            SPACE -> "Espace & cosmos"
            DEEP_OCEAN -> "Océan profond"
            LOFI_CHILL -> "Lo-Fi & refuge"
            MEDITATION_FOCUS -> "Concentration & thêta"
            CELESTIAL_NIGHT -> "Nuit céleste"
            COSMIC_NATURE -> "Nature cosmique"
        }
        com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
            SPACE -> "宇宙とコスモス"
            DEEP_OCEAN -> "深海"
            LOFI_CHILL -> "ローファイと安らぎ"
            MEDITATION_FOCUS -> "集中とシータ"
            CELESTIAL_NIGHT -> "天空の夜"
            COSMIC_NATURE -> "宇宙の自然"
        }
        else -> titleEn
    }
}

enum class RepeatMode { OFF, ALL, ONE }

enum class SoundProfile {
    SPACE_DRONE,
    ORBITAL_BEACON,
    PULSAR_ECHO,
    AURORA_PAD,
    OCEAN_SURGE,
    SUB_TRENCH,
    BIOLUM_CHIME,
    LOFI_CHORDS_1,
    LOFI_CHORDS_2,
    BINAURAL_THETA,
    SOLFEGGIO_TONE,
    SINGING_BOWL,
    CELESTIAL_HARP,
    RAIN_ON_GLASS,
    FOREST_WIND,
    COSMIC_HEARTH
}

enum class AmbientTrack(
    val title: String,
    val subtitle: String,
    val icon: String,
    val category: MusicCategory,
    val profile: SoundProfile,
    val pitchRatio: Float = 1.0f,
    val textureMix: Float = 0.5f
) {
    // =========================================================================
    // 1. SPACE & COSMOS (10 Tracks)
    // =========================================================================
    INTERSTELLAR_DRIFT(
        title = "Interstellar Drift",
        subtitle = "Deep silent expanse, gravitational hum & cosmic stellar wind",
        icon = "RocketLaunch",
        category = MusicCategory.SPACE,
        profile = SoundProfile.SPACE_DRONE,
        pitchRatio = 1.0f,
        textureMix = 0.5f
    ),
    ORBITAL_STATION(
        title = "Orbital Station Horizon",
        subtitle = "Gently pulsing telemetry, sub-harmonic resonance & solar drift",
        icon = "SatelliteAlt",
        category = MusicCategory.SPACE,
        profile = SoundProfile.ORBITAL_BEACON,
        pitchRatio = 1.0f,
        textureMix = 0.4f
    ),
    PULSAR_STARLIGHT(
        title = "Pulsar Starlight Echo",
        subtitle = "Rhythmic cosmic pulse, ethereal starry delay & spatial warmth",
        icon = "Star",
        category = MusicCategory.SPACE,
        profile = SoundProfile.PULSAR_ECHO,
        pitchRatio = 1.0f,
        textureMix = 0.3f
    ),
    CELESTIAL_AURORA(
        title = "Celestial Aurora Pad",
        subtitle = "Lush space harmonics, shimmering nebula lights & ethereal chords",
        icon = "AutoAwesome",
        category = MusicCategory.SPACE,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 1.0f,
        textureMix = 0.4f
    ),
    SATURN_RINGS(
        title = "Saturn Ring Harmonics",
        subtitle = "Icy crystal ring resonances and deep planetary hum",
        icon = "Star",
        category = MusicCategory.SPACE,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 0.89f,
        textureMix = 0.6f
    ),
    ANDROMEDA_CORE(
        title = "Andromeda Core Drone",
        subtitle = "Vast galactic spiral drone with 432Hz deep peace harmonics",
        icon = "RocketLaunch",
        category = MusicCategory.SPACE,
        profile = SoundProfile.SPACE_DRONE,
        pitchRatio = 0.84f,
        textureMix = 0.45f
    ),
    VOYAGER_TELEMETRY(
        title = "Voyager Telemetry Echo",
        subtitle = "Echoing beacon pulses across infinite black vacuum",
        icon = "SatelliteAlt",
        category = MusicCategory.SPACE,
        profile = SoundProfile.ORBITAL_BEACON,
        pitchRatio = 1.18f,
        textureMix = 0.35f
    ),
    KEPLER_ATMOSPHERE(
        title = "Kepler Exoplanet Wind",
        subtitle = "Warm wind harmonics filtering through distant alien skies",
        icon = "Air",
        category = MusicCategory.SPACE,
        profile = SoundProfile.FOREST_WIND,
        pitchRatio = 0.92f,
        textureMix = 0.7f
    ),
    SUPERNOVA_AFTERGLOW(
        title = "Supernova Afterglow",
        subtitle = "Warm expanding chord envelope and soothing astral radiation",
        icon = "AutoAwesome",
        category = MusicCategory.SPACE,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 1.12f,
        textureMix = 0.5f
    ),
    EVENT_HORIZON(
        title = "Event Horizon Stillness",
        subtitle = "Slow sub-bass gravitational tide and absolute mental silence",
        icon = "Bedtime",
        category = MusicCategory.SPACE,
        profile = SoundProfile.SUB_TRENCH,
        pitchRatio = 0.75f,
        textureMix = 0.25f
    ),

    // =========================================================================
    // 2. DEEP OCEAN & TRENCHES (10 Tracks)
    // =========================================================================
    COSMIC_OCEAN(
        title = "Cosmic Ocean Swell",
        subtitle = "Deep tidal waves, oceanic swell & resonant starlight surf",
        icon = "Waves",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.OCEAN_SURGE,
        pitchRatio = 1.0f,
        textureMix = 0.6f
    ),
    ABYSSAL_TRENCH(
        title = "Mariana Trench Sub-Bass",
        subtitle = "Massive warm sub-oceanic pressure, slow breathing & stillness",
        icon = "WaterDrop",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.SUB_TRENCH,
        pitchRatio = 1.0f,
        textureMix = 0.3f
    ),
    BIOLUMINESCENT_REEF(
        title = "Bioluminescent Tide",
        subtitle = "Gentle underwater ripples, crystal echoes & glowing coral reef",
        icon = "Diamond",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.BIOLUM_CHIME,
        pitchRatio = 1.0f,
        textureMix = 0.5f
    ),
    ABYSSAL_CHIMES(
        title = "Abyssal Rain & Chimes",
        subtitle = "Gentle ocean rain & celestial crystal bells in deep calm",
        icon = "Nightlight",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.BIOLUM_CHIME,
        pitchRatio = 1.15f,
        textureMix = 0.7f
    ),
    HYDROTHERMAL_VENT(
        title = "Hydrothermal Thermal Vent",
        subtitle = "Deep geothermic warmth and soothing underwater bubbling",
        icon = "Waves",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.SUB_TRENCH,
        pitchRatio = 1.12f,
        textureMix = 0.55f
    ),
    WHALE_FREQUENCY(
        title = "Whale Song Deep Resonance",
        subtitle = "Distant peaceful baleen whale echoes in the tranquil deep",
        icon = "Waves",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.SPACE_DRONE,
        pitchRatio = 0.7f,
        textureMix = 0.35f
    ),
    CORAL_TWILIGHT(
        title = "Coral Reef Twilight",
        subtitle = "Submerged gentle currents and soft mineral echoes",
        icon = "Diamond",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.BIOLUM_CHIME,
        pitchRatio = 0.95f,
        textureMix = 0.4f
    ),
    PELAGIC_DRIFT(
        title = "Pelagic Weightless Drift",
        subtitle = "Weightless underwater floating rhythm with warm low-pass filter",
        icon = "WaterDrop",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.OCEAN_SURGE,
        pitchRatio = 0.88f,
        textureMix = 0.45f
    ),
    SUNKEN_RUINS(
        title = "Sunken City Sanctuary",
        subtitle = "Mystical underwater organ echoes and ancient peaceful bells",
        icon = "Diamond",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.SINGING_BOWL,
        pitchRatio = 0.82f,
        textureMix = 0.3f
    ),
    MIDNIGHT_CURRENT(
        title = "Midnight Trench Current",
        subtitle = "Deep rolling subterranean ocean swells for sleep and peace",
        icon = "Waves",
        category = MusicCategory.DEEP_OCEAN,
        profile = SoundProfile.OCEAN_SURGE,
        pitchRatio = 0.78f,
        textureMix = 0.65f
    ),

    // =========================================================================
    // 3. LO-FI & SANCTUARY (10 Tracks)
    // =========================================================================
    NEBULA_LOFI(
        title = "Nebula Lo-Fi Chords",
        subtitle = "Warm electric Rhodes piano, gentle vinyl crackle & nostalgic tape",
        icon = "MusicNote",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_1,
        pitchRatio = 1.0f,
        textureMix = 0.5f
    ),
    MIDNIGHT_CAFE(
        title = "Midnight Celestial Café",
        subtitle = "Mellow 7th chords, soft jazzy warmth & gentle late-night breeze",
        icon = "LocalCafe",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_2,
        pitchRatio = 1.0f,
        textureMix = 0.55f
    ),
    STARDUST_DREAMS(
        title = "Stardust Lo-Fi Reverie",
        subtitle = "Dreamy floating chords, soft analog flutter & soothing cadence",
        icon = "Bedtime",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_1,
        pitchRatio = 0.94f,
        textureMix = 0.6f
    ),
    RAINY_WINDOW(
        title = "Rainy Window Sanctuary",
        subtitle = "Soft vinyl hiss, mellow minor chords and distant rainfall",
        icon = "WaterDrop",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_2,
        pitchRatio = 0.9f,
        textureMix = 0.75f
    ),
    COZY_BEDROOM(
        title = "Cozy Capsule Bedroom",
        subtitle = "Warm upright piano notes with slow lo-fi tape saturation",
        icon = "LocalCafe",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_1,
        pitchRatio = 1.06f,
        textureMix = 0.45f
    ),
    MOONLIT_STUDY(
        title = "Moonlit Study Desk",
        subtitle = "Chill jazz chords, gentle rhythmic clock ticking & quiet focus",
        icon = "MusicNote",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_2,
        pitchRatio = 1.05f,
        textureMix = 0.5f
    ),
    TOKYO_SKYLINE(
        title = "Tokyo Night Skyline",
        subtitle = "Lush mellow synthesizer chords and warm city rain ambiance",
        icon = "Nightlight",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_1,
        pitchRatio = 1.12f,
        textureMix = 0.65f
    ),
    RETRO_ARCADE(
        title = "Retro Cassette Tape",
        subtitle = "Warm vintage tape warble and nostalgic acoustic chords",
        icon = "MusicNote",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_2,
        pitchRatio = 0.85f,
        textureMix = 0.7f
    ),
    ANALOG_SUNSET(
        title = "Analog Sunset Horizon",
        subtitle = "Golden hour chords with gentle chorus and tape warmth",
        icon = "Star",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_1,
        pitchRatio = 1.18f,
        textureMix = 0.5f
    ),
    ROOFTOP_STARGAZING(
        title = "Rooftop Stargazing Chords",
        subtitle = "Chill acoustic harmony under vast open evening skies",
        icon = "AutoAwesome",
        category = MusicCategory.LOFI_CHILL,
        profile = SoundProfile.LOFI_CHORDS_2,
        pitchRatio = 1.15f,
        textureMix = 0.4f
    ),

    // =========================================================================
    // 4. FOCUS & THETA MEDITATION (10 Tracks)
    // =========================================================================
    THETA_DRONE(
        title = "Starlight Theta Drone",
        subtitle = "432Hz deep meditative focus drone with 5.5Hz theta binaural beats",
        icon = "SelfImprovement",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.BINAURAL_THETA,
        pitchRatio = 1.0f,
        textureMix = 0.2f
    ),
    SOLFEGGIO_528(
        title = "528Hz Miracle Wave",
        subtitle = "Solfeggio frequency of clarity, calm cellular restoration & peace",
        icon = "Spa",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SOLFEGGIO_TONE,
        pitchRatio = 1.0f,
        textureMix = 0.15f
    ),
    ZEN_MONASTERY(
        title = "Deep Astral Sanctuary",
        subtitle = "Harmonic singing bowl resonance, deep grounding gong & silence",
        icon = "Psychology",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SINGING_BOWL,
        pitchRatio = 1.0f,
        textureMix = 0.25f
    ),
    GAMMA_CONCENTRATION(
        title = "40Hz Gamma Focus",
        subtitle = "High clarity brainwave entrainment for deep study and writing",
        icon = "Psychology",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.BINAURAL_THETA,
        pitchRatio = 1.15f,
        textureMix = 0.1f
    ),
    ALPHA_CALM_10HZ(
        title = "Alpha Flow State (10Hz)",
        subtitle = "Gentle relaxed awareness frequency for effortless creative flow",
        icon = "SelfImprovement",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.BINAURAL_THETA,
        pitchRatio = 0.95f,
        textureMix = 0.2f
    ),
    DELTA_SLEEP_2HZ(
        title = "Delta Sleep Wave (2Hz)",
        subtitle = "Ultra-deep slow brainwave oscillation for restorative slumber",
        icon = "Bedtime",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.BINAURAL_THETA,
        pitchRatio = 0.75f,
        textureMix = 0.15f
    ),
    TIBETAN_BELLS(
        title = "Tibetan Singing Brass",
        subtitle = "Pure ringing brass overtone with sustained spiritual resonance",
        icon = "Spa",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SINGING_BOWL,
        pitchRatio = 1.25f,
        textureMix = 0.2f
    ),
    SCHUMANN_783(
        title = "Schumann Pulse (7.83Hz)",
        subtitle = "Earth's natural electromagnetic heartbeat frequency",
        icon = "SelfImprovement",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SOLFEGGIO_TONE,
        pitchRatio = 0.85f,
        textureMix = 0.25f
    ),
    PRANAYAMA_BREATH(
        title = "Zen Breath Anchor",
        subtitle = "Slow harmonic breath pacing tone: 4s inhale, 7s exhale",
        icon = "Spa",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SOLFEGGIO_TONE,
        pitchRatio = 1.08f,
        textureMix = 0.3f
    ),
    CRYSTAL_PYRAMID(
        title = "Crystal Pyramid Tone",
        subtitle = "Pure quartz crystal singing tone clearing all mental fatigue",
        icon = "Diamond",
        category = MusicCategory.MEDITATION_FOCUS,
        profile = SoundProfile.SINGING_BOWL,
        pitchRatio = 1.4f,
        textureMix = 0.18f
    ),

    // =========================================================================
    // 5. CELESTIAL NIGHT & HARMONY (10 Tracks)
    // =========================================================================
    LUNAR_ECLIPSE(
        title = "Lunar Eclipse Ambient",
        subtitle = "Soft midnight darkness, cooling lunar breeze and silver hum",
        icon = "Nightlight",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.SPACE_DRONE,
        pitchRatio = 0.9f,
        textureMix = 0.4f
    ),
    CONSTELLATION_HARP(
        title = "Constellation Harp Pluck",
        subtitle = "Ethereal harp pluck arpeggios echoing through the Milky Way",
        icon = "AutoAwesome",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.CELESTIAL_HARP,
        pitchRatio = 1.0f,
        textureMix = 0.35f
    ),
    MIDNIGHT_OBSIDIAN(
        title = "Midnight Obsidian Pad",
        subtitle = "Deep velvet night pad with whispering starlight chords",
        icon = "Bedtime",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 0.8f,
        textureMix = 0.45f
    ),
    STARDUST_LULLABY(
        title = "Stardust Slumber Lullaby",
        subtitle = "Soothing nocturnal melody designed for quiet bedtime reading",
        icon = "Star",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.CELESTIAL_HARP,
        pitchRatio = 0.88f,
        textureMix = 0.3f
    ),
    VELVET_COSMIC_SKY(
        title = "Velvet Cosmic Sky",
        subtitle = "Ultra-soft wide stereo drone for unwinding after a long day",
        icon = "Nightlight",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.SPACE_DRONE,
        pitchRatio = 1.05f,
        textureMix = 0.5f
    ),
    NORTHERN_LIGHTS(
        title = "Northern Lights Harmonics",
        subtitle = "Shimmering green-violet harmonics washing across the night",
        icon = "AutoAwesome",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 1.25f,
        textureMix = 0.4f
    ),
    ZERO_GRAVITY_SLEEP(
        title = "Zero Gravity Slumber",
        subtitle = "Weightless floating pads that release all physical tension",
        icon = "Bedtime",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.SUB_TRENCH,
        pitchRatio = 0.85f,
        textureMix = 0.3f
    ),
    OBSERVATORY_NIGHT(
        title = "Cosmic Observatory",
        subtitle = "Quiet mountain telescope dome ambiance and gentle cosmic wind",
        icon = "SatelliteAlt",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.ORBITAL_BEACON,
        pitchRatio = 0.95f,
        textureMix = 0.55f
    ),
    COMET_WHISPER(
        title = "Comet Tail Whisper",
        subtitle = "Soft crystalline white noise and delicate starry chimes",
        icon = "Star",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.BIOLUM_CHIME,
        pitchRatio = 1.3f,
        textureMix = 0.65f
    ),
    ETERNAL_STARPATH(
        title = "Eternal Starpath",
        subtitle = "Continuous infinite harmonic progression guiding your thoughts",
        icon = "RocketLaunch",
        category = MusicCategory.CELESTIAL_NIGHT,
        profile = SoundProfile.AURORA_PAD,
        pitchRatio = 1.04f,
        textureMix = 0.38f
    ),

    // =========================================================================
    // 6. COSMIC NATURE & ELEMENTS (10 Tracks)
    // =========================================================================
    RAIN_ON_STARSHIP(
        title = "Rain on Observation Dome",
        subtitle = "Soothing raindrops falling gently on transparent celestial glass",
        icon = "WaterDrop",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.RAIN_ON_GLASS,
        pitchRatio = 1.0f,
        textureMix = 0.85f
    ),
    THUNDER_NEBULA(
        title = "Thunder in the Nebula",
        subtitle = "Deep rumbling rolling distant thunder softened by warm rain",
        icon = "Waves",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.OCEAN_SURGE,
        pitchRatio = 0.65f,
        textureMix = 0.75f
    ),
    MOUNTAIN_STREAM(
        title = "Crystal Mountain Stream",
        subtitle = "Babbling clear freshwater stream under a glittering star field",
        icon = "WaterDrop",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.RAIN_ON_GLASS,
        pitchRatio = 1.25f,
        textureMix = 0.7f
    ),
    FOREST_TWILIGHT(
        title = "Pine Forest at Twilight",
        subtitle = "Gentle rustling pine needles, evening breeze and distant calm",
        icon = "Air",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.FOREST_WIND,
        pitchRatio = 1.0f,
        textureMix = 0.8f
    ),
    OCEAN_SHORE_SURF(
        title = "Night Ocean Shore Surf",
        subtitle = "Slow rolling surf crashing softly against warm evening sand",
        icon = "Waves",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.OCEAN_SURGE,
        pitchRatio = 1.1f,
        textureMix = 0.7f
    ),
    BAMBOO_GROVE_WIND(
        title = "Wind in Bamboo Grove",
        subtitle = "Gentle natural wind blowing through hollow calming bamboo",
        icon = "Air",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.FOREST_WIND,
        pitchRatio = 1.15f,
        textureMix = 0.6f
    ),
    STARLIGHT_HEARTH(
        title = "Starlight Campfire Hearth",
        subtitle = "Warm cozy wood fire crackle with gentle ambient embers",
        icon = "LocalCafe",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.COSMIC_HEARTH,
        pitchRatio = 1.0f,
        textureMix = 0.85f
    ),
    TROPICAL_MONSOON(
        title = "Tropical Monsoon Calm",
        subtitle = "Heavy enveloping tropical rain soundscape for total immersion",
        icon = "WaterDrop",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.RAIN_ON_GLASS,
        pitchRatio = 0.85f,
        textureMix = 0.95f
    ),
    DESERT_DUNES_WIND(
        title = "Desert Night Dunes Wind",
        subtitle = "Whispering soft sand dunes wind under vast open galaxies",
        icon = "Air",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.FOREST_WIND,
        pitchRatio = 0.8f,
        textureMix = 0.75f
    ),
    SACRED_SPRING(
        title = "Sacred Cavern Spring",
        subtitle = "Calm drops falling into a tranquil subterranean pool",
        icon = "Diamond",
        category = MusicCategory.COSMIC_NATURE,
        profile = SoundProfile.BIOLUM_CHIME,
        pitchRatio = 0.9f,
        textureMix = 0.6f
    )
}

class CosmicAudioEngine {

    private val sampleRate = 22050
    private var audioTrack: AudioTrack? = null
    private var audioThread: Thread? = null
    @Volatile private var isRunning = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow(AmbientTrack.INTERSTELLAR_DRIFT)
    val currentTrack: StateFlow<AmbientTrack> = _currentTrack.asStateFlow()

    private val _volume = MutableStateFlow(0.6f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _boostEnabled = MutableStateFlow(false)
    val boostEnabled: StateFlow<Boolean> = _boostEnabled.asStateFlow()

    /** Tracks the current playlist plays through, in order. */
    private val _queue = MutableStateFlow(AmbientTrack.values().toList())
    val queue: StateFlow<List<AmbientTrack>> = _queue.asStateFlow()

    /** Name of the playlist currently playing, null when playing the whole library. */
    private val _queueTitle = MutableStateFlow<String?>(null)
    val queueTitle: StateFlow<String?> = _queueTitle.asStateFlow()

    private val _shuffle = MutableStateFlow(false)
    val shuffle: StateFlow<Boolean> = _shuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    /** Liked tracks, stored by enum name. */
    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    /** Seconds left on the sleep timer, 0 when it is off. */
    private val _sleepTimerSeconds = MutableStateFlow(0)
    val sleepTimerSeconds: StateFlow<Int> = _sleepTimerSeconds.asStateFlow()

    /** Seconds since playback last started, used by the now playing screen. */
    private val _sessionSeconds = MutableStateFlow(0)
    val sessionSeconds: StateFlow<Int> = _sessionSeconds.asStateFlow()

    @Volatile private var fadeTarget = 0f
    @Volatile private var fadeCurrent = 0f
    @Volatile private var playToken = 0
    @Volatile private var tickerRunning = false

    companion object {
        @Volatile
        var activeInstance: CosmicAudioEngine? = null
            private set

        private const val TABLE_SIZE = 4096
        private const val TABLE_MASK = TABLE_SIZE - 1
        private val SINE_TABLE = FloatArray(TABLE_SIZE) { i ->
            sin(2.0 * PI * i / TABLE_SIZE).toFloat()
        }

        private const val NOISE_SIZE = 16384
        private const val NOISE_MASK = NOISE_SIZE - 1
        private val NOISE_TABLE = FloatArray(NOISE_SIZE) {
            (Random.nextFloat() * 2f - 1f)
        }

        private fun fastSin(phase: Double): Float {
            val normalized = (phase / (2.0 * PI)) % 1.0
            val positive = if (normalized < 0.0) normalized + 1.0 else normalized
            val index = (positive * TABLE_SIZE).toInt() and TABLE_MASK
            return SINE_TABLE[index]
        }

        /** Smooth tanh limiter: never wraps or hard-clips, peak stays at about -1.4 dB. */
        private fun softLimit(x: Float): Float {
            return kotlin.math.tanh(x.toDouble()).toFloat() * 0.85f
        }
    }

    init {
        activeInstance = this
        val storedFavorites = MusicLibraryStore.favorites()
        if (storedFavorites.isNotEmpty()) {
            _favorites.value = storedFavorites
        }
        _volume.value = MusicLibraryStore.volume(0.6f).coerceIn(0f, 0.75f)
        _shuffle.value = MusicLibraryStore.shuffle(false)
        _repeatMode.value = runCatching {
            RepeatMode.valueOf(MusicLibraryStore.repeatMode(RepeatMode.ALL.name))
        }.getOrDefault(RepeatMode.ALL)
        MusicLibraryStore.lastTrackName()?.let { name ->
            runCatching { AmbientTrack.valueOf(name) }.getOrNull()?.let { _currentTrack.value = it }
        }
    }

    fun nextTrack() {
        val tracks = _queue.value
        if (tracks.isEmpty()) return
        val current = _currentTrack.value
        when {
            _repeatMode.value == RepeatMode.ONE -> setTrack(current)
            _shuffle.value -> {
                val pool = tracks.filter { it != current }
                setTrack(pool.randomOrNull() ?: current)
            }
            else -> {
                val index = tracks.indexOf(current)
                when {
                    index < 0 -> setTrack(tracks.first())
                    index == tracks.lastIndex -> {
                        if (_repeatMode.value == RepeatMode.ALL) setTrack(tracks.first()) else pause()
                    }
                    else -> setTrack(tracks[index + 1])
                }
            }
        }
    }

    fun previousTrack() {
        val tracks = _queue.value
        if (tracks.isEmpty()) return
        val current = _currentTrack.value
        if (_shuffle.value) {
            val pool = tracks.filter { it != current }
            setTrack(pool.randomOrNull() ?: current)
            return
        }
        val index = tracks.indexOf(current)
        val target = when {
            index < 0 -> tracks.first()
            index == 0 -> tracks.last()
            else -> tracks[index - 1]
        }
        setTrack(target)
    }

    /** Starts a playlist from the top (or from [startTrack] when it is inside the playlist). */
    fun playPlaylist(
        tracks: List<AmbientTrack>,
        title: String? = null,
        startTrack: AmbientTrack? = null,
        shuffled: Boolean = false
    ) {
        if (tracks.isEmpty()) return
        _queue.value = if (shuffled) tracks.shuffled() else tracks
        _queueTitle.value = title
        setShuffle(shuffled)
        val first = startTrack?.takeIf { tracks.contains(it) } ?: _queue.value.first()
        if (_isPlaying.value) {
            setTrack(first)
        } else {
            _currentTrack.value = first
            MusicLibraryStore.setLastTrackName(first.name)
            play()
        }
    }

    /** Returns to the full library queue. */
    fun playWholeLibrary() {
        playPlaylist(AmbientTrack.values().toList(), null)
    }

    fun setShuffle(enabled: Boolean) {
        _shuffle.value = enabled
        MusicLibraryStore.setShuffle(enabled)
        if (enabled) {
            val current = _currentTrack.value
            _queue.value = listOf(current) + _queue.value.filter { it != current }.shuffled()
        }
    }

    fun toggleShuffle() = setShuffle(!_shuffle.value)

    fun setRepeatMode(mode: RepeatMode) {
        _repeatMode.value = mode
        MusicLibraryStore.setRepeatMode(mode.name)
    }

    fun cycleRepeatMode() {
        val next = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        setRepeatMode(next)
    }

    fun isFavorite(track: AmbientTrack): Boolean = _favorites.value.contains(track.name)

    fun toggleFavorite(track: AmbientTrack) {
        val current = _favorites.value
        val updated = if (current.contains(track.name)) current - track.name else current + track.name
        _favorites.value = updated
        MusicLibraryStore.setFavorites(updated)
    }

    fun favoriteTracks(): List<AmbientTrack> =
        AmbientTrack.values().filter { _favorites.value.contains(it.name) }

    fun startSleepTimer(minutes: Int) {
        _sleepTimerSeconds.value = (minutes * 60).coerceAtLeast(0)
        startTicker()
    }

    fun cancelSleepTimer() {
        _sleepTimerSeconds.value = 0
    }

    fun setTrack(track: AmbientTrack) {
        if (!_isPlaying.value) {
            _currentTrack.value = track
            MusicLibraryStore.setLastTrackName(track.name)
            return
        }
        // Fade the current texture out, swap the voice, then fade back in.
        // The synth thread keeps running, so there is no gap and no click.
        val token = playToken
        fadeTarget = 0f
        Thread {
            try {
                Thread.sleep(220)
            } catch (e: InterruptedException) {
                return@Thread
            }
            if (token != playToken || !_isPlaying.value) return@Thread
            _currentTrack.value = track
            MusicLibraryStore.setLastTrackName(track.name)
            fadeTarget = 1f
        }.apply { isDaemon = true }.start()
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _volume.value = clamped
        MusicLibraryStore.setVolume(clamped)
    }

    fun toggleBoost() {
        _boostEnabled.value = !_boostEnabled.value
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        if (_isPlaying.value) return
        _isPlaying.value = true
        isRunning = true
        playToken += 1
        _sessionSeconds.value = 0
        fadeTarget = 1f
        startTicker()

        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = (minBufferSize * 2).coerceAtLeast(8192)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            track.play()

            audioThread = Thread {
                try {
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_URGENT_AUDIO)
                } catch (e: Exception) {
                    // Ignored
                }

                val chunkShorts = 4096
                val shortBuffer = ShortArray(chunkShorts)
                val frames = chunkShorts / 2

                var phaseL = 0.0
                var phaseR = 0.0
                var lfoPhase = 0.0
                var lfoPhase2 = 0.0
                var timerCounter = 0
                var chordIndex = 0

                var noiseIdx = 0
                var noiseFilter1 = 0f
                var noiseFilter2 = 0f
                var subBassPhase = 0.0

                // Lo-fi chord progressions
                val lofiChords1 = listOf(
                    floatArrayOf(146.83f, 220.00f, 277.18f, 329.63f),
                    floatArrayOf(123.47f, 185.00f, 220.00f, 293.66f),
                    floatArrayOf(98.00f, 146.83f, 196.00f, 246.94f),
                    floatArrayOf(110.00f, 164.81f, 220.00f, 293.66f)
                )

                val lofiChords2 = listOf(
                    floatArrayOf(174.61f, 261.63f, 329.63f, 392.00f),
                    floatArrayOf(146.83f, 220.00f, 261.63f, 329.63f),
                    floatArrayOf(196.00f, 293.66f, 349.23f, 440.00f),
                    floatArrayOf(130.81f, 196.00f, 246.94f, 311.13f)
                )

                // Aurora chords
                val auroraChords = listOf(
                    floatArrayOf(174.61f, 261.63f, 329.63f, 392.00f),
                    floatArrayOf(220.00f, 261.63f, 329.63f, 493.88f),
                    floatArrayOf(164.81f, 246.94f, 293.66f, 392.00f),
                    floatArrayOf(196.00f, 246.94f, 293.66f, 440.00f)
                )

                // Pentatonic bells
                var chimePhase = 0.0
                var chimeFreq = 659.25f
                var chimeEnv = 0f
                var chimePan = 0.5f
                val pentatonic = floatArrayOf(587.33f, 659.25f, 783.99f, 880.00f, 987.77f, 1174.66f, 1318.51f)
                var chimeCooldown = 0

                // Harp arpeggio notes
                val harpNotes = floatArrayOf(261.63f, 329.63f, 392.00f, 523.25f, 659.25f, 783.99f, 659.25f, 523.25f)
                var harpIdx = 0
                var harpPhase = 0.0
                var harpEnv = 0f

                while (isRunning && _isPlaying.value) {
                    val trackDef = _currentTrack.value
                    val profile = trackDef.profile
                    val pitch = trackDef.pitchRatio
                    val texture = trackDef.textureMix
                    val baseVol = _volume.value
                    val boost = _boostEnabled.value
                    val masterGain = baseVol * (if (boost) 1.3f else 0.9f)

                    for (i in 0 until frames) {
                        var left = 0f
                        var right = 0f

                        val rawNoise = NOISE_TABLE[noiseIdx and NOISE_MASK]
                        noiseIdx++

                        when (profile) {
                            SoundProfile.SPACE_DRONE -> {
                                phaseL += 2.0 * PI * (43.65 * pitch) / sampleRate
                                phaseR += 2.0 * PI * (65.41 * pitch) / sampleRate
                                subBassPhase += 2.0 * PI * (32.7 * pitch) / sampleRate
                                lfoPhase += 2.0 * PI * 0.04 / sampleRate

                                val driftLfo = fastSin(lfoPhase) * 0.25f + 0.75f
                                val spaceWindNoise = rawNoise * (0.07f * texture)
                                noiseFilter1 += 0.03f * (spaceWindNoise - noiseFilter1)

                                val dL = fastSin(phaseL) * 0.45f + fastSin(subBassPhase) * 0.35f
                                val dR = fastSin(phaseR) * 0.45f + fastSin(subBassPhase) * 0.35f

                                left = (dL + noiseFilter1 * 0.6f) * driftLfo * 1.1f
                                right = (dR + noiseFilter1 * 0.6f) * driftLfo * 1.1f
                            }

                            SoundProfile.ORBITAL_BEACON -> {
                                phaseL += 2.0 * PI * (110.0 * pitch) / sampleRate
                                phaseR += 2.0 * PI * (112.5 * pitch) / sampleRate
                                subBassPhase += 2.0 * PI * (55.0 * pitch) / sampleRate
                                lfoPhase += 2.0 * PI * 0.15 / sampleRate

                                val telemetryPulse = if ((noiseIdx and 8191) < 500) (0.13f * texture) else 0.0f
                                val stationDroneL = fastSin(phaseL) * 0.35f + fastSin(subBassPhase) * 0.3f
                                val stationDroneR = fastSin(phaseR) * 0.35f + fastSin(subBassPhase) * 0.3f

                                left = stationDroneL + telemetryPulse
                                right = stationDroneR + telemetryPulse * 0.7f
                            }

                            SoundProfile.PULSAR_ECHO -> {
                                timerCounter++
                                val pulsarCycle = (sampleRate * (1.25 / pitch)).toInt().coerceAtLeast(1000)
                                if (timerCounter >= pulsarCycle) timerCounter = 0

                                val pulsarProgress = timerCounter.toFloat() / pulsarCycle
                                val pulseEnv = if (pulsarProgress < 0.08f) pulsarProgress / 0.08f else exp(-(pulsarProgress - 0.08f) * 6f)

                                phaseL += 2.0 * PI * (587.33 * pitch) / sampleRate
                                phaseR += 2.0 * PI * (880.00 * pitch) / sampleRate
                                subBassPhase += 2.0 * PI * (73.41 * pitch) / sampleRate

                                val pStarL = fastSin(phaseL) * pulseEnv * 0.48f
                                val pStarR = fastSin(phaseR) * pulseEnv * 0.48f
                                val subPad = fastSin(subBassPhase) * 0.35f

                                left = pStarL + subPad
                                right = pStarR + subPad
                            }

                            SoundProfile.AURORA_PAD -> {
                                timerCounter++
                                val cycleFrames = (sampleRate * 4.8).toInt()
                                if (timerCounter >= cycleFrames) {
                                    timerCounter = 0
                                    chordIndex = (chordIndex + 1) % auroraChords.size
                                }
                                val progress = timerCounter.toFloat() / cycleFrames
                                val padEnv = fastSin(progress.toDouble() * PI) * 0.8f + 0.2f

                                val chord = auroraChords[chordIndex]
                                var padL = 0f
                                var padR = 0f

                                lfoPhase += 2.0 * PI * 0.2 / sampleRate
                                val shimmer = fastSin(lfoPhase) * 0.15f + 0.85f

                                for (noteIdx in chord.indices) {
                                    val f = chord[noteIdx] * pitch
                                    val p1 = 2.0 * PI * f * timerCounter / sampleRate
                                    val p2 = 2.0 * PI * (f * 1.003) * timerCounter / sampleRate
                                    padL += fastSin(p1) * 0.24f
                                    padR += fastSin(p2) * 0.24f
                                }

                                left = padL * padEnv * shimmer * 1.1f
                                right = padR * padEnv * shimmer * 1.1f
                            }

                            SoundProfile.OCEAN_SURGE -> {
                                lfoPhase += 2.0 * PI * 0.07 / sampleRate
                                lfoPhase2 += 2.0 * PI * 0.11 / sampleRate
                                val tide1 = fastSin(lfoPhase) * 0.5f + 0.5f
                                val tide2 = fastSin(lfoPhase2) * 0.35f + 0.65f
                                val totalTide = tide1 * tide2

                                val filterCoeff = (0.04f + totalTide * 0.08f) * texture
                                noiseFilter1 += filterCoeff * (rawNoise - noiseFilter1)
                                noiseFilter2 += filterCoeff * (noiseFilter1 - noiseFilter2)
                                val oceanWave = noiseFilter2 * (0.8f + 1.2f * totalTide)

                                phaseL += 2.0 * PI * (73.41 * pitch) / sampleRate
                                phaseR += 2.0 * PI * (110.0 * pitch) / sampleRate
                                subBassPhase += 2.0 * PI * (55.0 * pitch) / sampleRate

                                val droneL = fastSin(phaseL) * 0.35f + fastSin(subBassPhase) * 0.25f
                                val droneR = fastSin(phaseR) * 0.35f + fastSin(subBassPhase) * 0.25f

                                left = oceanWave * 0.95f + droneL * (0.7f + 0.3f * totalTide)
                                right = oceanWave * 0.90f + droneR * (0.7f + 0.3f * totalTide)
                            }

                            SoundProfile.SUB_TRENCH -> {
                                subBassPhase += 2.0 * PI * (40.0 * pitch) / sampleRate
                                phaseL += 2.0 * PI * (80.0 * pitch) / sampleRate
                                lfoPhase += 2.0 * PI * 0.05 / sampleRate

                                val trenchBreath = fastSin(lfoPhase) * 0.3f + 0.7f
                                noiseFilter1 += 0.02f * (rawNoise - noiseFilter1)

                                val deepBass = fastSin(subBassPhase) * 0.62f + fastSin(phaseL) * 0.28f
                                left = (deepBass + noiseFilter1 * (0.35f * texture)) * trenchBreath
                                right = (deepBass + noiseFilter1 * (0.35f * texture)) * trenchBreath
                            }

                            SoundProfile.BIOLUM_CHIME -> {
                                noiseFilter1 += 0.14f * (rawNoise - noiseFilter1)
                                noiseFilter2 += 0.11f * (noiseFilter1 - noiseFilter2)
                                val ambientBg = noiseFilter2 * (0.28f * texture)

                                chimeCooldown--
                                if (chimeCooldown <= 0 && chimeEnv <= 0.01f && (noiseIdx and 511) == 0) {
                                    val pick = ((rawNoise + 1f) * 0.5f * pentatonic.size).toInt().coerceIn(0, pentatonic.size - 1)
                                    chimeFreq = pentatonic[pick] * pitch
                                    chimeEnv = 1.0f
                                    chimePan = ((rawNoise + 1f) * 0.5f).coerceIn(0.15f, 0.85f)
                                    chimeCooldown = (sampleRate * 1.4).toInt()
                                }

                                var chimeL = 0f
                                var chimeR = 0f
                                if (chimeEnv > 0.005f) {
                                    chimePhase += 2.0 * PI * chimeFreq / sampleRate
                                    val fundamental = fastSin(chimePhase)
                                    val overtone = fastSin(chimePhase * 2.76) * 0.35f
                                    val bell = (fundamental + overtone) * chimeEnv * 0.85f

                                    chimeL = bell * (1f - chimePan)
                                    chimeR = bell * chimePan
                                    chimeEnv *= 0.99982f
                                }

                                subBassPhase += 2.0 * PI * (130.81 * pitch) / sampleRate
                                val warmPad = fastSin(subBassPhase) * 0.3f

                                left = ambientBg + chimeL + warmPad
                                right = ambientBg + chimeR + warmPad
                            }

                            SoundProfile.LOFI_CHORDS_1, SoundProfile.LOFI_CHORDS_2 -> {
                                val currentChords = if (profile == SoundProfile.LOFI_CHORDS_1) lofiChords1 else lofiChords2
                                timerCounter++
                                val chordCycleFrames = (sampleRate * 4.0).toInt()
                                if (timerCounter >= chordCycleFrames) {
                                    timerCounter = 0
                                    chordIndex = (chordIndex + 1) % currentChords.size
                                }

                                val progress = timerCounter.toFloat() / chordCycleFrames
                                val chordEnv = if (progress < 0.10f) progress / 0.10f else exp(-(progress - 0.10f) * 2.0f)
                                val chordNotes = currentChords[chordIndex]
                                var sigL = 0f
                                var sigR = 0f

                                for (noteIdx in chordNotes.indices) {
                                    val noteFreq = chordNotes[noteIdx] * pitch
                                    val notePhase = 2.0 * PI * noteFreq * timerCounter / sampleRate
                                    val s = fastSin(notePhase) * 0.22f
                                    val harmonic = fastSin(notePhase * 2.0) * 0.07f
                                    sigL += s + harmonic
                                    sigR += s * 0.95f + harmonic * 1.05f
                                }

                                lfoPhase += 2.0 * PI * 0.3 / sampleRate
                                val tapeFlutter = 1.0f + fastSin(lfoPhase) * 0.04f

                                val vinylCrackle = if ((noiseIdx and 4095) < 30) rawNoise * 0.12f * texture else 0f
                                left = (sigL * chordEnv * tapeFlutter) + vinylCrackle
                                right = (sigR * chordEnv * tapeFlutter) + vinylCrackle
                            }

                            SoundProfile.BINAURAL_THETA -> {
                                val baseFreq = 432.0 * pitch
                                val beatOffset = 5.5
                                phaseL += 2.0 * PI * baseFreq / sampleRate
                                phaseR += 2.0 * PI * (baseFreq + beatOffset) / sampleRate
                                subBassPhase += 2.0 * PI * (baseFreq * 0.5) / sampleRate

                                val toneL = fastSin(phaseL) * 0.45f + fastSin(subBassPhase) * 0.35f
                                val toneR = fastSin(phaseR) * 0.45f + fastSin(subBassPhase) * 0.35f

                                left = toneL
                                right = toneR
                            }

                            SoundProfile.SOLFEGGIO_TONE -> {
                                val baseTone = 528.0 * pitch
                                phaseL += 2.0 * PI * baseTone / sampleRate
                                phaseR += 2.0 * PI * (baseTone * 1.002) / sampleRate
                                subBassPhase += 2.0 * PI * (baseTone * 0.25) / sampleRate

                                lfoPhase += 2.0 * PI * 0.1 / sampleRate
                                val breathe = fastSin(lfoPhase) * 0.2f + 0.8f

                                val sL = fastSin(phaseL) * 0.5f + fastSin(subBassPhase) * 0.3f
                                val sR = fastSin(phaseR) * 0.5f + fastSin(subBassPhase) * 0.3f

                                left = sL * breathe
                                right = sR * breathe
                            }

                            SoundProfile.SINGING_BOWL -> {
                                timerCounter++
                                val strikeCycle = (sampleRate * 6.0).toInt()
                                if (timerCounter >= strikeCycle) {
                                    timerCounter = 0
                                }
                                val strikeProgress = timerCounter.toFloat() / strikeCycle
                                val strikeEnv = exp(-strikeProgress * 3.5f)

                                val bowlFreq = 396.0 * pitch
                                phaseL += 2.0 * PI * bowlFreq / sampleRate
                                phaseR += 2.0 * PI * (bowlFreq * 2.756) / sampleRate
                                subBassPhase += 2.0 * PI * (bowlFreq * 0.5) / sampleRate

                                val b1 = fastSin(phaseL) * strikeEnv * 0.6f
                                val b2 = fastSin(phaseR) * strikeEnv * 0.25f
                                val bSub = fastSin(subBassPhase) * (0.35f + strikeEnv * 0.2f)

                                left = b1 + b2 + bSub
                                right = b1 + b2 * 0.85f + bSub
                            }

                            SoundProfile.CELESTIAL_HARP -> {
                                timerCounter++
                                val harpRate = (sampleRate * 0.55).toInt()
                                if (timerCounter >= harpRate) {
                                    timerCounter = 0
                                    harpIdx = (harpIdx + 1) % harpNotes.size
                                    harpEnv = 1.0f
                                }

                                if (harpEnv > 0.01f) {
                                    val f = harpNotes[harpIdx] * pitch
                                    harpPhase += 2.0 * PI * f / sampleRate
                                    val note = fastSin(harpPhase) * harpEnv * 0.6f
                                    harpEnv *= 0.9996f

                                    left += note * 0.9f
                                    right += note * 1.1f
                                }

                                subBassPhase += 2.0 * PI * (130.81 * pitch) / sampleRate
                                val celestialBase = fastSin(subBassPhase) * 0.3f
                                left += celestialBase
                                right += celestialBase
                            }

                            SoundProfile.RAIN_ON_GLASS -> {
                                noiseFilter1 += 0.25f * (rawNoise - noiseFilter1)
                                noiseFilter2 += 0.18f * (noiseFilter1 - noiseFilter2)
                                val rainBody = noiseFilter2 * (0.65f * texture)

                                val drip = if ((noiseIdx and 1023) < 4) rawNoise * 0.45f * texture else 0f

                                phaseL += 2.0 * PI * (65.4 * pitch) / sampleRate
                                val distantHum = fastSin(phaseL) * 0.25f

                                left = rainBody + drip + distantHum
                                right = rainBody * 0.96f + drip * 0.85f + distantHum
                            }

                            SoundProfile.FOREST_WIND -> {
                                lfoPhase += 2.0 * PI * 0.08 / sampleRate
                                val windSwell = fastSin(lfoPhase) * 0.4f + 0.6f

                                noiseFilter1 += (0.05f * windSwell) * (rawNoise - noiseFilter1)
                                noiseFilter2 += (0.05f * windSwell) * (noiseFilter1 - noiseFilter2)
                                val windSound = noiseFilter2 * (0.85f * texture)

                                phaseL += 2.0 * PI * (55.0 * pitch) / sampleRate
                                val forestDrone = fastSin(phaseL) * 0.3f

                                left = windSound + forestDrone
                                right = windSound * 0.92f + forestDrone
                            }

                            SoundProfile.COSMIC_HEARTH -> {
                                noiseFilter1 += 0.08f * (rawNoise - noiseFilter1)
                                val fireRoar = noiseFilter1 * (0.35f * texture)

                                val pop = if ((noiseIdx and 2047) < 8) rawNoise * 0.75f * texture else 0f

                                phaseL += 2.0 * PI * (98.0 * pitch) / sampleRate
                                val warmGlow = fastSin(phaseL) * 0.35f

                                left = fireRoar + pop + warmGlow
                                right = fireRoar + pop * 0.8f + warmGlow
                            }
                        }

                        // Smooth fade envelope so starting, stopping and switching
                        // tracks ramps the gain instead of cutting the waveform.
                        fadeCurrent += (fadeTarget - fadeCurrent) * 0.0006f
                        val fadedGain = masterGain * fadeCurrent

                        // Master gain & soft limiter
                        val outL = softLimit(left * fadedGain)
                        val outR = softLimit(right * fadedGain)

                        shortBuffer[i * 2] = (outL * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                        shortBuffer[i * 2 + 1] = (outR * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    }

                    audioTrack?.write(shortBuffer, 0, chunkShorts)
                }
            }
            audioThread?.start()
        } catch (e: Exception) {
            _isPlaying.value = false
            isRunning = false
        }
    }

    fun pause() {
        val wasPlaying = _isPlaying.value
        _isPlaying.value = false
        if (!wasPlaying) {
            stopAudioResources()
            return
        }
        // Let the envelope fall to silence before the stream is torn down.
        val token = playToken
        fadeTarget = 0f
        Thread {
            try {
                Thread.sleep(240)
            } catch (e: InterruptedException) {
                return@Thread
            }
            if (token != playToken || _isPlaying.value) return@Thread
            stopAudioResources()
        }.apply { isDaemon = true }.start()
    }

    private fun stopAudioResources() {
        isRunning = false
        try {
            audioThread?.interrupt()
            audioThread = null
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
        } catch (e: Exception) {
            // Ignored
        }
    }

    private fun startTicker() {
        if (tickerRunning) return
        tickerRunning = true
        Thread {
            while (tickerRunning) {
                try {
                    Thread.sleep(1000)
                } catch (e: InterruptedException) {
                    // Keep ticking
                }
                if (!_isPlaying.value) continue
                _sessionSeconds.value = _sessionSeconds.value + 1
                val remaining = _sleepTimerSeconds.value
                if (remaining > 0) {
                    val next = remaining - 1
                    _sleepTimerSeconds.value = next
                    if (next <= 0) {
                        pause()
                    }
                }
            }
        }.apply {
            isDaemon = true
            name = "lampo-music-ticker"
        }.start()
    }

    fun release() {
        pause()
        if (activeInstance == this) {
            activeInstance = null
        }
    }

    fun playFocusChime() {
        Thread {
            try {
                val chimeSampleRate = 22050
                val durationSec = 2.5f
                val totalSamples = (chimeSampleRate * durationSec).toInt()
                val buffer = ShortArray(totalSamples * 2)

                val fundamental = 528.0
                val harmonic = 1056.0
                val tertiary = 1584.0

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / chimeSampleRate
                    val env1 = exp(-2.2 * t).toFloat()
                    val env2 = exp(-3.8 * t).toFloat()
                    val env3 = exp(-5.0 * t).toFloat()

                    val sample1 = sin(2.0 * PI * fundamental * t).toFloat() * env1 * 0.55f
                    val sample2 = sin(2.0 * PI * harmonic * t).toFloat() * env2 * 0.25f
                    val sample3 = sin(2.0 * PI * tertiary * t).toFloat() * env3 * 0.12f

                    val mixed = (sample1 + sample2 + sample3).coerceIn(-1f, 1f)
                    val pcm = (mixed * 28000f).toInt().coerceIn(-32767, 32767).toShort()

                    buffer[i * 2] = pcm
                    buffer[i * 2 + 1] = pcm
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(chimeSampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong() + 200)
                track.stop()
                track.release()
            } catch (e: Exception) {
                // Ignore sonification errors
            }
        }.start()
    }
}
