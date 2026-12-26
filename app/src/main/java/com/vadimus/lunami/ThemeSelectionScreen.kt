package com.vadimus.lunami

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ThemeUiItem(
    val id: String,
    val title: String,
    val accent: Color
)

private val defaultThemes = listOf(
    ThemeUiItem("violet", "Фиолетовая", Color(0xFF9D4EDD)),
    ThemeUiItem("blue", "Синяя", Color(0xFF2979FF)),
    ThemeUiItem("cyan", "Голубая", Color(0xFF00E5FF)),
    ThemeUiItem("green", "Зелёная", Color(0xFF00E676)),
    ThemeUiItem("yellow", "Жёлтая", Color(0xFFFFD600)),
    ThemeUiItem("orange", "Оранжевая", Color(0xFFFF9100)),
    ThemeUiItem("red", "Красная", Color(0xFFFF1744)),
    ThemeUiItem("pink", "Розовая", Color(0xFFFF4081)),
    ThemeUiItem("mono", "Чёрно-белая", Color(0xFFE0E0E0))
)

private fun applyThemeDynamic(context: Context, themeId: String) {
    try {
        val methods = ThemeManager::class.java.methods

        val withContext = methods.firstOrNull {
            it.parameterCount == 2 &&
                it.parameterTypes[0].name == "android.content.Context" &&
                it.parameterTypes[1] == String::class.java
        }
        if (withContext != null) {
            withContext.invoke(ThemeManager, context, themeId)
            return
        }

        val withString = methods.firstOrNull {
            it.parameterCount == 1 &&
                it.parameterTypes[0] == String::class.java
        }
        if (withString != null) {
            withString.invoke(ThemeManager, themeId)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun ThemeSelectionScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val scroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.panel)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = theme.accentLight
                    )
                }
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "Оформление",
                    color = Color(0xFFF5F1FF),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Тема приложения",
                color = Color(0xFFF5F1FF),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.raised.copy(alpha = 0.5f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rows = defaultThemes.chunked(3)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(theme.panel)
                                    .border(
                                        1.dp,
                                        item.accent.copy(alpha = 0.5f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        applyThemeDynamic(context, item.id)
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(item.accent)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = item.title,
                                    color = Color(0xFFE8E2F5),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            AppIconPickerSection()

            Spacer(Modifier.height(24.dp))
        }
    }
}