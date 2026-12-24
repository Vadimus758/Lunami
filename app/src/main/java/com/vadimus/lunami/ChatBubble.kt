package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
private fun CrescentGlyph(
    color: Color,
    size: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            addOval(Rect(center = Offset(w * 0.50f, h * 0.50f), radius = w * 0.44f))
        }
        val inner = Path().apply {
            addOval(Rect(center = Offset(w * 0.66f, h * 0.40f), radius = w * 0.38f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)
        drawPath(crescent, color = color)
    }
}

@Composable
private fun MessageCrescentStatus(
    isRead: Boolean,
    modifier: Modifier = Modifier
) {
    val sentColor = Color(0xFF9E95B8)
    val readColor = ThemeManager.currentTheme.accentLight

    if (isRead) {
        Row(modifier = modifier) {
            CrescentGlyph(color = readColor, size = 12.dp)
            Spacer(Modifier.width(1.dp))
            CrescentGlyph(color = readColor, size = 12.dp)
        }
    } else {
        CrescentGlyph(color = sentColor, size = 12.dp, modifier = modifier)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatBubble(
    message: ChatMessage,
    isMine: Boolean,
    isRead: Boolean,
    onImageClick: (String) -> Unit,
    onReply: (ChatMessage) -> Unit,
    onCopy: (ChatMessage) -> Unit,
    onEdit: (ChatMessage) -> Unit,
    onDelete: (ChatMessage) -> Unit,
    onShare: (ChatMessage) -> Unit,
    onDetails: (ChatMessage) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val theme = ThemeManager.currentTheme
    val bubbleShape = if (isMine) {
        RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp)
    }
    val bubbleBg = if (isMine) {
        theme.accent.copy(alpha = 0.24f)
    } else {
        theme.panel
    }
    val bubbleBorder = if (isMine) {
        theme.accent.copy(alpha = 0.85f)
    } else {
        theme.raised
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Box {
            Column(
                modifier = Modifier
                    .widthIn(max = 285.dp)
                    .clip(bubbleShape)
                    .background(bubbleBg)
                    .border(1.dp, bubbleBorder, bubbleShape)
                    .combinedClickable(
                        onClick = { },
                        onLongClick = { menuExpanded = true }
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (message.replyToText.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(theme.accentLight)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            if (message.replyToSender.isNotBlank()) {
                                Text(
                                    text = message.replyToSender,
                                    color = theme.accentLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = message.replyToText,
                                color = theme.accentLight.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 2
                            )
                        }
                    }
                }

                when (message.type) {
                    "image" -> {
                        if (message.fileUrl.isNotBlank()) {
                            AsyncImage(
                                model = message.fileUrl,
                                contentDescription = "Изображение",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .combinedClickable(
                                        onClick = { onImageClick(message.fileUrl) },
                                        onLongClick = { menuExpanded = true }
                                    )
                            )
                        }
                        if (message.text.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = message.text,
                                color = Color(0xFFF5F1FF),
                                fontSize = 14.sp
                            )
                        }
                    }

                    "file" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Файл",
                                tint = theme.accentLight,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = message.fileName.ifBlank { "Файл" },
                                    color = Color(0xFFF5F1FF),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                                if (message.fileSize > 0L) {
                                    Text(
                                        text = formatAttachmentSize(message.fileSize),
                                        color = Color(0xFF9E95B8),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = message.text,
                            color = Color(0xFFF5F1FF),
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = formatTime(message.timestamp),
                        color = Color(0xFF9E95B8),
                        fontSize = 10.sp
                    )
                    if (message.editedAt > 0L) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "изменено",
                            color = Color(0xFF9E95B8),
                            fontSize = 9.sp
                        )
                    }
                    if (isMine) {
                        Spacer(Modifier.width(5.dp))
                        MessageCrescentStatus(isRead = isRead)
                    }
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Ответить") },
                    onClick = {
                        menuExpanded = false
                        onReply(message)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Копировать") },
                    onClick = {
                        menuExpanded = false
                        onCopy(message)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Поделиться") },
                    onClick = {
                        menuExpanded = false
                        onShare(message)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Детали") },
                    onClick = {
                        menuExpanded = false
                        onDetails(message)
                    }
                )
                if (isMine && message.type == "text") {
                    DropdownMenuItem(
                        text = { Text("Изменить") },
                        onClick = {
                            menuExpanded = false
                            onEdit(message)
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Удалить", color = Color(0xFFFF647D)) },
                    onClick = {
                        menuExpanded = false
                        onDelete(message)
                    }
                )
            }
        }
    }
}

private fun formatAttachmentSize(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format("%.1f МБ", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format("%.1f КБ", bytes / 1024.0)
        else -> "$bytes Б"
    }
}