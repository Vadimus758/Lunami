package com.vadimus.lunami

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

object AppIconManager {
    private const val TAG = "AppIconManager"
    private const val PREFS = "lunami_icon_prefs"
    private const val KEY_ALIAS = "current_alias"

    private val aliasByTheme = mapOf(
        "violet" to "LauncherViolet",
        "lunveil_void" to "LauncherViolet",
        "lunveil_lilac" to "LauncherViolet",
        "blue" to "LauncherBlue",
        "red" to "LauncherRed",
        "green" to "LauncherGreen",
        "yellow" to "LauncherYellow",
        "mono" to "LauncherMono",
        "lunveil_mono" to "LauncherMono",
        "lunveil_cyan" to "LauncherCyan"
    )

    private val allAliases = listOf(
        "LauncherViolet", "LauncherBlue", "LauncherRed",
        "LauncherGreen", "LauncherYellow", "LauncherMono", "LauncherCyan"
    )

    fun applyThemeIcon(context: Context, themeId: String) {
        val target = aliasByTheme[themeId] ?: "LauncherViolet"
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getString(KEY_ALIAS, "LauncherViolet") ?: "LauncherViolet"
        if (current == target) return

        val pm = context.packageManager
        val pkg = context.packageName
        try {
            // Включаем новый алиас
            val targetComp = ComponentName(pkg, "$pkg.$target")
            pm.setComponentEnabledSetting(
                targetComp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            // Отключаем все остальные
            allAliases.forEach { alias ->
                if (alias != target) {
                    val comp = ComponentName(pkg, "$pkg.$alias")
                    pm.setComponentEnabledSetting(
                        comp,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            prefs.edit().putString(KEY_ALIAS, target).apply()
            Log.d(TAG, "Icon switched to $target")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch icon", e)
        }
    }
}