/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.book

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Stickers the user makes themselves: a typed emoji or phrase, a photo from the
 * gallery, or a quick hand drawing. The definition carries either a glyph (text)
 * or an imagePath pointing at a PNG saved in app storage.
 */
object CustomStickerStore {

    const val CATEGORY = "Mine"

    private const val PREFS = "lampo_custom_stickers"
    private const val KEY = "definitions"

    private val _stickers = MutableStateFlow<List<StickerDefinition>>(emptyList())
    val stickers: StateFlow<List<StickerDefinition>> = _stickers.asStateFlow()

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        _stickers.value = load(appContext!!)
    }

    fun current(): List<StickerDefinition> = _stickers.value

    private fun dir(context: Context): File {
        val d = File(context.filesDir, "custom_stickers")
        if (!d.exists()) d.mkdirs()
        return d
    }

    private fun load(context: Context): List<StickerDefinition> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                StickerDefinition(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    category = CATEGORY,
                    glyph = o.optString("glyph", "✨"),
                    description = o.optString("description", ""),
                    imagePath = o.optString("imagePath").takeIf { it.isNotBlank() },
                    isCustom = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persist(context: Context, list: List<StickerDefinition>) {
        val array = JSONArray()
        list.forEach { def ->
            array.put(
                JSONObject().apply {
                    put("id", def.id)
                    put("name", def.name)
                    put("glyph", def.glyph)
                    put("description", def.description)
                    put("imagePath", def.imagePath ?: "")
                }
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
        _stickers.value = list
    }

    fun addText(context: Context, text: String, name: String = text): StickerDefinition? {
        val glyph = text.trim()
        if (glyph.isEmpty()) return null
        val def = StickerDefinition(
            id = "custom_" + UUID.randomUUID().toString(),
            name = name.ifBlank { glyph }.take(24),
            category = CATEGORY,
            glyph = glyph,
            description = "Your sticker",
            isCustom = true
        )
        persist(context, _stickers.value + def)
        return def
    }

    fun addImage(context: Context, uri: Uri, name: String = "My photo"): StickerDefinition? {
        val target = File(dir(context), "sticker_${System.currentTimeMillis()}.png")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            val def = StickerDefinition(
                id = "custom_" + UUID.randomUUID().toString(),
                name = name,
                category = CATEGORY,
                glyph = "🖼️",
                description = "Your photo sticker",
                imagePath = target.absolutePath,
                isCustom = true
            )
            persist(context, _stickers.value + def)
            def
        } catch (_: Exception) {
            null
        }
    }

    fun addBitmap(context: Context, bitmap: android.graphics.Bitmap, name: String = "My drawing"): StickerDefinition? {
        val target = File(dir(context), "drawing_${System.currentTimeMillis()}.png")
        return try {
            target.outputStream().use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            }
            val def = StickerDefinition(
                id = "custom_" + UUID.randomUUID().toString(),
                name = name,
                category = CATEGORY,
                glyph = "✏️",
                description = "Your drawing",
                imagePath = target.absolutePath,
                isCustom = true
            )
            persist(context, _stickers.value + def)
            def
        } catch (_: Exception) {
            null
        }
    }

    fun remove(context: Context, id: String) {
        val def = _stickers.value.find { it.id == id }
        def?.imagePath?.let { path -> runCatching { File(path).delete() } }
        persist(context, _stickers.value.filterNot { it.id == id })
    }
}
