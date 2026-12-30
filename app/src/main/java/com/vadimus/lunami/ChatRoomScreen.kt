package com.vadimus.lunami

import android.widget.Toast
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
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
    val listState = rememberLazyListState()

    var messages by remember { mutableStateOf<List<ChatMessageUi>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showManage by remember { mutableStateOf(false) }
    var headerMenu by remember { mutableStateOf(false) }
    var chatThemeId by remember { mutableStateOf<String?>(null) }
    var chatDisappearingSeconds by remember { mutableStateOf(0L) }
    var menuMessageId by remember { mutableStateOf<String?>(null) }
    var favorites by remember { mutableStateOf(SettingsPrefs.getFavorites(context, chatRoomId)) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var forwardSingle by remember { mutableStateOf<ForwardItem?>(null) }
    var forwardBatch by remember { mutableStateOf<List<ForwardItem>?>(null) }
    var displayName by remember { mutableStateOf(chatName) }
    var otherStatus by remember { mutableStateOf("") }

    val sync = AppIconManager.isSyncWithTheme(context)
    val defaultChatThemeId = if (sync) SettingsPrefs.getDefaultChatTheme(context) else ""
    val effectiveChatThemeId = chatThemeId ?: defaultChatThemeId.ifBlank { null }
    val chatTheme: ChatTheme? = effectiveChatThemeId?.let { ChatThemeManager.get(it) }
    val tickStyle = ThemeManager.tickStyle

    val bgBrush: Brush = chatTheme?.background
        ?: Brush.verticalGradient(listOf(globalTheme.background, globalTheme.background))
    val panelColor = chatTheme?.panel ?: globalTheme.panel
    val textPrimary = chatTheme?.textPrimary ?: globalTheme.textPrimary
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val accentLight = chatTheme?.accentLight ?: globalTheme.accentLight
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.15f)

    DisposableEffect(chatRoomId) {
        val regChat = db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, _ ->
                chatThemeId = doc?.getString("chatTheme")
                chatDisappearingSeconds = doc?.getLong("disappearingSeconds") ?: 0L
            }
        val regMsg = db.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val now = System.currentTimeMillis()
                    messages = snap.documents.mapNotNull { doc ->
                        val d = doc.data ?: emptyMap()
                        val expiresAt = readLongSafeInfo(d["expiresAt"])
                        if (expiresAt > 0L && expiresAt < now) return@mapNotNull null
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
                            read = senderId == myHardwareId && readBy.any { it != myHardwareId },
                            readBy = readBy
                        )
                    }
                }
            }
        onDispose { regChat.remove(); regMsg.remove() }
    }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { doc ->
            val participants = doc.get("participants") as? List<*>
            val other = participants?.mapNotNull { it as? String }?.firstOrNull { it != myHardwareId }
            if (other != null) {
                db.collection("users").document(other).get().addOnSuccessListener { u ->
                    val nick = u.getString("nickname") ?: ""
                    val real = u.getString("realName") ?: ""
                    val pub = u.getString("publicId") ?: ""
                    displayName = real.ifBlank { nick }.ifBlank { pub }.ifBlank { chatName.ifBlank { "@user" } }
                    val online = u.getBoolean("isOnline") ?: false
                    val mode = u.getString("statusMode") ?: "online"
                    val lastSeen = readLongSafeInfo(u.get("lastSeen"))
                    otherStatus = when (mode) {
                        "hidden" -> "Скрыто"
                        "recent" -> "Недавно"
                        else -> if (online) "В сети" else getStatusText(false, lastSeen, false)
                    }
                }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(messages, isAppForeground) {
        if (!isAppForeground) return@LaunchedEffect
        val unread = messages.filter { it.senderId != myHardwareId && myHardwareId !in it.readBy }
        if (unread.isNotEmpty()) {
            val batch = db.batch()
            unread.forEach { msg ->
                batch.update(
                    db.collection("chats").document(chatRoomId).collection("messages").document(msg.id),
                    "readBy", FieldValue.arrayUnion(myHardwareId)
                )
            }
            batch.commit()
        }
    }

    val displayed = if (searchMode && searchQuery.isNotBlank()) {
        messages.filter { it.text.contains(searchQuery, true) || it.fileName.contains(searchQuery, true) }
    } else messages

    if (showInfo) {
        ChatInfoScreen(
            chatRoomId = chatRoomId,
            chatName = displayName,
            myHardwareId = myHardwareId,
            onBack = { showInfo = false },
            onOpenMessage = { id ->
                showInfo = false
                searchMode = true
                searchQuery = messages.firstOrNull { it.id == id }?.text ?: ""
            }
        )
        return
    }
    if (showTheme) {
        ChatThemeScreen(chatRoomId, chatThemeId, { showTheme = false }, { chatThemeId = it })
        return
    }
    if (showManage) {
        ChatManageScreen(chatRoomId, myHardwareId, { showManage = false }, onBack)
        return
    }

    Column(Modifier.fillMaxSize().background(bgBrush)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(panelColor).border(1.dp, borderColor)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LunveilBackButton(
                onClick = {
                    when {
                        selectionMode -> { selectionMode = false; selectedIds = emptySet() }
                        searchMode -> { searchMode = false; searchQuery = "" }
                        else -> onBack()
                    }
                },
                chatTheme = chatTheme
            )
            Spacer(Modifier.width(10.dp))

            if (selectionMode) {
                Text("Выбрано: ${selectedIds.size}", color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            } else if (searchMode) {
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(panelColor).border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                        textStyle = TextStyle(color = textPrimary, fontSize = 14.sp),
                        singleLine = true,
                        cursorBrush = SolidColor(accentLight),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) Text("Поиск по сообщениям...", color = textSecondary, fontSize = 14.sp)
                            inner()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, "Очистить", tint = textSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            } else {
                Box(Modifier.size(38.dp).clip(CircleShape).background(chatTheme?.bubbleOther ?: globalTheme.raised), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = accentLight)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).clickable { showInfo = true }) {
                    Text(displayName.ifBlank { "@user" }, color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (otherStatus.isNotBlank()) {
                        Text(otherStatus, color = textSecondary, fontSize = 11.sp)
                    }
                }
                Box {
                    IconButton(onClick = { headerMenu = true }) {
                        Icon(Icons.Default.MoreVert, "Меню чата", tint = textPrimary)
                    }
                    DropdownMenu(expanded = headerMenu, onDismissRequest = { headerMenu = false }) {
                        DropdownMenuItem(text = { Text("Поиск") }, onClick = { headerMenu = false; searchMode = true })
                        DropdownMenuItem(text = { Text("Тема чата") }, onClick = { headerMenu = false; showTheme = true })
                        DropdownMenuItem(text = { Text("Управление чатом") }, onClick = { headerMenu = false; showManage = true })
                        DropdownMenuItem(text = { Text("Закрепить / открепить") }, onClick = {
                            headerMenu = false
                            SettingsPrefs.togglePinnedChat(context, chatRoomId)
                            Toast.makeText(context, "Закрепление переключено", Toast.LENGTH_SHORT).show()
                        })
                        DropdownMenuItem(text = { Text("В архив / из архива") }, onClick = {
                            headerMenu = false
                            SettingsPrefs.toggleArchivedChat(context, chatRoomId)
                            Toast.makeText(context, "Архив переключён", Toast.LENGTH_SHORT).show()
                        })
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            itemsIndexed(displayed, key = { _, m -> m.id.ifBlank { m.hashCode().toString() } }) { index, msg ->
                val prevTs = if (index > 0) displayed[index - 1].timestamp else 0L
                val showDate = index == 0 || chatFormatDate(prevTs) != chatFormatDate(msg.timestamp)
                Column {
                    if (showDate && msg.timestamp > 0L) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = chatFormatDate(msg.timestamp),
                                color = textSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.clip(RoundedCornerShape(12.dp))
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
                        selectionMode = selectionMode,
                        selected = msg.id in selectedIds,
                        tickStyle = tickStyle,
                        onDismissMenu = { menuMessageId = null },
                        onOpenMenu = { menuMessageId = msg.id },
                        onToggleSelect = {
                            selectedIds = if (msg.id in selectedIds) selectedIds - msg.id else selectedIds + msg.id
                        },
                        onStartSelection = {
                            selectionMode = true
                            selectedIds = setOf(msg.id)
                            menuMessageId = null
                        },
                        onForward = {
                            forwardSingle = ForwardItem(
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

        if (selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth().background(panelColor).border(1.dp, borderColor)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Переслать выбранные (${selectedIds.size})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(globalTheme.accent)
                        .clickable {
                            val items = messages.filter { it.id in selectedIds }.map {
                                ForwardItem(it.id, it.senderName, it.text, it.fileName, it.fileUrl, it.timestamp)
                            }
                            if (items.isNotEmpty()) forwardBatch = items
                            selectionMode = false
                            selectedIds = emptySet()
                        }
                        .padding(vertical = 12.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    "Отмена",
                    color = textSecondary,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                        .clickable { selectionMode = false; selectedIds = emptySet() }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        } else {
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
                        val now = System.currentTimeMillis()
                        db.collection("chats").document(chatRoomId).collection("messages").add(
                            mapOf(
                                "senderId" to myHardwareId,
                                "senderName" to myRealName.ifBlank { myNickname },
                                "text" to inpu