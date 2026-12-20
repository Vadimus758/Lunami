package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MessageDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    isMine: Boolean,
    hasText: Boolean,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    onDetails: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = Panel,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(220.dp)
    ) {
        MenuItem("Ответить", Icons.Default.ArrowBack) { onReply() }
        if (hasText) {
            MenuItemCustomIcon(
                text = "Копировать",
                color = Color.White,
                onClick = { onCopy() }
            ) { color ->
                CopyIcon(modifier = Modifier.size(20.dp), color = color)
            }
        }
        MenuItem("Поделиться", Icons.Default.Share) { onShare() }
        if (isMine) MenuItem("Изменить", Icons.Default.Edit) { onEdit() }
        MenuItem("Подробности", Icons.Default.Info) { onDetails() }
        if (isMine) {
            MenuItem(
                text = "Удалить",
                icon = Icons.Default.Delete,
                color = Color(0xFFFF647D)
            ) { onDelete() }
        }
    }
}

@Composable
private fun MenuItem(
    text: String,
    icon: ImageVector,
    color: Color = Color.White,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text, color = color, fontSize = 15.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color) },
        onClick = onClick
    )
}

@Composable
private fun MenuItemCustomIcon(
    text: String,
    color: Color,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    DropdownMenuItem(
        text = { Text(text, color = color, fontSize = 15.sp) },
        leadingIcon = { icon(color) },
        onClick = onClick
    )
}

@Composable
private fun CopyIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.10f

        // Задний лист (смещён вправо-вверх)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.58f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = stroke)
        )

        // Передний лист (смещён влево-вниз, перекрывает)
        drawRoundRect(
            color = Panel,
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