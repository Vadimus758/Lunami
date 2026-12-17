package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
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

    // 1. Слушаем документ чата: получаем otherId и lastReadTime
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

    // 2. Реал-тайм подписка на статус собеседника
    DisposableEffect(otherId) {
        val oid = otherId ?: ""
        val reg = if (oid.isNotBlank()) {
            db.collection("users").document(oid)
                .addSnapshotListener { userDoc, error ->
                    if (error == null && userDoc != null && userDoc.exists()) {
                        otherIsInvisible = userDoc.getBoolean("isInvisible") ?: false
                        otherIsOnline = userDoc.getBoolean("isOnline") ?: false
                        otherLastSeen = readLong(userDoc.get("lastSeen"))
                    }
                }
        } else null
        onDispose { reg?.remove() }
    }

    // 3. Тикер: пересчёт статуса каждые 15 секунд (на случай устаревшего lastSeen)
    LaunchedEffect(otherId) {
        if (otherId == null) return@LaunchedEffect
        while (true) {
            delay(15_000)
            tick++
        }
    }

    val otherStatusText = remember(
        otherId, otherIsInvisible, otherIsOnline, otherLastSeen, tick
    ) {
        if (otherId == null) "" else getStatusText(otherIsInvisible, otherLastSeen, otherIsOnline)
    }

    // 4. Слушаем сообщения и отмечаем прочтение только в фоне переднего плана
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White) }
            Column {
                Text(chatName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (otherStatusText.isNotBlank()) {
                    Text(otherStatusText, color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        val reversedMessages = messages.reversed()

        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        ) {
            itemsIndexed(reversedMessages) { index, message ->
                val isOldestOfDay = index == reversedMessages.lastIndex ||
                        getFormattedDate(message.timestamp) !=
                        getFormattedDate(reversedMessages[index + 1].timestamp)

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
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

                    val isMine = message.senderId == myHardwareId
                    val bubbleColor = if (isMine) Raised else Panel
                    val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
                    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                    val isRead = isMine && otherLastReadTime > 0L &&
                            message.timestamp <= otherLastReadTime

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Text(
                            if (isMine) "Вы" else message.senderName.ifBlank { message.senderNickname },
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
                        )

                        Card(
                            shape = shape,
                            colors = CardDefaults.cardColors(containerColor = bubbleColor),
                            border = BorderStroke(1.dp, VioletColor.copy(alpha = 0.5f)),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(message.text, color = Color.White, modifier = Modifier.weight(1f, fill = false))
                                Spacer(Modifier.width(8.dp))
                                Text(formatTime(message.timestamp), color = Color.Gray, fontSize = 10.sp)
                                if (isMine) {
                                    Spacer(Modifier.width(6.dp))
                                    MoonStatus(isRead = isRead)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...", color = Color.Gray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VioletColor,
                    unfocusedBorderColor = Raised,
                    focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.5f)
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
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
                },
                colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
            ) { Text("Отправить", color = Color.White) }
        }
    }
}