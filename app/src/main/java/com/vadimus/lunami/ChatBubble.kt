package com.vadimus.lunami

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatBubble(
    message: ChatMessage,
    isMine: Boolean,
    isRead: Boolean
) {
    val bubbleColor = if (isMine) VioletColor else Panel
    val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    val border: BorderStroke? = if (isMine) null else BorderStroke(1.dp, Raised)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Text(
            text = if (isMine) "Вы" else message.senderName.ifBlank { message.senderNickname },
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
        )
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            border = border,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTime(message.timestamp),
                    color = if (isMine) Color.White.copy(alpha = 0.7f) else Color.Gray,
                    fontSize = 10.sp
                )
                if (isMine) {
                    Spacer(Modifier.width(6.dp))
                    MoonStatus(isRead = isRead, onViolet = true)
                }
            }
        }
    }
}