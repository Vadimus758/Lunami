package com.vadimus.lunami

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit
) {
    var sub by remember { mutableStateOf("main") }

    BackHandler(enabled = sub != "main") {
        sub = "main"
    }

    when (sub) {
        "theme" -> ThemeSelectionScreen(onBack = { sub = "main" })
        "recovery" -> RecoverySettingsSubScreen(
            myHardwareId = myHardwareId,
            myPublicId = myPublicId,
            onBack = { sub = "main" }
        )
        "notifications" -> NotificationsSettingsSubScreen(onBack = { sub = "main" })
        "privacy" -> PrivacySettingsSubScreen(
            myHardwareId = myHardwareId,
            onBack = { sub = "main" }
        )
        "devices" -> DevicesSettingsSubScreen(
            myHardwareId = myHardwareId,
            myPublicId = myPublicId,
            onBack = { sub = "main" }
        )
        "about" -> AboutSettingsSubScreen(onBack = { sub = "main" })
        else -> SettingsMainScreen(
            onBack = onBack,
            onThemeClick = { sub = "theme" },
            onRecoveryClick = { sub = "recovery" },
            onNotificationsClick = { sub = "notifications" },
            onPrivacyClick = { sub = "privacy" },
            onDevicesClick = { sub = "devices" },
            onAboutClick = { sub = "about" }
        )
    }
}

@Composable
private fun SettingsHeader(
    title: String,
    onBack: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(theme.raised)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "←",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.size(12.dp))
        Text(
            text = title,
            color = Color(0xFFF5F1FF),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsMainScreen(
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onRecoveryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onDevicesClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader(title = "Настройки", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsRow("🎨", "Тема оформления", onThemeClick)
            SettingsRow("🔔", "Уведомления", onNotificationsClick)
            SettingsRow("🔒", "Конфиденциальность", onPrivacyClick)
            SettingsRow("🔑", "Ключ восстановления", onRecoveryClick)
            SettingsRow("📱", "Устройства", onDevicesClick)
            SettingsRow("ℹ️", "О приложении", onAboutClick)
        }

        Spacer(Modifier.height(18.dp))
        AppIconPickerSection()
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SettingsRow(
    emoji: String,
    title: String,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$emoji  $title",
            color = Color(0xFFF5F1FF),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "›",
            color = theme.accentLight,
            fontSize = 22.sp
        )
    }
}

@Composable
private fun NotificationsSettingsSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val prefs = remember {
        context.getSharedPreferences("lunami_settings_prefs", Context.MODE_PRIVATE)
    }

    var notifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var soundEnabled by remember { mutableStateOf(prefs.getBoolean("notif_sound", true)) }
    var vibrationEnabled by remember { mutableStateOf(prefs.getBoolean("notif_vibration", true)) }
    var previewEnabled by remember { mutableStateOf(prefs.getBoolean("notif_preview", true)) }

    fun saveBool(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader(title = "Уведомления", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        SettingsSwitchRow(
            title = "Уведомления",
            subtitle = "Показывать уведомления о новых сообщениях",
            checked = notifEnabled,
            onCheckedChange = {
                notifEnabled = it
                saveBool("notif_enabled", it)
            }
        )
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow(
            title = "Звук",
            subtitle = "Звуковое оповещение",
            checked = soundEnabled,
            onCheckedChange = {
                soundEnabled = it
                saveBool("notif_sound", it)
            }
        )
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow(
            title = "Вибрация",
            subtitle = "Виброотклик при сообщениях",
            checked = vibrationEnabled,
            onCheckedChange = {
                vibrationEnabled = it
                saveBool("notif_vibration", it)
            }
        )
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow(
            title = "Текст в уведомлении",
            subtitle = "Показывать содержимое сообщения",
            checked = previewEnabled,
            onCheckedChange = {
                previewEnabled = it
                saveBool("notif_preview", it)
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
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
            Text(
                text = title,
                color = Color(0xFFF5F1FF),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color(0xFF9E95B8),
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = theme.accent,
                uncheckedThumbColor = Color(0xFF9E95B8),
                uncheckedTrackColor = theme.raised
            )
        )
    }
}

@Composable
private fun PrivacySettingsSubScreen(
    myHardwareId: String,
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    var isInvisible by remember { mutableStateOf(false) }

    DisposableEffect(myHardwareId) {
        val reg = db.collection("users").document(myHardwareId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    isInvisible = doc.getBoolean("isInvisible") ?: false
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
        SettingsHeader(title = "Конфиденциальность", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        SettingsSwitchRow(
            title = "Невидимка",
            subtitle = "Скрыть статус «В сети» от других пользователей",
            checked = isInvisible,
            onCheckedChange = { checked ->
                isInvisible = checked
                db.collection("users").document(myHardwareId)
                    .set(mapOf("isInvisible" to checked), SetOptions.merge())
            }
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Если включён режим «Невидимка», другие пользователи не видят ваш статус «В сети», но вы по-прежнему можете общаться.",
            color = Color(0xFF9E95B8),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun RecoverySettingsSubScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    var hasKey by remember { mutableStateOf<Boolean?>(null) }
    var loading by remember { mutableStateOf(false) }
    var generatedKey by remember { mutableStateOf("") }
    var showKeyScreen by remember { mutableStateOf(false) }

    LaunchedEffect(myHardwareId) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc ->
                hasKey = !doc.getString("recoveryHash").isNullOrBlank()
            }
            .addOnFailureListener {
                hasKey = false
            }
    }

    if (showKeyScreen && generatedKey.isNotBlank()) {
        RecoveryKeyDisplayScreen(
            key = generatedKey,
            onDone = {
                showKeyScreen = false
                generatedKey = ""
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader(title = "Ключ восстановления", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        Text(
            text = when (hasKey) {
                true -> "Ключ восстановления создан. В целях безопасности в облаке хранится только его хэш, поэтому сам ключ нельзя показать повторно."
                false -> "Ключ восстановления ещё не создан."
                null -> "Проверка ключа..."
            },
            color = Color(0xFFF5F1FF),
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Если вы потеряли ключ или хотите заменить его, создайте новый. Старый ключ после этого перестанет действовать.",
            color = Color(0xFF9E95B8),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                if (!loading) {
                    loading = true
                    val key = RecoveryKey.generateKey()
                    val hash = RecoveryKey.hashKey(key)
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("recoveryHash" to hash), SetOptions.merge())
                        .addOnSuccessListener {
                            generatedKey = key
                            showKeyScreen = true
                            hasKey = true
                            loading = false
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Ошибка: ${it.message}", Toast.LENGTH_LONG).show()
                            loading = false
                        }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (hasKey == true) "Создать новый ключ" else "Создать ключ восстановления",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(theme.panel)
                .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                .clickable {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Lunveil ID", myPublicId))
                    Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
                }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Мой публичный ID", color = Color(0xFF9E95B8), fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(myPublicId, color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text("Копировать", color = theme.accentLight, fontSize = 13.sp)
        }
    }
}

@Composable
private fun DevicesSettingsSubScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit
) {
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
        SettingsHeader(title = "Устройства", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        InfoCard(
            label = "ID этого устройства",
            value = myHardwareId,
            onCopy = {
                clipboard.setPrimaryClip(ClipData.newPlainText("Device ID", myHardwareId))
                Toast.makeText(context, "ID устройства скопирован", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(Modifier.height(10.dp))

        InfoCard(
            label = "Публичный ID",
            value = myPublicId,
            onCopy = {
                clipboard.setPrimaryClip(ClipData.newPlainText("Public ID", myPublicId))
                Toast.makeText(context, "Публичный ID скопирован", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Сброс привязки устройства удалит сохранённый локально ID. Войти снова можно будет по ключу восстановления (если он у вас есть) или как новому пользователю.",
            color = Color(0xFF9E95B8),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )

        Spacer(Modifier.height(14.dp))

        if (!confirmReset) {
            Button(
                onClick = { confirmReset = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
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
                Text(
                    text = "Точно сбросить вход на этом устройстве?",
                    color = Color(0xFFF5F1FF),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { confirmReset = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.raised)
                    ) {
                        Text("Отмена", color = Color.White)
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
              