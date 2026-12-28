package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity

@Composable
fun AppLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val activity = context as? FragmentActivity

    val pinEnabled = SettingsPrefs.isPinEnabled(context) && SettingsPrefs.getPinCode(context).length >= 4
    val bioEnabled = SettingsPrefs.isBiometricEnabled(context)
    val bioAvailable = remember { BiometricAuth.isAvailable(context) }
    val savedPin = remember { SettingsPrefs.getPinCode(context) }

    var pinMode by remember {
        mutableStateOf(!(bioEnabled && bioAvailable))
    }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(theme.background, theme.panel))
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(theme.panel)
                    .border(2.dp, theme.accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = theme.accentLight,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Lunveil защищён",
                color = theme.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Подтвердите личность, чтобы войти",
                color = theme.textSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(28.dp))

            if (bioEnabled && bioAvailable && !pinMode) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(theme.raised)
                        .border(1.5.dp, theme.accent, CircleShape)
                        .clickable {
                            error = ""
                            if (activity != null) {
                                BiometricAuth.authenticate(
                                    activity = activity,
                                    onSuccess = { onUnlocked() },
                                    onError = { error = it }
                                )
                            } else {
                                error = "Биометрия недоступна"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("👆", fontSize = 42.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Приложите палец",
                    color = theme.accentLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (pinEnabled) {
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { pinMode = true; error = "" }) {
                        Text("Ввести PIN", color = theme.accentLight)
                    }
                }
            } else if (pinEnabled) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        val max = savedPin.length.coerceAtLeast(4)
                        if (input.length <= max && input.all { it.isDigit() }) {
                            pin = input
                            error = ""
                            if (input.length == savedPin.length) {
                                if (input == savedPin) {
                                    onUnlocked()
                                } else {
                                    error = "Неверный PIN"
                                    pin = ""
                                }
                            }
                        }
                    },
                    label = { Text("PIN-код") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimary,
                        unfocusedTextColor = theme.textPrimary,
                        focusedBorderColor = theme.accent,
                        unfocusedBorderColor = theme.accent.copy(alpha = 0.4f),
                        cursorColor = theme.accent,
                        focusedLabelColor = theme.accentLight,
                        unfocusedLabelColor = theme.textSecondary
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Введите $ {savedPin.length}-значный PIN".replace("$ ", "$"),
                    color = theme.textSecondary,
                    fontSize = 12.sp
                )
                if (bioEnabled && bioAvailable) {
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { pinMode = false; error = "" }) {
                        Text("Использовать отпечаток", color = theme.accentLight)
                    }
                }
            } else {
                Text(
                    text = "Способы входа не настроены",
                    color = theme.textSecondary,
                    fontSize = 13.sp
                )
            }

            if (error.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = error,
                    color = Color(0xFFEF4444),
                    fontSize = 13.sp
                )
            }
        }
    }
}