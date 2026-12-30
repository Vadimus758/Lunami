package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun VaultMoonLockIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Полумесяц
        val outer = Path().apply {
            addOval(Rect(0f, 0f, w * 0.72f, h))
        }
        val inner = Path().apply {
            addOval(Rect(w * 0.20f, -h * 0.02f, w * 0.86f, h * 0.98f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)
        drawPath(crescent, color)

        // Замок: корпус
        val lockLeft = w * 0.52f
        val lockTop = h * 0.48f
        val lockW = w * 0.42f
        val lockH = h * 0.38f
        drawRoundRect(
            color = color,
            topLeft = Offset(lockLeft, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(lockW * 0.16f)
        )

        // Дужка замка
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(lockLeft + lockW * 0.18f, lockTop - lockH * 0.42f),
            size = Size(lockW * 0.64f, lockH * 0.74f),
            style = Stroke(width = lockW * 0.13f)
        )
    }
}