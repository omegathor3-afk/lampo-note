package com.example.data.db

import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase

/** Removes only unchanged legacy samples. Never runs a broad title-only delete. */
internal object LegacySeedCleanup {
    private val originals = listOf(
        "The Deep Ocean of Stars" to "Look up at the midnight celestial expanse and gaze down into the abyssal ocean trenches. They are twins: infinite, silent, and glowing with bioluminescent wonder.\n\nHere in this space notebook, time slows down. The weight of the hurried world dissolves into calming waves and starlight drones. \n\nWhenever you need clarity, pause and listen to the ambient lo-fi tracks. Let the cosmic muse suggest your next line, or simply journal whatever whispers from the deep.\n\n\"The cosmos is within us. We are made of star-stuff. We are a way for the cosmos to know itself.\" — Carl Sagan",
        "Cosmic Vision & Ideas" to "1. A journal that breathes with the user through gentle starlight animations.\n2. Binaural theta waves paired with resonant ocean tides to induce calm focus.\n3. A reader mode that paces words gently, letting the soul absorb each paragraph.\n4. Secure private locks for dreams and midnight reflections.",
        "Companion Demo" to "المصباح على المكتب يومض حين يأتي المد. أحتفظ بقائمة أشياء أريد إنهاءها قبل الشتاء، والمصباح أولها.",
        "Companion Demo" to "The lamp on the desk flickers when the tide comes in. I keep a list of things I want to finish before winter, and the lamp is the first of them.",
        "Video Demo" to "رجل يمشي ٣ خطوات ثم يقفز مرتين",
        "Video Demo" to "The robot waves, then dances 3 times"
    )
    fun run(db: SupportSQLiteDatabase) {
        val marker = "legacy_seed_cleanup_v1"
        db.query("SELECT value FROM app_settings WHERE `key` = ?", arrayOf(marker)).use {
            if (it.moveToFirst()) return
        }
        db.beginTransaction()
        try {
            val removed = mutableListOf<String>()
            val kept = mutableListOf<String>()
            for (title in originals.map { it.first }.distinct()) {
                db.query("SELECT id, content, stickersJson, pageAppearanceJson, chaptersJson, writingMetadataJson FROM notes WHERE title = ?", arrayOf(title)).use { rows ->
                    while (rows.moveToNext()) {
                        val id = rows.getLong(0)
                        val body = rows.getString(1)
                        val exact = originals.any { it.first == title && it.second == body }
                        val annotated = db.query("SELECT 1 FROM highlights WHERE noteId = ? LIMIT 1", arrayOf(id)).use { it.moveToFirst() }
                        val stickers = rows.getString(2)
                        val originalSticker = title == "Video Demo" && stickers == """[{"id":"seed-teddy-1","stickerId":"cute_teddy","category":"Cute","xPercent":0.5,"yPercent":0.62,"scale":1.2,"rotation":0.0,"zIndex":0,"hasWhiteOutline":true,"outlineThickness":2.5,"hasShadow":true,"opacity":1.0}]"""
                        val decorated = (stickers != "[]" && !originalSticker) || rows.getString(3) != "{}" || rows.getString(4) != "[]" || rows.getString(5) != "{}"
                        if (exact && !annotated && !decorated) {
                            db.execSQL("DELETE FROM notes WHERE id = ? AND title = ? AND content = ?", arrayOf(id, title, body))
                            removed.add(title)
                        } else kept.add(title)
                    }
                }
            }
            val report = "removed=${removed.size}:$removed; kept=${kept.size}:$kept"
            db.execSQL("INSERT OR REPLACE INTO app_settings (`key`, value, updatedAt) VALUES (?, ?, ?)", arrayOf(marker, report, System.currentTimeMillis()))
            Log.i("LegacySeedCleanup", report)
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
}
