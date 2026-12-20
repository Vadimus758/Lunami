package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot

@Composable
fun ChatListScreen(myHardwareId: String, onChatClick: (String, String) -> Unit) {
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
                            val rawUnread = unreadMap?.get(myHardwareId) ?: doc.get("unreadCounts.$myHardwareId")
                            val myUnread = readInt(rawUnread)

                            db.collection("users").document(otherId).get()
                                .addOnSuccessListener { userDoc ->
                                    val nickname = userDoc.getString("nickname") ?: "Неизвестный"
                                    val realName = userDoc.getString("realName") ?: ""
                                    val avatar = userDoc.getString("avatarUrl") ?: ""
                                    val displayName = realName.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: nickname
                                    chatList.removeAll { it.chatId == doc.id }
                                    chatList.add(
                                        ChatItem(
                                            chatId = doc.id,
                                            otherUserName = displayName,
                                            lastMessage = lastMsg,
                                            lastSenderName = lastSenderName,
                                            lastTimestamp = lastTime,
                                            unreadCount = myUnread,
                                            lastSenderId = lastSenderId,
                                            otherAvatarUrl = avatar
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
                    textAlign = TextAlign.Center
                )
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
                            Box(
                                modifier = Modifier.size(50.dp).clip(CircleShape).background(Raised),
                                contentAlignment = Alignment.Center
                            ) {
                                if (chat.otherAvatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = chat.otherAvatarUrl,
                                        contentDescription = "Аватар",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Default.Person, null, tint = Lilac)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(chat.otherUserName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(formatTime(chat.lastTimestamp), color = Color.Gray, fontSize = 12.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val prefix = if (chat.lastSenderId == myHardwareId) "Вы: "
                                    else if (chat.lastSenderName.isNotEmpty()) "${chat.lastSenderName}: " else ""
                                    Text(
                                        "$prefix${chat.lastMessage}",
                                        color = if (chat.unreadCount > 0) Color.White else Color.Gray,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (chat.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier.padding(start = 8.dp).size(20.dp).clip(CircleShape).background(VioletColor),
                                            contentAlignment = Alignment.Center
                                        ) {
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