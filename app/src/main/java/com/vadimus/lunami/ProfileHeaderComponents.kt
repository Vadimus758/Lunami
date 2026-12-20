package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ProfileCoverHeader(
    avatarUrl: String,
    isUploading: Boolean,
    onAvatarClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A0B2E), Color(0xFF3A1C71), Color(0xFF1D1533))
                    )
                )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                // Мягкое свечение: радиус больше экрана, чтобы край не был виден
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VioletColor.copy(alpha = 0.35f),
                            VioletColor.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        radius = size.width * 1.1f,
                        center = Offset(size.width * 0.85f, size.height * 0.20f)
                    ),
                    radius = size.width * 1.1f,
                    center = Offset(size.width * 0.85f, size.height * 0.20f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Lilac.copy(alpha = 0.20f),
                            Lilac.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        radius = size.width * 0.9f,
                        center = Offset(size.width * 0.10f, size.height * 0.80f)
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.10f, size.height * 0.80f)
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter).size(112.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Raised)
                    .border(2.dp, VioletColor.copy(alpha = 0.8f), CircleShape)
                    .clickable(enabled = !isUploading) { onAvatarClick() },
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Аватар",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(64.dp))
                }
                if (isUploading) {
                    CircularProgressIndicator(color = VioletColor, modifier = Modifier.size(34.dp))
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(VioletColor),
                contentAlignment = Alignment.Center
            ) {
                CameraBadgeIcon(Modifier.size(18.dp), Color.White, VioletColor)
            }
        }
    }
}

@Composable
fun CameraBadgeIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    holeColor: Color = VioletColor
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.32f),
            size = Size(w * 0.84f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.16f),
            size = Size(w * 0.32f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(color = holeColor, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.60f))
        drawCircle(color = color, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.60f))
    }
}

@Composable
fun ProfileStatusPill(statusText: String, dotColor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Panel)
            .border(1.dp, Raised, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(8.dp))
        Text(statusText, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ProfileIdCard(publicId: String, onCopy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .border(1.dp, Raised, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IdCardIcon(Modifier.size(28.dp), VioletColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("ID пользователя", color = Color.Gray, fontSize = 11.sp)
            Text(publicId, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onCopy() },
            contentAlignment = Alignment.Center
        ) {
            CopyIconSmall(Modifier.size(20.dp), Lilac, Panel)
        }
    }
}

@Composable
fun ProfileBioCard(bio: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .border(1.dp, Raised, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Person, null, tint = Lilac, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("О себе", color = Color.Gray, fontSize = 11.sp)
            Text(
                text = if (bio.isBlank()) "Добавьте описание" else bio,
                color = if (bio.isBlank()) Color.Gray else Color.White,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text("›", color = Color.Gray, fontSize = 22.sp)
    }
}

@Composable
fun CopyIconSmall(
    modifier: Modifier = Modifier,
    color: Color = Lilac,
    holeColor: Color = Panel
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.10f

        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.58f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = holeColor,
            topLeft = Offset(w * 0.08f, h * 0.26f),
            size = Size(w * 0.58f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.26f),
            size = Size(w * 0.58f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke)
        )
    }
}

@Composable
fun IdCardIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f

        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.06f, h * 0.22f),
            size = Size(w * 0.88f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke)
        )
        // Голова человечка внутри карточки
        drawCircle(color = color, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.46f))
        // Плечи
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.20f, h * 0.52f),
            size = Size(w * 0.20f, h * 0.14f),
            style = Stroke(width = stroke)
        )
        // Две линии справа (текст на карте)
        drawLine(
            color = color,
            start = Offset(w * 0.52f, h * 0.42f),
            end = Offset(w * 0.84f, h * 0.42f),
            strokeWidth = stroke
        )
        drawLine(
            color = color,
            start = Offset(w * 0.52f, h * 0.56f),
            end = Offset(w * 0.74f, h * 0.56f),
            strokeWidth = stroke
        )
    }
}