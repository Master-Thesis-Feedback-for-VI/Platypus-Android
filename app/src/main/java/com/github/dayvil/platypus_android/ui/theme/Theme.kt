package com.github.dayvil.platypus_android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun PlatypusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) darkColorScheme(
        primary = Color(0xFF0A84FF), onPrimary = Color.White,
        background = Color.Black, onBackground = Color.White,
        surface = Color(0xFF1C1C1E), onSurface = Color.White,
        onSurfaceVariant = Color(0xFFAEAEB2), outlineVariant = Color(0xFF38383A),
    ) else lightColorScheme(
        primary = Color(0xFF007AFF), onPrimary = Color.White,
        background = Color(0xFFF2F2F7), onBackground = Color(0xFF1C1C1E),
        surface = Color.White, onSurface = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFF636366), outlineVariant = Color(0xFFD1D1D6),
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}
