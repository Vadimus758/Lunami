package com.vadimus.lunami

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val SendMonochromeFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0f, 0f, 0f, 0f, 255f,
            0f, 0f, 0f, 0f, 255f,
            0f, 0f, 0f, 0f, 255f,
            0.3f, 0.59f, 0.11f, 0f, 0f
        )
    )
)

@Composable
private fun SendIcon(active: Boolean, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_send_lunveil),
        contentDescription = "Отправить",
        colorFilter = SendMonochromeFilter,
        modifier = modifier
            .size(28.dp)
            .alpha(if (active) 1f else 0.45f)
    )
}

@Composable
private fun PaperclipGlyph(color: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Default.List,
        contentDescription = "Прикрепить",
        tint = color,
        modifier = modifier.size(20.dp)
    )
}

@Composable
fun ChatInputBar(
    inputText: String,
    onValueChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    isUploading: Boolean,
    replyTo: ChatMessage?,
    onCancelReply: () -> Unit,
    pendingAttachment: PendingAttachment?,
    onCancelAttachment: () -> Unit,
    onSend: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    val canSend = (inputText.isNotBlank() || pendingAttachment != null) && !isUploading

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(theme.panel.copy(alpha = 0.96f))
                .border(1.dp, theme.accent.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            if (pendingAttachment != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.raised.copy(alpha = 0.65f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pendingAttachment.type == "image") {
                        AsyncImage(
                            model = pendingAttachment.uri,
                            contentDescription = "Выбранное фото",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(theme.panel),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Файл",
                                tint = theme.accentLight
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (pendingAttachment.type == "image") "Фото" else pendingAttachment.name,
                            color = Color(0xFFF5F1FF),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (pendingAttachment.size > 0L) {
                            Text(
                                text = formatPendingSize(pendingAttachment.size),
                                color = Color(0xFF9E95B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onCancelAttachment,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Убрать вложение",
                            tint = Color(0xFF9E95B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (replyTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.raised)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(theme.accent)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = replyTo.senderName.ifBlank { replyTo.senderNickname },
                            color = theme.accentLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = replyTo.text.ifBlank { replyTo.fileName.ifBlank { "Вложение" } },
                            color = Color(0xFF9E95B8),
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = onCancelReply,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Отмена",
                            tint = Color(0xFF9E95B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.raised.copy(alpha = 0.7f))
                        .clickable(enabled = !isUploading) { onAttachClick() },
                    contentAlignment = Alignment.Center
                ) {
                    PaperclipGlyph(color = theme.accentLight)
                }

                Spacer(Modifier.width(6.dp))

                BasicTextField(
                    value = inputText,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp),
                    textStyle = TextStyle(
                        color = Color(0xFFF5F1FF),
                        fontSize = 15.sp
                    ),
                    maxLines = 4,
                    cursorBrush = SolidColor(theme.accent),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(theme.raised.copy(alpha = 0.45f))
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = if (pendingAttachment != null) "Добавить подпись..." else "Сообщение...",
                                    color = Color(0xFF9E95B8),
                                    fontSize = 15.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(theme.raised.copy(alpha = 0.8f))
                        .border(
                            width = 1.2.dp,
                            color = theme.accentLight.copy(alpha = if (canSend) 0.95f else 0.55f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canSend) { onSend() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = theme.accentLight,
                            strokeWidth = 2.dp
                        )
                    } else {
                        SendIcon(active = canSend)
                    }
                }
            }
        }
    }
}

private fun formatPendingSize(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format("%.1f МБ", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format("%.1f КБ", bytes / 1024.0)
        else -> "$bytes Б"
    }
}