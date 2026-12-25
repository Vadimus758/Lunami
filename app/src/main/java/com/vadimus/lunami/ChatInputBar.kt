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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
private fun NeonMoonPlaneIcon(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val glow = if (active) 1f else 0.55f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.46f, h * 0.52f)

        // Мягкое неоновое свечение
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF8945FF).copy(alpha = 0.42f * glow),
                    Color(0xFF4C1D95).copy(alpha = 0.18f * glow),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = center
        )

        // Орбита
        val orbitTopLeft = Offset(w * 0.02f, h * 0.44f)
        val orbitSize = Size(w * 0.92f, h * 0.30f)
        rotate(degrees = -22f, pivot = center) {
            drawOval(
                color = Color(0xFFB985FF).copy(alpha = 0.28f * glow),
                topLeft = orbitTopLeft,
                size = orbitSize,
                style = Stroke(width = 3.5.dp.toPx())
            )
            drawOval(
                color = Color(0xFFE9D5FF).copy(alpha = 0.8f * glow),
                topLeft = orbitTopLeft,
                size = orbitSize,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Полумесяц
        val outer = Path().apply {
            addOval(Rect(center = Offset(w * 0.40f, h * 0.52f), radius = w * 0.32f))
        }
        val inner = Path().apply {
            addOval(Rect(center = Offset(w * 0.55f, h * 0.44f), radius = w * 0.25f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)

        drawPath(
            path = crescent,
            color = Color(0xFF8945FF).copy(alpha = 0.48f * glow)
        )
        drawPath(
            path = crescent,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF6C2BD9),
                    Color(0xFF9D4EDD),
                    Color(0xFFE9D5FF),
                    Color.White
                ),
                start = Offset(w * 0.12f, h * 0.82f),
                end = Offset(w * 0.62f, h * 0.22f)
            )
        )
        drawPath(
            path = crescent,
            color = Color(0xFFF3E8FF).copy(alpha = 0.85f),
            style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round)
        )

        // Передняя часть орбиты
        rotate(degrees = -22f, pivot = center) {
            drawArc(
                color = Color(0xFFF3E8FF).copy(alpha = 0.85f * glow),
                startAngle = 15f,
                sweepAngle = 135f,
                useCenter = false,
                topLeft = orbitTopLeft,
                size = orbitSize,
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Бумажный самолётик
        val nose = Offset(w * 0.96f, h * 0.14f)
        val leftTip = Offset(w * 0.44f, h * 0.42f)
        val notch = Offset(w * 0.66f, h * 0.54f)
        val keelBottom = Offset(w * 0.56f, h * 0.86f)
        val rightTail = Offset(w * 0.82f, h * 0.62f)

        val leftWing = Path().apply {
            moveTo(nose.x, nose.y)
            lineTo(leftTip.x, leftTip.y)
            lineTo(notch.x, notch.y)
            close()
        }
        drawPath(
            path = leftWing,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFE9D5FF), Color(0xFF9D4EDD)),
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
                colors = listOf(Color(0xFFD8B4FE), Color(0xFF8945FF), Color(0xFF4C1D95)),
                start = nose,
                end = rightTail
            )
        )

        val keel = Path().apply {
            moveTo(leftTip.x, leftTip.y)
            lineTo(keelBottom.x, keelBottom.y)
            lineTo(notch.x, notch.y)
            close()
        }
        drawPath(
            path = keel,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF7C3AED), Color(0xFF3B0764)),
                start = notch,
                end = keelBottom
            )
        )

        val outline = Path().apply {
            moveTo(nose.x, nose.y)
            lineTo(leftTip.x, leftTip.y)
            lineTo(keelBottom.x, keelBottom.y)
            lineTo(notch.x, notch.y)
            lineTo(rightTail.x, rightTail.y)
            close()
        }
        drawPath(
            path = outline,
            color = Color(0xFFF3E8FF).copy(alpha = 0.85f),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
        drawLine(
            color = Color(0xFF4C1D95).copy(alpha = 0.75f),
            start = nose,
            end = notch,
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFE9D5FF).copy(alpha = 0.65f),
            start = notch,
            end = keelBottom,
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round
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
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = if (canSend) {
                                    listOf(Color(0xFF2A1750), Color(0xFF0B0618))
                                } else {
                                    listOf(Color(0xFF1A152B), Color(0xFF0E0B18))
                                }
                            )
                        )
                        .border(
                            width = if (canSend) 1.4.dp else 1.dp,
                            color = if (canSend) Color(0xFFB985FF) else theme.raised,
                            shape = CircleShape
                        )
                        .clickable(enabled = canSend) { onSend() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = theme.accentLight,
                            strokeWidth = 2.dp
                        )
                    } else {
                        NeonMoonPlaneIcon(
                            active = canSend,
                            modifier = Modifier.alpha(if (canSend) 1f else 0.6f)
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