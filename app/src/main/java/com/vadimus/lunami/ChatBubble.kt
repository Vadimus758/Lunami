package com.vadimus.lunami

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage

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
    var showMenu by remember { mutableStateOf(false) }
    val theme = ThemeManager.currentTheme

    val bubbleShape = if (isMine) {
        RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp)
    }
    val bubbleBg = if (isMine) {
        theme.accent.copy(alpha = 0.20f)
    } else {
        theme.panel
    }
    val bubbleBorder = if (isMine) {
        theme.accent.copy(alpha = 0.55f)
    } else {
        theme.raised
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 64.dp, max = 280.dp)
                .clip(bubbleShape)
                .background(bubbleBg)
                .border(1.dp, bubbleBorder, bubbleShape)
                .combinedClickable(
                    onClick = { },
                    onLongClick = { showMenu = true }
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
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
                            .height(32.dp)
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
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .widthIn(max = 235.dp)
                                .heightIn(max = 320.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = { onImageClick(message.fileUrl) },
                                    onLongClick = { showMenu = true }
                                )
                        )
                    }
                    if (message.text.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = message.text,
                            color = Color(0xFFF5F1FF),
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                "file" -> {
                    Row(
                        modifier = Modifier.widthIn(max = 250.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Файл",
                            tint = theme.accentLight,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.widthIn(max = 190.dp)) {
                            Text(
                                text = message.fileName.ifBlank { "Файл" },
                                color = Color(0xFFF5F1FF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                    if (message.text.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = message.text,
                            color = Color(0xFFF5F1FF),
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                else -> {
                    Text(
                        text = message.text,
                        color = Color(0xFFF5F1FF),
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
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
    }

    if (showMenu) {
        MessageActionDialog(
            message = message,
            isMine = isMine,
            onDismiss = { showMenu = false },
            onReply = {
                showMenu = false
                onReply(message)
            },
            onCopy = {
                showMenu = false
                onCopy(message)
            },
            onShare = {
                showMenu = false
                onShare(message)
            },
            onDetails = {
                showMenu = false
                onDetails(message)
            },
            onEdit = {
                showMenu = false
                onEdit(message)
            },
            onDelete = {
                showMenu = false
                onDelete(message)
            }
        )
    }
}

@Composable
private fun MessageActionDialog(
    message: ChatMessage,
    isMine: Boolean,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDetails: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = ThemeManager.currentTheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(theme.panel)
                    .border(1.dp, theme.accent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { }
                    )
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Сообщение",
                        color = Color(0xFF9E95B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatTime(message.timestamp),
                        color = Color(0xFF9E95B8),
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionTile(
                        icon = Icons.Default.ArrowBack,
                        label = "Ответить",
                        accent = theme.accentLight,
                        panel = theme.raised.copy(alpha = 0.75f),
                        border = theme.raised,
                        onClick = onReply,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        icon = Icons.Default.List,
                        label = "Копировать",
                        accent = theme.accentLight,
                        panel = theme.raised.copy(alpha = 0.75f),
                        border = theme.raised,
                        onClick = onCopy,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionTile(
                        icon = Icons.Default.Share,
                        label = "Поделиться",
                        accent = theme.accentLight,
                        panel = theme.raised.copy(alpha = 0.75f),
                        border = theme.raised,
                        onClick = onShare,
                        modifier = Modifier.weight(1f)
                    )
                    ActionTile(
                        icon = Icons.Default.Info,
                        label = "Детали",
                        accent = theme.accentLight,
                        panel = theme.raised.copy(alpha = 0.75f),
                        border = theme.raised,
                        onClick = onDetails,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isMine && message.type == "text") {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionTile(
                            icon = Icons.Default.Edit,
                            label = "Изменить",
                            accent = theme.accentLight,
                            panel = theme.raised.copy(alpha = 0.75f),
                            border = theme.raised,
                            onClick = onEdit,
                            modifier = Modifier.weight(1f)
                        )
                        ActionTile(
                            icon = Icons.Default.Delete,
                            label = "Удалить",
                            accent = Color(0xFFFF647D),
                            panel = Color(0xFFFF647D).copy(alpha = 0.12f),
                            border = Color(0xFFFF647D).copy(alpha = 0.35f),
                            onClick = onDelete,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    ActionTile(
                        icon = Icons.Default.Delete,
                        label = "Удалить",
                        accent = Color(0xFFFF647D),
                        panel = Color(0xFFFF647D).copy(alpha = 0.12f),
                        border = Color(0xFFFF647D).copy(alpha = 0.35f),
                        onClick = onDelete,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.accent.copy(alpha = 0.18f))
                        .border(1.dp, theme.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Закрыть",
                        color = theme.accentLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    panel: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(panel)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (label == "Удалить") accent else Color(0xFFF5F1FF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

private fun formatAttachmentSize(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format("%.1f МБ", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format("%.1f КБ", bytes / 1024.0)
        else -> "$bytes Б"
    }
}