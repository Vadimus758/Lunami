package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
private fun PaperclipGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.35f, h * 0.65f)
            lineTo(w * 0.68f, h * 0.32f)
            quadraticBezierTo(w * 0.82f, h * 0.18f, w * 0.92f, h * 0.30f)
            quadraticBezierTo(w * 1.00f, h * 0.42f, w * 0.84f, h * 0.58f)
            lineTo(w * 0.46f, h * 0.92f)
            quadraticBezierTo(w * 0.30f, h * 1.04f, w * 0.16f, h * 0.88f)
            quadraticBezierTo(w * 0.04f, h * 0.72f, w * 0.20f, h * 0.56f)
            lineTo(w * 0.58f, h * 0.20f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun SendMoonPlaneIcon(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val theme = ThemeManager.currentTheme
    val accent = theme.accent
    val light = theme.accentLight

    Canvas(modifier = modifier.fillMaxSize().padding(4.dp)) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.50f, h * 0.50f)

        // Мягкое свечение по центру круга
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = if (active) 0.40f else 0.25f),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = center
        )

        // Полумесяц
        val outer = Path().apply {
            addOval(Rect(center = Offset(w * 0.39f, h * 0.54f), radius = w * 0.27f))
        }
        val inner = Path().apply {
            addOval(Rect(center = Offset(w * 0.48f, h * 0.47f), radius = w * 0.22f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)

        drawPath(
            path = crescent,
            brush = Brush.linearGradient(
                colors = listOf(
                    accent,
                    light,
                    Color.White
                ),
                start = Offset(w * 0.14f, h * 0.78f),
                end = Offset(w * 0.52f, h * 0.28f)
            )
        )

        drawPath(
            path = crescent,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 0.7.dp.toPx())
        )

        // Бумажный самолётик
        val nose = Offset(w * 0.86f, h * 0.22f)
        val leftTip = Offset(w * 0.48f, h * 0.43f)
        val notch = Offset(w * 0.65f, h * 0.51f)
        val bottomKeel = Offset(w * 0.59f, h * 0.69f)
        val rightTail = Offset(w * 0.77f, h * 0.57f)

        val leftWing = Path().apply {
            moveTo(nose.x, nose.y)
            lineTo(leftTip.x, leftTip.y)
            lineTo(notch.x, notch.y)
            close()
        }
        drawPath(
            path = leftWing,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    light,
                    accent
                ),
                start = nose,
                end = leftTip
            )
        )

        val rightWing = Path().apply {
            moveTo(nose.x, nose.y)
            lineTo(rightTail.x, rightTail.y)
            lineTo(notch.x, notch.y)
            close()
        }
        drawPath(
            path = rightWing,
            brush = Brush.linearGradient(
                colors = listOf(
                    light,
                    accent,
                    accent.copy(alpha = 0.8f)
                ),
                start = nose,
                end = rightTail
            )
        )

        val keel = Path().apply {
            moveTo(leftTip.x, leftTip.y)
            lineTo(bottomKeel.x, bottomKeel.y)
            lineTo(notch.x, notch.y)
            close()
        }
        drawPath(
            path = keel,
            brush = Brush.linearGradient(
                colors = listOf(
                    accent.copy(alpha = 0.9f),
                    accent.copy(alpha = 0.55f)
                ),
                start = notch,
                end = bottomKeel
            )
        )

        val outline = Path().apply {
            moveTo(nose.x, nose.y)
            lineTo(leftTip.x, leftTip.y)
            lineTo(bottomKeel.x, bottomKeel.y)
            lineTo(notch.x, notch.y)
            lineTo(rightTail.x, rightTail.y)
            close()
        }
        drawPath(
            path = outline,
            color = Color.White.copy(alpha = 0.75f),
            style = Stroke(
                width = 0.8.dp.toPx(),
                join = StrokeJoin.Round,
                cap = StrokeCap.Round
            )
        )
    }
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
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    theme.accent.copy(alpha = 0.35f),
                                    Color(0xFF0B0618)
                                )
                            )
                        )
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
                        SendMoonPlaneIcon(
                            active = canSend,
                            modifier = Modifier.alpha(if (canSend) 1f else 0.8f)
                        )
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