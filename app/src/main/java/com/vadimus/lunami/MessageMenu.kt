package com.vadimus.lunami

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.graphics.Color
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
        if (hasText) MenuItem("Копировать", Icons.Default.ContentCopy) { onCopy() }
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