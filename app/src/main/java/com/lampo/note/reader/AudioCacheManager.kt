/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.reader

import android.content.Context
import java.io.File
import java.security.MessageDigest

/**
 * Manages caching for synthesized voice audio segments to prevent redundant speech generation
 * during repeat reading and chapter navigation.
 */
class AudioCacheManager(private val context: Context) {

    private val cacheDir: File by lazy {
        File(context.cacheDir, "reader_voice_cache").apply {
            if (!exists()) mkdirs()
        }
    }

    /**
     * Generates a stable key for an audio segment.
     */
    fun getCacheKey(text: String, voiceId: String, styleId: String, speechRate: Float): String {
        return computeKey(text, voiceId, styleId, speechRate)
    }

    /**
     * Retrieves cached audio file if it exists.
     */
    fun getCachedFile(key: String): File? {
        val file = File(cacheDir, "$key.wav")
        return if (file.exists() && file.length() > 0) file else null
    }

    /**
     * Prepares a target file for caching synthesized audio.
     */
    fun createCacheTarget(key: String): File {
        return File(cacheDir, "$key.wav")
    }

    /**
     * Total size of cached voice files in bytes.
     */
    fun getCacheSizeBytes(): Long {
        return try {
            cacheDir.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Formats cache size in KB / MB.
     */
    fun getFormattedCacheSize(): String {
        val bytes = getCacheSizeBytes()
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
        }
    }

    /**
     * Clears all cached speech audio files.
     */
    fun clearCache(): Boolean {
        return try {
            cacheDir.listFiles()?.forEach { it.delete() }
            true
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        fun computeKey(text: String, voiceId: String, styleId: String, speechRate: Float): String {
            val input = "$text|$voiceId|$styleId|$speechRate"
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(input.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
