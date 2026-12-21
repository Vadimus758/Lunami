package com.vadimus.lunami

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun LunveilQrIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.1f
        val sqSize = w * 0.35f
        val innerPad = sqSize * 0.3f
        val strokeWidth = w * 0.12f

        fun drawSquareWithHole(x: Float, y: Float) {
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(x, y, x + sqSize, y + sqSize))
                addRect(Rect(x + innerPad, y + innerPad, x + sqSize - innerPad, y + sqSize - innerPad))
            }
            drawPath(path, color)
        }

        drawSquareWithHole(pad, pad)
        drawSquareWithHole(w - pad - sqSize, pad)
        drawSquareWithHole(pad, h - pad - sqSize)

        val lX = w - pad - sqSize
        val lY = h - pad - sqSize
        drawPath(
            path = Path().apply {
                moveTo(lX, lY)
                lineTo(lX + strokeWidth, lY)
                lineTo(lX + strokeWidth, lY + sqSize - strokeWidth)
                lineTo(lX + sqSize, lY + sqSize - strokeWidth)
                lineTo(lX + sqSize, lY + sqSize)
                lineTo(lX, lY + sqSize)
                close()
            },
            color = color
        )
    }
}

@Composable
fun MoonQrCode(text: String) {
    val accent = ThemeManager.currentTheme.accent
    val bitmap = remember(text) {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        for (x in 0 until 512) {
            for (y in 0 until 512) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bmp
    }

    Box(modifier = Modifier.size(280.dp).padding(16.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val crescentPath = Path().apply {
                fillType = PathFillType.EvenOdd
                addOval(Rect(0f, 0f, size.width, size.height))
                addOval(Rect(size.width * 0.4f, -size.height * 0.2f, size.width * 1.4f, size.height * 0.8f))
            }
            drawPath(
                path = crescentPath,
                brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.6f), Color.Transparent)),
                style = Fill
            )
        }

        Box(modifier = Modifier.size(200.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(8.dp)) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = "QR Code", modifier = Modifier.fillMaxSize())
        }
    }
}