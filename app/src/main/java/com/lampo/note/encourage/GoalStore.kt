/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The user's daily word goal.
 *
 * The goal used to be the literal 300 in two places in WritingPulseCard. It is a
 * stored setting now so the lamp can ask for it once, on the first run, and so the
 * encouragement triggers have a real number to fire against.
 *
 * Kept dependency free and readable at startup, the same way MusicLibraryStore is.
 */
object GoalStore {

    private const val PREFS_NAME = "lampo_goal"
    private const val KEY_GOAL = "daily_word_goal"
    private const val KEY_ASKED = "goal_asked"

    const val DEFAULT_GOAL = 300
    val CHOICES = listOf(100, 300, 500)

    private var prefs: SharedPreferences? = null
    private val _goal = MutableStateFlow(DEFAULT_GOAL)
    val goal: StateFlow<Int> = _goal.asStateFlow()
    private val _asked = MutableStateFlow(false)
    val asked: StateFlow<Boolean> = _asked.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        _goal.value = p.getInt(KEY_GOAL, DEFAULT_GOAL).coerceIn(1, 100_000)
        _asked.value = p.getBoolean(KEY_ASKED, false)
    }

    fun current(): Int = _goal.value

    fun set(value: Int) {
        val v = value.coerceIn(1, 100_000)
        _goal.value = v
        prefs?.edit()?.putInt(KEY_GOAL, v)?.putBoolean(KEY_ASKED, true)?.apply()
        _asked.value = true
    }

    /** Called when the first-run ask is dismissed without a choice, so it is not asked again. */
    fun markAsked() {
        prefs?.edit()?.putBoolean(KEY_ASKED, true)?.apply()
        _asked.value = true
    }
}
