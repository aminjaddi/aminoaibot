package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GamingColorScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF381005),
    onPrimaryContainer = NeonFire,
    secondary = NeonCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003840),
    onSecondaryContainer = NeonCyan,
    tertiary = NeonGreen,
    onTertiary = Color.Black,
    background = GamingBackground,
    onBackground = TextWhite,
    surface = GamingSurface,
    onSurface = TextWhite,
    surfaceVariant = GamingCardBg,
    onSurfaceVariant = TextMuted,
    outline = GamingCardBorder,
    error = NeonRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GamingColorScheme,
        typography = Typography,
        content = content
    )
}
