package com.vadimus.lunami

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay

@Composable
fun UserProfileScreen(
    targetUserId: String,
    myHardwareId: String,
    onBack: () -> Unit,
    onStartChat: (String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var name by remember { mutableStateOf("Загрузка...") }
    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }
    var isInvisible by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }
    var tick by remember { mutableStateOf(0) }

    BackHandler {
        onBack()
    }

    DisposableEffect(targetUserId) {
        val reg = db.collection("users").document(targetUserId)
            .addSnapshotListener { doc: DocumentSnapshot?, error: Exception? ->
                if (error == null && doc != null && doc.exists()) {
                    name = doc.getString("realName").takeIf { !it.isNullOrBlank() } ?: "Без имени"
                    nickname = doc.getString("nickname") ?: ""
                    bio = doc.getString("bio") ?: ""
                    publicId = doc.getString("publicId") ?: ""
                    avatarUrl = doc.getString("avatarUrl") ?: ""
                    isInvisible = doc.getBoolean("isInvisible") ?: false
                    isOnline = doc.getBoolean("isOnline") ?: false
                    lastSeen = readLong(doc.get("lastSeen"))
                }
            }
        onDispose { reg.remove() }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            tick++
        }
    }

    val statusText = remember(isInvisible, isOnline, lastSeen, tick) {
        getStatusText(isInvisible, lastSeen, isOnline)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(120.dp)
                .clip(CircleShape)
                .background(Raised),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Аватар",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(70.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            name,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            nickname,
            color = VioletColor,
            fontSize = 16.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            statusText,
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            "ID: $publicId",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (bio.isNotBlank()) {
            Text("О себе:", color = Color.Gray, fontSize = 12.sp)
            Text(
                bio,
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = {
                val chatRoomId = if (myHardwareId < targetUserId) {
                    "${myHardwareId}_$targetUserId"
                } else {
                    "${targetUserId}_$myHardwareId"
                }
                val chatRef = db.collection("chats").document(chatRoomId)
                chatRef.get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                    val initialUnread = hashMapOf(myHardwareId to 0L, targetUserId to 0L)
                    val chatData = hashMapOf(
                        "participants" to listOf(myHardwareId, targetUserId),
                        "unreadCounts" to initialUnread
                    )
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
        ) {
            Text("Написать сообщение", color = Color.White, fontSize = 16.sp)
        }
    }
}