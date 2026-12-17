/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Launcher icon switching.
 *
 * Every icon, including the original one, is an activity-alias in the manifest.
 * Picking a variant enables that alias and disables the others, so exactly one
 * launcher entry exists and the home-screen icon is replaced rather than added.
 * The original artwork is always kept as the IconDefault alias.
 *
 * The manifest package and the application id differ, so an alias is addressed
 * by both candidate names and the one the package manager accepts is used. The
 * chosen alias is enabled *before* the old one is disabled: if that enable does
 * not take, the old icon is left alone rather than leaving the app with no
 * launcher entry at all.
 */
object AppIconManager {

    const val DEFAULT = "default"
    const val MOON = "moon"
    const val WAVE = "wave"
    const val STAR = "star"

    val variants = listOf(DEFAULT, MOON, WAVE, STAR)

    private const val PREFS = "lampo_icon_prefs"
    private const val KEY = "variant"

    private val aliasShortNames = linkedMapOf(
        DEFAULT to "IconDefault",
        MOON to "IconMoon",
        WAVE to "IconWave",
        STAR to "IconStar"
    )

    fun current(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT) ?: DEFAULT

    /** Applies [variant], or leaves the current icon alone if it cannot be applied. */
    fun apply(context: Context, variant: String) {
        val wanted = aliasShortNames[variant] ?: aliasShortNames.getValue(DEFAULT)
        val enabled = setState(context, wanted, PackageManager.COMPONENT_ENABLED_STATE_ENABLED) &&
            isEnabled(context, wanted)
        if (!enabled) {
            setState(context, aliasShortNames.getValue(DEFAULT), PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
            return
        }
        for (short in aliasShortNames.values) {
            if (short != wanted) {
                setState(context, short, PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, variant).commit()
    }

    /**
     * Sets one alias and reports whether the package manager took it. A name the
     * package does not know is rejected, which is how the right name is found
     * without asking the package manager about a component that is disabled.
     */
    private fun setState(context: Context, short: String, state: Int): Boolean {
        for (candidate in candidates(context, short)) {
            val applied = runCatching {
                context.packageManager.setComponentEnabledSetting(
                    candidate, state, PackageManager.DONT_KILL_APP
                )
            }.isSuccess
            if (applied) return true
        }
        return false
    }

    private fun isEnabled(context: Context, short: String): Boolean {
        for (candidate in candidates(context, short)) {
            val state = runCatching {
                context.packageManager.getComponentEnabledSetting(candidate)
            }.getOrNull() ?: continue
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true
        }
        return false
    }

    private fun candidates(context: Context, short: String): List<ComponentName> = listOf(
        ComponentName(context.packageName, context.packageName + "." + short),
        ComponentName(context.packageName, "com.lampo.note." + short)
    )
}
