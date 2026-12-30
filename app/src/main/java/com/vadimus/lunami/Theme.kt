package com.vadimus.lunami

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

val Void: Color @Composable get() = MaterialTheme.colorScheme.background
val Panel: Color @Composable get() = MaterialTheme.colorScheme.surface
val Raised: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val VioletColor: Color @Composable get() = MaterialTheme.colorScheme.primary
val Lilac: Color @Composable get() = MaterialTheme.colorScheme.secondary

@Composable
fun LunamiTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val preset = ThemeManager.currentTheme
    val highContrast = SettingsPrefs.highContrast(context)
    val fontScale = (SettingsPrefs.fontScale(context).toIntOrNull() ?: 100) / 100f

    val effectivePreset = if (highContrast) {
        preset.copy(
            textPrimary = Color.White,
            textSecondary = Color(0xFFDDDDDD),
            border = preset.accent
        )
    } else preset

    val scheme = if (preset.isLight) {
        lightColorScheme(
            primary = effectivePreset.accent,
            onPrimary = Color.White,
            secondary = effectivePreset.accentLight,
            onSecondary = Color.White,
            background = effectivePreset.background,
            onBackground = effectivePreset.textPrimary,
            surface = effectivePreset.panel,
            onSurface = effectivePreset.textPrimary,
            surfaceVariant = effectivePreset.raised,
            onSurfaceVariant = effectivePreset.textSecondary,
            outline = effectivePreset.accent.copy(alpha = 0.3f)
        )
    } else {
        darkColorScheme(
            primary = effectivePreset.accent,
            onPrimary = Color.White,
            secondary = effectivePreset.accentLight,
            onSecondary = Color.White,
            background = effectivePreset.background,
            onBackground = effectivePreset.textPrimary,
            surface = effectivePreset.panel,
            onSurface = effectivePreset.textPrimary,
            surfaceVariant = effectivePreset.raised,
            onSurfaceVariant = effectivePreset.textSecondary,
            outline = effectivePreset.accent.copy(alpha = 0.3f)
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

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, fontScale = fontScale)
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}