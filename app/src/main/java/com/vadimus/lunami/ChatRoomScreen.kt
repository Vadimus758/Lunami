package com.vadimus.lunami

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@OptIn(ExperimentalFoundationApi::class)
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
    val globalTheme = ThemeManager.currentTheme

    var messages by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var forwardTarget by remember { mutableStateOf<ForwardItem?>(null) }
    var showInfo by remember { mutableStateOf(false) }
    var chatThemeId by remember { mutableStateOf<String?>(null) }
    var menuMessageId by remember { mutableStateOf<String?>(null) }
    var favorites by remember { mutableStateOf(SettingsPrefs.getFavorites(context, chatRoomId)) }

    val chatTheme: ChatTheme? = chatThemeId?.let { ChatThemeManager.get(it) }

    val bgBrush: Brush = chatTheme?.background
        ?: Brush.verticalGradient(listOf(globalTheme.background, globalTheme.background))
    val panelColor = chatTheme?.panel ?: globalTheme.panel
    val accentColor = chatTheme?.accent ?: globalTheme.accent
    val accentLightColor = chatTheme?.accentLight ?: globalTheme.accentLight
    val textPrimary = chatTheme?.textPrimary ?: globalTheme.textPrimary
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val bubbleMineColor = chatTheme?.bubbleMine ?: globalTheme.accent.copy(alpha = 0.25f)
    val bubbleOtherColor = chatTheme?.bubbleOther ?: globalTheme.panel
    val bubbleMineText = chatTheme?.bubbleMineText ?: textPrimary
    val bubbleOtherText = chatTheme?.bubbleOtherText ?: textPrimary
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.18f)

    DisposableEffect(chatRoomId) {
        val regChat = db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, _ ->
                chatThemeId = doc?.getString("chatTheme")
            }
        val regMsg = db.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    messages = snap.documents.map { doc ->
                        val d = doc.data ?: emptyMap()
                        mapOf(
                            "id" to doc.id,
                            "senderId" to (d["senderId"] as? String ?: ""),
                            "senderName" to ((d["senderName"] as? String)
                                ?: (d["senderNickname"] as? String) ?: ""),
                            "text" to (d["text"] as? String ?: ""),
                            "fileName" to (d["fileName"] as? String ?: ""),
                            "fileUrl" to (d["fileUrl"] as? String ?: ""),
                            "timestamp" to readLongSafe(d["timestamp"]),
                            "forwarded" to (d["forwarded"] as? Boolean ?: false)
                        )
                    }
                }
            }
        onDispose {
            regChat.remove()
            regMsg.remove()
        }
    }

    if (showInfo) {
        ChatInfoScreen(
            chatRoomId = chatRoomId,
            chatName = chatName,
            myHardwareId = myHardwareId,
            onBack = { showInfo = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(panelColor)
                    .border(1.dp, borderColor)
                    .clickable { showInfo = true }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LunveilBackButton(onClick = onBack)
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(chatTheme?.bubbleOther ?: globalTheme.raised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = accentLightColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        chatName.ifBlank { "@user" },
                        color = textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = chatTheme?.title ?: "Тема: как в приложении",
                        color = textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    messages,
                    key = { it["id"] as? String ?: it.hashCode().toString() }
                ) { msg ->
                    val msgId = msg["id"] as? String ?: ""
                    val isMine = msg["senderId"] == myHardwareId
                    val text = msg["text"] as? String ?: ""
                    val fileName = msg["fileName"] as? String ?: ""
                    val fileUrl = msg["fileUrl"] as? String ?: ""
                    val forwarded = msg["forwarded"] as? Boolean ?: false

                    Box {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isMine) bubbleMineColor else bubbleOtherColor)
                                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = {
                                        forwardTarget = ForwardItem(
                                            id = msgId,
                                            senderName = msg["senderName"] as? String ?: "",
                                            text = text,
                                            fileName = fileName,
                                            fileUrl = fileUrl,
                                            timestamp = msg["timestamp"] as? Long ?: 0L
                                        )
                                    },
                                    onLongClick = { menuMessageId = msgId }
                                )
                                .padding(10.dp)
                        ) {
                            if (forwarded) {
                                Text(
                                    "Переслано",
                                    color = if (isMine) bubbleMineText.copy(alpha = 0.8f)
                                    else accentLightColor,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = text.ifBlank {
                                    fileName.ifBlank {
                                        if (fileUrl.isNotBlank()) "[Медиа]" else ""
                                    }
                                },
                                color = if (isMine) bubbleMineText else bubbleOtherText,
                                fontSize = 14.sp
                            )
                        }

                        DropdownMenu(
                            expanded = menuMessageId == msgId,
                            onDismissRequest = { menuMessageId = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Переслать") },
                                onClick = {
                                    forwardTarget = ForwardItem(
                                        id = msgId,
                                        senderName = msg["senderName"] as? String ?: "",
                                        text = text,
                                        fileName = fileName,
                                        fileUrl = fileUrl,
                                        timestamp = msg["timestamp"] as? Long ?: 0L
                                    )
                                    menuMessageId = null
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (msgId in favorites) "Убрать из избранного"
                                        else "В избранное"
                                    )
                                },
                                onClick = {
                                    SettingsPrefs.toggleFavorite(context, chatRoomId, msgId)
                                    favorites = SettingsPrefs.getFavorites(context, chatRoomId)
                                    menuMessageId = null
                                }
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

    forwardTarget?.let { target ->
        ForwardSelectionDialog(
            sourceChatId = null,
            singleMessage = target,
            myHardwareId = myHardwareId,
            onDismiss = { forwardTarget = null }
        )
    }
}

private fun readLongSafe(value: Any?): Long = when (value) {
    is Long -> value
    is Int -> value.toLong()
    is com.google.firebase.Timestamp -> value.toDate().time
    is java.util.Date -> value.time
    else -> 0L
}