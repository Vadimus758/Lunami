package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MoonStatus(isRead: Boolean, onViolet: Boolean = false, modifier: Modifier = Modifier) {
    val color = when {
        onViolet && isRead -> Color.White
        onViolet && !isRead -> Color.White.copy(alpha = 0.35f)
        !onViolet && isRead -> VioletColor
        else -> Color.White
    }
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.76f, h * 0.08f)
            cubicTo(w * 0.06f, h * 0.12f, w * 0.22f, h * 1.02f, w * 0.90f, h * 0.72f)
            cubicTo(w * 0.54f, h * 0.68f, w * 0.44f, h * 0.22f, w * 0.76f, h * 0.08f)
            close()
        }
        drawPath(path, color, style = Fill)
    }
}

fun getFormattedDate(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val messageDate = sdf.format(Date(timestamp))
    val today = sdf.format(Date())
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = sdf.format(calendar.time)
    return when (messageDate) {
        today -> "Сегодня"
        yesterday -> "Вчера"
        else -> messageDate
    }
}

fun formatTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
}

fun readLong(value: Any?): Long {
    return when (value) {
        is Long -> value
        is Double -> value.toLong()
        is Int -> value.toLong()
        is Timestamp -> value.toDate().time
        else -> 0L
    }
}

fun readInt(value: Any?): Int {
    return when (value) {
        is Long -> value.toInt()
        is Double -> value.toInt()
        is Int -> value
        else -> 0
    }
}

fun getStatusText(isInvisible: Boolean, lastSeen: Long, isOnline: Boolean): String {
    if (isInvisible) return "Скрыт(а)"
    if (!isOnline) return "Не в сети"
    if (lastSeen <= 0L) return "Не в сети"
    val diff = System.currentTimeMillis() - lastSeen
    return if (diff < 2 * 60 * 1000) "В сети" else "Не в сети"
}