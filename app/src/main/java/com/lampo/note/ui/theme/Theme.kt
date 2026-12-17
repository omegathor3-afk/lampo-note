/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppTheme = staticCompositionLocalOf { AppTheme.COSMIC_OCEAN }

private fun createColorSchemeForTheme(theme: AppTheme) = if (theme.isLight) {
    lightColorScheme(
        primary = theme.primaryColor,
        onPrimary = Color.White,
        primaryContainer = theme.cardColor,
        onPrimaryContainer = theme.primaryColor,
        secondary = theme.secondaryColor,
        onSecondary = Color.White,
        secondaryContainer = theme.surfaceColor,
        onSecondaryContainer = theme.accentColor,
        tertiary = theme.accentColor,
        onTertiary = Color.White,
        background = theme.backgroundColor,
        onBackground = theme.textPrimaryColor,
        surface = theme.surfaceColor,
        onSurface = theme.textPrimaryColor,
        surfaceVariant = theme.cardColor,
        onSurfaceVariant = theme.textMutedColor,
        outline = theme.cardBorderColor,
        error = DeepCoral,
        onError = Color.White
    )
} else {
    darkColorScheme(
        primary = theme.primaryColor,
        onPrimary = theme.backgroundColor,
        primaryContainer = theme.cardColor,
        onPrimaryContainer = theme.primaryColor,
        secondary = theme.secondaryColor,
        onSecondary = StarWhite,
        secondaryContainer = theme.surfaceColor,
        onSecondaryContainer = theme.accentColor,
        tertiary = theme.accentColor,
        onTertiary = theme.backgroundColor,
        background = theme.backgroundColor,
        onBackground = theme.textPrimaryColor,
        surface = theme.surfaceColor,
        onSurface = theme.textPrimaryColor,
        surfaceVariant = theme.cardColor,
        onSurfaceVariant = theme.textMutedColor,
        outline = theme.cardBorderColor,
        error = DeepCoral,
        onError = theme.backgroundColor
    )
}

private val HighContrastSpaceColorScheme = darkColorScheme(
    primary = HighContrastCyan,
    onPrimary = HighContrastBg,
    primaryContainer = HighContrastSurface,
    onPrimaryContainer = HighContrastCyan,
    secondary = SolarGold,
    onSecondary = HighContrastBg,
    tertiary = StarlightAzure,
    onTertiary = HighContrastBg,
    background = HighContrastBg,
    onBackground = HighContrastText,
    surface = HighContrastSurface,
    onSurface = HighContrastText,
    surfaceVariant = Color(0xFF161B2E),
    onSurfaceVariant = Color(0xFFD8E2FF),
    outline = HighContrastCyan,
    error = DeepCoral,
    onError = HighContrastBg
)

@Composable
fun SpaceOceanTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val activeTheme by ThemeManager.currentTheme.collectAsState()

    val colorScheme = if (highContrast) {
        HighContrastSpaceColorScheme
    } else {
        createColorSchemeForTheme(activeTheme)
    }

    CompositionLocalProvider(LocalAppTheme provides activeTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

