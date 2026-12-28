package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.google.firebase.firestore.Query

@Composable
fun ChatRoomScreen(
    myHardwareId: String,
    myNickname: String,
    myRealName: String,
    chatRoomId: String,
    chatName: String,
    isAppForeground: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var messages by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var forwardTarget by remember { mutableStateOf<ForwardItem?>(null) }
    var forwardWholeChat by remember { mutableStateOf(false) }

    DisposableEffect(chatRoomId) {
        val reg = db.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    messages = snap.documents.map { doc ->
                        mapOf(
                            "id" to doc.id,
                            "senderId" to doc.getString("senderId"),
                            "senderName" to (doc.getString("senderName") ?: doc.getString("senderNickname") ?: ""),
                            "text" to (doc.getString("text") ?: ""),
                            "fileName" to (doc.getString("fileName") ?: ""),
                            "fileUrl" to (doc.getString("fileUrl") ?: ""),
                            "timestamp" to (doc.getLong("timestamp") ?: 0L),
                            "forwarded" to (doc.getBoolean("forwarded") ?: false)
                        )
                    }
                }
            }
        onDispose { reg.remove() }
    }

    if (forwardTarget != null || forwardWholeChat) {
        ForwardSelectionDialog(
            sourceChatId = chatRoomId,
            singleMessage = forwardTarget,
            myHardwareId = myHardwareId,
            onDismiss = {
                forwardTarget = null
                forwardWholeChat = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.panel)
                .border(1.dp, theme.accent.copy(alpha = 0.15f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LunveilBackButton(onClick = onBack)
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(theme.raised),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = theme.accentLight)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(chatName.ifBlank { "@user" }, color = theme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Чат", color = theme.textSecondary, fontSize = 12.sp)
            }
            Text(
                text = "Переслать чат",
                color = theme.accentLight,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.raised)
                    .clickable { forwardWholeChat = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMine = msg["senderId"] == myHardwareId
                val text = msg["text"] as? String ?: ""
                val fileName = msg["fileName"] as? String ?: ""
                val forwarded = msg["forwarded"] as? Boolean ?: false
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isMine) theme.accent.copy(alpha = 0.25f) else theme.panel)
                            .border(1.dp, theme.accent.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                            .clickable {
                                forwardTarget = ForwardItem(
                                    id = msg["id"] as? String ?: "",
                                    senderName = msg["senderName"] as? String ?: "",
                                    text = text,
                                    fileName = fileName,
                                    fileUrl = msg["fileUrl"] as? String ?: "",
                                    timestamp = msg["timestamp"] as? Long ?: 0L
                                )
                            }
                            .padding(10.dp)
                    ) {
                        if (forwarded) {
                            Text("Переслано", color = theme.accentLight, fontSize = 10.sp)
                        }
                        Text(
                            text = text.ifBlank { fileName.ifBlank { "[Медиа]" } },
                            color = theme.textPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        ChatInputBar(
            inputText = inputText,
            onValueChange = { inputText = it },
            onAttachClick = {},
            isUploading = false,
            replyTo = null,
            onCancelReply = {},
            pendingAttachment = null,
            onCancelAttachment = {},
            onSend = {
                if (inputText.isNotBlank()) {
                    db.collection("chats").document(chatRoomId)
                        .collection("messages")
                        .add(
                            mapOf(
                                "senderId" to myHardwareId,
                                "senderName" to myRealName.ifBlank { myNickname },
                                "text" to inputText.trim(),
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                    inputText = ""
                }
            }
        )
    }
}