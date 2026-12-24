package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(
    onAnonymousLogin: () -> Unit,
    onRecovery: () -> Unit
) {
    val theme = ThemeManager.currentTheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF070512),
                        Color(0xFF100A26),
                        Color(0xFF180E36)
                    )
                )
            )
    ) {
        // Тонкий звёздный фон
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Triple(0.12f, 0.14f, 5f),
                Triple(0.86f, 0.12f, 7f),
                Triple(0.78f, 0.24f, 4f),
                Triple(0.20f, 0.30f, 3f),
                Triple(0.88f, 0.42f, 4f),
                Triple(0.10f, 0.68f, 4f),
                Triple(0.84f, 0.74f, 5f),
                Triple(0.28f, 0.84f, 3f),
                Triple(0.70f, 0.88f, 4f)
            )
            stars.forEach { (fx, fy, r) ->
                val pos = Offset(size.width * fx, size.height * fy)
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = r.dp.toPx() * 0.32f,
                    center = pos
                )
                if (r >= 6f) {
                    val len = 6.dp.toPx()
                    drawLine(
                        color = Color(0xFFB985FF).copy(alpha = 0.38f),
                        start = Offset(pos.x - len, pos.y),
                        end = Offset(pos.x + len, pos.y),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFB985FF).copy(alpha = 0.38f),
                        start = Offset(pos.x, pos.y - len),
                        end = Offset(pos.x, pos.y + len),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.55f))

            // Чистый векторный знак Lunveil без растровых картинок и текста внутри
            Box(
                modifier = Modifier.size(172.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.40f

                    // Мягкое свечение
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                theme.accent.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.52f
                        ),
                        radius = size.minDimension * 0.52f,
                        center = center
                    )

                    // Тонкое внешнее кольцо
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.35f),
                        radius = r * 1.22f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )

                    // Орбита
                    val orbitWidth = r * 2.15f
                    val orbitHeight = r * 0.62f
                    drawOval(
                        color = theme.accentLight.copy(alpha = 0.45f),
                        topLeft = Offset(center.x - orbitWidth / 2f, center.y - orbitHeight / 2f),
                        size = androidx.compose.ui.geometry.Size(orbitWidth, orbitHeight),
                        style = Stroke(width = 1.4.dp.toPx())
                    )

                    // Полумесяц
                    val outer = Path().apply {
                        addOval(Rect(center = Offset(center.x - r * 0.08f, center.y), radius = r * 0.82f))
                    }
                    val inner = Path().apply {
                        addOval(Rect(center = Offset(center.x + r * 0.24f, center.y - r * 0.14f), radius = r * 0.72f))
                    }
                    val crescent = Path.combine(PathOperation.Difference, outer, inner)

                    drawPath(
                        path = crescent,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                theme.accent,
                                theme.accentLight,
                                Color(0xFFF2E6FF)
                            ),
                            start = Offset(center.x - r, center.y + r),
                            end = Offset(center.x + r, center.y - r)
                        )
                    )

                    // 4-лучевая звезда в центре
                    val sx = center.x + r * 0.28f
                    val sy = center.y - r * 0.02f
                    val big = r * 0.46f
                    val small = r * 0.10f
                    val star = Path().apply {
                        moveTo(sx, sy - big)
                        quadraticBezierTo(sx + small, sy - small, sx + big, sy)
                        quadraticBezierTo(sx + small, sy + small, sx, sy + big)
                        quadraticBezierTo(sx - small, sy + small, sx - big, sy)
                        quadraticBezierTo(sx - small, sy - small, sx, sy - big)
                        close()
                    }
                    drawPath(
                        path = star,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, theme.accentLight)
                        )
                    )

                    // Маленькие звёзды-искры
                    val spark1 = Offset(center.x + r * 0.72f, center.y - r * 0.48f)
                    val spark2 = Offset(center.x + r * 0.50f, center.y + r * 0.40f)
                    listOf(spark1, spark2).forEach { p ->
                        val s = r * 0.14f
                        val sp = Path().apply {
                            moveTo(p.x, p.y - s)
                            quadraticBezierTo(p.x, p.y, p.x + s, p.y)
                            quadraticBezierTo(p.x, p.y, p.x, p.y + s)
                            quadraticBezierTo(p.x, p.y, p.x - s, p.y)
                            quadraticBezierTo(p.x, p.y, p.x, p.y - s)
                            close()
                        }
                        drawPath(sp, color = Color(0xFFE5C8FF).copy(alpha = 0.9f))
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "LUNVEIL",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Твоя закрытая сеть",
                color = theme.accentLight,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(42.dp))

            Button(
                onClick = onAnonymousLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) {
                Text(
                    text = "Войти в приложение",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onRecovery,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = theme.panel.copy(alpha = 0.55f),
                    contentColor = theme.accentLight
                )
            ) {
                Text(
                    text = "Восстановить по ключу",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.weight(0.45f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.panel.copy(alpha = 0.85f))
                    .border(1.dp, theme.raised, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.raised.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = theme.accentLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Вход по устройству",
                        color = Color(0xFFF5F1FF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Без регистрации, телефона и почты",
                        color = Color(0xFF9E95B8),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Версия 1.0.0",
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}