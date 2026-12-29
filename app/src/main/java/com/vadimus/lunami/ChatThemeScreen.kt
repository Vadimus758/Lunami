package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatThemeScreen(
    chatRoomId: String,
    currentThemeId: String?,
    onBack: () -> Unit,
    onThemeChanged: (String?) -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Тема чата", onBack)
        Spacer(Modifier.height(10.dp))
        Text(
            "Отдельные темы только для этого чата. Не влияют на оформление приложения.",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))
        ChatThemePickerSection(
            chatRoomId = chatRoomId,
            currentThemeId = currentThemeId,
            onThemeChanged = onThemeChanged
        )
        Spacer(Modifier.height(24.dp))
    }
}