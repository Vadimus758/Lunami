package com.vadimus.lunami

import android.net.Uri
import android.widget.Toast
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
    val scope = rememberCoroutineScope()
    val foregroundState = rememberUpdatedState(isAppForeground)

    val myDisplayName = myRealName.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: myNickname
    val other = rememberOtherUserState(db, chatRoomId, myHardwareId, chatName)

    val uploadAndSend: (Uri, String) -> Unit = { uri, type ->
        if (!isUploading) {
            isUploading = true
            scope.launch {
                try {
                    val uploaded = uploadToCloudinary(context, uri)
                    sendAttachmentMessage(
                        db, chatRoomId, myHardwareId, myNickname, myDisplayName,
                        type, uploaded.url, uploaded.name, uploaded.size
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isUploading = false
                }
            }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) uploadAndSend(uri, "image")
    }
    val pickFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) uploadAndSend(uri, "file")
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
                                text = doc.getString("text") ?: "",
                                senderId = doc.getString("senderId") ?: "",
                                senderNickname = doc.getString("senderNickname") ?: "",
                                senderName = doc.getString("senderName") ?: "",
                                timestamp = readLong(doc.get("timestamp")),
                                type = doc.getString("type") ?: "text",
                                fileUrl = doc.getString("fileUrl") ?: "",
                                fileName = doc.getString("fileName") ?: "",
                                fileSize = readLong(doc.get("fileSize"))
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
            onPhoto = { showAttachSheet = false; pickImageLauncher.launch("image/*") },
            onFile = { showAttachSheet = false; pickFileLauncher.launch("*/*") }
        )
    }

    previewImageUrl?.let { url ->
        ImageViewerDialog(url = url, onDismiss = { previewImageUrl = null })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        ChatHeader(displayName = other.displayName, statusText = other.statusText, onBack = onBack)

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
                        onImageClick = { url -> previewImageUrl = url }
                    )
                }
            }
        }

        ChatInputBar(
            inputText = inputText,
            onValueChange = { inputText = it },
            onAttachClick = { showAttachSheet = true },
            isUploading = isUploading,
            onSend = {
                if (inputText.isNotBlank() && !isUploading) {
                    sendTextMessage(db, chatRoomId, myHardwareId, myNickname, myDisplayName, inputText)
                    inputText = ""
                }
            }
        )
    }
}