package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
                        Color(0xFF120B2E),
                        Color(0xFF1B103F)
                    )
                )
            )
    ) {
        // Звёздный фон
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Triple(0.12f, 0.16f, 6f),
                Triple(0.84f, 0.13f, 8f),
                Triple(0.76f, 0.27f, 4f),
                Triple(0.22f, 0.34f, 4f),
                Triple(0.18f, 0.52f, 3f),
                Triple(0.86f, 0.44f, 5f),
                Triple(0.78f, 0.62f, 4f),
                Triple(0.10f, 0.72f, 4f),
                Triple(0.88f, 0.78f, 6f),
                Triple(0.30f, 0.86f, 3f),
                Triple(0.68f, 0.90f, 4f)
            )
            stars.forEach { (fx, fy, r) ->
                val pos = Offset(size.width * fx, size.height * fy)
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = r.dp.toPx() * 0.35f,
                    center = pos
                )
                if (r > 5f) {
                    val len = 7.dp.toPx()
                    drawLine(
                        color = Color(0xFFB985FF).copy(alpha = 0.45f),
                        start = Offset(pos.x - len, pos.y),
                        end = Offset(pos.x + len, pos.y),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFB985FF).copy(alpha = 0.45f),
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
            Spacer(Modifier.weight(0.6f))

            // Круглая рамка с логотипом: внутренний отступ, чтобы фото не наезжало на кольцо
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF07030F))
                    .border(
                        width = 1.8.dp,
                        brush = Brush.sweepGradient(
                            listOf(
                                theme.accent.copy(alpha = 0.85f),
                                theme.accentLight.copy(alpha = 0.95f),
                                theme.accent.copy(alpha = 0.45f),
                                theme.accent.copy(alpha = 0.85f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_moon),
                    contentDescription = "Lunveil",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "LUNVEIL",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Твоя закрытая сеть",
                color = Color(0xFFB985FF),
                fontSize = 15.sp,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(46.dp))

            Button(
                onClick = onAnonymousLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) {
                Text(
                    text = "Войти в приложение",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = onRecovery,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.2.dp,
                    Color.White.copy(alpha = 0.55f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB985FF))
            ) {
                Text(
                    text = "Восстановить по ключу",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.weight(0.4f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.panel.copy(alpha = 0.85f))
                    .border(1.dp, theme.raised, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = theme.accentLight,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Вход по устройству",
                        color = Color.White,
                        fontSize = 15.sp,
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