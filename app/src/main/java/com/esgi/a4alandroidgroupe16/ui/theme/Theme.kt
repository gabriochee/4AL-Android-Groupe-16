package com.esgi.a4alandroidgroupe16.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = Ink,
    onPrimaryContainer = Color.White,
    inversePrimary = LightPanel,
    secondary = Ink,
    onSecondary = Color.White,
    secondaryContainer = LightPanel,
    onSecondaryContainer = Ink,
    tertiary = LightMutedText,
    onTertiary = Color.White,
    tertiaryContainer = LightPanel,
    onTertiaryContainer = Ink,
    background = Color.White,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = LightPanel,
    onSurfaceVariant = LightMutedText,
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    outline = Color(0xFF808080),
    outlineVariant = LightBorder,
    surfaceBright = Color.White,
    surfaceDim = LightBorder,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightCard,
    surfaceContainer = LightPanel,
    surfaceContainerHigh = LightPanel,
    surfaceContainerHighest = LightBorder
)

private val DarkColors = darkColorScheme(
    primary = LightPanel,
    onPrimary = Ink,
    primaryContainer = NightHighlight,
    onPrimaryContainer = Color.White,
    inversePrimary = Ink,
    secondary = LightPanel,
    onSecondary = Ink,
    secondaryContainer = NightPanel,
    onSecondaryContainer = LightPanel,
    tertiary = NightMutedText,
    onTertiary = Ink,
    tertiaryContainer = NightHighlight,
    onTertiaryContainer = LightPanel,
    background = NightBackground,
    onBackground = LightPanel,
    surface = NightBackground,
    onSurface = LightPanel,
    surfaceVariant = NightHighlight,
    onSurfaceVariant = NightMutedText,
    inverseSurface = LightPanel,
    inverseOnSurface = Ink,
    outline = Color(0xFF999999),
    outlineVariant = NightBorder,
    surfaceBright = NightHighlight,
    surfaceDim = NightBackground,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightPanel,
    surfaceContainerHigh = NightHighlight,
    surfaceContainerHighest = NightBorder
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
