package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
fun ChatSectionTitle(text: String) {
    val theme = ThemeManager.currentTheme
    Text(text, color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun QuickAction(emoji: String, label: String, onClick: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(2.dp))
        Text(label, color = theme.textSecondary, fontSize = 11.sp)
    }
}

@Composable
fun FileRow(emoji: String, name: String, url: String) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(theme.raised.copy(alpha = 0.5f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = theme.textPrimary, fontSize = 13.sp)
            Text(url, color = theme.textSecondary, fontSize = 10.sp, maxLines = 1)
        }
    }
}

fun guessType(fileName: String, fileUrl: String): String {
    val lower = (fileName + fileUrl).lowercase()
    return when {
        lower.contains(".jpg") || lower.contains(".jpeg") || lower.contains(".png") ||
            lower.contains(".webp") || lower.contains(".gif") -> "image"
        lower.contains(".mp3") || lower.contains(".ogg") ||
            lower.contains(".m4a") || lower.contains(".wav") -> "audio"
        lower.contains(".mp4") || lower.contains(".mov") ||
            lower.contains(".mkv") || lower.contains(".webm") -> "video"
        else -> "file"
    }
}

fun isGifFile(fileName: String, fileUrl: String): Boolean {
    val lower = (fileName + fileUrl).lowercase()
    return lower.contains(".gif")
}

fun readLongSafeInfo(value: Any?): Long = when (value) {
    is Long -> value
    is Int -> value.toLong()
    is com.google.firebase.Timestamp -> value.toDate().time
    is java.util.Date -> value.time
    else -> 0L
}