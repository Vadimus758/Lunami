package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit,
    onThemeClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {},
    onDevicesClick: () -> Unit = {},
    onAboutClick: () -> Unit = {}
) {
    val theme = ThemeManager.currentTheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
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
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsRow(
                emoji = "🎨",
                title = "Тема оформления",
                onClick = onThemeClick
            )
            SettingsRow(
                emoji = "🔔",
                title = "Уведомления",
                onClick = onNotificationsClick
            )
            SettingsRow(
                emoji = "🔒",
                title = "Конфиденциальность",
                onClick = onPrivacyClick
            )
            SettingsRow(
                emoji = "📱",
                title = "Устройства",
                onClick = onDevicesClick
            )
            SettingsRow(
                emoji = "ℹ️",
                title = "О приложении",
                onClick = onAboutClick
            )
        }

        Spacer(Modifier.height(18.dp))

        AppIconPickerSection()

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsRow(
    emoji: String,
    title: String,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$emoji  $title",
            color = Color(0xFFF5F1FF),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "›",
            color = theme.accentLight,
            fontSize = 22.sp
        )
    }
}