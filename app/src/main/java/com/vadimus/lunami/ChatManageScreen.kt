package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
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
    var showForward by remember { mutableStateOf(false) }

    if (showForward) {
        ForwardSelectionDialog(
            sourceChatId = chatRoomId,
            singleMessage = null,
            myHardwareId = myHardwareId,
            onDismiss = { showForward = false }
        )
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

        SettingsActionButton("Переслать чат / фрагмент") { showForward = true }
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