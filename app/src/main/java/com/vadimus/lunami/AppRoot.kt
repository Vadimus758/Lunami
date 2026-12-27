package com.vadimus.lunami

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun AppRoot() {
    var currentScreen by remember { mutableStateOf("main") }

    when (currentScreen) {
        "main" -> MainScreen(
            onOpenSettings = { currentScreen = "settings" },
            onOpenProfile = { currentScreen = "profile" },
            onOpenTheme = { currentScreen = "theme" }
        )
        "settings" -> SettingsScreen(
            onBack = { currentScreen = "main" },
            onTheme = { currentScreen = "theme" },
            onOpenAdvanced = { currentScreen = "advanced" }
        )
        "theme" -> ThemeSelectionScreen(
            onBack = { currentScreen = "settings" }
        )
        "advanced" -> AdvancedSettingsScreen(
            onBack = { currentScreen = "settings" }
        )
        "profile" -> MyProfileScreen(
            onBack = { currentScreen = "main" },
            onOpenAdvanced = { currentScreen = "advanced" }
        )
    }
}