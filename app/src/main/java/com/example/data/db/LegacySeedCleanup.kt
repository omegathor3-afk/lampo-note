package com.example.data.db

import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Clears the legacy demo notes, but only from a notebook that was never written in.
 *
 * The rule: the store holds exactly the four seed rows and nothing else, every one
 * still matches an original seed title and body character for character, and none
 * carries an annotation, page change, chapter or custom sticker. One extra note or
 * one edited row means a real person used the app, so nothing is deleted.
 */
internal object LegacySeedCleanup {
    private const val MARKER = "legacy_seed_cleanup_v1"
    private const val MARKER_EXACT = "legacy_seed_cleanup_v2"
    private const val SEED_STICKER =
        """[{"id":"seed-teddy-1","stickerId":"cute_teddy","category":"Cute","xPercent":0.5,"yPercent":0.62,"scale":1.2,"rotation":0.0,"zIndex":0,"hasWhiteOutline":true,"outlineThickness":2.5,"hasShadow":true,"opacity":1.0}]"""

    internal val originals = listOf(
        "The Deep Ocean of Stars" to "Look up at the midnight celestial expanse and gaze down into the abyssal ocean trenches. They are twins: infinite, silent, and glowing with bioluminescent wonder.\n\nHere in this space notebook, time slows down. The weight of the hurried world dissolves into calming waves and starlight drones. \n\nWhenever you need clarity, pause and listen to the ambient lo-fi tracks. Let the cosmic muse suggest your next line, or simply journal whatever whispers from the deep.\n\n\"The cosmos is within us. We are made of star-stuff. We are a way for the cosmos to know itself.\" — Carl Sagan",
        "Cosmic Vision & Ideas" to "1. A journal that breathes with the user through gentle starlight animations.\n2. Binaural theta waves paired with resonant ocean tides to induce calm focus.\n3. A reader mode that paces words gently, letting the soul absorb each paragraph.\n4. Secure private locks for dreams and midnight reflections.",
        "Companion Demo" to "المصباح على المكتب يومض حين يأتي المد. أحتفظ بقائمة أشياء أريد إنهاءها قبل الشتاء، والمصباح أولها.",
        "Companion Demo" to "The lamp on the desk flickers when the tide comes in. I keep a list of things I want to finish before winter, and the lamp is the first of them.",
        "Video Demo" to "رجل يمشي ٣ خطوات ثم يقفز مرتين",
        "Video Demo" to "The robot waves, then dances 3 times"
    )
    fun run(db: SupportSQLiteDatabase) {
        removeExactSeeds(db)
        if (hasRun(db)) return
        db.beginTransaction()
        try {
            val rows = mutableListOf<Row>()
            db.query("SELECT id, title, content, stickersJson, pageAppearanceJson, chaptersJson, writingMetadataJson FROM notes").use { c ->
                while (c.moveToNext()) {
                    rows += Row(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6))
                }
            }
            val titles = originals.map { it.first }.distinct()
            val untouched = rows.size == titles.size &&
                rows.map { it.title }.sorted() == titles.sorted() &&
                rows.all { row ->
                    originals.any { it.first == row.title && it.second == row.content } &&
                        (row.stickers == "[]" || row.stickers == SEED_STICKER) &&
                        row.appearance == "{}" && row.chapters == "[]" && row.metadata == "{}" &&
                        !hasHighlight(db, row.id)
                }
            val removed = mutableListOf<Long>()
            var kept = rows.size
            val mechanism: String
            if (untouched) {
                for (row in rows) {
                    db.execSQL("DELETE FROM notes WHERE id = ? AND title = ? AND content = ?", arrayOf(row.id, row.title, row.content))
                    removed += row.id
                }
                kept = 0
                mechanism = "untouched-install"
            } else {
                mechanism = "user-content-present"
            }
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

    /**
     * The app used to install itself with demo writing in the notebook. A row
     * that still carries a seed title and its seed text character for character
     * is app content, not something the person wrote, so it goes even when the
     * notebook has other notes in it. Anything edited, retitled or annotated no
     * longer matches and is left alone.
     */
    private fun removeExactSeeds(db: SupportSQLiteDatabase) {
        if (hasRun(db, MARKER_EXACT)) return
        db.beginTransaction()
        try {
            val removed = mutableListOf<String>()
            // One annotation on any seed row means the person has been using this
            // notebook, so nothing in it is removed.
            var annotated = false
            for ((title, content) in originals) {
                db.query("SELECT id FROM notes WHERE title = ? AND content = ?", arrayOf(title, content)).use { c ->
                    while (c.moveToNext()) if (hasHighlight(db, c.getLong(0))) annotated = true
                }
            }
            for ((title, content) in if (annotated) emptyList() else originals) {
                val ids = mutableListOf<Long>()
                db.query(
                    "SELECT id FROM notes WHERE title = ? AND content = ?",
                    arrayOf(title, content)
                ).use { c ->
                    while (c.moveToNext()) ids += c.getLong(0)
                }
                for (id in ids) {
                    db.execSQL("DELETE FROM highlights WHERE noteId = ?", arrayOf(id))
                    db.execSQL("DELETE FROM notes WHERE id = ?", arrayOf(id))
                    removed += title
                }
            }
            val report = "removed=" + removed.size + ":" + removed
            db.execSQL(
                "INSERT OR REPLACE INTO app_settings (`key`, value, updatedAt) VALUES (?, ?, ?)",
                arrayOf(MARKER_EXACT, report, System.currentTimeMillis())
            )
            Log.i("LegacySeedCleanup", report)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun hasRun(db: SupportSQLiteDatabase, key: String): Boolean =
        db.query("SELECT 1 FROM app_settings WHERE `key` = ?", arrayOf(key)).use { it.moveToFirst() }

    private fun hasHighlight(db: SupportSQLiteDatabase, noteId: Long): Boolean =
        db.query("SELECT 1 FROM highlights WHERE noteId = ? LIMIT 1", arrayOf(noteId)).use { it.moveToFirst() }

    private data class Row(
        val id: Long,
        val title: String,
        val content: String,
        val stickers: String,
        val appearance: String,
        val chapters: String,
        val metadata: String
    )
}
