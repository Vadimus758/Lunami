package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun UserProfileScreen(targetUserId: String, myHardwareId: String, onBack: () -> Unit, onStartChat: (String, String) -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    var name by remember { mutableStateOf("Загрузка...") }
    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }
    var isInvisible by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }

    LaunchedEffect(targetUserId) {
        db.collection("users").document(targetUserId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            if (doc.exists()) {
                name = doc.getString("realName").takeIf { !it.isNullOrBlank() } ?: "Без имени"
                nickname = doc.getString("nickname") ?: ""
                bio = doc.getString("bio") ?: ""
                publicId = doc.getString("publicId") ?: ""
                isInvisible = doc.getBoolean("isInvisible") ?: false
                isOnline = doc.getBoolean("isOnline") ?: false
                lastSeen = readLong(doc.get("lastSeen"))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        IconButton(onClick = onBack) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White) }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(120.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(70.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(nickname, color = VioletColor, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(getStatusText(isInvisible, lastSeen, isOnline), color = Color.Gray, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("ID: $publicId", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(modifier = Modifier.height(24.dp))

        if (bio.isNotBlank()) {
            Text("О себе:", color = Color.Gray, fontSize = 12.sp)
            Text(bio, color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val chatRoomId = if (myHardwareId < targetUserId) "${myHardwareId}_$targetUserId" else "${targetUserId}_$myHardwareId"
                val chatRef = db.collection("chats").document(chatRoomId)
                chatRef.get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                    val initialUnread = hashMapOf<String, Long>(myHardwareId to 0L, targetUserId to 0L)
                    val chatData = hashMapOf<String, Any>("participants" to listOf(myHardwareId, targetUserId), "unreadCounts" to initialUnread)
                    if (!chatDoc.exists()) {
                        chatData["lastMessage"] = "Чат создан"
                        chatData["lastTimestamp"] = System.currentTimeMillis()
                    }
                    chatRef.set(chatData, SetOptions.merge()).addOnSuccessListener {
                        val display = name.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: nickname
                        onStartChat(chatRoomId, display)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Написать сообщение", color = Color.White, fontSize = 16.sp) }
    }
}