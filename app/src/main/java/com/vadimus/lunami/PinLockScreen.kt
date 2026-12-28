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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PinLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var entered by remember { mutableStateOf("") }
    val saved = SettingsPrefs.getPinCode(context)

    Column(
        modifier = Modifier.fillMaxSize().background(theme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Lunveil защищён", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("Введите PIN-код", color = theme.textSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = entered,
            onValueChange = { input ->
                if (input.length <= 6 && input.all { it.isDigit() }) {
                    entered = input
                    if (input == saved && saved.isNotBlank()) {
                        SettingsPrefs.markLockedNow(context)
                        onUnlocked()
                    } else if (input.length == saved.length && input != saved) {
                        Toast.makeText(context, "Неверный PIN", Toast.LENGTH_SHORT).show()
                        entered = ""
                    }
                }
            },
            label = { Text("PIN") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
    }
}