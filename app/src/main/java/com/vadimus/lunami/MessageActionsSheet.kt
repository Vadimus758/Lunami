package com.vadimus.lunami

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageActionsSheet(
    message: ChatMessage,
    isMine: Boolean,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Panel) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Сообщение",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (message.text.isNotBlank()) {
                ActionRow("Копировать") { onDismiss(); onCopy() }
            }
            ActionRow("Ответить") { onDismiss(); onReply() }
            if (isMine && message.type == "text") {
                ActionRow("Изменить") { onDismiss(); onEdit() }
            }
            if (isMine) {
                ActionRow("Удалить", color = Color(0xFFFF647D)) { onDismiss(); onDelete() }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ActionRow(text: String, color: Color = Color.White, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = color, fontSize = 16.sp)
    }
}