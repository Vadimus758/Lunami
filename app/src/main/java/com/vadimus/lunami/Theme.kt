package com.vadimus.lunami

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val Void: Color @Composable get() = MaterialTheme.colorScheme.background
val Panel: Color @Composable get() = MaterialTheme.colorScheme.surface
val Raised: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val VioletColor: Color @Composable get() = MaterialTheme.colorScheme.primary
val Lilac: Color @Composable get() = MaterialTheme.colorScheme.secondary

@Composable
fun LunamiTheme(content: @Composable () -> Unit) {
    val preset = ThemeManager.currentTheme
    val scheme = if (preset.isLight) {
        lightColorScheme(
            primary = preset.accent,
            onPrimary = Color.White,
            secondary = preset.accentLight,
            onSecondary = Color.White,
            background = preset.background,
            onBackground = preset.textPrimary,
            surface = preset.panel,
            onSurface = preset.textPrimary,
            surfaceVariant = preset.raised,
            onSurfaceVariant = preset.textSecondary,
            outline = preset.accent.copy(alpha = 0.3f)
        )
    } else {
        darkColorScheme(
            primary = preset.accent,
            onPrimary = Color.White,
            secondary = preset.accentLight,
            onSecondary = Color.White,
            background = preset.background,
            onBackground = preset.textPrimary,
            surface = preset.panel,
            onSurface = preset.textPrimary,
            surfaceVariant = preset.raised,
            onSurfaceVariant = preset.textSecondary,
            outline = preset.accent.copy(alpha = 0.3f)
        )
    }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            window.statusBarColor = preset.background.toArgb()
            window.navigationBarColor = preset.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = preset.isLight
                isAppearanceLightNavigationBars = preset.isLight
            }
        }
    }

    MaterialTheme(colorScheme = scheme, content = content)
}