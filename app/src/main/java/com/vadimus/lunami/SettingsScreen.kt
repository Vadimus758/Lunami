package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onTheme: () -> Unit = {},
    onOpenTheme: () -> Unit = {},
    onThemeClick: () -> Unit = {},
    onRecovery: () -> Unit = {},
    onOpenRecovery: () -> Unit = {},
    onRecoveryKey: () -> Unit = {},
    onOpenRecoveryKey: () -> Unit = {},
    onProfile: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var selectedIconId by remember { mutableStateOf(AppIconManager.getSavedIconId(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07030F))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Шапка
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(theme.raised)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "←",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.size(12.dp))
            Text(
                text = "Настройки",
                color = Color(0xFFF5F1FF),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Кнопка перехода к теме оформления (не влияет на иконку)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.panel)
                    .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .clickable {
                        onTheme()
                        onOpenTheme()
                        onThemeClick()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎨  Тема оформления",
                    color = Color(0xFFF5F1FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "›",
                    color = theme.accentLight,
                    fontSize = 22.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            // Блок выбора иконки приложения
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.panel)
                    .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Иконка приложения",
                    color = Color(0xFFF5F1FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Выбери цвет иконки отдельно от темы оформления",
                    color = Color(0xFF9E95B8),
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))

                val rows = AppIconManager.options.chunked(3)
                rows.forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isSelected = option.id == selectedIconId
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) theme.accent.copy(alpha = 0.22f)
                                        else theme.raised.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.8.dp else 1.dp,
                                        color = if (isSelected) theme.accentLight
                                        else theme.accent.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        AppIconManager.applyIcon(context, option.id)
                                        selectedIconId = option.id
                                        Toast.makeText(
                                            context,
                                            "Иконка: ${option.title}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = option.drawableRes),
                                    contentDescription = option.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = option.title,
                                    color = if (isSelected) Color.White else Color(0xFFCFC7E6),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    if (rowIndex < rows.lastIndex) {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}