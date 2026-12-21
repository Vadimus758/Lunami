package com.vadimus.lunami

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
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen() {
    var subScreen by remember { mutableStateOf<String?>(null) }

    when (subScreen) {
        "theme" -> { ThemeSelectionScreen(onBack = { subScreen = null }); return }
        "sound" -> { SoundSettingsScreen(onBack = { subScreen = null }); return }
        "privacy" -> { PrivacySettingsScreen(onBack = { subScreen = null }); return }
        "data" -> { DataSettingsScreen(onBack = { subScreen = null }); return }
        "about" -> { AboutScreen(onBack = { subScreen = null }); return }
    }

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

        SettingsSectionTitle("Основное")
        SettingsClickRow(
            icon = Icons.Default.Star,
            title = "Тема",
            subtitle = ThemeManager.currentTheme.name,
            onClick = { subScreen = "theme" }
        )
        SettingsClickRow(
            icon = Icons.Default.Notifications,
            title = "Звук и вибрация",
            subtitle = "Уведомления, громкость",
            onClick = { subScreen = "sound" }
        )
        SettingsClickRow(
            icon = Icons.Default.Lock,
            title = "Приватность",
            subtitle = "Статус «В сети»",
            onClick = { subScreen = "privacy" }
        )

        SettingsSectionTitle("Данные")
        SettingsClickRow(
            icon = Icons.Default.List,
            title = "Данные и кэш",
            subtitle = "Временные файлы",
            onClick = { subScreen = "data" }
        )

        SettingsSectionTitle("О приложении")
        SettingsClickRow(
            icon = Icons.Default.Info,
            title = "О Lunveil",
            subtitle = "Версия 1.0.0",
            onClick = { subScreen = "about" }
        )
    }
}

@Composable
fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = Color.Gray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun SettingsClickRow(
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