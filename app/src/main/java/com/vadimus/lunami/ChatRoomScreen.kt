package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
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
    val db = remember { FirebaseFirestore.getInstance() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var otherLastReadTime by remember { mutableStateOf(0L) }
    var otherId by remember { mutableStateOf<String?>(null) }
    var otherRealName by remember { mutableStateOf("") }
    var otherNickname by remember { mutableStateOf("") }
    var otherIsInvisible by remember { mutableStateOf(false) }
    var otherIsOnline by remember { mutableStateOf(false) }
    var otherLastSeen by remember { mutableStateOf(0L) }
    var tick by remember { mutableStateOf(0) }
    val foregroundState = rememberUpdatedState(isAppForeground)

    val myDisplayName = myRealName.trim()
        .split(" ")
        .firstOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: myNickname

    val lastTimestamp = messages.lastOrNull()?.timestamp ?: 0L
    LaunchedEffect(lastTimestamp) {
        if (messages.isNotEmpty()) {
            val atBottom = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < 100
            if (atBottom) listState.scrollToItem(0)
        }
    }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    val participants = doc.get("participants") as? List<*>
                    val oid = participants?.find { it != myHardwareId } as? String
                    if (oid != null) {
                        otherId = oid
                        val readMap = doc.get("lastReadTime") as? Map<*, *>
                        val raw = readMap?.get(oid) ?: doc.get("lastReadTime.$oid")
                        otherLastReadTime = readLong(raw)
                    }
                }
            }
    }

    DisposableEffect(otherId) {
        val oid = otherId ?: ""
        val reg = if (oid.isNotBlank()) {
            db.collection("users").document(oid)
                .addSnapshotListener { userDoc, error ->
                    if (error == null && userDoc != null && userDoc.exists()) {
                        otherRealName = userDoc.getString("realName") ?: ""
                        otherNickname = userDoc.getString("nickname") ?: ""
                        otherIsInvisible = userDoc.getBoolean("isInvisible") ?: false
                        otherIsOnline = userDoc.getBoolean("isOnline") ?: false
                        otherLastSeen = readLong(userDoc.get("lastSeen"))
                    }
                }
        } else null
        onDispose { reg?.remove() }
    }

    LaunchedEffect(otherId) {
        if (otherId == null) return@LaunchedEffect
        while (true) {
            delay(15_000)
            tick++
        }
    }

    val otherDisplayName = remember(otherRealName, otherNickname, chatName) {
        otherRealName.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() }
            ?: otherNickname.ifBlank { chatName }
    }

    val otherStatusText = remember(
        otherId, otherIsInvisible, otherIsOnline, otherLastSeen, tick
    ) {
        if (otherId == null) "" else getStatusText(otherIsInvisible, otherLastSeen, otherIsOnline)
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
                                timestamp = readLong(doc.get("timestamp"))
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Raised),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = Lilac, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    otherDisplayName,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (otherStatusText.isNotBlank()) {
                    Text(otherStatusText, color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        val reversedMessages = messages.reversed()

        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        ) {
            itemsIndexed(reversedMessages) { index, message ->
                val isOldestOfDay = index == reversedMessages.lastIndex ||
                        getFormattedDate(message.timestamp) !=
                        getFormattedDate(reversedMessages[index + 1].timestamp)

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isOldestOfDay) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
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
                                otherLastReadTime > 0L &&
                                message.timestamp <= otherLastReadTime
                    )
                }
            }
        }

        ChatInputBar(
            inputText = inputText,
            onValueChange = { inputText = it },
            onSend = {
                if (inputText.isNotBlank()) {
                    val messageText = inputText
                    val messageData = hashMapOf(
                        "text" to messageText,
                        "senderId" to myHardwareId,
                        "senderNickname" to myNickname,
                        "senderName" to myDisplayName,
                        "timestamp" to FieldValue.serverTimestamp()
                    )
                    db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
                    db.collection("chats").document(chatRoomId).get()
                        .addOnSuccessListener { chatDoc ->
                            val participants = chatDoc.get("participants") as? List<*>
                            val otherIdLocal = participants?.find { it != myHardwareId } as? String
                            val updates = hashMapOf<String, Any>(
                                "lastMessage" to messageText,
                                "lastSenderName" to myDisplayName,
                                "lastSenderId" to myHardwareId,
                                "lastTimestamp" to FieldValue.serverTimestamp(),
                                "unreadCounts.$myHardwareId" to 0L,
                                "lastReadTime.$myHardwareId" to FieldValue.serverTimestamp()
                            )
                            if (otherIdLocal != null) {
                                updates["unreadCounts.$otherIdLocal"] = FieldValue.increment(1)
                            }
                            db.collection("chats").document(chatRoomId).update(updates)
                        }
                    inputText = ""
                }
            }
        )
    }
}