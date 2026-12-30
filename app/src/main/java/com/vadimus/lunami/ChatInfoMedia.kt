package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ChatInfoMediaSections(
    chatRoomId: String,
    messages: List<InfoMessage>,
    favorites: Set<String>,
    onFavoritesChanged: (Set<String>) -> Unit,
    onForwardMessage: (InfoMessage) -> Unit
) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("photos") }

    val photos = messages.filter {
        it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "image" && !isGifFile(it.fileName, it.fileUrl)
    }
    val gifs = messages.filter {
        it.fileUrl.isNotBlank() && isGifFile(it.fileName, it.fileUrl)
    }
    val videos = messages.filter {
        it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "video"
    }
    val docs = messages.filter {
        it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "file"
    }
    val audios = messages.filter {
        it.fileUrl.isNotBlank() && guessType(it.fileName, it.fileUrl) == "audio"
    }
    val links = messages.flatMap { m ->
        Regex("https?://\\S+").findAll(m.text).map { it.value }
    }.distinct()

    val categories = listOf(
        Triple("photos", "Фото", photos.size),
        Triple("videos", "Видео", videos.size),
        Triple("gifs", "GIF", gifs.size),
        Triple("docs", "Документы", docs.size),
        Triple("audios", "Голосовые", audios.size),
        Triple("links", "Ссылки", links.size)
    )

    ChatSectionTitle("Медиа и файлы")
    Spacer(Modifier.height(10.dp))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (id, label, count) ->
                    val selected = selectedCategory == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) theme.accent.copy(alpha = 0.2f)
                                else theme.raised.copy(alpha = 0.5f)
                            )
                            .border(
                                1.dp,
                                if (selected) theme.accent else theme.accent.copy(alpha = 0.15f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedCategory = id }
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (count > 0) "$label ($count)" else label,
                            color = if (selected) theme.textPrimary else theme.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    when (selectedCategory) {
        "photos" -> {
            if (photos.isEmpty()) Text("Нет фото", color = theme.textSecondary, fontSize = 13.sp)
            else Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photos.forEach { m ->
                    AsyncImage(
                        model = m.fileUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.raised)
                    )
                }
            }
        }
        "videos" -> {
            if (videos.isEmpty()) Text("Нет видео", color = theme.textSecondary, fontSize = 13.sp)
            else videos.forEach { FileRow("🎬", it.fileName.ifBlank { "Видео" }, it.fileUrl) }
        }
        "gifs" -> {
            if (gifs.isEmpty()) Text("Нет GIF", color = theme.textSecondary, fontSize = 13.sp)
            else Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                gifs.forEach { m ->
                    AsyncImage(
                        model = m.fileUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.raised)
                    )
                }
            }
        }
        "docs" -> {
            if (docs.isEmpty()) Text("Нет документов", color = theme.textSecondary, fontSize = 13.sp)
            else docs.forEach { FileRow("📄", it.fileName.ifBlank { "Файл" }, it.fileUrl) }
        }
        "audios" -> {
            if (audios.isEmpty()) Text("Нет голосовых", color = theme.textSecondary, fontSize = 13.sp)
            else audios.forEach { FileRow("🎤", it.fileName.ifBlank { "Аудио" }, it.fileUrl) }
        }
        "links" -> {
            if (links.isEmpty()) Text("Нет ссылок", color = theme.textSecondary, fontSize = 13.sp)
            else links.forEach { link ->
                Text(link, color = theme.accentLight, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    ChatSectionTitle("Поиск по переписке")
    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = theme.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
            textStyle = TextStyle(color = theme.textPrimary, fontSize = 14.sp),
            singleLine = true,
            cursorBrush = SolidColor(theme.accent),
            decorationBox = { inner ->
                if (searchQuery.isEmpty()) {
                    Text("Поиск по сообщениям...", color = theme.textSecondary, fontSize = 14.sp)
                }
                inner()
            }
        )
        if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Очистить",
                    tint = theme.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    if (searchQuery.isNotBlank()) {
        val found = messages.filter {
            it.text.contains(searchQuery, true) || it.fileName.contains(searchQuery, true)
        }
        if (found.isEmpty()) {
            Text("Ничего не найдено", color = theme.textSecondary, fontSize = 13.sp)
        } else {
            found.forEach { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.raised.copy(alpha = 0.4f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• ${m.text.ifBlank { m.fileName.ifBlank { "[Медиа]" } }}",
                        color = theme.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Переслать",
                        color = theme.accentLight,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onForwardMessage(m) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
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
                        onFavoritesChanged(SettingsPrefs.getFavorites(context, chatRoomId))
                    }
                )
            }
        }
    }
}