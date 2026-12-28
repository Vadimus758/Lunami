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

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            QuickAction("💬", "Сообщение") { onBack() }
            QuickAction("📞", "Звонок") {
                Toast.makeText(context, "Позже", Toast.LENGTH_SHORT).show()
            }
            QuickAction("🎥", "Видео") {
                Toast.makeText(context, "Позже", Toast.LENGTH_SHORT).show()
            }
            QuickAction("🔍", "Поиск") {
                Toast.makeText(context, "См. раздел ниже", Toast.LENGTH_SHORT).show()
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

        ChatSectionTitle("Медиа и файлы")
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
            videos.forEach { FileRow("🎬", it.fileName.ifBlank { "Видео" }, it.fileUrl) }
            Spacer(Modifier.height(10.dp))
        }

        if (docs.isNotEmpty()) {
            Text("Документы", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            docs.forEach { FileRow("📄", it.fileName.ifBlank { "Файл" }, it.fileUrl) }
            Spacer(Modifier.height(10.dp))
        }

        if (audios.isNotEmpty()) {
            Text("Голосовые", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            audios.forEach { FileRow("🎤", it.fileName.ifBlank { "Аудио" }, it.fileUrl) }
            Spacer(Modifier.height(10.dp))
        }

        if (links.isNotEmpty()) {
            Text("Ссылки", color = theme.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            links.forEach { link ->
                Text(link, color = theme.accentLight, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }
        }

        if (photos.isEmpty() && videos.isEmpty() && docs.isEmpty() && audios.isEmpty() && links.isEmpty()) {
            Text("Пока нет медиафайлов и ссылок", color = theme.textSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(20.dp))
        ChatSectionTitle("Поиск по переписке")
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
                it.text.contains(searchQuery, true) || it.fileName.contains(searchQuery, true)
            }
            if (found.isEmpty()) {
                Text("Ничего не найдено", color = theme.textSecondary, fontSize = 13.sp)
            } else {
                found.forEach { m ->
                    Text("• ${m.text.ifBlank { m.fileName }}", color = theme.textPrimary, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        ChatSectionTitle("Избранное в этом чате")
        Spacer(Modifier.height(8.dp))
        val favMessages = messages.filter { it.id in favorites }
        if (favMessages.isEmpty()) {
            Text(
                "Долгое нажатие на сообщение → «В избранное».",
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
        ChatSectionTitle("Тема чата")
        Spacer(Modifier.height(4.dp))
        Text(
            "Отдельные темы только для этого чата. Не влияют на оформление приложения.",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(10.dp))

        ChatThemePickerSection(
            chatRoomId = chatRoomId,
            currentThemeId = chatThemeId,
            onThemeChanged = { chatThemeId = it }
        )

        Spacer(Modifier.height(20.dp))
        ChatSectionTitle("Управление чатом")
        Spacer(Modifier.height(10.dp))

        SettingsActionButton("Переслать чат / фрагмент") { showForward = true }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Закрепить / открепить") {
            SettingsPrefs.togglePinnedChat(context, chatRoomId)
            Toast.makeText(context, "Закрепление переключено", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Архивировать / разархивировать") {
            SettingsPrefs.toggleArchivedChat(context, chatRoomId)
            Toast.makeText(context, "Архив переключён", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Очистить историю", danger = true) {
            db.collection("chats").document(chatRoomId).collection("messages").get()
                .addOnSuccessListener { snap ->
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit()
                    Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
                }
        }
        Spacer(Modifier.height(8.dp))
        SettingsActionButton("Удалить чат", danger = true) {
            db.collection("chats").document(chatRoomId).delete()
                .addOnSuccessListener {
                    Toast.makeText(context, "Чат удалён", Toast.LENGTH_SHORT).show()
                    onBack()
                }
        }
        Spacer(Modifier.height(30.dp))
    }
}