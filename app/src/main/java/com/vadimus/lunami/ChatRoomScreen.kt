package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.launch

private fun queryAttachmentMeta(context: Context, uri: Uri): Pair<String, Long> {
    var name = "Файл"
    var size = 0L
    try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIdx >= 0) {
                    name = cursor.getString(nameIdx) ?: name
                }
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
    } catch (_: Exception) {
    }
    return name to size
}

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
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var showAttachSheet by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var editMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var replyTo by remember { mutableStateOf<ChatMessage?>(null) }
    var pendingAttachment by remember { mutableStateOf<PendingAttachment?>(null) }
    val scope = rememberCoroutineScope()
    val foregroundState = rememberUpdatedState(isAppForeground)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    BackHandler {
        onBack()
    }

    val myDisplayName = myRealName.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: myNickname
    val other = rememberOtherUserState(db, chatRoomId, myHardwareId, chatName)

    fun sendPendingAttachment() {
        val attach = pendingAttachment ?: return
        if (isUploading) return
        val caption = inputText.trim()
        val rt = replyTo
        isUploading = true
        scope.launch {
            try {
                val uploaded = uploadToCloudinary(context, attach.uri)
                sendAttachmentMessage(
                    db = db,
                    chatRoomId = chatRoomId,
                    myHardwareId = myHardwareId,
                    myNickname = myNickname,
                    myDisplayName = myDisplayName,
                    type = attach.type,
                    fileUrl = uploaded.url,
                    fileName = attach.name.ifBlank { uploaded.name },
                    fileSize = if (attach.size > 0L) attach.size else uploaded.size,
                    text = caption,
                    replyToText = rt?.text ?: "",
                    replyToSender = rt?.let { it.senderName.ifBlank { it.senderNickname } } ?: ""
                )
                pendingAttachment = null
                inputText = ""
                replyTo = null
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isUploading = false
            }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val meta = queryAttachmentMeta(context, uri)
            pendingAttachment = PendingAttachment(
                uri = uri,
                type = "image",
                name = meta.first,
                size = meta.second
            )
        }
    }

    val pickFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val meta = queryAttachmentMeta(context, uri)
            pendingAttachment = PendingAttachment(
                uri = uri,
                type = "file",
                name = meta.first,
                size = meta.second
            )
        }
    }

    val lastTimestamp = messages.lastOrNull()?.timestamp ?: 0L
    LaunchedEffect(lastTimestamp) {
        if (messages.isNotEmpty()) {
            val atBottom = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < 100
            if (atBottom) listState.scrollToItem(0)
        }
    }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: Exception? ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (doc in snapshot.documents) {
                        messages.add(
                            ChatMessage(
                                id = doc.id,
                                text = doc.getString("text") ?: "",
                                senderId = doc.getString("senderId") ?: "",
                                senderNickname = doc.getString("senderNickname") ?: "",
                                senderName = doc.getString("senderName") ?: "",
                                timestamp = readLong(doc.get("timestamp")),
                                type = doc.getString("type") ?: "text",
                                fileUrl = doc.getString("fileUrl") ?: "",
                                fileName = doc.getString("fileName") ?: "",
                                fileSize = readLong(doc.get("fileSize")),
                                replyToText = doc.getString("replyToText") ?: "",
                                replyToSender = doc.getString("replyToSender") ?: "",
                                editedAt = readLong(doc.get("editedAt"))
                            )
                        )
                    }
                    if (foregroundState.value) {
                        db.collection("chats").document(chatRoomId).update(
                            mapOf(
                                "lastReadTime.$myHardwareId" to FieldValue.serverTimestamp(),
                                "unreadCounts.$myHardwareId" to 0L
                            )
                        )
                    }
                }
            }
    }

    LaunchedEffect(isAppForeground, chatRoomId) {
        if (isAppForeground) {
            db.collection("chats").document(chatRoomId).update(
                mapOf(
                    "lastReadTime.$myHardwareId" to FieldValue.serverTimestamp(),
                    "unreadCounts.$myHardwareId" to 0L
                )
            )
        }
    }

    if (showAttachSheet) {
        AttachmentBottomSheet(
            onDismiss = { showAttachSheet = false },
            onPhoto = {
                showAttachSheet = false
                pickImageLauncher.launch("image/*")
            },
            onFile = {
                showAttachSheet = false
                pickFileLauncher.launch("*/*")
            }
        )
    }

    previewImageUrl?.let { url ->
        ImageViewerDialog(url = url, onDismiss = { previewImageUrl = null })
    }

    editMessage?.let { msg ->
        EditMessageDialog(
            initialText = msg.text,
            onDismiss = { editMessage = null },
            onSave = { newText ->
                if (msg.id.isNotBlank()) {
                    db.collection("chats").document(chatRoomId)
                        .collection("messages").document(msg.id)
                        .update(mapOf("text" to newText, "editedAt" to FieldValue.serverTimestamp()))
                }
                editMessage = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ChatHeader(
            displayName = other.displayName,
            statusText = other.statusText,
            avatarUrl = other.avatarUrl,
            onBack = onBack
        )

        val reversedMessages = messages.reversed()
        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        ) {
            itemsIndexed(reversedMessages) { index, message ->
                val isOldestOfDay = index == reversedMessages.lastIndex ||
                        getFormattedDate(message.timestamp) != getFormattedDate(reversedMessages[index + 1].timestamp)
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isOldestOfDay) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(color = Raised, shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    getFormattedDate(message.timestamp),
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    ChatBubble(
                        message = message,
                        isMine = message.senderId == myHardwareId,
                        isRead = message.senderId == myHardwareId &&
                                other.lastReadTime > 0L &&
                                message.timestamp <= other.lastReadTime,
                        onImageClick = { url -> previewImageUrl = url },
                        onReply = { msg -> replyTo = msg },
                        onCopy = { msg ->
                            clipboard.setPrimaryClip(ClipData.newPlainText("message", msg.text))
                            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { msg -> editMessage = msg },
                        onDelete = { msg ->
                            if (msg.id.isNotBlank()) {
                                db.collection("chats").document(chatRoomId)
                                    .collection("messages").document(msg.id).delete()
                            }
                        },
                        onShare = { msg ->
                            val shareText = when {
                                msg.type == "image" && msg.fileUrl.isNotBlank() -> msg.fileUrl
                                msg.type == "file" && msg.fileUrl.isNotBlank() -> msg.fileUrl
                                else -> msg.text
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Поделиться"))
                        },
                        onDetails = { msg ->
                            val sent = formatTime(msg.timestamp)
                            val edited = if (msg.editedAt > 0L) ", изменено ${formatTime(msg.editedAt)}" else ""
                            Toast.makeText(context, "Отправлено: $sent$edited", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        ChatInputBar(
            inputText = inputText,
            onValueChange = { inputText = it },
            onAttachClick = { showAttachSheet = true },
            isUploading = isUploading,
            replyTo = replyTo,
            onCancelReply = { replyTo = null },
            pendingAttachment = pendingAttachment,
            onCancelAttachment = { pendingAttachment = null },
            onSend = {
                if (pendingAttachment != null) {
                    sendPendingAttachment()
                } else if (inputText.isNotBlank() && !isUploading) {
                    val rt = replyTo
                    sendTextMessage(
                        db = db,
                        chatRoomId = chatRoomId,
                        myHardwareId = myHardwareId,
                        myNickname = myNickname,
                        myDisplayName = myDisplayName,
                        text = inputText,
                        replyToText = rt?.text ?: "",
                        replyToSender = rt?.let { it.senderName.ifBlank { it.senderNickname } } ?: ""
                    )
                    inputText = ""
                    replyTo = null
                }
            }
        )
    }
}