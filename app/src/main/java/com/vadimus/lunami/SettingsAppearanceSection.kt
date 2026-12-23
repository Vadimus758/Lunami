package com.vadimus.lunami

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun SettingsAppearanceSection(
    onThemeClick: () -> Unit,
    onDesignPreviewClick: () -> Unit
) {
    SettingsSectionCard(title = "Оформление") {
        SettingRow(
            title = "Тема приложения",
            subtitle = "Текущая: ${ThemeManager.currentTheme.name}",
            onClick = onThemeClick,
            trailing = {
                Text("Выбрать", color = Lilac, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
        SettingRow(
            title = "Предпросмотр дизайна",
            subtitle = "Палитра и компоненты Lunveil",
            onClick = onDesignPreviewClick,
            trailing = {
                Text("Открыть", color = Color(0xFF46DCE6), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        )
    }
}