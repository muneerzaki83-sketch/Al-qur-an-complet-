package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = GoldSecondary,
    onSecondary = GoldOnSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldOnContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    background = ParchmentBackground,
    onBackground = ParchmentOnBackground,
    surface = ParchmentSurface,
    onSurface = ParchmentOnBackground,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = ParchmentOnSurfaceVariant,
    surfaceContainerLow = ParchmentSurfaceElevated,
    surfaceContainer = ParchmentSurfaceVariant,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldOnContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkGoldOnSecondary,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkGoldOnContainer,
    tertiary = TealTertiary,
    onTertiary = DarkMidnightOnBackground,
    background = DarkMidnightBackground,
    onBackground = DarkMidnightOnBackground,
    surface = DarkMidnightSurface,
    onSurface = DarkMidnightOnBackground,
    surfaceVariant = DarkMidnightSurfaceVariant,
    onSurfaceVariant = DarkMidnightOnSurfaceVariant,
    surfaceContainerLow = DarkMidnightSurfaceElevated,
    surfaceContainer = DarkMidnightSurfaceVariant,
    outline = DarkMidnightOutline,
    outlineVariant = DarkMidnightOutline
)

@Composable
fun AlQuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
