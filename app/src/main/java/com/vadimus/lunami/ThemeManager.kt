package com.vadimus.lunami

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class ThemePreset(
    val id: String,
    val title: String,
    val background: Long,
    val panel: Long,
    val raised: Long,
    val accent: Long,
    val accentLight: Long
)

object ThemeManager {
    private const val PREFS = "lunami_theme_prefs"
    private const val KEY_THEME_ID = "selected_theme_id"

    val presets: List<ThemePreset> = listOf(
        ThemePreset("violet", "Фиолетовая", 0xFF07030F, 0xFF120A24, 0xFF1C1035, 0xFF9B5CFF, 0xFFC9A6FF),
        ThemePreset("blue", "Синяя", 0xFF03070F, 0xFF0A1224, 0xFF101C35, 0xFF3B82F6, 0xFF93C5FD),
        ThemePreset("cyan", "Голубая", 0xFF030F0F, 0xFF0A1F24, 0xFF103035, 0xFF06B6D4, 0xFF67E8F9),
        ThemePreset("green", "Зелёная", 0xFF030F07, 0xFF0A1F12, 0xFF10301C, 0xFF22C55E, 0xFF86EFAC),
        ThemePreset("yellow", "Жёлтая", 0xFF0F0F03, 0xFF1F1F0A, 0xFF303010, 0xFFEAB308, 0xFFFDE047),
        ThemePreset("orange", "Оранжевая", 0xFF0F0703, 0xFF1F120A, 0xFF301C10, 0xFFF97316, 0xFFFDBA74),
        ThemePreset("red", "Красная", 0xFF0F0303, 0xFF1F0A0A, 0xFF301010, 0xFFEF4444, 0xFFFCA5A5),
        ThemePreset("pink", "Розовая", 0xFF0F030A, 0xFF1F0A15, 0xFF301020, 0xFFEC4899, 0xFFF9A8D4),
        ThemePreset("mono", "Чёрно-белая", 0xFF070707, 0xFF121212, 0xFF1C1C1C, 0xFF9E9E9E, 0xFFE0E0E0)
    )

    var currentTheme: ThemePreset by mutableStateOf(presets.first())
        private set

    fun getSavedThemeId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME_ID, "violet") ?: "violet"
    }

    fun applyTheme(context: Context, themeId: String) {
        val target = presets.firstOrNull { it.id == themeId } ?: presets.first()
        currentTheme = target
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, target.id)
            .apply()
    }

    fun init(context: Context) {
        val savedId = getSavedThemeId(context)
        currentTheme = presets.firstOrNull { it.id == savedId } ?: presets.first()
    }
}