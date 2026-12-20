package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun AuthBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF090713),
                        Color(0xFF130E23),
                        Color(0xFF1E1238),
                        Color(0xFF2A1B4D)
                    )
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 70) {
                val x = ((i * 37) % 100) / 100f * w
                val y = ((i * 73) % 100) / 100f * h
                val r = (((i * 13) % 4) + 1) * 0.6f
                val alpha = (((i * 29) % 60) + 30) / 100f
                drawCircle(Color.White.copy(alpha = alpha), radius = r, center = Offset(x, y))
            }
            drawStarCross(Offset(w * 0.12f, h * 0.16f), w * 0.022f, Color.White.copy(alpha = 0.85f))
            drawStarCross(Offset(w * 0.86f, h * 0.12f), w * 0.016f, Lilac.copy(alpha = 0.9f))
            drawStarCross(Offset(w * 0.78f, h * 0.42f), w * 0.012f, Color.White.copy(alpha = 0.6f))
            drawStarCross(Offset(w * 0.20f, h * 0.70f), w * 0.010f, VioletColor.copy(alpha = 0.7f))
        }
        content()
    }
}

private fun DrawScope.drawStarCross(center: Offset, size: Float, color: Color) {
    drawLine(color, Offset(center.x - size, center.y), Offset(center.x + size, center.y), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - size), Offset(center.x, center.y + size), strokeWidth = 1.5f, cap = StrokeCap.Round)
}

@Composable
fun NeonMoonLogo(modifier: Modifier = Modifier, logoSize: Int = 180) {
    Box(modifier = modifier.size(logoSize.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VioletColor.copy(alpha = 0.38f), Color.Transparent)
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
        Box(
            modifier = Modifier
                .size((logoSize * 0.78f).dp)
                .clip(CircleShape)
                .background(Color.Black)
                .border(2.dp, VioletColor.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.send_icon),
                contentDescription = "Lunveil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}