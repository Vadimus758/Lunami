package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatBubble(
    message: ChatMessage,
    isMine: Boolean,
    isRead: Boolean,
    onImageClick: (String) -> Unit = {},
    onReply: (ChatMessage) -> Unit = {},
    onCopy: (ChatMessage) -> Unit = {},
    onEdit: (ChatMessage) -> Unit = {},
    onDelete: (ChatMessage) -> Unit = {},
    onShare: (ChatMessage) -> Unit = {},
    onDetails: (ChatMessage) -> Unit = {}
) {
    val bubbleColor = if (isMine) VioletColor else Panel
    val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    val border: BorderStroke? = if (isMine) null else BorderStroke(1.dp, Raised)
    val timeColor = if (isMine) Color.White.copy(alpha = 0.7f) else Color.Gray
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Text(
            text = if (isMine) "Вы" else message.senderName.ifBlank { message.senderNickname },
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
        )

        Box {
            Card(
                shape = shape,
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                border = border,
                modifier = Modifier
                    .widthIn(max = 270.dp)
                    .combinedClickable(
                        onClick = { },
                        onLongClick = { expanded = true }
                    )
            ) {
                Column {
                    if (message.replyToText.isNotBlank() || message.replyToSender.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = message.replyToSender,
                                color = if (isMine) Color.White.copy(alpha = 0.85f) else Lilac,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = message.replyToText,
                                color = if (isMine) Color.White.copy(alpha = 0.75f) else Color.Gray,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(
                            color = if (isMine) Color.White.copy(alpha = 0.25f) else Raised
                        )
                    }

                    when {
                        message.type == "image" && message.fileUrl.isNotBlank() -> {
                            Column(modifier = Modifier.padding(6.dp)) {
                                AsyncImage(
                                    model = message.fileUrl,
                                    contentDescription = "Фото",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Raised)
                                        .clickable { onImageClick(message.fileUrl) }
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (message.editedAt > 0L) {
                                        Text("изменено", color = timeColor, fontSize = 10.sp)
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(formatTime(message.timestamp), color = timeColor, fontSize = 10.sp)
                                    if (isMine) {
                                        Spacer(Modifier.width(6.dp))
                                        MoonStatus(isRead = isRead, onViolet = true)
                                    }
                                }
                            }
                        }
                        message.type == "file" && message.fileUrl.isNotBlank() -> {
                            val uriHandler = LocalUriHandler.current
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.clickable { uriHandler.openUri(message.fileUrl) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.List,
                                        contentDescription = null,
                                        tint = if (isMine) Color.White else Lilac,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.widthIn(max = 180.dp)) {
                                        Text(
                                            text = message.fileName.ifBlank { "Файл" },
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (message.fileSize > 0) {
                                            Text(
                                                text = formatFileSize(message.fileSize),
                                                color = timeColor,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (message.editedAt > 0L) {
                                        Text("изменено", color = timeColor, fontSize = 10.sp)
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(formatTime(message.timestamp), color = timeColor, fontSize = 10.sp)
                                    if (isMine) {
                                        Spacer(Modifier.width(6.dp))
                                        MoonStatus(isRead = isRead, onViolet = true)
                                    }
                                }
                            }
                        }
                        else -> {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = message.text,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(Modifier.width(8.dp))
                                if (message.editedAt > 0L) {
                                    Text("изменено", color = timeColor, fontSize = 10.sp)
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(formatTime(message.timestamp), color = timeColor, fontSize = 10.sp)
                                if (isMine) {
                                    Spacer(Modifier.width(6.dp))
                                    MoonStatus(isRead = isRead, onViolet = true)
                                }
                            }
                        }
                    }
                }
            }

            MessageDropdownMenu(
                expanded = expanded,
                onDismiss = { expanded = false },
                isMine = isMine,
                hasText = message.text.isNotBlank(),
                onReply = { expanded = false; onReply(message) },
                onCopy = { expanded = false; onCopy(message) },
                onEdit = { expanded = false; onEdit(message) },
                onDelete = { expanded = false; onDelete(message) },
                onShare = { expanded = false; onShare(message) },
                onDetails = { expanded = false; onDetails(message) }
            )
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    val kb = bytes / 1024.0
    return if (kb < 1024) String.format(Locale.getDefault(), "%.1f КБ", kb)
    else String.format(Locale.getDefault(), "%.1f МБ", kb / 1024.0)
}