package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class InfoMessage(
    val id: String,
    val text: String,
    val fileName: String,
    val fileUrl: String,
    val fileType: String,
    val timestamp: Long,
    val senderName: String
)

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

    var messages by remember { mutableStateOf<List<InfoMessage>>(emptyList()) }
    var otherUser by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var chatThemeId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showForward by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(SettingsPrefs.getFavorites(context, chatRoomId)) }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { doc ->
            chatThemeId = doc.getString("chatTheme")
            val participants = doc.get("participants") as? List<*>
            val otherId = participants?.mapNotNull { it as? String }?.firstOrNull { it != myHardwareId }
            if (otherId != null) {
                db.collection("users").document(otherId).get().addOnSuccessListener { u ->
                    otherUser = u.data
                }
            }
        }
        db.collection("chats").document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { snap ->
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

    if (showForward) {
        ForwardSelectionDialog(
            sourceChatId = chatRoomId,
            singleMessage = null,
            myHardwareId = myHardwareId,
            onDismiss = { showForward = false }
        )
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

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(theme.raised)
                    .border(2.dp, theme.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, tint = theme.accentLight, modifier = Modifier.size(44.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            realName.ifBlank { nickname },
            color = theme.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            nickname,
            color = theme.textSecondary,
            fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        if (publicId.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "ID: $publicId",
                color = theme.accentLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (statusText == "В сети") Color(0xFF43DD91) else theme.textSecondary)
            )
            Spacer(Modifier.width(6.dp))
            Text(statusText, color = theme.textSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickAction("💬", "Сообщение") { onBack() }
            QuickAction("📞", "Звонок") {
                Toast.makeText(context, "Голосовые звонки появятся позже", Toast.LENGTH_SHORT).show()
            }
            QuickAction("🎥", "Видео") {
                Toast.makeText(context, "Видеозвонки появятся позже", Toast.LENGTH_SHORT).show()
            }
            QuickAction("🔍", "Поиск") {
                Toast.makeText(context, "Введи запрос в разделе поиска ниже", Toast.LENGTH_SHORT).show()
            }
        }

        Spacer(Modifier.height(22.dp))

        val photos = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "image" }
        val videos = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "video" }
        val docs = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "file" }
        val audios = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "audio" }
        val links = messages.flatMap { m ->
            Regex("https?://\\S+").findAll(m.text).map { it.value }
        }.distinct()
        val allFiles = messages.filter { it.fileUrl.isNotBlank() }

        SectionTitle("Медиа и файлы")
        Spacer(Modifier.height(8.dp))

        if (photos.isNotEmpty()) {
            Text("Фото", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photos.forEach { m ->
                    AsyncImage(
                        model = m.fileUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.raised)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (videos.isNotEmpty()) {
            Text("Видео", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            videos.forEach { m ->
                FileRow("🎬", m.fileName.ifBlank { "Видео" }, m.fileUrl)
            }
            Spacer(Modifier.height(10.dp))
        }

        if (docs.isNotEmpty()) {
            Text("Документы", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            docs.forEach { m ->
                FileRow("📄", m.fileName.ifBlank { "Файл" }, m.fileUrl)
            }
            Spacer(Modifier.height(10.dp))
        }

        if (audios.isNotEmpty()) {
            Text("Голосовые", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            audios.forEach { m ->
                FileRow("🎤", m.fileName.ifBlank { "Аудио" }, m.fileUrl)
            }
            Spacer(Modifier.height(10.dp))
        }

        if (links.isNotEmpty()) {
            Text("Ссылки", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            links.forEach { link ->
                Text(link, color = theme.accentLight, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }
            Spacer(Modifier.height(10.dp))
        }

        if (allFiles.isEmpty() && links.isEmpty()) {
            Text("Пока нет медиафайлов и ссылок", color = theme.textSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Поиск по переписке")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Найти сообщение") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        if (searchQuery.isNotBlank()) {
            val found = messages.filter {
                it.text.contains(searchQuery, ignoreCase = true) ||
                    it.fileName.contains(searchQuery, ignoreCase = true)
            }
            if (found.isEmpty()) {
                Text("Ничего не найдено", color = theme.textSecondary, fontSize = 13.sp)
            } else {
                found.forEach { m ->
                    Text(
                        "• ${m.text.ifBlank { m.fileName }}",
                        color = theme.textPrimary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Избранное в этом чате")
        Spacer(Modifier.height(8.dp))
        val favMessages = messages.filter { it.id in favorites }
        if (favMessages.isEmpty()) {
            Text(
                "Пока нет сохранённых сообщений. Долгое нажатие на сообщение → «В избранное».",
                color = theme.textSecondary,
                fontSize = 13.sp
            )
        } else {
            favMessages.forEach { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.raised.copy(alpha = 0.5f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = m.text.ifBlank { m.fileName.ifBlank { "[Медиа]" } },
                        color = theme.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Убрать",
                        color = theme.accentLight,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            SettingsPrefs.toggleFavorite(context, chatRoomId, m.id)
                            favorites = SettingsPrefs.getFavorites(context, chatRoomId)
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Тема чата")
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Отдельные темы только для этого чата. Не влияют на оформление приложения.",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(10.dp))

        // "Как в приложении"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(theme.panel)
                .border(
                    width = if (chatThemeId == null) 1.6.dp else 1.dp,
                    color = if (chatThemeId == null) theme.accent
                    else theme.accent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                    db.collection("chats").document(chatRoomId)
                        .update("chatTheme", FieldValue.delete())
                    chatThemeId = null
                }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(theme.accent.copy(alpha = 0.25f))
                    .border(1.dp, theme.accent, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "Как в приложении",
                color = theme.textPrimary,
                fontSize = 14.sp,
                fontWeight = if (chatThemeId == null) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (chatThemeId == null) {
                Text("✓", color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Список уникальных чат-тем
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChatThemeManager.presets.forEach { chatTheme ->
                val selected = chatThemeId == chatTheme.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.panel)
                        .border(
                            width = if (selected) 1.6.dp else 1.dp,
                            color = if (selected) theme.accent
                            else theme.accent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            db.collection("chats").document(chatRoomId)
                                .update("chatTheme", chatTheme.id)
                            chatThemeId = chatTheme.id
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(chatTheme.background)
                            .border(1.dp, chatTheme.border, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(chatTheme.bubbleMine)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            chatTheme.title,
                            color = theme.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(chatTheme.bubbleMine)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(chatTheme.bubbleOther)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(chatTheme.accent)
                            )
                        }
                    }
                    if (selected) {
                        Text("✓", color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Управление чатом")
     