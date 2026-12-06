package com.example.data.db

import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Removes generated sample notes only when the local store can prove the app made
 * them. Legacy builds recorded no provenance, so an upgraded install deletes
 * nothing by content: a note the user copied or imported can equal a demo note
 * character for character and must survive.
 */
internal object LegacySeedCleanup {
    private const val MARKER = "legacy_seed_cleanup_v1"
    private const val PROVENANCE = "seed_note_ids"
    private val originals = listOf(
        "The Deep Ocean of Stars" to "Look up at the midnight celestial expanse and gaze down into the abyssal ocean trenches. They are twins: infinite, silent, and glowing with bioluminescent wonder.\n\nHere in this space notebook, time slows down. The weight of the hurried world dissolves into calming waves and starlight drones. \n\nWhenever you need clarity, pause and listen to the ambient lo-fi tracks. Let the cosmic muse suggest your next line, or simply journal whatever whispers from the deep.\n\n\"The cosmos is within us. We are made of star-stuff. We are a way for the cosmos to know itself.\" — Carl Sagan",
        "Cosmic Vision & Ideas" to "1. A journal that breathes with the user through gentle starlight animations.\n2. Binaural theta waves paired with resonant ocean tides to induce calm focus.\n3. A reader mode that paces words gently, letting the soul absorb each paragraph.\n4. Secure private locks for dreams and midnight reflections.",
        "Companion Demo" to "المصباح على المكتب يومض حين يأتي المد. أحتفظ بقائمة أشياء أريد إنهاءها قبل الشتاء، والمصباح أولها.",
        "Companion Demo" to "The lamp on the desk flickers when the tide comes in. I keep a list of things I want to finish before winter, and the lamp is the first of them.",
        "Video Demo" to "رجل يمشي ٣ خطوات ثم يقفز مرتين",
        "Video Demo" to "The robot waves, then dances 3 times"
    )
    fun run(db: SupportSQLiteDatabase) {
        if (hasRun(db)) return
        db.beginTransaction()
        try {
            val proven = provenSeeds(db)
            val removed = mutableListOf<Long>()
            var kept = 0
            for ((id, title) in proven) {
                db.query("SELECT content FROM notes WHERE id = ?", arrayOf(id)).use { rows ->
                    if (rows.moveToFirst()) {
                        val body = rows.getString(0)
                        val unchanged = originals.any { it.first == title && it.second == body }
                        if (unchanged) {
                            db.execSQL("DELETE FROM notes WHERE id = ? AND content = ?", arrayOf(id, body))
                            removed.add(id)
                        } else {
                            kept++
                        }
                    }
                }
            }
            val mechanism = if (proven.isEmpty()) "provenance-absent" else "provenance"
            val report = "removed=" + removed.size + ":" + removed + "; kept=" + kept + "; mechanism=" + mechanism
            db.execSQL(
                "INSERT OR REPLACE INTO app_settings (`key`, value, updatedAt) VALUES (?, ?, ?)",
                arrayOf(MARKER, report, System.currentTimeMillis())
            )
            Log.i("LegacySeedCleanup", report)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun hasRun(db: SupportSQLiteDatabase): Boolean =
        db.query("SELECT 1 FROM app_settings WHERE `key` = ?", arrayOf(MARKER)).use { it.moveToFirst() }

    /** Rows the app itself recorded as generated, written as "id|title" lines. */
    private fun provenSeeds(db: SupportSQLiteDatabase): List<Pair<Long, String>> {
        val raw = db.query("SELECT value FROM app_settings WHERE `key` = ?", arrayOf(PROVENANCE)).use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val cut = line.indexOf('|')
            if (cut <= 0) null else line.substring(0, cut).toLongOrNull()?.let { it to line.substring(cut + 1) }
        }.toList()
    }
}
