package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BangladeshGreen,
    onPrimary = Color.White,
    secondary = BengalOrange,
    onSecondary = Color.White,
    background = CosmicDarkBackground,
    onBackground = Color.White,
    surface = CharcoalGrayCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF263238),
    onSurfaceVariant = Color.White,
    error = AlertDangerRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = BangladeshGreen,
    onPrimary = Color.White,
    secondary = BengalOrange,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = Color(0xFF121212),
    surface = SurfaceCardLight,
    onSurface = Color(0xFF121212),
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = Color(0xFF37474F),
    error = AlertDangerRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
