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
import androidx.compose.material3.OutlinedTextField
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
import java.io.File

@Composable
fun AppLockSettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var pinEnabled by remember { mutableStateOf(SettingsPrefs.isPinEnabled(context)) }
    var bioEnabled by remember { mutableStateOf(SettingsPrefs.isBiometricEnabled(context)) }
    var pinCode by remember { mutableStateOf(SettingsPrefs.getPinCode(context)) }
    var autoLock by remember { mutableStateOf(SettingsPrefs.getAutoLockMinutes(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Блокировка приложения", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow("PIN-код", "Запрашивать PIN при открытии", pinEnabled) {
            pinEnabled = it
            SettingsPrefs.setPinEnabled(context, it)
            if (!it) SettingsPrefs.setPinCode(context, "")
        }
        if (pinEnabled) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = pinCode,
                onValueChange = {
                    if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                        pinCode = it
                        SettingsPrefs.setPinCode(context, it)
                    }
                },
                label = { Text("PIN (до 6 цифр)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Биометрия", "Использовать отпечаток/лицо", bioEnabled) {
            bioEnabled = it
            SettingsPrefs.setBiometricEnabled(context, it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsRow("⏱️", "Автоблокировка", "Через $autoLock мин в фоне") {
            autoLock = when (autoLock) {
                "1" -> "5"
                "5" -> "15"
                else -> "1"
            }
            SettingsPrefs.setAutoLockMinutes(context, autoLock)
        }
    }
}

@Composable
fun BlockedUsersSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var blocked by remember { mutableStateOf(SettingsPrefs.getBlockedUsers(context)) }
    var newId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Заблокированные", onBack)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = newId,
            onValueChange = { newId = it },
            label = { Text("ID пользователя") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        SettingsActionButton("Заблокировать") {
            if (newId.isNotBlank()) {
                SettingsPrefs.blockUser(context, newId.trim())
                blocked = SettingsPrefs.getBlockedUsers(context)
                newId = ""
            }
        }
        Spacer(Modifier.height(16.dp))
        blocked.forEach { id ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.panel)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(id, color = theme.textPrimary, modifier = Modifier.weight(1f))
                Text(
                    "Разблокировать",
                    color = theme.accentLight,
                    modifier = Modifier.clickable {
                        SettingsPrefs.unblockUser(context, id)
                        blocked = SettingsPrefs.getBlockedUsers(context)
                    }
                )
            }
        }
    }
}

@Composable
fun RecoverySettingsSubScreen(myHardwareId: String, myPublicId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var hasKey by remember { mutableStateOf<Boolean?>(null) }
    var generatedKey by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Ключ восстановления", onBack)
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Экспорт ключа восстановления: сохрани его в надёжном месте, чтобы перенести аккаунт на новый телефон.",
            color = theme.textSecondary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(14.dp))
        if (generatedKey.isNotBlank()) {
            InfoCard("Новый ключ восстановления", generatedKey) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Recovery Key", generatedKey))
                Toast.makeText(context, "Ключ скопирован", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(10.dp))
        }
        SettingsActionButton("Создать / экспортировать ключ") {
            val key = RecoveryKey.generateKey()
            val hash = RecoveryKey.hashKey(key)
            db.collection("users").document(myHardwareId)
                .set(mapOf("recoveryHash" to hash), SetOptions.merge())
                .addOnSuccessListener {
                    generatedKey = key
                    hasKey = true
                }
        }
        Spacer(Modifier.height(10.dp))
        InfoCard("Публичный ID", myPublicId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Public ID", myPublicId))
        }
    }
}

@Composable
fun AccountTransferSubScreen(myHardwareId: String, myPublicId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Перенос аккаунта", onBack)
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Добавление второго устройства и перенос на новый телефон: скопируй ключ восстановления на старом устройстве и введи его на новом в разделе «Восстановление».",
            color = theme.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(14.dp))
        InfoCard("ID для привязки второго устройства", myHardwareId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Device ID", myHardwareId))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun StorageSettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var cacheText by remember { mutableStateOf("") }
    var backupEnabled by remember { mutableStateOf(SettingsPrefs.getBool(context, "backup_enabled", true)) }

    fun updateCacheInfo() {
        val cacheDir: File = context.cacheDir
        var size = 0L
        cacheDir.walkTopDown().forEach { if (it.isFile) size += it.length() }
        cacheText = "${size / 1024} КБ"
    }

    DisposableEffect(Unit) { updateCacheInfo(); onDispose {} }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Память и хранилище", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsRow("🧹", "Кэш приложения", "Текущий размер: $cacheText") {
            context.cacheDir.deleteRecursively()
            updateCacheInfo()
            Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Резервные копии", "Хранить резервные копии настроек", backupEnabled) {
            backupEnabled = it
            SettingsPrefs.setBool(context, "backup_enabled", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsRow("🖼️", "Медиафайлы", "Фото и файлы из чатов") { }
    }
}

@Composable
fun AccessibilitySettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var fontScale by remember { mutableStateOf(ThemeManager.fontScale) }
    var contrast by remember { mutableStateOf(ThemeManager.highContrast) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Доступность", onBack)
        Spacer(Modifier.height(18.dp))
        SettingsRow("🔠", "Размер текста", "Текущий: ${(fontScale * 100).toInt()}%") {
            fontScale = when {
                fontScale < 1.1f -> 1.15f
                fontScale < 1.25f -> 1.3f
                else -> 1.0f
            }
            ThemeManager.setFontScale(context, fontScale)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Повышенный контраст", "Усилить границы и контраст", contrast) {
            contrast = it
            ThemeManager.setHighContrast(context, it)
        }
    }
}