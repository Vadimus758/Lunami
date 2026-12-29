package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ChatInfoScreen(
    chatRoomId: String,
    chatName: String,
    myHardwareId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var sub by remember { mutableStateOf("info") }
    var messages by remember { mutableStateOf<List<InfoMessage>>(emptyList()) }
    var otherUser by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var chatThemeId by remember { mutableStateOf<String?>(null) }
    var favorites by remember { mutableStateOf(SettingsPrefs.getFavorites(context, chatRoomId)) }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { doc ->
            chatThemeId = doc.getString("chatTheme")
            val participants = doc.get("participants") as? List<*>
            val otherId = participants?.mapNotNull { it as? String }?.firstOrNull { it != myHardwareId }
            if (otherId != null) {
                db.collection("users").document(otherId).get().addOnSuccessListener { u -> otherUser = u.data }
            }
        }
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp").get().addOnSuccessListener { snap ->
                messages = snap.documents.map { doc ->
                    val d = doc.data ?: emptyMap()
                    InfoMessage(
                        id = doc.id,
                        text = d["text"] as? String ?: "",
                        fileName = d["fileName"] as? String ?: "",
                        fileUrl = d["fileUrl"] as? String ?: "",
                        fileType = d["fileType"] as? String ?: "",
                        timestamp = readLongSafeInfo(d["timestamp"]),
                        senderName = d["senderName"] as? String ?: ""
                    )
                }
            }
    }

    if (sub == "theme") {
        ChatThemeScreen(
            chatRoomId = chatRoomId,
            currentThemeId = chatThemeId,
            onBack = { sub = "info" },
            onThemeChanged = { chatThemeId = it }
        )
        return
    }
    if (sub == "manage") {
        ChatManageScreen(
            chatRoomId = chatRoomId,
            myHardwareId = myHardwareId,
            onBack = { sub = "info" },
            onExitChat = onBack
        )
        return
    }

    val nickname = otherUser?.get("nickname") as? String ?: chatName.ifBlank { "@user" }
    val realName = otherUser?.get("realName") as? String ?: ""
    val publicId = otherUser?.get("publicId") as? String ?: ""
    val avatarUrl = otherUser?.get("avatarUrl") as? String ?: ""
    val isOnline = otherUser?.get("isOnline") as? Boolean ?: false
    val lastSeen = readLongSafeInfo(otherUser?.get("lastSeen"))
    val statusMode = otherUser?.get("statusMode") as? String ?: "online"
    val statusText = when (statusMode) {
        "hidden" -> "Скрыто"
        "recent" -> "Недавно"
        else -> if (isOnline) "В сети" else getStatusText(false, lastSeen, false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader(title = "Информация о чате", onBack = onBack)
        Spacer(Modifier.height(18.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape)
                    .background(theme.raised).border(2.dp, theme.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl, contentDescription = null,
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, tint = theme.accentLight, modifier = Modifier.size(44.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            realName.ifBlank { nickname },
            color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            nickname, color = theme.textSecondary, fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        if (publicId.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "ID: $publicId", color = theme.accentLight, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(8.dp).clip(CircleShape)
                    .background(if (statusText == "В сети") Color(0xFF43DD91) else theme.textSecondary)
            )
            Spacer(Modifier.width(6.dp))
            Text(statusText, color = theme.textSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            QuickAction("💬", "Сообщение") { onBack() }
            QuickAction("📞", "Звонок") { Toast.makeText(context, "Позже", Toast.LENGTH_SHORT).show() }
            QuickAction("🎥", "Видео") { Toast.makeText(context, "Позже", Toast.LENGTH_SHORT).show() }
            QuickAction("🔍", "Поиск") { Toast.makeText(context, "Введите запрос ниже", Toast.LENGTH_SHORT).show() }
        }

        Spacer(Modifier.height(18.dp))
        SettingsActionButton("Тема чата") { sub = "theme" }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Управление чатом") { sub = "manage" }

        Spacer(Modifier.height(20.dp))
        ChatInfoMediaSections(
            chatRoomId = chatRoomId,
            messages = messages,
            favorites = favorites,
            onFavoritesChanged = { favorites = it }
        )
        Spacer(Modifier.height(30.dp))
    }
}