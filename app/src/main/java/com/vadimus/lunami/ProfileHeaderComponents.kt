package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ProfileHeaderBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val theme = ThemeManager.currentTheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(theme.gradient)
            .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column {
            // Здесь можно оставить текст или добавить аватар
        }
    }
}