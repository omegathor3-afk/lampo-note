/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.audio

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * A playlist the user created: a name plus an ordered list of ambient track names.
 * Track names are [AmbientTrack] enum names so the list survives app updates and locale changes.
 */
data class UserMusicPlaylist(
    val id: String,
    val name: String,
    val trackNames: List<String>
) {
    fun tracks(): List<AmbientTrack> = trackNames.mapNotNull { name ->
        runCatching { AmbientTrack.valueOf(name) }.getOrNull()
    }
}

/**
 * Small persisted store for the music section: liked tracks, user playlists,
 * last played track, volume and playback modes. SharedPreferences keeps it
 * dependency free and instant to read at startup.
 */
object MusicLibraryStore {

    private const val PREFS_NAME = "lampo_music_library"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_PLAYLISTS = "user_playlists"
    private const val KEY_LAST_TRACK = "last_track"
    private const val KEY_VOLUME = "volume"
    private const val KEY_SHUFFLE = "shuffle"
    private const val KEY_REPEAT = "repeat_mode"

    private var prefs: SharedPreferences? = null

    private val _playlistsFlow = MutableStateFlow<List<UserMusicPlaylist>>(emptyList())
    val playlistsFlow: StateFlow<List<UserMusicPlaylist>> = _playlistsFlow.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            _playlistsFlow.value = playlists()
        }
    }

    private fun p(): SharedPreferences? = prefs

    fun favorites(): Set<String> {
        val raw = p()?.getStringSet(KEY_FAVORITES, null) ?: return emptySet()
        return raw.toSet()
    }

    fun setFavorites(names: Set<String>) {
        p()?.edit()?.putStringSet(KEY_FAVORITES, names)?.apply()
    }

    fun playlists(): List<UserMusicPlaylist> {
        val raw = p()?.getString(KEY_PLAYLISTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val id = obj.optString("id")
                val name = obj.optString("name")
                if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
                val trackArray = obj.optJSONArray("tracks") ?: JSONArray()
                val names = (0 until trackArray.length()).map { trackArray.optString(it) }
                    .filter { it.isNotEmpty() }
                UserMusicPlaylist(id = id, name = name, trackNames = names)
            }
        }.getOrDefault(emptyList())
    }

    fun setPlaylists(playlists: List<UserMusicPlaylist>) {
        _playlistsFlow.value = playlists
        val array = JSONArray()
        playlists.forEach { playlist ->
            val obj = JSONObject()
            obj.put("id", playlist.id)
            obj.put("name", playlist.name)
            obj.put("tracks", JSONArray(playlist.trackNames))
            array.put(obj)
        }
        p()?.edit()?.putString(KEY_PLAYLISTS, array.toString())?.apply()
    }

    fun lastTrackName(): String? = p()?.getString(KEY_LAST_TRACK, null)

    fun setLastTrackName(name: String) {
        p()?.edit()?.putString(KEY_LAST_TRACK, name)?.apply()
    }

    fun volume(defaultValue: Float): Float = p()?.getFloat(KEY_VOLUME, defaultValue) ?: defaultValue

    fun setVolume(value: Float) {
        p()?.edit()?.putFloat(KEY_VOLUME, value)?.apply()
    }

    fun shuffle(defaultValue: Boolean): Boolean = p()?.getBoolean(KEY_SHUFFLE, defaultValue) ?: defaultValue

    fun setShuffle(value: Boolean) {
        p()?.edit()?.putBoolean(KEY_SHUFFLE, value)?.apply()
    }

    fun repeatMode(defaultValue: String): String = p()?.getString(KEY_REPEAT, defaultValue) ?: defaultValue

    fun setRepeatMode(value: String) {
        p()?.edit()?.putString(KEY_REPEAT, value)?.apply()
    }
}
