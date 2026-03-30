package com.opentorah.thaibible.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    outline = md_theme_light_outline
)

private val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    outline = md_theme_dark_outline
)

private val SepiaColorScheme = lightColorScheme(
    primary = md_theme_sepia_primary,
    onPrimary = md_theme_sepia_onPrimary,
    primaryContainer = md_theme_sepia_primaryContainer,
    onPrimaryContainer = md_theme_sepia_onPrimaryContainer,
    secondary = md_theme_sepia_secondary,
    onSecondary = md_theme_sepia_onSecondary,
    secondaryContainer = md_theme_sepia_secondaryContainer,
    onSecondaryContainer = md_theme_sepia_onSecondaryContainer,
    surface = md_theme_sepia_surface,
    onSurface = md_theme_sepia_onSurface,
    surfaceVariant = md_theme_sepia_surfaceVariant,
    onSurfaceVariant = md_theme_sepia_onSurfaceVariant,
    surfaceContainer = md_theme_sepia_surfaceContainer,
    surfaceContainerHigh = md_theme_sepia_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_sepia_surfaceContainerHighest,
    surfaceContainerLow = md_theme_sepia_surfaceContainerLow,
    surfaceContainerLowest = md_theme_sepia_surfaceContainerLowest,
    background = md_theme_sepia_background,
    onBackground = md_theme_sepia_onBackground,
    tertiaryContainer = md_theme_sepia_tertiaryContainer,
    outline = md_theme_sepia_outline
)

@Composable
fun ThaiBlibleTheme(
    themeMode: ThemeMode = ThemeMode.NORMAL,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.SEPIA -> SepiaColorScheme
        ThemeMode.NORMAL -> if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
