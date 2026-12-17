package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ChatInputBar(
    inputText: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Сообщение...", color = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VioletColor,
                unfocusedBorderColor = Raised,
                focusedContainerColor = Panel,
                unfocusedContainerColor = Panel
            )
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(VioletColor)
                .clickable { onSend() },
            contentAlignment = Alignment.Center
        ) {
            SendIcon(modifier = Modifier.size(46.dp))
        }
    }
}

@Composable
fun SendIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Полумесяц, открытый вправо (как на референсе)
        val crescent = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(w * 0.04f, h * 0.12f, w * 0.80f, h * 0.90f))
            addOval(Rect(w * 0.34f, h * -0.02f, w * 1.10f, h * 0.72f))
        }
        drawPath(
            path = crescent,
            color = Color.White.copy(alpha = 0.72f)
        )

        // Бумажный самолётик — крупный, смотрит вверх-вправо
        val plane = Path().apply {
            moveTo(w * 0.98f, h * 0.08f)   // нос
            lineTo(w * 0.38f, h * 0.42f)   // левое крыло
            lineTo(w * 0.64f, h * 0.53f)   // сгиб
            lineTo(w * 0.48f, h * 0.90f)   // нижнее крыло
            close()
        }
        drawPath(plane, Color.White)

        // Линия сгиба самолётика
        val crease = Path().apply {
            moveTo(w * 0.64f, h * 0.53f)
            lineTo(w * 0.98f, h * 0.08f)
        }
        drawPath(
            path = crease,
            color = VioletColor.copy(alpha = 0.65f),
            style = Stroke(width = w * 0.035f)
        )
    }
}