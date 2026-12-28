package com.vadimus.lunami

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = theme.textSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = theme.accent,
                uncheckedThumbColor = theme.textSecondary,
                uncheckedTrackColor = theme.raised
            )
        )
    }
}

@Composable
fun NotificationsSettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val prefs = remember { context.getSharedPreferences("lunami_settings_prefs", Context.MODE_PRIVATE) }
    var notifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var soundEnabled by remember { mutableStateOf(prefs.getBoolean("notif_sound", true)) }
    var vibrationEnabled by remember { mutableStateOf(prefs.getBoolean("notif_vibration", true)) }
    var previewEnabled by remember { mutableStateOf(prefs.getBoolean("notif_preview", true)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Уведомления", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow("Уведомления", "Показывать уведомления о новых сообщениях", notifEnabled) {
            notifEnabled = it
            prefs.edit().putBoolean("notif_enabled", it).apply()
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Звук", "Звуковое оповещение", soundEnabled) {
            soundEnabled = it
            prefs.edit().putBoolean("notif_sound", it).apply()
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Вибрация", "Виброотклик при сообщениях", vibrationEnabled) {
            vibrationEnabled = it
            prefs.edit().putBoolean("notif_vibration", it).apply()
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Текст в уведомлении", "Показывать содержимое сообщения", previewEnabled) {
            previewEnabled = it
            prefs.edit().putBoolean("notif_preview", it).apply()
        }
    }
}

@Composable
fun PrivacySettingsSubScreen(myHardwareId: String, onBack: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    var statusMode by remember { mutableStateOf("online") }

    DisposableEffect(myHardwareId) {
        val reg = db.collection("users").document(myHardwareId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    statusMode = doc.getString("statusMode")
                        ?: if (doc.getBoolean("isInvisible") == true) "hidden" else "online"
                }
            }
        onDispose { reg.remove() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Конфиденциальность", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow(
            title = "Невидимка",
            subtitle = "Скрыть статус «В сети» от других",
            checked = statusMode == "hidden"
        ) { checked ->
            val newMode = if (checked) "hidden" else "online"
            statusMode = newMode
            db.collection("users").document(myHardwareId)
                .set(mapOf("statusMode" to newMode, "isInvisible" to checked), SetOptions.merge())
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Если включён режим «Невидимка», другие не видят ваш статус «В сети», но вы можете общаться.",
            color = theme.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun DevicesSettingsSubScreen(myHardwareId: String, myPublicId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Устройства", onBack)
        Spacer(Modifier.height(18.dp))
        InfoCard("ID этого устройства", myHardwareId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Device ID", myHardwareId))
            Toast.makeText(context, "ID устройства скопирован", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(10.dp))
        InfoCard("Публичный ID", myPublicId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Public ID", myPublicId))
            Toast.makeText(context, "Публичный ID скопирован", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Сброс привязки удалит локальный ID. Войти снова можно по ключу восстановления или как новый пользователь.",
            color = theme.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(14.dp))
        if (!confirmReset) {
            Button(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) {
                Text("Сбросить вход на этом устройстве", color = Color.White, fontWeight = FontWeight.Bold)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.panel)
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Text("Точно сбросить вход?", color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { confirmReset = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.raised)
                    ) {
                        Text("Отмена", color = theme.textPrimary)
                    }
                    Button(
                        onClick = {
                            DeviceAuth(context).saveId("")
                            Toast.makeText(context, "Вход сброшен", Toast.LENGTH_SHORT).show()
                            (context as? Activity)?.recreate()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("Сбросить", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(label: String, value: String, onCopy: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable { onCopy() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(value, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(label, color = theme.textSecondary, fontSize = 12.sp)
        }
        Text("Копировать", color = theme.accentLight, fontSize = 13.sp)
    }
}

@Composable
fun AboutSettingsSubScreen(onBack: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("О приложении", onBack)
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(theme.panel)
                .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Lunveil", color = theme.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Версия 1.0.0", color = theme.accentLight, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Мессенджер без обязательной регистрации. Анонимный вход, чаты, медиафайлы, восстановление по ключу и кастомизация.",
                color = theme.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}