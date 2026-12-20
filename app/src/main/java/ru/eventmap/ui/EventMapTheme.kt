package ru.eventmap.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EventColors = lightColorScheme(
    primary = Color(0xFF176B62),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7F1EA),
    onPrimaryContainer = Color(0xFF083B35),
    secondary = Color(0xFF55746E),
    tertiary = Color(0xFFB35D3D),
    background = Color(0xFFF7F8F6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9EFEC),
    onSurface = Color(0xFF1A2421),
)

@Composable
fun EventMapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EventColors,
        typography = Typography(),
        content = content,
    )
}
