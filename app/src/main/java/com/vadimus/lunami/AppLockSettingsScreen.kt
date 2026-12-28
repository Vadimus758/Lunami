package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppLockSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme

    var pinEnabled by remember { mutableStateOf(SettingsPrefs.isPinEnabled(context)) }
    var pinCode by remember { mutableStateOf(SettingsPrefs.getPinCode(context)) }
    var showPinSetup by remember { mutableStateOf(pinEnabled) }
    var bioEnabled by remember { mutableStateOf(SettingsPrefs.isBiometricEnabled(context)) }
    var autoLock by remember { mutableStateOf(SettingsPrefs.getAutoLockMinutes(context)) }

    val bioAvailable = remember { BiometricAuth.isAvailable(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Блокировка приложения", onBack)
        Spacer(Modifier.height(18.dp))

        SettingsSwitchRow(
            title = "PIN-код",
            subtitle = "Запрашивать PIN при открытии",
            checked = pinEnabled
        ) { checked ->
            if (checked) {
                showPinSetup = true
            } else {
                pinEnabled = false
                pinCode = ""
                showPinSetup = false
                SettingsPrefs.setPinEnabled(context, false)
                SettingsPrefs.setPinCode(context, "")
                SettingsPrefs.markUnlocked(context)
            }
        }

        if (showPinSetup || pinEnabled) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = pinCode,
                onValueChange = { input ->
                    if (input.length <= 6 && input.all { it.isDigit() }) {
                        pinCode = input
                        if (input.length >= 4) {
                            SettingsPrefs.setPinCode(context, input)
                            SettingsPrefs.setPinEnabled(context, true)
                            SettingsPrefs.markUnlocked(context)
                            pinEnabled = true
                        }
                    }
                },
                label = { Text("PIN (4–6 цифр)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (pinCode.length >= 4) "PIN сохранён"
                else "Введите минимум 4 цифры",
                color = theme.textSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        SettingsSwitchRow(
            title = "Биометрия",
            subtitle = if (bioAvailable) "Отпечаток / лицо" else "Недоступно на этом устройстве",
            checked = bioEnabled
        ) { checked ->
            if (checked && !bioAvailable) {
                Toast.makeText(context, "Биометрия недоступна", Toast.LENGTH_SHORT).show()
            } else {
                bioEnabled = checked
                SettingsPrefs.setBiometricEnabled(context, checked)
                SettingsPrefs.markUnlocked(context)
            }
        }

        Spacer(Modifier.height(10.dp))

        SettingsRow(
            emoji = "⏱️",
            title = "Автоблокировка",
            subtitle = "Через $autoLock мин в фоне"
        ) {
            autoLock = when (autoLock) {
                "1" -> "5"
                "5" -> "15"
                else -> "1"
            }
            SettingsPrefs.setAutoLockMinutes(context, autoLock)
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Экран блокировки оформлен в стиле Lunveil. Системное окно отпечатка вызывается с него и оформляется средствами Android.",
            color = theme.textSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}