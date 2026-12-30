package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class ChatMessageUi(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val fileName: String,
    val fileUrl: String,
    val fileSize: Long,
    val timestamp: Long,
    val forwarded: Boolean,
    val read: Boolean,
    val readBy: List<String> = emptyList(),
    val replyToSender: String = "",
    val replyToText: String = ""
)

fun chatFormatTime(ts: Long): String =
    if (ts <= 0L) "" else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))

fun chatFormatDate(ts: Long): String =
    if (ts <= 0L) "" else SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(ts))

fun formatChatFileSize(bytes: Long): String = when {
    bytes <= 0L -> ""
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f МБ", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.1f КБ", bytes / 1024.0)
    else -> "$bytes Б"
}

@Composable
fun CrescentTick(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val outer = Path().apply { addOval(Rect(0f, 0f, w, h)) }
        val inner = Path().apply { addOval(Rect(w * 0.34f, h * 0.08f, w * 1.06f, h * 0.92f)) }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)
        drawPath(crescent, color)
    }
}

@Composable
private fun SelectionCircle(selected: Boolean, accentLight: Color, textSecondary: Color) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) accentLight else Color.Transparent)
            .border(1.5.dp, if (selected) accentLight else textSecondary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Text("✓", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TickIcon(
    style: String,
    read: Boolean,
    accentLight: Color,
    textSecondary: Color
) {
    val color = if (read) accentLight else textSecondary
    when (style) {
        "check" -> {
            if (read) {
                Row {
                    Icon(Icons.Default.Check, null, tint = color, modifier = Modifier.size(14.dp))
                    Icon(
                        Icons.Default.Check, null, tint = color,
                        modifier = Modifier.size(14.dp).offset(x = (-6).dp)
                    )
                }
            } else {
                Icon(Icons.Default.Check, null, tint = color, modifier = Modifier.size(14.dp))
            }
        }
        "dot" -> {
            Row {
                Box(Modifier.size(6.dp).clip(CircleShape).background(color))
                if (read) {
                    Spacer(Modifier.width(2.dp))
                    Box(Modifier.size(6.dp).clip(CircleShape).background(color))
                }
            }
        }
        else -> {
            if (read) {
                Row {
                    CrescentTick(color = color, modifier = Modifier.size(12.dp))
                    CrescentTick(
                        color = color,
                        modifier = Modifier.size(12.dp).offset(x = (-4).dp)
                    )
                }
            } else {
                CrescentTick(color = color, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatMessageBubble(
    msg: ChatMessageUi,
    isMine: Boolean,
    chatTheme: ChatTheme?,
    globalTheme: ThemePreset,
    isFavorite: Boolean,
    menuExpanded: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    tickStyle: String,
    onDismissMenu: () -> Unit,
    onOpenMenu: () -> Unit,
    onToggleSelect: () -> Unit,
    onStartSelection: () -> Unit,
    onReply: () -> Unit,
    onForward: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val bubbleMine = chatTheme?.bubbleMine ?: globalTheme.accent.copy(alpha = 0.25f)
    val bubbleOther = chatTheme?.bubbleOther ?: globalTheme.panel
    val bubbleMineText = chatTheme?.bubbleMineText ?: globalTheme.textPrimary
    val bubbleOtherText = chatTheme?.bubbleOtherText ?: globalTheme.textPrimary
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.18f)
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val accentLight = chatTheme?.accentLight ?: globalTheme.accentLight

    val bubbleColor = if (isMine) bubbleMine else bubbleOther
    val textColor = if (isMine) bubbleMineText else bubbleOtherText
    val isImage = msg.fileUrl.isNotBlank() && guessType(msg.fileName, msg.fileUrl) == "image"
    val isFile = msg.fileUrl.isNotBlank() && !isImage

    var offsetX by remember { mutableStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .pointerInput(msg.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (offsetX < -120f) {
                            onReply()
                        }
                        offsetX = 0f
                    },
                    onDragCancel = { offsetX = 0f }
                ) { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount).coerceIn(-200f, 0f)
                }
            }
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectionMode) {
            SelectionCircle(selected = selected, accentLight = accentLight, textSecondary = textSecondary)
        }
        Box {
            Column(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bubbleColor)
                    .border(1.dp, if (selected && selectionMode) accentLight else borderColor, RoundedCornerShape(18.dp))
                    .combinedClickable(
                        onClick = {
                            if (selectionMode) onToggleSelect() else onOpenMenu()
                        },
                        onLongClick = {
                            if (selectionMode) onToggleSelect() else onStartSelection()
                        }
                    )
                    .padding(10.dp)
            ) {
                if (msg.forwarded) {
                    Text(
                        "Переслано",
                        color = if (isMine) bubbleMineText.copy(alpha = 0.75f) else accentLight,
                        fontSize = 10.sp
                    )
                }

                if (msg.replyToText.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(6.dp)
                    ) {
                        Text(
                            msg.replyToSender.ifBlank { "Ответ" },
                            color = accentLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            msg.replyToText,
                            color = textColor.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            maxLines = 2
                        )
                    }
                }

                if (isImage) {
                    AsyncImage(
                        model = msg.fileUrl,
                        contentDescription = msg.fileName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .heightIn(max = 220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    if (msg.text.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(msg.text, color = textColor, fontSize = 14.sp)
                    }
                } else if (isFile) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.List, null, tint = textColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = msg.fileName.ifBlank { "Файл" },
                                color = textColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2
                            )
                            val sizeText = formatChatFileSize(msg.fileSize)
                            if (sizeText.isNotBlank()) {
                                Text(sizeText, color = textSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                    if (msg.text.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(msg.text, color = textColor, fontSize = 14.sp)
                    }
                } else {
                    Text(msg.text, color = textColor, fontSize = 15.sp)
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFavorite) {
                        Text("★ ", color = accentLight, fontSize = 11.sp)
                    }
                    Text(chatFormatTime(msg.timestamp), color = textSecondary, fontSize = 10.sp)
                    if (isMine) {
                        Spacer(Modifier.width(5.dp))
                        TickIcon(
                            style = tickStyle,
                            read = msg.read,
                            accentLight = accentLight,
                            textSecondary = textSecondary
                        )
                    }
                }
            }

            if (!selectionMode) {
                DropdownMenu(expanded = menuExpanded, onDismissRequest = onDismissMenu) {
                    DropdownMenuItem(text = { Text("Переслать") }, onClick = onForward)
                    DropdownMenuItem(text = { Text("Выбрать несколько") }, onClick = onStartSelection)
                    DropdownMenuItem(
                        text = { Text(if (isFavorite) "Убрать из избранного" else "В избранное") },
                        onClick = onToggleFavorite
                    )
                }
            }
        }
    }
}