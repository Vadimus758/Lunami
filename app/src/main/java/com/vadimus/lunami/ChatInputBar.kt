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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
                .size(56.dp)
                .clip(CircleShape)
                .background(VioletColor)
                .clickable { onSend() },
            contentAlignment = Alignment.Center
        ) {
            SendIcon(modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
fun SendIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Полумесяц (слева-снизу, полупрозрачный — фоновый акцент)
        val moonPath = Path().apply {
            moveTo(w * 0.08f, h * 0.34f)
            cubicTo(w * 0.28f, h * 0.12f, w * 0.62f, h * 0.16f, w * 0.72f, h * 0.44f)
            cubicTo(w * 0.72f, h * 0.70f, w * 0.48f, h * 0.90f, w * 0.22f, h * 0.86f)
            cubicTo(w * 0.40f, h * 0.76f, w * 0.50f, h * 0.58f, w * 0.46f, h * 0.44f)
            cubicTo(w * 0.38f, h * 0.30f, w * 0.22f, h * 0.34f, w * 0.08f, h * 0.34f)
            close()
        }
        drawPath(moonPath, Color.White.copy(alpha = 0.65f))

        // Бумажный самолётик (справа-сверху, крупный акцент)
        val planePath = Path().apply {
            moveTo(w * 0.98f, h * 0.06f)   // носик
            lineTo(w * 0.30f, h * 0.46f)   // заднее верхнее крыло
            lineTo(w * 0.54f, h * 0.58f)   // точка сгиба
            lineTo(w * 0.48f, h * 0.92f)   // заднее нижнее крыло
            close()
        }
        drawPath(planePath, Color.White)

        // Линия сгиба — придаёт объём
        val foldPath = Path().apply {
            moveTo(w * 0.54f, h * 0.58f)
            lineTo(w * 0.98f, h * 0.06f)
        }
        drawPath(
            path = foldPath,
            color = VioletColor.copy(alpha = 0.6f),
            style = Stroke(width = w * 0.03f)
        )
    }
}