package com.vadimus.lunami

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class ThemePreset(
    val id: String,
    val name: String,
    val title: String,
    val background: Color,
    val panel: Color,
    val raised: Color,
    val accent: Color,
    val accentLight: Color,
    val gradient: Brush,
    val textPrimary: Color = Color(0xFFF5F1FF),
    val textSecondary: Color = Color(0xFF9E95B8),
    val isLight: Boolean = false
)

object ThemeManager {
    private const val PREFS = "lunami_theme_prefs"
    private const val KEY_THEME_ID = "selected_theme_id"

    val presets: List<ThemePreset> = listOf(
        ThemePreset("violet", "violet", "Фиолетовая", Color(0xFF07030F), Color(0xFF120A24), Color(0xFF1C1035), Color(0xFF9B5CFF), Color(0xFFC9A6FF), Brush.verticalGradient(listOf(Color(0xFF1C1035), Color(0xFF07030F)))),
        ThemePreset("blue", "blue", "Синяя", Color(0xFF03070F), Color(0xFF0A1224), Color(0xFF101C35), Color(0xFF3B82F6), Color(0xFF93C5FD), Brush.verticalGradient(listOf(Color(0xFF101C35), Color(0xFF03070F)))),
        ThemePreset("cyan", "cyan", "Голубая", Color(0xFF030F0F), Color(0xFF0A1F24), Color(0xFF103035), Color(0xFF06B6D4), Color(0xFF67E8F9), Brush.verticalGradient(listOf(Color(0xFF103035), Color(0xFF030F0F)))),
        ThemePreset("green", "green", "Зелёная", Color(0xFF030F07), Color(0xFF0A1F12), Color(0xFF10301C), Color(0xFF22C55E), Color(0xFF86EFAC), Brush.verticalGradient(listOf(Color(0xFF10301C), Color(0xFF030F07)))),
        ThemePreset("yellow", "yellow", "Жёлтая", Color(0xFF0F0F03), Color(0xFF1F1F0A), Color(0xFF303010), Color(0xFFEAB308), Color(0xFFFDE047), Brush.verticalGradient(listOf(Color(0xFF303010), Color(0xFF0F0F03)))),
        ThemePreset("orange", "orange", "Оранжевая", Color(0xFF0F0703), Color(0xFF1F120A), Color(0xFF301C10), Color(0xFFF97316), Color(0xFFFDBA74), Brush.verticalGradient(listOf(Color(0xFF301C10), Color(0xFF0F0703)))),
        ThemePreset("red", "red", "Красная", Color(0xFF0F0303), Color(0xFF1F0A0A), Color(0xFF301010), Color(0xFFEF4444), Color(0xFFFCA5A5), Brush.verticalGradient(listOf(Color(0xFF301010), Color(0xFF0F0303)))),
        ThemePreset("pink", "pink", "Розовая", Color(0xFF0F030A), Color(0xFF1F0A15), Color(0xFF301020), Color(0xFFEC4899), Color(0xFFF9A8D4), Brush.verticalGradient(listOf(Color(0xFF301020), Color(0xFF0F030A)))),
        ThemePreset("mono", "mono", "Чёрно-белая", Color(0xFF070707), Color(0xFF121212), Color(0xFF1C1C1C), Color(0xFF9E9E9E), Color(0xFFE0E0E0), Brush.verticalGradient(listOf(Color(0xFF1C1C1C), Color(0xFF070707)))),
        ThemePreset("white", "white", "Белая", Color(0xFFF7F7FA), Color(0xFFFFFFFF), Color(0xFFECECF2), Color(0xFF1A1A1A), Color(0xFF555555), Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF0F0F5))), textPrimary = Color(0xFF111111), textSecondary = Color(0xFF6B6B6B), isLight = true)
    )

    var currentTheme: ThemePreset by mutableStateOf(presets.first())
        private set

    var fontScale: Float by mutableStateOf(1f)
        private set

    var highContrast: Boolean by mutableStateOf(false)
        private set

    var tickStyle: String by mutableStateOf("crescent")
        private set

    fun getSavedThemeId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME_ID, "violet") ?: "violet"
    }

    fun chatThemeFor(themeId: String): String = when (themeId) {
        "violet" -> "violet_night"
        "blue" -> "ocean"
        "cyan" -> "ocean"
        "green" -> "forest"
        "yellow" -> "amber"
        "orange" -> "sunset"
        "red" -> "ember"
        "pink" -> "rose"
        "mono" -> "mono"
        "white" -> "graphite"
        else -> "midnight"
    }

    fun applyTheme(context: Context, themeId: String) {
        val target = presets.firstOrNull { it.id == themeId } ?: presets.first()
        currentTheme = target
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, target.id)
            .apply()
        if (AppIconManager.isSyncWithTheme(context)) {
            AppIconManager.applyThemeIcon(context, target.id)
            SettingsPrefs.setDefaultChatTheme(context, chatThemeFor(target.id))
        }
    }

    fun init(context: Context) {
        val savedId = getSavedThemeId(context)
        currentTheme = presets.firstOrNull { it.id == savedId } ?: presets.first()
        fontScale = (SettingsPrefs.fontScale(context).toIntOrNull() ?: 100) / 100f
        highContrast = SettingsPrefs.highContrast(context)
        tickStyle = SettingsPrefs.getTickStyle(context)
    }

    fun setFontScale(context: Context, value: Float) {
        fontScale = value
        SettingsPrefs.setString(context, "font_scale", (value * 100).toInt().toString())
    }

    fun setHighContrast(context: Context, value: Boolean) {
        highContrast = value
        SettingsPrefs.setBool(context, "high_contrast", value)
    }

    fun setTickStyle(context: Context, value: String) {
        tickStyle = value
        SettingsPrefs.setTickStyle(context, value)
    }
}