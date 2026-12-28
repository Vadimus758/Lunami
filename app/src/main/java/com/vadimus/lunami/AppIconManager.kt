package com.vadimus.lunami

import android.content.ComponentName
import android.content.Context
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
    private const val KEY_SELECTED = "selected_icon_id"
    private const val KEY_APPLIED = "applied_icon_id"
    private const val KEY_PENDING = "pending_icon_id"
    private const val KEY_SYNC = "sync_with_theme"

    val options: List<AppIconOption> = listOf(
        AppIconOption("violet", "Фиолетовая", R.drawable.ic_icon_violet, "LauncherViolet"),
        AppIconOption("blue", "Синяя", R.drawable.ic_icon_blue, "LauncherBlue"),
        AppIconOption("cyan", "Голубая", R.drawable.ic_icon_cyan, "LauncherCyan"),
        AppIconOption("green", "Зелёная", R.drawable.ic_icon_green, "LauncherGreen"),
        AppIconOption("yellow", "Жёлтая", R.drawable.ic_icon_yellow, "LauncherYellow"),
        AppIconOption("orange", "Оранжевая", R.drawable.ic_icon_orange, "LauncherOrange"),
        AppIconOption("red", "Красная", R.drawable.ic_icon_red, "LauncherRed"),
        AppIconOption("pink", "Розовая", R.drawable.ic_icon_pink, "LauncherPink"),
        AppIconOption("mono", "Чёрно-белая", R.drawable.ic_icon_mono, "LauncherMono"),
        AppIconOption("white", "Белая", R.drawable.ic_icon_white, "LauncherWhite")
    )

    private val allAliases = options.map { it.alias }

    fun getSavedIconId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SELECTED, "violet") ?: "violet"
    }

    fun isSyncWithTheme(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SYNC, false)
    }

    fun setSyncWithTheme(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SYNC, enabled).apply()
        if (enabled) {
            val themeId = ThemeManager.currentTheme.id
            if (options.any { it.id == themeId }) {
                requestIcon(context, themeId)
            }
        }
    }

    fun applyThemeIcon(context: Context, themeId: String) {
        if (!isSyncWithTheme(context)) return
        if (options.any { it.id == themeId }) {
            requestIcon(context, themeId)
        }
    }

    fun applyIcon(context: Context, iconId: String) {
        requestIcon(context, iconId)
    }

    fun requestIcon(context: Context, iconId: String) {
        val option = options.firstOrNull { it.id == iconId } ?: return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SELECTED, option.id)
            .putString(KEY_PENDING, option.id)
            .apply()
    }

    fun commitPendingIcon(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pendingId = prefs.getString(KEY_PENDING, null) ?: return
        val appliedId = prefs.getString(KEY_APPLIED, "violet")
        if (pendingId == appliedId) {
            prefs.edit().remove(KEY_PENDING).apply()
            return
        }
        val option = options.firstOrNull { it.id == pendingId } ?: return
        val pm = context.packageManager
        val pkg = context.packageName
        try {
            val targetComp = ComponentName(pkg, "$pkg.${option.alias}")
            pm.setComponentEnabledSetting(
                targetComp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            allAliases.forEach { alias ->
                if (alias != option.alias) {
                    val comp = ComponentName(pkg, "$pkg.$alias")
                    pm.setComponentEnabledSetting(
                        comp,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            prefs.edit()
                .putString(KEY_APPLIED, option.id)
                .remove(KEY_PENDING)
                .apply()
            Log.d(TAG, "Applied icon ${option.alias}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply icon", e)
        }
    }
}