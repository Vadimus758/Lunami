package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ChatInfoMediaSections(
    chatRoomId: String,
    messages: List<InfoMessage>,
    favorites: Set<String>,
    onFavoritesChanged: (Set<String>) -> Unit
) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var searchQuery by remember { mutableStateOf("") }

    val photos = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "image" }
    val videos = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "video" }
    val docs = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "file" }
    val audios = messages.filter { it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "audio" }
    val links = messages.flatMap { m -> Regex("https?://\\S+").findAll(m.text).map { it.value } }.distinct()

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
                    model = m.fileUrl, contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(82.dp).clip(RoundedCornerShape(12.dp)).background(theme.raised)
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
            color = theme.textSecondary, fontSize = 13.sp
        )
    } else {
        favMessages.forEach { m ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.raised.copy(alpha = 0.5f)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = m.text.ifBlank { m.fileName.ifBlank { "[Медиа]" } },
                    color = theme.textPrimary, fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Убрать", color = theme.accentLight, fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        SettingsPrefs.toggleFavorite(context, chatRoomId, m.id)
                        onFavoritesChanged(SettingsPrefs.getFavorites(context, chatRoomId))
                    }
                )
            }
        }
    }
}