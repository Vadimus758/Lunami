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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CheckMark(isRead: Boolean) {
    val color = if (isRead) Color(0xFF46DCE6) else Color.Gray
    Canvas(modifier = Modifier.size(16.dp)) {
        val strokeWidth = size.width * 0.15f
        val path1 = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.5f)
            lineTo(size.width * 0.3f, size.height * 0.8f)
            lineTo(size.width * 0.7f, size.height * 0.2f)
        }
        drawPath(path1, color, style = Stroke(width = strokeWidth))
        
        if (isRead) {
            val path2 = Path().apply {
                moveTo(size.width * 0.4f, size.height * 0.5f)
                lineTo(size.width * 0.6f, size.height * 0.8f)
                lineTo(size.width * 1.0f, size.height * 0.2f)
            }
            drawPath(path2, color, style = Stroke(width = strokeWidth))
        }
    }
}

fun getFormattedDate(timestamp: Long): String {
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

@Composable
fun ChatListScreen(myHardwareId: String, onChatClick: (String, String) -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val chatList = remember { mutableStateListOf<ChatItem>() }

    fun formatTime(timestamp: Long): String {
        if (timestamp == 0L) return ""
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    LaunchedEffect(myHardwareId) {
        db.collection("chats").whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: com.google.firebase.firestore.FirebaseFirestoreException? ->
                if (error == null && snapshot != null) {
                    chatList.clear()
                    for (doc: DocumentSnapshot in snapshot.documents) {
                        val participants = doc.get("participants") as? List<*>
                        val otherId = participants?.find { it != myHardwareId } as? String
                        if (otherId != null) {
                            val lastMsg = doc.getString("lastMessage") ?: "Нет сообщений"
                            val lastSenderId = doc.getString("lastSenderId") ?: ""
                            val lastSenderName = doc.getString("lastSenderName") ?: ""
                            val lastTime = doc.getLong("lastTimestamp") ?: 0L
                            
                            val unreadMap = doc.get("unreadCounts") as? Map<*, *>
                            val myUnreadRaw = unreadMap?.get(myHardwareId)
                            val myUnread = when (myUnreadRaw) { 
                                is Long -> myUnreadRaw.toInt()
                                is Double -> myUnreadRaw.toInt()
                                else -> 0 
                            }

                            db.collection("users").document(otherId).get().addOnSuccessListener { userDoc ->
                                val name = userDoc.getString("nickname") ?: "Неизвестный"
                                chatList.removeAll { it.chatId == doc.id }
                                chatList.add(ChatItem(doc.id, name, lastMsg, lastSenderName, lastTime, myUnread, lastSenderId))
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
                Text("У вас пока нет чатов.\nПерейдите во вкладку Поиск.", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(chatList) { _, chat ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onChatClick(chat.chatId, chat.otherUserName) },
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        border = BorderStroke(1.dp, Raised),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Lilac)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(chat.otherUserName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(formatTime(chat.lastTimestamp), color = Color.Gray, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    val prefix = if (chat.lastSenderId == myHardwareId) "Вы: " else if (chat.lastSenderName.isNotEmpty()) "${chat.lastSenderName}: " else ""
                                    Text("$prefix${chat.lastMessage}", color = if (chat.unreadCount > 0) Color.White else Color.Gray, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    
                                    if (chat.unreadCount > 0) {
                                        Box(modifier = Modifier.padding(start = 8.dp).size(20.dp).clip(CircleShape).background(VioletColor), contentAlignment = Alignment.Center) {
                                            Text(chat.unreadCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
fun ChatRoomScreen(myHardwareId: String, myNickname: String, chatRoomId: String, chatName: String, onBack: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    
    var otherLastReadTime by remember { mutableStateOf(0L) }

    // Слушаем время прочтения собеседником
    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).addSnapshotListener { doc, error ->
            if (error == null && doc != null && doc.exists()) {
                val participants = doc.get("participants") as? List<*>
                val otherId = participants?.find { it != myHardwareId } as? String
                if (otherId != null) {
                    val readMap = doc.get("lastReadTime") as? Map<*, *>
                    val rawReadTime = readMap?.get(otherId)
                    
                    // Надежный парсинг времени
                    otherLastReadTime = when (rawReadTime) {
                        is Long -> rawReadTime
                        is Double -> rawReadTime.toLong()
                        is Int -> rawReadTime.toLong()
                        is com.google.firebase.Timestamp -> rawReadTime.toDate().time
                        else -> 0L
                    }
                }
            }
        }
    }

    // Слушаем сообщения и скроллим вниз
    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: com.google.firebase.firestore.FirebaseFirestoreException? ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (doc: DocumentSnapshot in snapshot.documents) {
                        val msg = doc.toObject(ChatMessage::class.java)
                        if (msg != null) messages.add(msg)
                    }
                    // Отмечаем прочтение
                    db.collection("chats").document(chatRoomId).set(
                        mapOf("lastReadTime.$myHardwareId" to System.currentTimeMillis(),
                              "unreadCounts.$myHardwareId" to 0L),
                        SetOptions.merge()
                    )
                }
            }
    }

    // Автоскролл вниз при новом сообщении
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // imePadding() поднимает контент над клавиатурой
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        // Шапка (не уезжает)
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White) }
            Text(text = chatName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        
        // Лента сообщений
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
            itemsIndexed(messages) { index, message ->
                val showDate = index == 0 || getFormattedDate(message.timestamp) != getFormattedDate(messages[index - 1].timestamp)
                if (showDate) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Surface(color = Raised, shape = RoundedCornerShape(12.dp)) {
                            Text(getFormattedDate(message.timestamp), color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                        }
                    }
                }

                val isMine = message.senderId == myHardwareId
                val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                val bubbleColor = if (isMine) Raised else Panel
                val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp) else RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                
                // Логика галочки: сообщение прочитано, если время прочтения больше или равно времени отправки
                val isRead = isMine && otherLastReadTime > 0 && message.timestamp <= otherLastReadTime

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
                    Text(text = if (isMine) "Вы" else message.senderNickname, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp))
                    Card(shape = shape, colors = CardDefaults.cardColors(containerColor = bubbleColor), border = BorderStroke(1.dp, VioletColor.copy(alpha = 0.5f)), modifier = Modifier.widthIn(max = 280.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(message.text, color = Color.White, modifier = Modifier.weight(1f, fill = false))
                            if (isMine) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CheckMark(isRead = isRead)
                            }
                        }
                    }
                }
            }
        }
        
        // Поле ввода
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = inputText, onValueChange = { inputText = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...", color = Color.Gray) }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor, unfocusedBorderColor = Raised, focusedContainerColor = Color.Black.copy(alpha = 0.5f), unfocusedContainerColor = Color.Black.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val messageText = inputText
                        val messageData = hashMapOf("text" to messageText, "senderId" to myHardwareId, "senderNickname" to myNickname, "timestamp" to System.currentTimeMillis())
                        db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
                        
                        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { chatDoc ->
                            val participants = chatDoc.get("participants") as? List<*>
                            val otherId = participants?.find { it != myHardwareId } as? String
                            
                            val updates = hashMapOf<String, Any>(
                                "lastMessage" to messageText, 
                                "lastSenderName" to myNickname, 
                                "lastSenderId" to myHardwareId, 
                                "lastTimestamp" to System.currentTimeMillis(), 
                                "unreadCounts.$myHardwareId" to 0L
                            )
                            if (otherId != null) updates["unreadCounts.$otherId"] = FieldValue.increment(1)
                            db.collection("chats").document(chatRoomId).set(updates, SetOptions.merge())
                        }
                        inputText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
            ) { Text("Отправить", color = Color.White) }
        }
    }
}