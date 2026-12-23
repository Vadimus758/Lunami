package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    val theme = ThemeManager.currentTheme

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
                                    val nickname = userDoc.getString("nickname") ?: "Неизвестный"
                                    val realName = userDoc.getString("realName") ?: ""
                                    val avatar = userDoc.getString("avatarUrl") ?: ""
                                    val displayName = realName.trim().split(" ").firstOrNull()
                                        ?.takeIf { it.isNotBlank() } ?: nickname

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        if (chatList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "У вас пока нет чатов.\nПерейдите во вкладку Поиск.",
                    color = Color(0xFF9E95B8),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(chatList) { _, chat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChatClick(chat.chatId, chat.otherUserName) },
                        colors = CardDefaults.cardColors(containerColor = theme.panel),
                        border = BorderStroke(1.dp, theme.raised),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(theme.accent, theme.accentLight)
                                        )
                                    ),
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
                                    Text(
                                        text = chat.otherUserName.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = chat.otherUserName,
                                        color = Color(0xFFF5F1FF),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = formatTime(chat.lastTimestamp),
                                        color = Color(0xFF9E95B8),
                                        fontSize = 11.sp
                                    )
                                }

                                Spacer(Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val prefix = when {
                                        chat.lastSenderId == myHardwareId -> "Вы: "
                                        chat.lastSenderName.isNotEmpty() -> "${chat.lastSenderName}: "
                                        else -> ""
                                    }
                                    Text(
                                        text = "$prefix${chat.lastMessage}",
                                        color = if (chat.unreadCount > 0) Color(0xFFF5F1FF) else Color(0xFF9E95B8),
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (chat.unreadCount > 0) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(theme.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = chat.unreadCount.toString(),
                                                color = Color.White,
                                                fontSize = 11.sp,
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