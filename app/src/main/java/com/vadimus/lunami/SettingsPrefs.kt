package com.vadimus.lunami

import android.content.Context

object SettingsPrefs {
    private const val PREFS_NAME = "lunveil_settings"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_VIBRATION = "vibration_enabled"
    private const val KEY_SHOW_STATUS = "show_status"
    private const val KEY_DARK_THEME = "dark_theme"
    private const val KEY_THEME_ID = "theme_id"
    private const val KEY_VOLUME = "notification_volume"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSoundEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SOUND, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    fun isVibrationEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_VIBRATION, true)

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_VIBRATION, enabled).apply()
    }

    fun isShowStatusEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_STATUS, true)

    fun setShowStatusEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_STATUS, enabled).apply()
    }

    fun isDarkThemeEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK_THEME, true)

    fun setDarkThemeEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun getThemeId(context: Context): String =
        prefs(context).getString(KEY_THEME_ID, "violet") ?: "violet"

    fun setThemeId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_THEME_ID, id).apply()
    }

    fun getNotificationVolume(context: Context): Float =
        prefs(context).getFloat(KEY_VOLUME, 1f)

    fun setNotificationVolume(context: Context, value: Float) {
        prefs(context).edit().putFloat(KEY_VOLUME, value).apply()
    }
}