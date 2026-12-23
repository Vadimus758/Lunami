package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CrescentIcon(
    color: Color,
    size: Dp = 13.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            addOval(Rect(center = Offset(w * 0.50f, h * 0.50f), radius = w * 0.44f))
        }
        val inner = Path().apply {
            addOval(Rect(center = Offset(w * 0.66f, h * 0.40f), radius = w * 0.38f))
        }
        val crescent = Path.combine(PathOperation.Difference, outer, inner)
        drawPath(crescent, color = color)
    }
}

@Composable
fun MessageCrescentStatus(
    isRead: Boolean,
    modifier: Modifier = Modifier
) {
    val sentColor = Color(0xFF9E95B8)
    val readColor = ThemeManager.currentTheme.accentLight

    if (isRead) {
        Row(modifier = modifier) {
            CrescentIcon(color = readColor, size = 12.dp)
            Spacer(Modifier.width(1.dp))
            CrescentIcon(color = readColor, size = 12.dp)
        }
    } else {
        CrescentIcon(color = sentColor, size = 12.dp, modifier = modifier)
    }
}