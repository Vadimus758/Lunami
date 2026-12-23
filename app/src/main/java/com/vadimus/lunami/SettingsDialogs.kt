package com.vadimus.lunami

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun SettingsDialogs(
    showRegenKeyDialog: Boolean,
    onDismissRegenKey: () -> Unit,
    onConfirmRegenKey: () -> Unit,
    showChangeIdDialog: Boolean,
    onDismissChangeId: () -> Unit,
    onConfirmChangeId: () -> Unit,
    showResetDeviceDialog: Boolean,
    onDismissResetDevice: () -> Unit,
    onConfirmResetDevice: () -> Unit,
    showDeleteAccountDialog: Boolean,
    onDismissDeleteAccount: () -> Unit,
    onConfirmDeleteAccount: () -> Unit
) {
    if (showRegenKeyDialog) {
        AlertDialog(
            onDismissRequest = onDismissRegenKey,
            title = { Text("Новый ключ восстановления?") },
            text = { Text("Старый ключ сразу перестанет работать. Новый ключ нужно сохранить.") },
            confirmButton = {
                TextButton(onClick = onConfirmRegenKey) {
                    Text("Создать", color = VioletColor)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRegenKey) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }

    if (showChangeIdDialog) {
        AlertDialog(
            onDismissRequest = onDismissChangeId,
            title = { Text("Сменить публичный ID?") },
            text = { Text("По старому ID вас больше нельзя будет найти в поиске.") },
            confirmButton = {
                TextButton(onClick = onConfirmChangeId) {
                    Text("Сменить", color = VioletColor)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissChangeId) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }

    if (showResetDeviceDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetDevice,
            title = { Text("Сбросить устройство?") },
            text = { Text("Приложение выйдет из аккаунта. Войти снова можно будет по ключу восстановления или как новый пользователь.") },
            confirmButton = {
                TextButton(onClick = onConfirmResetDevice) {
                    Text("Выйти", color = Color(0xFFFFB74D))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissResetDevice) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteAccount,
            title = { Text("Удалить аккаунт?") },
            text = { Text("Профиль будет удалён из Firestore без возможности восстановления.") },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteAccount) {
                    Text("Удалить", color = Color(0xFFFF6B81))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteAccount) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }
}