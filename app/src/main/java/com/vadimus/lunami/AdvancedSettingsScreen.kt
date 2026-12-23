package com.vadimus.lunami

import android.content.Context
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UI_PREFS = "lunami_ui_prefs"
private const val KEY_SHOW_STATUS = "show_status"
private const val KEY_HIDE_LAST_SEEN = "hide_last_seen"
private const val KEY_SOUND = "sound_enabled"
private const val KEY_VIBRATION = "vibration_enabled"
private const val KEY_QUIET_HOURS = "quiet_hours"
private const val KEY_AUTO_DELETE_DAYS = "auto_delete_days"

private fun genPublicId(): String {
    val part1 = (1000..9999).random()
    val part2 = (1000..9999).random()
    return "$part1-$part2"
}

private fun clearStoredDeviceId(context: Context) {
    val names = listOf("lunami_prefs", "device_auth", "app_prefs", "Lunami")
    val keys = listOf("hardware_id", "device_id", "my_id", "stored_id", "hw_id")
    for (name in names) {
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (key in keys) {
            editor.remove(key)
        }
        editor.apply()
    }
}

@Composable
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()

    val uiPrefs = remember {
        context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE)
    }

    var currentPublicId by remember(myPublicId) { mutableStateOf(myPublicId) }
    var isInvisible by remember { mutableStateOf(false) }

    var showStatus by remember { mutableStateOf(uiPrefs.getBoolean(KEY_SHOW_STATUS, true)) }
    var hideLastSeen by remember { mutableStateOf(uiPrefs.getBoolean(KEY_HIDE_LAST_SEEN, false)) }
    var soundEnabled by remember { mutableStateOf(uiPrefs.getBoolean(KEY_SOUND, true)) }
    var vibrationEnabled by remember { mutableStateOf(uiPrefs.getBoolean(KEY_VIBRATION, true)) }
    var quietHours by remember { mutableStateOf(uiPrefs.getBoolean(KEY_QUIET_HOURS, false)) }
    var autoDeleteDays by remember { mutableStateOf(uiPrefs.getInt(KEY_AUTO_DELETE_DAYS, 0)) }

    var biometricEnabled by remember { mutableStateOf(BiometricPrefs.isEnabled(context)) }
    var biometricTimeout by remember { mutableStateOf(BiometricPrefs.getTimeoutSeconds(context)) }
    var flagSecure by remember { mutableStateOf(BiometricPrefs.isFlagSecure(context)) }

    var showRegenKeyDialog by remember { mutableStateOf(false) }
    var newKeyToShow by remember { mutableStateOf<String?>(null) }
    var showChangeIdDialog by remember { mutableStateOf(false) }
    var showResetDeviceDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(myHardwareId) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc ->
                isInvisible = doc.getBoolean("isInvisible") ?: false
            }
    }

    if (newKeyToShow != null) {
        RecoveryKeyDisplayScreen(
            key = newKeyToShow!!,
            onDone = { newKeyToShow = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Настройки",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        SettingsSectionCard(title = "Безопасность") {
            SettingRow(
                title = "Вход по отпечатку / лицу",
                subtitle = "При запуске или возврате в приложение",
                trailing = {
                    Switch(
                        checked = biometricEnabled,
                        onCheckedChange = { checked ->
                            if (checked && !BiometricAuthHelper.isAnyAuthAvailable(context)) {
                                Toast.makeText(
                                    context,
                                    "Сначала настройте отпечаток или экран блокировки в телефоне",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                biometricEnabled = checked
                                BiometricPrefs.setEnabled(context, checked)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            val timeoutOptions = listOf(0, 30, 60, 300)
            val timeoutLabel = when (biometricTimeout) {
                0 -> "Сразу"
                30 -> "30 секунд"
                60 -> "1 минута"
                else -> "5 минут"
            }
            SettingRow(
                title = "Блокировать после сворачивания",
                subtitle = "Таймаут: $timeoutLabel",
                onClick = {
                    val idx = timeoutOptions.indexOf(biometricTimeout).coerceAtLeast(0)
                    val next = timeoutOptions[(idx + 1) % timeoutOptions.size]
                    biometricTimeout = next
                    BiometricPrefs.setTimeoutSeconds(context, next)
                },
                trailing = {
                    Text("▸", color = Lilac, fontSize = 18.sp)
                }
            )

            SettingRow(
                title = "Защита от скриншотов",
                subtitle = "Запрет снимков экрана в приложении",
                trailing = {
                    Switch(
                        checked = flagSecure,
                        onCheckedChange = { checked ->
                            flagSecure = checked
                            BiometricPrefs.setFlagSecure(context, checked)
                            val activity = context.findActivity()
                            if (checked) {
                                activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                            } else {
                                activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Перегенерировать ключ восстановления",
                subtitle = "Старый ключ перестанет действовать",
                onClick = { showRegenKeyDialog = true },
                trailing = {
                    Text("Сменить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )
        }

        SettingsSectionCard(title = "Приватность и анонимность") {
            SettingRow(
                title = "Невидимка",
                subtitle = "Скрывать статус «В сети» от других",
                trailing = {
                    Switch(
                        checked = isInvisible,
                        onCheckedChange = { checked ->
                            isInvisible = checked
                            db.collection("users").document(myHardwareId)
                                .set(mapOf("isInvisible" to checked), SetOptions.merge())
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Показывать статус «В сети»",
                subtitle = "Локальная настройка отображения",
                trailing = {
                    Switch(
                        checked = showStatus,
                        onCheckedChange = { checked ->
                            showStatus = checked
                            uiPrefs.edit().putBoolean(KEY_SHOW_STATUS, checked).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Скрывать «был(а) недавно»",
                subtitle = "Не показывать время последнего визита",
                trailing = {
                    Switch(
                        checked = hideLastSeen,
                        onCheckedChange = { checked ->
                            hideLastSeen = checked
                            uiPrefs.edit().putBoolean(KEY_HIDE_LAST_SEEN, checked).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Сменить публичный ID",
                subtitle = "Текущий: $currentPublicId",
                onClick = { showChangeIdDialog = true },
                trailing = {
                    Text("Изменить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )
        }

        SettingsSectionCard(title = "Звук и уведомления") {
            SettingRow(
                title = "Звук сообщений",
                trailing = {
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { checked ->
                            soundEnabled = checked
                            uiPrefs.edit().putBoolean(KEY_SOUND, checked).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Вибрация",
                trailing = {
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = { checked ->
                            vibrationEnabled = checked
                            uiPrefs.edit().putBoolean(KEY_VIBRATION, checked).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )

            SettingRow(
                title = "Тихие часы",
                subtitle = "Не беспокоить с 23:00 до 08:00",
                trailing = {
                    Switch(
                        checked = quietHours,
                        onCheckedChange = { checked ->
                            quietHours = checked
                            uiPrefs.edit().putBoolean(KEY_QUIET_HOURS, checked).apply()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VioletColor,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Raised
                        )
                    )
                }
            )
        }

        SettingsSectionCard(title = "Данные и кэш") {
            val deleteLabel = when (autoDeleteDays) {
                7 -> "7 дней"
                30 -> "30 дней"
                else -> "Выключено"
            }
            SettingRow(
                title = "Автоудаление кэша медиа",
                subtitle = "Текущий режим: $deleteLabel",
                onClick = {
                    autoDeleteDays = when (autoDeleteDays) {
                        0 -> 7
                        7 -> 30
                        else -> 0
                    }
                    uiPrefs.edit().putInt(KEY_AUTO_DELETE_DAYS, autoDeleteDays).apply()
                },
                trailing = {
                    Text("▸", color = Lilac, fontSize = 18.sp)
                }
            )

            SettingRow(
                title = "Очистить локальный кэш",
                subtitle = "Временные файлы и превью",
                onClick = {
                    try {
                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                        Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Ошибка очистки: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                trailing = {
                    Text("Очистить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )
        }

        SettingsSectionCard(title = "Аккаунт и устройство") {
            SettingRow(
                title = "Публичный ID",
                subtitle = currentPublicId,
                trailing = {
                    Text("QR", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )

            SettingRow(
                title = "Сбросить устройство",
                subtitle = "Выйти из текущего аккаунта на этом устройстве",
                onClick = { showResetDeviceDialog = true },
                trailing = {
                    Text("Выйти", color = Color(0xFFFFB74D), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )

            SettingRow(
                title = "Удалить аккаунт",
                subtitle = "Удалить профиль из Firestore и выйти",
                onClick = { showDeleteAccountDialog = true },
                trailing = {
                    Text("Удалить", color = Color(0xFFFF6B81), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            )
        }

        SettingsSectionCard(title = "О приложении") {
            SettingRow(
                title = "Lunveil",
                subtitle = "Версия 1.0.0 · Анонимный мессенджер",
                trailing = {}
            )
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showRegenKeyDialog) {
        AlertDialog(
            onDismissRequest = { showRegenKeyDialog = false },
            title = { Text("Новый ключ восстановления?") },
            text = { Text("Старый ключ сразу перестанет работать. Новый ключ нужно сохранить.") },
            confirmButton = {
                TextButton(onClick = {
                    showRegenKeyDialog = false
                    val key = RecoveryKey.generateKey()
                    val hash = RecoveryKey.hashKey(key)
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("recoveryHash" to hash), SetOptions.merge())
                        .addOnSuccessListener {
                            newKeyToShow = key
                        }
                }) {
                    Text("Создать", color = VioletColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegenKeyDialog = false }) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }

    if (showChangeIdDialog) {
        AlertDialog(
            onDismissRequest = { showChangeIdDialog = false },
            title = { Text("Сменить публичный ID?") },
            text = { Text("По старому ID вас больше нельзя будет найти в поиске.") },
            confirmButton = {
                TextButton(onClick = {
                    showChangeIdDialog = false
                    val newId = genPublicId()
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("publicId" to newId), SetOptions.merge())
                        .addOnSuccessListener {
                            currentPublicId = newId
                            Toast.makeText(
                                context,
                                "Новый ID: $newId",
                                Toast.LENGTH_LONG
                            ).show()
                            val activity = context.findActivity()
                            scope.launch {
                                delay(600L)
                                activity?.recreate()
                            }
                        }
                }) {
                    Text("Сменить", color = VioletColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeIdDialog = false }) {
                    Text("Отмена", color = Color.G