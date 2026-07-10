package com.example.weatherforecast.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0277BD),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3E5FC),
    onPrimaryContainer = Color(0xFF01579B),
    secondary = Color(0xFF00838F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2EBF2),
    onSecondaryContainer = Color(0xFF006064),
    background = Color(0xFFE3F2FD),
    onBackground = Color(0xFF102027),
    surface = Color(0xFFF5FBFF),
    onSurface = Color(0xFF102027),
    surfaceVariant = Color(0xFFDCEEF8),
    onSurfaceVariant = Color(0xFF455A64),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81D4FA),
    onPrimary = Color(0xFF01579B),
    primaryContainer = Color(0xFF0277BD),
    onPrimaryContainer = Color(0xFFB3E5FC),
    secondary = Color(0xFF4DD0E1),
    onSecondary = Color(0xFF006064),
    secondaryContainer = Color(0xFF00838F),
    onSecondaryContainer = Color(0xFFB2EBF2),
    background = Color(0xFF0D1B2A),
    onBackground = Color(0xFFE1F5FE),
    surface = Color(0xFF102A43),
    onSurface = Color(0xFFE1F5FE),
    surfaceVariant = Color(0xFF1B3A57),
    onSurfaceVariant = Color(0xFFB0BEC5),
)

@Composable
fun WeatherForecastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
