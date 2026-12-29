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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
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
    val globalTheme = ThemeManager.currentTheme

    var messages by remember { mutableStateOf<List<ChatMessageUi>>(emptyList()) }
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
    val textPrimary = chatTheme?.textPrimary ?: globalTheme.textPrimary
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val accentLight = chatTheme?.accentLight ?: globalTheme.accentLight
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.15f)

    DisposableEffect(chatRoomId) {
        val regChat = db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, _ -> chatThemeId = doc?.getString("chatTheme") }
        val regMsg = db.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    messages = snap.documents.map { doc ->
                        val d = doc.data ?: emptyMap()
                        val senderId = d["senderId"] as? String ?: ""
                        val readBy = (d["readBy"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                        ChatMessageUi(
                            id = doc.id,
                            senderId = senderId,
                            senderName = (d["senderName"] as? String) ?: (d["senderNickname"] as? String) ?: "",
                            text = d["text"] as? String ?: "",
                            fileName = d["fileName"] as? String ?: "",
                            fileUrl = d["fileUrl"] as? String ?: "",
                            fileSize = readLongSafeInfo(d["fileSize"]),
                            timestamp = readLongSafeInfo(d["timestamp"]),
                            forwarded = d["forwarded"] as? Boolean ?: false,
                            read = senderId == myHardwareId && readBy.isNotEmpty()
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
        Column(Modifier.fillMaxSize().background(bgBrush)) {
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
                    modifier = Modifier.size(38.dp).clip(CircleShape)
                        .background(chatTheme?.bubbleOther ?: globalTheme.raised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = accentLight)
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
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(messages, key = { _, m -> m.id.ifBlank { m.hashCode().toString() } }) { index, msg ->
                    val prevTs = if (index > 0) messages[index - 1].timestamp else 0L
                    val showDate = index == 0 || chatFormatDate(prevTs) != chatFormatDate(msg.timestamp)
                    Column {
                        if (showDate && msg.timestamp > 0L) {
                            Box(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chatFormatDate(msg.timestamp),
                                    color = textSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(panelColor.copy(alpha = 0.8f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        val isMine = msg.senderId == myHardwareId
                        ChatMessageBubble(
                            msg = msg,
                            isMine = isMine,
                            chatTheme = chatTheme,
                            globalTheme = globalTheme,
                            isFavorite = msg.id in favorites,
                            menuExpanded = menuMessageId == msg.id,
                            onDismissMenu = { menuMessageId = null },
                            onOpenMenu = { menuMessageId = msg.id },
                            onForward = {
                                forwardTarget = ForwardItem(
                                    id = msg.id,
                                    senderName = msg.senderName,
                                    text = msg.text,
                                    fileName = msg.fileName,
                                    fileUrl = msg.fileUrl,
                                    timestamp = msg.timestamp
                                )
                                menuMessageId = null
                            },
                            onToggleFavorite = {
                                SettingsPrefs.toggleFavorite(context, chatRoomId, msg.id)
                                favorites = SettingsPrefs.getFavorites(context, chatRoomId)
                                menuMessageId = null
                            }
                        )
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