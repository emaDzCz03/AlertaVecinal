package com.example.alertavecinal.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tonos de superficie y acentos en azul grisáceo para evitar el tono lavanda por defecto de Material 3
private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BluePrimary,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6F0),
    onSecondaryContainer = BluePrimary,
    tertiary = SlateSecondary,
    tertiaryContainer = Color(0xFFE3E9F0),
    onTertiaryContainer = OnSurfaceLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Color(0xFFE6ECF3),
    onSurfaceVariant = SlateSecondary,
    surfaceTint = BluePrimary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F6FA),
    surfaceContainer = Color(0xFFEEF2F7),
    surfaceContainerHigh = Color(0xFFE8EDF4),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = OutlineLight,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = Color(0xFF003258),
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = BluePrimaryDark,
    secondary = SlateSecondaryDark,
    onSecondary = Color(0xFF1F2A36),
    secondaryContainer = Color(0xFF2B3A4A),
    onSecondaryContainer = BluePrimaryDark,
    tertiary = SlateSecondaryDark,
    tertiaryContainer = Color(0xFF2A333D),
    onTertiaryContainer = OnSurfaceDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = Color(0xFF2A343E),
    onSurfaceVariant = SlateSecondaryDark,
    surfaceTint = BluePrimaryDark,
    surfaceContainerLowest = Color(0xFF0E1216),
    surfaceContainerLow = Color(0xFF1A2026),
    surfaceContainer = Color(0xFF1E262E),
    surfaceContainerHigh = Color(0xFF232C35),
    surfaceContainerHighest = Color(0xFF2A343E),
    outline = OutlineDark,
    error = ErrorRedDark
)

// Se usa siempre la paleta de marca; el parámetro se conserva por compatibilidad con AppRoot
@Composable
fun AlertavecinalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
