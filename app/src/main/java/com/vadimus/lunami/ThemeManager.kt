package com.vadimus.lunami

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeManager {
    var currentTheme by mutableStateOf(ThemePresets.list.first())
        private set

    fun init(context: Context) {
        val id = SettingsPrefs.getThemeId(context)
        currentTheme = ThemePresets.byId(id)
    }

    fun setTheme(context: Context, id: String) {
        currentTheme = ThemePresets.byId(id)
        SettingsPrefs.setThemeId(context, id)
    }
}