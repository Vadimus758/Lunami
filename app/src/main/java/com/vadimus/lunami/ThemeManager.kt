package com.vadimus.lunami

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeManager {
    private const val PREFS_NAME = "lunami_theme_prefs"
    private const val KEY_THEME_ID = "theme_id"

    private var appContext: Context? = null

    var currentTheme: ThemePreset by mutableStateOf(ThemePresets.all.first())
        private set

    val presets: List<ThemePreset>
        get() = ThemePresets.all

    fun init(context: Context) {
        appContext = context.applicationContext
        val savedId = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_ID, null)
        val saved = ThemePresets.findById(savedId)
        if (saved != null) {
            currentTheme = saved
        }
        AppIconManager.applyThemeIcon(context.applicationContext, currentTheme.id)
    }

    fun setTheme(preset: ThemePreset) {
        currentTheme = preset
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(KEY_THEME_ID, preset.id)
            ?.apply()
        appContext?.let { AppIconManager.applyThemeIcon(it, preset.id) }
    }

    fun setTheme(context: Context, preset: ThemePreset) {
        appContext = context.applicationContext
        setTheme(preset)
    }

    fun setThemeById(context: Context, id: String?) {
        val preset = ThemePresets.findById(id) ?: return
        setTheme(context, preset)
    }
}