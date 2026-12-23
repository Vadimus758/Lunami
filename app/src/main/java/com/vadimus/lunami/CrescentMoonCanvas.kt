package com.vadimus.lunami

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CrescentFingerprintMoon(
    state: CrescentFingerprintState,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "crescent_moon")

    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scanProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan"
    )

    val accentColor = when (state) {
        CrescentFingerprintState.IDLE -> Color(0xFFB388FF)
        CrescentFingerprintState.SCANNING -> Color(0xFF7C4DFF)
        CrescentFingerprintState.SUCCESS -> Color(0xFF69F0AE)
        CrescentFingerprintState.ERROR -> Color(0xFFFF5252)
    }

    val stars = remember {
        List(26) { index ->
            val angle = index * (2.0 * PI / 26.0)
            val radiusFactor = 0.62f + (index % 5) * 0.075f
            val sizeFactor = 1.2f + (index % 3) * 0.7f
            Triple(
                cos(angle).toFloat() * radiusFactor,
                sin(angle).toFloat() * radiusFactor,
                sizeFactor
            )
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.27f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                center = center,
                radius = size.minDimension * 0.5f
            ),
            radius = size.minDimension * 0.5f,
            center = center
        )

        stars.forEachIndexed { idx, (dx, dy, starSize) ->
            val twinkle = if ((idx + (rotation / 30f).toInt()) % 3 == 0) 0.9f else 0.35f
            val pos = Offset(
                center.x + dx * size.minDimension * 0.5f,
                center.y + dy * size.minDimension * 0.5f
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f * twinkle),
                radius = starSize.dp.toPx() * 0.45f,
                center = pos
            )
        }

        drawCircle(
            color = accentColor.copy(alpha = 0.25f),
            radius = baseRadius * 1.75f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        val outerCircle = Path().apply {
            addOval(Rect(center = center, radius = baseRadius * 1.25f))
        }
        val innerCircle = Path().apply {
            addOval(
                Rect(
                    center = Offset(
                        center.x + baseRadius * 0.42f,
                        center.y - baseRadius * 0.18f
                    ),
                    radius = baseRadius * 1.08f
                )
            )
        }
        val crescentPath = Path.combine(PathOperation.Difference, outerCircle, innerCircle)

        drawPath(
            path = crescentPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.95f),
                    accentColor.copy(alpha = 0.35f)
                ),
                start = Offset(center.x - baseRadius, center.y + baseRadius),
                end = Offset(center.x + baseRadius, center.y - baseRadius)
            )
        )

        drawPath(
            path = crescentPath,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 1.6.dp.toPx())
        )

        clipPath(crescentPath) {
            val ridgeColor = when (state) {
                CrescentFingerprintState.IDLE -> Color.White.copy(alpha = 0.38f)
                CrescentFingerprintState.SCANNING -> Color.White.copy(alpha = 0.8f)
                CrescentFingerprintState.SUCCESS -> Color(0xFF0A2E1A).copy(alpha = 0.65f)
                CrescentFingerprintState.ERROR -> Color(0xFF4A0A0A).copy(alpha = 0.75f)
            }

            for (i in 0 until 7) {
                val r = baseRadius * (0.22f + i * 0.135f)
                drawArc(
                    color = ridgeColor,
                    startAngle = 105f,
                    sweepAngle = 165f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r * 1.15f),
                    size = Size(r * 2f, r * 2.25f),
                    style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            for (i in 0..3) {
                val ox = center.x - baseRadius * 0.45f + i * baseRadius * 0.28f
                drawLine(
                    color = ridgeColor,
                    start = Offset(ox, center.y - baseRadius * 0.55f),
                    end = Offset(ox + baseRadius * 0.05f, center.y + baseRadius * 0.65f),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            if (state == CrescentFingerprintState.SCANNING) {
                val scanY = center.y - baseRadius * 1.2f + baseRadius * 2.4f * scanProgress
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFE1BEE7).copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        startY = scanY - baseRadius * 0.25f,
                        endY = scanY + baseRadius * 0.25f
                    ),
                    topLeft = Offset(center.x - baseRadius * 1.3f, scanY - baseRadius * 0.25f),
                    size = Size(baseRadius * 2.6f, baseRadius * 0.5f)
                )
            }
        }

        if (state == CrescentFingerprintState.SUCCESS) {
            drawCircle(
                color = Color(0xFF69F0AE).copy(alpha = 0.35f * (1f - scanProgress)),
                radius = baseRadius * (1.3f + scanProgress * 1.2f),
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}