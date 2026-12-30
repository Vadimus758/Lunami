package com.vadimus.lunami

import android.widget.Toast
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppLockSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme

    var enabled by remember { mutableStateOf(SettingsPrefs.isLockEnabled(context)) }
    var method by remember { mutableStateOf(SettingsPrefs.getLockMethod(context)) }
    var pin by remember { mutableStateOf(SettingsPrefs.getPinCode(context)) }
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
            title = "Включить блокировку",
            subtitle = "Запрашивать при открытии после сворачивания",
            checked = enabled
        ) { checked ->
            enabled = checked
            SettingsPrefs.setLockEnabled(context, checked)
            if (!checked) {
                SettingsPrefs.setLocked(context, false)
            }
        }

        if (enabled) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Способ входа",
                color = theme.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MethodChip(
                    label = "PIN-код",
                    selected = method == "pin",
                    enabled = true
                ) {
                    method = "pin"
                    SettingsPrefs.setLockMethod(context, "pin")
                }
                MethodChip(
                    label = "Отпечаток / лицо",
                    selected = method == "biometric",
                    enabled = bioAvailable
                ) {
                    if (bioAvailable) {
                        method = "biometric"
                        SettingsPrefs.setLockMethod(context, "biometric")
                    } else {
                        Toast.makeText(context, "Биометрия недоступна", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (method == "pin") {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        if (input.length <= 6 && input.all { it.isDigit() }) {
                            pin = input
                            if (input.length >= 4) {
                                SettingsPrefs.setPinCode(context, input)
                            } else {
                                SettingsPrefs.setPinCode(context, "")
                            }
                        }
                    },
                    label = { Text("PIN (4–6 цифр)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (pin.length >= 4) "PIN сохранён" else "Введите минимум 4 цифры",
                    color = theme.textSecondary,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    text = if (bioAvailable) "Биометрия доступна на этом устройстве" else "Биометрия недоступна",
                    color = if (bioAvailable) theme.accentLight else Color(0xFFEF4444),
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "Блокировка срабатывает сразу при уходе приложения в фон. Выбирается один способ входа.",
                color = theme.textSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun MethodChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    !enabled -> theme.raised.copy(alpha = 0.3f)
                    selected -> theme.accent.copy(alpha = 0.2f)
                    else -> theme.raised.copy(alpha = 0.5f)
                }
            )
            .border(
                1.dp,
                when {
                    !enabled -> theme.accent.copy(alpha = 0.1f)
                    selected -> theme.accent
                    else -> theme.accent.copy(alpha = 0.2f)
                },
                RoundedCornerShape(14.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = when {
                !enabled -> theme.textSecondary.copy(alpha = 0.5f)
                selected -> theme.textPrimary
                else -> theme.textSecondary
            },
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}