package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import java.text.SimpleDateFormat
import java.util.*

// --- ПОЛУМЕСЯЦ ВМЕСТО ГАЛОЧКИ ---
// Не прочитано = белый, прочитано = фиолетовый
@Composable
fun MoonStatus(isRead: Boolean, modifier: Modifier = Modifier) {
    val color = if (isRead) VioletColor else Color.White

    Canvas(modifier = modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            // Основной круг
            addOval(Rect(0f, 0f, w, h))
            // Вырезаем кусок, чтобы получился полумесяц
            addOval(Rect(w * 0.45f, -h * 0.25f, w * 1.45f, h * 0.75f))
        }
        drawPath(path, color, style = Fill)
    }
}

fun getFormattedDate(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val messageDate = sdf.format(Date(timestamp))
    val today = sdf.format(Date())

    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = sdf.format(calendar.time)

    return when (messageDate) {
        today -> "Сегодня"
        yesterday -> "Вчера"
        else -> messageDate
    }
}

private fun formatTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
}

private fun readLong(value: Any?): Long {
    return when (value) {
        is Long -> value
        is Double -> value.toLong()
        is Int -> value.toLong()
        is Timestamp -> value.toDate().time
        else -> 0L
    }
}

private fun readInt(value: Any?): Int {
    return when (value) {
        is Long -> value.toInt()
        is Double -> value.toInt()
        is Int -> value
        else -> 0
    }
}

@Composable
fun ChatListScreen(
    myHardwareId: String,
    onChatClick: (String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val chatList = remember { mutableStateListOf<ChatItem>() }

    LaunchedEffect(myHardwareId) {
        db.collection("chats")
            .whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: Exception? ->
                if (error == null && snapshot != null) {
                    chatList.clear()
                    for (doc: DocumentSnapshot in snapshot.documents) {
                        val participants = doc.get("participants") as? List<*>
                        val otherId = participants?.find { it != myHardwareId } as? String

                        if (otherId != null) {
                            val lastMsg = doc.getString("lastMessage") ?: "Нет сообщений"
                            val lastSenderId = doc.getString("lastSenderId") ?: ""
                            val lastSenderName = doc.getString("lastSenderName") ?: ""
                            val lastTime = readLong(doc.get("lastTimestamp"))

                            val unreadMap = doc.get("unreadCounts") as? Map<*, *>
                            val rawUnread = unreadMap?.get(myHardwareId)
                                ?: doc.get("unreadCounts.$myHardwareId")
                            val myUnread = readInt(rawUnread)

                            db.collection("users").document(otherId).get()
                                .addOnSuccessListener { userDoc ->
                                    val name = userDoc.getString("nickname") ?: "Неизвестный"
                                    chatList.removeAll { it.chatId == doc.id }
                                    chatList.add(
                                        ChatItem(
                                            chatId = doc.id,
                                            otherUserName = name,
                                            lastMessage = lastMsg,
                                            lastSenderName = lastSenderName,
                                            lastTimestamp = lastTime,
                                            unreadCount = myUnread,
                                            lastSenderId = lastSenderId
                                        )
                                    )
                                    chatList.sortByDescending { it.lastTimestamp }
                                }
                        }
                    }
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (chatList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "У вас пока нет чатов.\nПерейдите во вкладку Поиск.",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(chatList) { _, chat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onChatClick(chat.chatId, chat.otherUserName) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        border = BorderStroke(1.dp, Raised),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Raised),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Lilac
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        chat.otherUserName,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        formatTime(chat.lastTimestamp),
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val prefix = if (chat.lastSenderId == myHardwareId) {
                                        "Вы: "
                                    } else if (chat.lastSenderName.isNotEmpty()) {
                                        "${chat.lastSenderName}: "
                                    } else {
                                        ""
                                    }
                                    Text(
                                        text = "$prefix${chat.lastMessage}",
                                        color = if (chat.unreadCount > 0) Color.White else Color.Gray,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (chat.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .padding(start = 8.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(VioletColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = chat.unreadCount.toString(),
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRoomScreen(
    myHardwareId: String,
    myNickname: String,
    chatRoomId: String,
    chatName: String,
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var otherLastReadTime by remember { mutableStateOf(0L) }

    // Слушаем время прочтения собеседником
    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    val participants = doc.get("participants") as? List<*>
                    val otherId = participants?.find { it != myHardwareId } as? String
                    if (otherId != null) {
                        val readMap = doc.get("lastReadTime") as? Map<*, *>
                        val raw = readMap?.get(otherId)
                            ?: doc.get("lastReadTime.$otherId")
                        otherLastReadTime = readLong(raw)
                    }
                }
            }
    }

    // Слушаем сообщения и отмечаем прочтение
    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: Exception? ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (doc in snapshot.documents) {
                        val msg = doc.toObject(ChatMessage::class.java)
                        if (msg != null) messages.add(msg)
                    }

                    db.collection("chats").document(chatRoomId).update(
                        mapOf(
                            "lastReadTime.$myHardwareId" to System.currentTimeMillis(),
                            "unreadCounts.$myHardwareId" to 0L
                        )
                    )
                }
            }
    }

    // Автоскролл вниз
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Шапка чата
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }
            Text(
                text = chatName,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Лента сообщений
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        ) {
            itemsIndexed(messages) { index, message ->
                val showDate = index == 0 ||
                        getFormattedDate(message.timestamp) != getFormattedDate(messages[index - 1].timestamp)

                if (showDate) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Raised,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = getFormattedDate(message.timestamp),
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                val isMine = message.senderId == myHardwareId
                val bubbleColor = if (isMine) Raised else Panel
                val shape = if (isMine) {
                    RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
                } else {
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                }

                val isRead = isMine &&
                        otherLastReadTime > 0L &&
                        message.timestamp <= otherLastReadTime

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = if (isMine) "Вы" else message.senderNickname,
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
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = message.text,
                                color = Color.White,
                                modifier = Modifier.weight(1f, fill = false)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = formatTime(message.timestamp),
                                color = Color.Gray,
                                fontSize = 10.sp
                            )

                            if (isMine) {
                                Spacer(modifier = Modifier.width(4.dp))
                                MoonStatus(isRead = isRead)
                            }
                        }
                    }
                }
            }
        }

        // Поле ввода
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val messageText = inputText
                        val now = System.currentTimeMillis()
                        val messageData = hashMapOf(
                            "text" to messageText,
                            "senderId" to myHardwareId,
                            "senderNickname" to myNickname,
                            "timestamp" to now
                        )

                        db.collection("chats").document(chatRoomId)
                            .collection("messages").add(messageData)

                        db.collect