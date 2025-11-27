package com.example.nutriapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = LavenderPrimary,
    onPrimary = Color.White,
    primaryContainer = LavenderDark,
    onPrimaryContainer = Color.White,
    secondary = LavenderLight,
    onSecondary = LavenderTextPrimary,
    background = LavenderBackground,
    onBackground = LavenderTextPrimary,
    surface = LavenderSurface,
    onSurface = LavenderTextPrimary,
    error = ErrorRed,
    onError = Color.White,
    outline = LavenderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = LavenderDark,
    onPrimary = Color.White,
    secondary = LavenderPrimary,
    onSecondary = Color.White,
    background = Color(0xFF2A1C3D),
    onBackground = Color(0xFFF4E7FF),
    surface = Color(0xFF3A2854),
    onSurface = Color(0xFFF4E7FF),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun NutriAppTheme(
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
