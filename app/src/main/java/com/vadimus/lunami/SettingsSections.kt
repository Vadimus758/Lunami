package com.vadimus.lunami

import android.content.Context
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun SettingsSecuritySection(
    context: Context,
    biometricEnabled: Boolean,
    onBiometricChange: (Boolean) -> Unit,
    biometricTimeout: Int,
    onTimeoutChange: (Int) -> Unit,
    flagSecure: Boolean,
    onFlagSecureChange: (Boolean) -> Unit,
    onRegenKeyClick: () -> Unit
) {
    SettingsSectionCard(title = "Безопасность") {
        SettingRow(
            title = "Вход по отпечатку / лицу",
            subtitle = "При запуске или возврате в приложение",
            trailing = {
                Switch(
                    checked = biometricEnabled,
                    onCheckedChange = onBiometricChange,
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
                onTimeoutChange(next)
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
                    onCheckedChange = onFlagSecureChange,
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
            onClick = onRegenKeyClick,
            trailing = {
                Text("Сменить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
    }
}

@Composable
fun SettingsPrivacySection(
    isInvisible: Boolean,
    onInvisibleChange: (Boolean) -> Unit,
    showStatus: Boolean,
    onShowStatusChange: (Boolean) -> Unit,
    hideLastSeen: Boolean,
    onHideLastSeenChange: (Boolean) -> Unit,
    currentPublicId: String,
    onChangeIdClick: () -> Unit
) {
    SettingsSectionCard(title = "Приватность и анонимность") {
        SettingRow(
            title = "Невидимка",
            subtitle = "Скрывать статус «В сети» от других",
            trailing = {
                Switch(
                    checked = isInvisible,
                    onCheckedChange = onInvisibleChange,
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
                    onCheckedChange = onShowStatusChange,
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
                    onCheckedChange = onHideLastSeenChange,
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
            onClick = onChangeIdClick,
            trailing = {
                Text("Изменить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
    }
}

@Composable
fun SettingsSoundSection(
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    vibrationEnabled: Boolean,
    onVibrationChange: (Boolean) -> Unit,
    quietHours: Boolean,
    onQuietHoursChange: (Boolean) -> Unit
) {
    SettingsSectionCard(title = "Звук и уведомления") {
        SettingRow(
            title = "Звук сообщений",
            trailing = {
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onSoundChange,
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
                    onCheckedChange = onVibrationChange,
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
                    onCheckedChange = onQuietHoursChange,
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
}

@Composable
fun SettingsDataSection(
    context: Context,
    autoDeleteDays: Int,
    onAutoDeleteChange: (Int) -> Unit,
    onClearCache: () -> Unit
) {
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
                val newDays = when (autoDeleteDays) {
                    0 -> 7
                    7 -> 30
                    else -> 0
                }
                onAutoDeleteChange(newDays)
            },
            trailing = {
                Text("▸", color = Lilac, fontSize = 18.sp)
            }
        )

        SettingRow(
            title = "Очистить локальный кэш",
            subtitle = "Временные файлы и превью",
            onClick = onClearCache,
            trailing = {
                Text("Очистить", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
    }
}

@Composable
fun SettingsAccountSection(
    currentPublicId: String,
    onResetDeviceClick: () -> Unit,
    onDeleteAccountClick: () -> Unit
) {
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
            onClick = onResetDeviceClick,
            trailing = {
                Text("Выйти", color = Color(0xFFFFB74D), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )

        SettingRow(
            title = "Удалить аккаунт",
            subtitle = "Удалить профиль из Firestore и выйти",
            onClick = onDeleteAccountClick,
            trailing = {
                Text("Удалить", color = Color(0xFFFF6B81), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
    }
}