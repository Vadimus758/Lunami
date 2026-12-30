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
fun NotificationsSettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var notif by remember { mutableStateOf(SettingsPrefs.getBool(context, "notif_enabled", true)) }
    var sound by remember { mutableStateOf(SettingsPrefs.getBool(context, "notif_sound", true)) }
    var vibration by remember { mutableStateOf(SettingsPrefs.getBool(context, "notif_vibration", true)) }
    var hideContent by remember { mutableStateOf(SettingsPrefs.hideNotificationContent(context)) }

    Column(
        modifier = Modifier.fillMaxSize().background(theme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SettingsHeader("Уведомления", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow("Уведомления", "Показывать уведомления", notif) {
            notif = it
            SettingsPrefs.setBool(context, "notif_enabled", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Звук", "Звуковое оповещение", sound) {
            sound = it
            SettingsPrefs.setBool(context, "notif_sound", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Вибрация", "Виброотклик", vibration) {
            vibration = it
            SettingsPrefs.setBool(context, "notif_vibration", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Скрывать содержимое", "Скрытие содержимого уведомлений", hideContent) {
            hideContent = it
            SettingsPrefs.setBool(context, "hide_notif_content", it)
        }
    }
}

@Composable
fun PrivacySettingsSubScreen(myHardwareId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    var statusMode by remember { mutableStateOf("online") }
    var readReceipts by remember { mutableStateOf(SettingsPrefs.readReceipts(context)) }
    var typing by remember { mutableStateOf(SettingsPrefs.typingIndicator(context)) }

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

    fun setStatus(mode: String) {
        statusMode = mode
        db.collection("users").document(myHardwareId)
            .set(mapOf("statusMode" to mode, "isInvisible" to (mode == "hidden")), SetOptions.merge())
    }

    Column(
        modifier = Modifier.fillMaxSize().background(theme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SettingsHeader("Конфиденциальность", onBack)
        Spacer(Modifier.height(18.dp))

        Text("Статус «В сети»", color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))

        StatusModeOption(
            title = "В сети",
            description = "Другие видят зелёную точку и что вы сейчас в сети.",
            selected = statusMode == "online",
            onClick = { setStatus("online") }
        )
        Spacer(Modifier.height(8.dp))
        StatusModeOption(
            title = "Недавно",
            description = "Другие видят, что вы были недавно, но точное время скрыто.",
            selected = statusMode == "recent",
            onClick = { setStatus("recent") }
        )
        Spacer(Modifier.height(8.dp))
        StatusModeOption(
            title = "Скрыто",
            description = "Другие не видят ваш статус и время последнего визита.",
            selected = statusMode == "hidden",
            onClick = { setStatus("hidden") }
        )

        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow("Отметки «Прочитано»", "Показывать собеседнику прочтение", readReceipts) {
            readReceipts = it
            SettingsPrefs.setBool(context, "read_receipts", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Индикатор набора текста", "Показывать «печатает…»", typing) {
            typing = it
            SettingsPrefs.setBool(context, "typing_indicator", it)
        }
    }
}

@Composable
private fun StatusModeOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.raised.copy(alpha = 0.4f))
            .border(
                1.dp,
                if (selected) theme.accent else theme.accent.copy(alpha = 0.15f),
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                color = theme.textPrimary,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Text("✓", color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(description, color = theme.textSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
fun ChatAndForwardSettingsSubScreen(myHardwareId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var preventSave by remember { mutableStateOf(SettingsPrefs.preventGallerySave(context)) }
    var preventScreens by remember { mutableStateOf(SettingsPrefs.preventScreenshots(context)) }
    var autoplayGif by remember { mutableStateOf(SettingsPrefs.autoPlayGif(context)) }
    var swipeReply by remember { mutableStateOf(SettingsPrefs.swipeToReply(context)) }
    var includeMedia by remember { mutableStateOf(SettingsPrefs.forwardIncludeMedia(context)) }
    var displayMode by remember { mutableStateOf(SettingsPrefs.getChatDisplayMode(context)) }
    var tickStyle by remember { mutableStateOf(ThemeManager.tickStyle) }

    Column(
        modifier = Modifier.fillMaxSize().background(theme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SettingsHeader("Чаты и пересылка", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsRow("🗂️", "Отображение чатов", when (displayMode) {
            "grid_square" -> "Квадратные в два ряда"
            "grid_flat" -> "Плоские в два ряда"
            else -> "Стандарт"
        }) {
            displayMode = when (displayMode) {
                "standard" -> "grid_square"
                "grid_square" -> "grid_flat"
                else -> "standard"
            }
            SettingsPrefs.setChatDisplayMode(context, displayMode)
        }
        Spacer(Modifier.height(10.dp))
        SettingsRow("✓", "Стиль галочек", when (tickStyle) {
            "check" -> "Галочки"
            "dot" -> "Точки"
            else -> "Полумесяцы"
        }) {
            tickStyle = when (tickStyle) {
                "crescent" -> "check"
                "check" -> "dot"
                else -> "crescent"
            }
            ThemeManager.setTickStyle(context, tickStyle)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Запрет сохранения фото", "Не сохранять фото автоматически в галерею", preventSave) {
            preventSave = it; SettingsPrefs.setBool(context, "prevent_gallery_save", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Запрет скриншотов", "Блокировать скриншоты и запись экрана в чатах", preventScreens) {
            preventScreens = it
            SettingsPrefs.setPreventScreenshots(context, it)
            (context as? Activity)?.recreate()
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Автовоспроизведение GIF", "Запускать GIF автоматически", autoplayGif) {
            autoplayGif = it; SettingsPrefs.setBool(context, "autoplay_gif", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Свайпы в чате", "Свайп для ответа на сообщение", swipeReply) {
            swipeReply = it; SettingsPrefs.setBool(context, "swipe_reply", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Пересылка с медиа", "Включать фото и файлы при пересылке", includeMedia) {
            includeMedia = it; SettingsPrefs.setBool(context, "forward_include_media", it)
        }
    }
}

@Composable
fun DevicesSettingsSubScreen(myHardwareId: String, myPublicId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(theme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SettingsHeader("Устройства", onBack)
        Spacer(Modifier.height(18.dp))
        InfoCard("ID этого устройства", myHardwareId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Device ID", myHardwareId))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(10.dp))
        InfoCard("Публичный ID", myPublicId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Public ID", myPublicId))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(20.dp))
        if (!confirmReset) {
            Button(
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) { Text("Сбросить вход на этом устройстве", color = Color.White, fontWeight = FontWeight.Bold) }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(theme.panel).border(1.dp, Color(0xFFEF4444), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Text("Точно сбросить вход?", color = theme.textPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { confirmReset = false },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.raised)
                    ) { Text("Отмена", color = theme.textPrimary) }
                    Button(
                        onClick = {
                            DeviceAuth(context).saveId("")
                            Toast.makeText(context, "Вход сброшен", Toast.LENGTH_SHORT).show()
                            (context as? Activity)?.recreate()
                        },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) { Text("Сбросить", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun AboutSettingsSubScreen(onBack: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier.fillMaxSize().background(theme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SettingsHeader("О приложении", onBack)
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(theme.panel).border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Lunveil", color = theme.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Версия 1.0.0", color = theme.accentLight, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Text("Мессенджер без обязательной регистрации.", color = theme.textSecondary, fontSize = 13.sp)
        }
    }
}