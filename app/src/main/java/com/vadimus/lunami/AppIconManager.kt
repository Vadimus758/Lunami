package com.vadimus.lunami

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    fun applyIcon(context: Context, iconId: String) {
        val targetOption = options.firstOrNull { it.id == iconId } ?: options.first()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val currentId = prefs.getString(KEY_ICON_ID, "violet") ?: "violet"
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
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch icon", e)
        }
    }
}

@Composable
fun AppIconPickerSection() {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var selectedId by remember { mutableStateOf(AppIconManager.getSavedIconId(context)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Иконка приложения",
            color = Color(0xFFF5F1FF),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Выбери цвет иконки отдельно от темы оформления",
            color = Color(0xFF9E95B8),
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))

        val rows = AppIconManager.options.chunked(3)
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { option ->
                    val isSelected = option.id == selectedId
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) theme.accent.copy(alpha = 0.22f)
                                else theme.raised.copy(alpha = 0.5f)
                            )
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) theme.accentLight
                                else theme.accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                AppIconManager.applyIcon(context, option.id)
                                selectedId = option.id
                                Toast.makeText(
                                    context,
                                    "Иконка: ${option.title}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = option.drawableRes),
                            contentDescription = option.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = option.title,
                            color = if (isSelected) Color.White else Color(0xFFCFC7E6),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
            if (rowIndex < rows.lastIndex) {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}