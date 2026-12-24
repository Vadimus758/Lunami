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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
private fun SendMoonPlaneGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height

        // Полумесяц слева
        val outer = Path().apply {
            addOval(Rect(center = Offset(w * 0.40f, h * 0.52f), radius = w * 0.34f))
        }
        val inner = Path().apply {
            addOval(Rect(center = Offset(w * 0.50f, h * 0.44f), radius = w * 0.30f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)
        drawPath(path = crescent, color = color)

        // Бумажный самолётик справа вверху
        val plane = Path().apply {
            moveTo(w * 0.50f, h * 0.40f)
            lineTo(w * 0.92f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.60f)
            lineTo(w * 0.64f, h * 0.46f)
            lineTo(w * 0.72f, h * 0.36f)
            lineTo(w * 0.58f, h * 0.44f)
            close()
        }
        drawPath(
            path = plane,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, color),
                start = Offset(w * 0.50f, h * 0.60f),
                end = Offset(w * 0.92f, h * 0.20f)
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
    onSend: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    val canSend = inputText.isNotBlank() && !isUploading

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
                                    text = "Сообщение...",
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(theme.raised.copy(alpha = 0.75f))
                        .border(
                            width = 1.dp,
                            color = if (canSend) theme.accent else theme.raised,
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
                        SendMoonPlaneGlyph(
                            color = if (canSend) theme.accentLight else Color(0xFF7A7194),
                            modifier = Modifier.alpha(if (canSend) 1f else 0.65f)
                        )
                    }
                }
            }
        }
    }
}