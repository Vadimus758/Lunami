package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

@Composable
fun AuthBackground(content: @Composable () -> Unit) {
    val theme = ThemeManager.currentTheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        content()
    }
}