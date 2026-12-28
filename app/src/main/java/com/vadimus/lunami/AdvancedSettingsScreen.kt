package com.vadimus.lunami

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit,
    initialSub: String = "main"
) {
    var sub by remember(initialSub) { mutableStateOf(initialSub) }
    BackHandler(enabled = sub != "main") { sub = "main" }

    when (sub) {
        "theme" -> ThemeSelectionScreen(onBack = { sub = "main" })
        "recovery" -> RecoverySettingsSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "notifications" -> NotificationsSettingsSubScreen { sub = "main" }
        "privacy" -> PrivacySettingsSubScreen(myHardwareId) { sub = "main" }
        "chat_prefs" -> ChatAndForwardSettingsSubScreen(myHardwareId) { sub = "main" }
        "devices" -> DevicesSettingsSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "storage" -> StorageSettingsSubScreen { sub = "main" }
        "accessibility" -> AccessibilitySettingsSubScreen { sub = "main" }
        "lock" -> AppLockSettingsScreen { sub = "main" }
        "blocked" -> BlockedUsersSubScreen { sub = "main" }
        "transfer" -> AccountTransferSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "about" -> AboutSettingsSubScreen { sub = "main" }
        else -> SettingsMainScreen(
            onBack = onBack,
            onThemeClick = { sub = "theme" },
            onNotificationsClick = { sub = "notifications" },
            onPrivacyClick = { sub = "privacy" },
            onChatPrefsClick = { sub = "chat_prefs" },
            onRecoveryClick = { sub = "recovery" },
            onDevicesClick = { sub = "devices" },
            onStorageClick = { sub = "storage" },
            onAccessibilityClick = { sub = "accessibility" },
            onLockClick = { sub = "lock" },
            onBlockedClick = { sub = "blocked" },
            onTransferClick = { sub = "transfer" },
            onAboutClick = { sub = "about" }
        )
    }
}

@Composable
fun SettingsMainScreen(
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onChatPrefsClick: () -> Unit,
    onRecoveryClick: () -> Unit,
    onDevicesClick: () -> Unit,
    onStorageClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onLockClick: () -> Unit,
    onBlockedClick: () -> Unit,
    onTransferClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Настройки", onBack)
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsRow("🎨", "Оформление и иконка", "Темы, иконка, синхронизация", onThemeClick)
            SettingsRow("🔔", "Уведомления", "Звук, вибрация, скрытие текста", onNotificationsClick)
            SettingsRow("💬", "Чаты и пересылка", "Исчезающие, свайпы, пересылка по датам", onChatPrefsClick)
            SettingsRow("🔒", "Конфиденциальность", "Статус «В сети», прочитано, печатает", onPrivacyClick)
            SettingsRow("🛡️", "Блокировка приложения", "PIN, биометрия, автоблокировка", onLockClick)
            SettingsRow("🚫", "Заблокированные", "Список заблокированных", onBlockedClick)
            SettingsRow("🔑", "Ключ восстановления", "Экспорт и создание ключа", onRecoveryClick)
            SettingsRow("📱", "Устройства", "Второе устройство и сессии", onDevicesClick)
            SettingsRow("🔄", "Перенос аккаунта", "На новый телефон", onTransferClick)
            SettingsRow("💾", "Память и хранилище", "Медиа, кэш, резервные копии", onStorageClick)
            SettingsRow("♿", "Доступность", "Размеры, контраст", onAccessibilityClick)
            SettingsRow("ℹ️", "О приложении", "Версия 1.0.0", onAboutClick)
        }
        Spacer(Modifier.height(28.dp))
    }
}package com.vadimus.lunami

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdvancedSettingsScreen(
    myHardwareId: String,
    myPublicId: String,
    onBack: () -> Unit,
    initialSub: String = "main"
) {
    var sub by remember(initialSub) { mutableStateOf(initialSub) }
    BackHandler(enabled = sub != "main") { sub = "main" }

    when (sub) {
        "theme" -> ThemeSelectionScreen(onBack = { sub = "main" })
        "recovery" -> RecoverySettingsSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "notifications" -> NotificationsSettingsSubScreen { sub = "main" }
        "privacy" -> PrivacySettingsSubScreen(myHardwareId) { sub = "main" }
        "chat_prefs" -> ChatAndForwardSettingsSubScreen(myHardwareId) { sub = "main" }
        "devices" -> DevicesSettingsSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "storage" -> StorageSettingsSubScreen { sub = "main" }
        "accessibility" -> AccessibilitySettingsSubScreen { sub = "main" }
        "lock" -> AppLockSettingsSubScreen { sub = "main" }
        "blocked" -> BlockedUsersSubScreen { sub = "main" }
        "transfer" -> AccountTransferSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "about" -> AboutSettingsSubScreen { sub = "main" }
        else -> SettingsMainScreen(
            onBack = onBack,
            onThemeClick = { sub = "theme" },
            onNotificationsClick = { sub = "notifications" },
            onPrivacyClick = { sub = "privacy" },
            onChatPrefsClick = { sub = "chat_prefs" },
            onRecoveryClick = { sub = "recovery" },
            onDevicesClick = { sub = "devices" },
            onStorageClick = { sub = "storage" },
            onAccessibilityClick = { sub = "accessibility" },
            onLockClick = { sub = "lock" },
            onBlockedClick = { sub = "blocked" },
            onTransferClick = { sub = "transfer" },
            onAboutClick = { sub = "about" }
        )
    }
}

@Composable
fun SettingsMainScreen(
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onChatPrefsClick: () -> Unit,
    onRecoveryClick: () -> Unit,
    onDevicesClick: () -> Unit,
    onStorageClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onLockClick: () -> Unit,
    onBlockedClick: () -> Unit,
    onTransferClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Настройки", onBack)
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsRow("🎨", "Оформление и иконка", "Темы, иконка, синхронизация", onThemeClick)
            SettingsRow("🔔", "Уведомления", "Звук, вибрация, скрытие текста", onNotificationsClick)
            SettingsRow("💬", "Чаты и пересылка", "Исчезающие, свайпы, пересылка по датам", onChatPrefsClick)
            SettingsRow("🔒", "Конфиденциальность", "Статус «В сети», прочитано, печатает", onPrivacyClick)
            SettingsRow("🛡️", "Блокировка приложения", "PIN-код, биометрия, автоблокировка", onLockClick)
            SettingsRow("🚫", "Заблокированные", "Список заблокированных пользователей", onBlockedClick)
            SettingsRow("🔑", "Ключ восстановления", "Экспорт и создание ключа", onRecoveryClick)
            SettingsRow("📱", "Устройства", "Второе устройство и сессии", onDevicesClick)
            SettingsRow("🔄", "Перенос аккаунта", "На новый телефон и второе устройство", onTransferClick)
            SettingsRow("💾", "Память и хранилище", "Медиа, кэш, резервные копии", onStorageClick)
            SettingsRow("♿", "Доступность", "Размеры, контраст, удобство", onAccessibilityClick)
            SettingsRow("ℹ️", "О приложении", "Версия 1.0.0", onAboutClick)
        }
        Spacer(Modifier.height(28.dp))
    }
}