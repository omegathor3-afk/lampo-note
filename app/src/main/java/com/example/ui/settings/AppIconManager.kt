package com.example.ui.settings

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
 */
object AppIconManager {

    const val DEFAULT = "default"
    const val MOON = "moon"
    const val WAVE = "wave"
    const val STAR = "star"

    val variants = listOf(DEFAULT, MOON, WAVE, STAR)

    private const val PREFS = "lampo_icon_prefs"
    private const val KEY = "variant"

    private val aliasShortNames = mapOf(
        DEFAULT to "IconDefault",
        MOON to "IconMoon",
        WAVE to "IconWave",
        STAR to "IconStar"
    )

    fun current(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT) ?: DEFAULT

    /**
     * Applies [variant]. Resolution of the alias component name is done at
     * runtime because the manifest package and the application id differ, and
     * the merged name is the one the package manager knows.
     */
    fun apply(context: Context, variant: String) {
        val pm = context.packageManager
        val wanted = aliasShortNames[variant]
        for ((_, short) in aliasShortNames) {
            val component = resolve(context, short) ?: continue
            val state = if (short == wanted) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, variant).commit()
    }

    private fun resolve(context: Context, short: String): ComponentName? {
        val candidates = listOf(
            ComponentName(context.packageName, context.packageName + "." + short),
            ComponentName(context.packageName, "com.example." + short)
        )
        for (candidate in candidates) {
            val known = runCatching { context.packageManager.getActivityInfo(candidate, 0) }.isSuccess
            if (known) return candidate
        }
        return null
    }
}
