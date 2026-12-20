package com.vadimus.lunami

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentBottomSheet(
    onDismiss: () -> Unit,
    onPhoto: () -> Unit,
    onFile: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Panel) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Прикрепить",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onPhoto() }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhotoIcon(modifier = Modifier.size(24.dp), color = Lilac)
                Spacer(Modifier.width(16.dp))
                Text("Фото", color = Color.White)
            }
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onFile() }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.List, null, tint = Lilac, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(16.dp))
                Text("Файл / документ", color = Color.White)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PhotoIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.18f),
            size = Size(w * 0.84f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = w * 0.10f)
        )
        drawCircle(color = color, radius = w * 0.07f, center = Offset(w * 0.68f, h * 0.36f))
        val p = Path().apply {
            moveTo(w * 0.18f, h * 0.72f)
            lineTo(w * 0.42f, h * 0.48f)
            lineTo(w * 0.58f, h * 0.64f)
            lineTo(w * 0.72f, h * 0.52f)
            lineTo(w * 0.86f, h * 0.72f)
        }
        drawPath(p, color, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}