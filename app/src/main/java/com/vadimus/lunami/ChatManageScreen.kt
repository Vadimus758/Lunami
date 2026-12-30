package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ChatManageScreen(
    chatRoomId: String,
    myHardwareId: String,
    onBack: () -> Unit,
    onExitChat: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    var disappearing by remember { mutableStateOf(0L) }
    var savePhotosBlocked by remember { mutableStateOf(false) }
    var screenshotsBlocked by remember { mutableStateOf(false) }
    var inVault by remember { mutableStateOf(chatRoomId in SettingsPrefs.getVaultChats(context)) }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).get()
            .addOnSuccessListener { doc ->
                disappearing = doc.getLong("disappearingSeconds") ?: 0L
                savePhotosBlocked = doc.getBoolean("savePhotosBlocked") ?: false
                screenshotsBlocked = doc.getBoolean("screenshotsBlocked") ?: false
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Управление чатом", onBack)
        Spacer(Modifier.height(14.dp))

        SettingsActionButton(
            text = "Исчезающие сообщения: " + when {
                disappearing == 0L -> "выкл"
                disappearing < 60L -> "${disappearing} сек"
                disappearing < 3600L -> "${disappearing / 60} мин"
                else -> "${disappearing / 3600} ч"
            }
        ) {
            val next = when (disappearing) {
                0L -> 60L
                60L -> 300L
                300L -> 3600L
                3600L -> 86400L
                else -> 0L
            }
            disappearing = next
            db.collection("chats").document(chatRoomId)
                .update("disappearingSeconds", next)
            Toast.makeText(context, "Таймер обновлён", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))

        SettingsSwitchRow(
            title = "Запрет сохранения фото",
            subtitle = "Не сохранять фото из этого чата в галерею",
            checked = savePhotosBlocked
        ) { checked ->
            savePhotosBlocked = checked
            db.collection("chats").document(chatRoomId)
                .update("savePhotosBlocked", checked)
        }
        Spacer(Modifier.height(8.dp))

        SettingsSwitchRow(
            title = "Запрет скриншотов",
            subtitle = "Блокировать скриншоты и запись экрана в этом чате",
            checked = screenshotsBlocked
        ) { checked ->
            screenshotsBlocked = checked
            db.collection("chats").document(chatRoomId)
                .update("screenshotsBlocked", checked)
        }
        Spacer(Modifier.height(8.dp))

        SettingsActionButton(
            text = if (inVault) "Убрать из Лунного сейфа" else "Скрыть в Лунный сейф"
        ) {
            SettingsPrefs.toggleVaultChat(context, chatRoomId)
            inVault = chatRoomId in SettingsPrefs.getVaultChats(context)
            Toast.makeText(context, if (inVault) "Чат скрыт в сейф" else "Чат возвращён", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))

        SettingsActionButton("Закрепить / открепить") {
            SettingsPrefs.togglePinnedChat(context, chatRoomId)
            Toast.makeText(context, "Закрепление переключено", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Архивировать / разархивировать") {
            SettingsPrefs.toggleArchivedChat(context, chatRoomId)
            Toast.makeText(context, "Архив переключён", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Очистить историю", danger = true) {
            db.collection("chats").document(chatRoomId).collection("messages").get()
                .addOnSuccessListener { snap ->
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit()
                    Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
                }
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Удалить чат", danger = true) {
            db.collection("chats").document(chatRoomId).delete()
                .addOnSuccessListener {
                    Toast.makeText(context, "Чат удалён", Toast.LENGTH_SHORT).show()
                    onExitChat()
                }
        }
        Spacer(Modifier.height(24.dp))
    }
}