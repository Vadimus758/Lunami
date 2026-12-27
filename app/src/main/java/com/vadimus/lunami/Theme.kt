package com.vadimus.lunami

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Void: Color @Composable get() = MaterialTheme.colorScheme.background
val Panel: Color @Composable get() = MaterialTheme.colorScheme.surface
val Raised: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val VioletColor: Color @Composable get() = MaterialTheme.colorScheme.primary
val Lilac: Color @Composable get() = MaterialTheme.colorScheme.secondary

@Composable
fun LunamiTheme(
    content: @Composable () -> Unit
) {
    val preset = ThemeManager.currentTheme

    val colorScheme = darkColorScheme(
        primary = preset.accent,
        onPrimary = Color.White,
        secondary = preset.accentLight,
        onSecondary = Color.White,
        background = preset.background,
        onBackground = Color(0xFFF5F1FF),
        surface = preset.panel,
        onSurface = Color(0xFFF5F1FF),
        surfaceVariant = preset.raised,
        onSurfaceVariant = Color(0xFFCFC7E6),
        outline = preset.accent.copy(alpha = 0.3f)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}