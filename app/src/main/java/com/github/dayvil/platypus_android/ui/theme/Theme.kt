package com.github.dayvil.platypus_android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

// Mirrors Views/AppTheme.swift. Do not use dynamic colors: contrast is intentional.
private val HighContrastColors = darkColorScheme(
    primary = Color.Yellow, onPrimary = Color.Black,
    primaryContainer = Color.Yellow, onPrimaryContainer = Color.Black,
    secondary = Color.Yellow, onSecondary = Color.Black,
    secondaryContainer = Color(0xFF333333), onSecondaryContainer = Color.Yellow,
    tertiary = Color.Yellow, onTertiary = Color.Black,
    background = Color.Black, onBackground = Color.Yellow,
    surface = Color.Black, onSurface = Color.Yellow,
    surfaceVariant = Color(0xFF1C1C1E), onSurfaceVariant = Color.White,
    surfaceDim = Color.Black, surfaceBright = Color(0xFF333333),
    surfaceContainerLowest = Color.Black, surfaceContainerLow = Color.Black,
    surfaceContainer = Color.Black, surfaceContainerHigh = Color.Black,
    surfaceContainerHighest = Color(0xFF1C1C1E),
    surfaceTint = Color.Black,
    outline = Color.Yellow, outlineVariant = Color.White,
    error = Color(0xFFFF8C8C), onError = Color.Black,
    errorContainer = Color.Black, onErrorContainer = Color(0xFFFF8C8C),
)

// Larger defaults still use sp, preserving the user's accessibility font scaling.
private val HighContrastTypography = Typography().let { defaults ->
    defaults.copy(
        bodyLarge = defaults.bodyLarge.copy(fontSize = 21.sp, lineHeight = 29.sp),
        bodyMedium = defaults.bodyMedium.copy(fontSize = 21.sp, lineHeight = 29.sp),
        bodySmall = defaults.bodySmall.copy(fontSize = 18.sp, lineHeight = 25.sp),
        labelLarge = defaults.labelLarge.copy(fontSize = 20.sp, lineHeight = 28.sp),
        titleLarge = defaults.titleLarge.copy(fontSize = 26.sp, lineHeight = 34.sp),
        headlineLarge = defaults.headlineLarge.copy(fontSize = 38.sp, lineHeight = 46.sp),
    )
}

@Composable
fun PlatypusTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = HighContrastColors, typography = HighContrastTypography, content = content)
}
