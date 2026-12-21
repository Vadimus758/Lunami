package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    var showThemeScreen by remember { mutableStateOf(false) }

    if (showThemeScreen) {
        ThemeSelectionScreen(onBack = { showThemeScreen = false })
        return
    }

    var soundEnabled by remember { mutableStateOf(SettingsPrefs.isSoundEnabled(context)) }
    var vibrationEnabled by remember { mutableStateOf(SettingsPrefs.isVibrationEnabled(context)) }
    var showStatus by remember { mutableStateOf(SettingsPrefs.isShowStatusEnabled(context)) }
    var darkTheme by remember { mutableStateOf(SettingsPrefs.isDarkThemeEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        Text(
            "Настройки",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        SectionTitle("Внешний вид")
        SettingsClickRow(
            icon = Icons.Default.Star,
            title = "Тема",
            subtitle = ThemeManager.currentTheme.name,
            onClick = { showThemeScreen = true }
        )
        SettingsSwitchRow(
            icon = Icons.Default.Star,
            title = "Тёмная тема",
            subtitle = "Всегда включена в Lunveil",
            checked = darkTheme,
            onCheckedChange = {
                darkTheme = it
                SettingsPrefs.setDarkThemeEnabled(context, it)
            }
        )

        SectionTitle("Уведомления")
        SettingsSwitchRow(
            icon = Icons.Default.Notifications,
            title = "Звук",
            subtitle = "Звуковые сигналы при новых сообщениях",
            checked = soundEnabled,
            onCheckedChange = {
                soundEnabled = it
                SettingsPrefs.setSoundEnabled(context, it)
            }
        )
        SettingsSwitchRow(
            icon = Icons.Default.Notifications,
            title = "Вибрация",
            subtitle = "Виброотклик при уведомлениях",
            checked = vibrationEnabled,
            onCheckedChange = {
                vibrationEnabled = it
                SettingsPrefs.setVibrationEnabled(context, it)
            }
        )

        SectionTitle("Приватность")
        SettingsSwitchRow(
            icon = Icons.Default.Lock,
            title = "Показывать статус «В сети»",
            subtitle = "Другие видят, когда вы онлайн",
            checked = showStatus,
            onCheckedChange = {
                showStatus = it
                SettingsPrefs.setShowStatusEnabled(context, it)
            }
        )

        SectionTitle("Данные")
        SettingsClickRow(
            icon = Icons.Default.List,
            title = "Очистить кэш",
            subtitle = "Освободить временные файлы",
            onClick = { Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show() }
        )

        SectionTitle("О приложении")
        SettingsClickRow(
            icon = Icons.Default.Info,
            title = "О Lunveil",
            subtitle = "Версия 1.0.0",
            onClick = {
                Toast.makeText(context, "Lunveil 1.0.0 — твоя закрытая сеть", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.Gray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Color.Gray, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun SettingsClickRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Color.Gray, fontSize = 11.sp)
            }
        }
        Text("›", color = accent, fontSize = 22.sp)
    }
}