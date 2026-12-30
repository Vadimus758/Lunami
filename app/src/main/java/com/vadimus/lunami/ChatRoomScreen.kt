package com.vadimus.lunami

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
    val activity = context as? Activity

    var messages by remember { mutableStateOf<List<ChatMessageUi>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showManage by remember { mutableStateOf(false) }
    var chatThemeId by remember { mutableStateOf<String?>(null) }
    var chatDisappearingSeconds by remember { mutableStateOf(0L) }
    var chatScreenshotsBlocked by remember { mutableStateOf(false) }
    var menuMessageId by remember { mutableStateOf<String?>(null) }
    var favorites by remember { mutableStateOf(SettingsPrefs.getFavorites(context, chatRoomId)) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var forwardSingle by remember { mutableStateOf<ForwardItem?>(null) }
    var forwardBatch by remember { mutableStateOf<List<ForwardItem>?>(null) }
    var replyTarget by remember { mutableStateOf<ChatMessageUi?>(null) }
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
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.15f)

    DisposableEffect(chatScreenshotsBlocked, activity) {
        if (activity != null) {
            if (chatScreenshotsBlocked) {
                activity.window.setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
                )
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    DisposableEffect(chatRoomId) {
        val regChat = db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, _ ->
                chatThemeId = doc?.getString("chatTheme")
                chatDisappearingSeconds = doc?.getLong("disappearingSeconds") ?: 0L
                chatScreenshotsBlocked = doc?.getBoolean("screenshotsBlocked") ?: false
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
                            readBy = readBy,
                            replyToSender = d["replyToSender"] as? String ?: "",
                            replyToText = d["replyToText"] as? String ?: ""
                        )
                    }
                }
            }
        onDispose {
            regChat.remove()
            regMsg.remove()
        }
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
        ChatHeaderBar(
            chatName = displayName,
            otherStatus = otherStatus,
            chatRoomId = chatRoomId,
            chatTheme = chatTheme,
            globalTheme = globalTheme,
            selectionMode = selectionMode,
            selectedCount = selectedIds.size,
            searchMode = searchMode,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onBackClick = {
                when {
                    selectionMode -> { selectionMode = false; selectedIds = emptySet() }
                    searchMode -> { searchMode = false; searchQuery = "" }
                    else -> onBack()
                }
            },
            onOpenInfo = { showInfo = true },
            onStartSearch = { searchMode = true },
            onStartTheme = { showTheme = true },
            onStartManage = { showManage = true }
        )

        ChatMessagesList(
            messages = displayed,
            myHardwareId = myHardwareId,
            chatTheme = chatTheme,
            globalTheme = globalTheme,
            favorites = favorites,
            menuMessageId = menuMessageId,
            selectionMode = selectionMode,
            selectedIds = selectedIds,
            tickStyle = tickStyle,
            listState = listState,
            onMenuOpen = { menuMessageId = it },
            onMenuDismiss = { menuMessageId = null },
            onToggleSelect = { id ->
                selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
            },
            onStartSelection = { id ->
                selectionMode = true
                selectedIds = setOf(id)
                menuMessageId = null
            },
            onReply = { msg ->
                replyTarget = msg
                menuMessageId = null
            },
            onForward = { msg ->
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
            onToggleFavorite = { id ->
                SettingsPrefs.toggleFavorite(context, chatRoomId, id)
                favorites = SettingsPrefs.getFavorites(context, chatRoomId)
                menuMessageId = null
            },
            modifier = Modifier.weight(1f)
        )

        if (selectionMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(panelColor)
                    .border(1.dp, borderColor)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Переслать выбранные (${selectedIds.size})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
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
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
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
                replyTo = replyTarget,
                onCancelReply = { replyTarget = null },
                pendingAttachment = null,
                onCancelAttachment = {},
                onSend = {
                    if (inputText.isNotBlank()) {
                        val now = System.currentTimeMillis()
                        val rt = replyTarget
                        db.collection("chats").document(chatRoomId).collection("messages").add(
                            mapOf(
                                "senderId" to myHardwareId,
                                "senderName" to myRealName.ifBlank { myNickname },
                                "text" to inputText.trim(),
                                "timestamp" to now,
                                "readBy" to emptyList<String>(),
                                "expiresAt" to if (chatDisappearingSeconds > 0L) now + chatDisappearingSeconds * 1000L else 0L,
                                "replyToSender" to (rt?.senderName ?: ""),
                                "replyToText" to (rt?.text ?: "")
                            )
                        )
                        inputText = ""
                        replyTarget = null
                    }
                },
                chatTheme = chatTheme
            )
        }
    }

    forwardSingle?.let { item ->
        ForwardTargetDialog(
            items = listOf(item),
            myHardwareId = myHardwareId,
            onDismiss = { forwardSingle = null }
        )
    }
    forwardBatch?.let { items ->
        ForwardTargetDialog(
            items = items,
            myHardwareId = myHardwareId,
            onDismiss = { forwardBatch = null }
        )
    }
}