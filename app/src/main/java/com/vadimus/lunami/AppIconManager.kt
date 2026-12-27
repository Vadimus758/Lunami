package com.vadimus.lunami

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log

data class AppIconOption(
    val id: String,
    val title: String,
    val drawableRes: Int,
    val alias: String
)

object AppIconManager {
    private const val TAG = "AppIconManager"
    private const val PREFS = "lunami_icon_prefs"
    private const val KEY_ICON_ID = "selected_icon_id"

    val options: List<AppIconOption> = listOf(
        AppIconOption("violet", "Фиолетовая", R.drawable.ic_icon_violet, "LauncherViolet"),
        AppIconOption("blue", "Синяя", R.drawable.ic_icon_blue, "LauncherBlue"),
        AppIconOption("cyan", "Голубая", R.drawable.ic_icon_cyan, "LauncherCyan"),
        AppIconOption("green", "Зелёная", R.drawable.ic_icon_green, "LauncherGreen"),
        AppIconOption("yellow", "Жёлтая", R.drawable.ic_icon_yellow, "LauncherYellow"),
        AppIconOption("orange", "Оранжевая", R.drawable.ic_icon_orange, "LauncherOrange"),
        AppIconOption("red", "Красная", R.drawable.ic_icon_red, "LauncherRed"),
        AppIconOption("pink", "Розовая", R.drawable.ic_icon_pink, "LauncherPink"),
        AppIconOption("mono", "Чёрно-белая", R.drawable.ic_icon_mono, "LauncherMono")
    )

    private val allAliases = options.map { it.alias }

    fun getSavedIconId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ICON_ID, "violet") ?: "violet"
    }

    fun applyThemeIcon(context: Context, themeId: String) {
        // Заглушка для совместимости
    }

    fun applyIcon(context: Context, iconId: String) {
        val targetOption = options.firstOrNull { it.id == iconId } ?: options.first()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val currentId = prefs.getString(KEY_ICON_ID, "violet")
        val currentAlias = options.firstOrNull { it.id == currentId }?.alias ?: "LauncherViolet"

        if (currentAlias == targetOption.alias) return

        val pm = context.packageManager
        val pkg = context.packageName

        try {
            val targetComp = ComponentName(pkg, "$pkg.${targetOption.alias}")
            pm.setComponentEnabledSetting(
                targetComp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            allAliases.forEach { alias ->
                if (alias != targetOption.alias) {
                    val comp = ComponentName(pkg, "$pkg.$alias")
                    pm.setComponentEnabledSetting(
                        comp,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }

            prefs.edit().putString(KEY_ICON_ID, targetOption.id).apply()
            Log.d(TAG, "Icon switched to ${targetOption.alias}")

            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            launchIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch icon", e)
        }
    }
}