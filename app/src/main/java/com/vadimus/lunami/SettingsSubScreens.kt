package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
fun SettingsBackHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
        }
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsSwitchRow(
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
fun SoundSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var soundEnabled by remember { mutableStateOf(SettingsPrefs.isSoundEnabled(context)) }
    var vibrationEnabled by remember { mutableStateOf(SettingsPrefs.isVibrationEnabled(context)) }
    var volume by remember { mutableStateOf(SettingsPrefs.getNotificationVolume(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        SettingsBackHeader("Звук и вибрация", onBack)

        Spacer(Modifier.height(12.dp))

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

        Spacer(Modifier.height(16.dp))

        Text(
            "Громкость уведомлений",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp)
        )
        Spacer(Modifier.height(8.dp))
        Slider(
            value = volume,
            onValueChange = {
                volume = it
                SettingsPrefs.setNotificationVolume(context, it)
            },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
        Text(
            "${(volume * 100).toInt()}%",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun PrivacySettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var showStatus by remember { mutableStateOf(SettingsPrefs.isShowStatusEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        SettingsBackHeader("Приватность", onBack)

        Spacer(Modifier.height(12.dp))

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
    }
}

@Composable
fun DataSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        SettingsBackHeader("Данные и кэш", onBack)

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Очистить кэш", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        SettingsBackHeader("О Lunveil", onBack)

        Spacer(Modifier.height(16.dp))

        Text(
            "Lunveil",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Твоя закрытая сеть",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Версия 1.0.0",
            color = Color.Gray,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Приватный мессенджер с входом по устройству, без телефона и почты.",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}