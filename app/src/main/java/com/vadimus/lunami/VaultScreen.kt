package com.vadimus.lunami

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun VaultScreen(
    myHardwareId: String,
    onBack: () -> Unit,
    onOpenChat: (String, String) -> Unit
) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    var unlocked by remember { mutableStateOf(false) }

    if (!unlocked) {
        VaultLockScreen(onBack = onBack, onUnlocked = { unlocked = true })
        return
    }

    val db = remember { FirebaseFirestore.getInstance() }
    var chats by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    val vault = SettingsPrefs.getVaultChats(context)

    DisposableEffect(myHardwareId) {
        val reg = db.collection("chats")
            .whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    chats = snap.documents
                        .filter { it.id in vault }
                        .map { doc ->
                            val d = doc.data ?: emptyMap()
                            doc.id to ((d["name"] as? String) ?: doc.id)
                        }
                }
            }
        onDispose { reg.remove() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(16.dp)
    ) {
        SettingsHeader("Лунный сейф", onBack)
        Spacer(Modifier.height(16.dp))

        if (chats.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Сейф пуст. Скройте чат через «Управление чатом».",
                    color = theme.textSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chats) { (id, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(theme.panel)
                            .border(1.dp, theme.accent.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                            .clickable { onOpenChat(id, name) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(theme.raised),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name.take(1).uppercase(), color = theme.accentLight, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(name, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultLockScreen(
    onBack: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val theme = ThemeManager.currentTheme
    val activity = context as? FragmentActivity
    val savedPin = SettingsPrefs.getVaultPin(context)
    val bioAvailable = remember { BiometricAuth.isAvailable(context) }

    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LunveilBackButton(onClick = onBack)
            Spacer(Modifier.width(12.dp))
            Text("Лунный сейф", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(40.dp))
        Text("🌙", fontSize = 54.sp)
        Spacer(Modifier.height(12.dp))
        Text("Сейф защищён", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            if (savedPin.isBlank()) "Придумайте PIN для сейфа" else "Введите PIN сейфа",
            color = theme.textSecondary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = pin,
            onValueChange = { input ->
                if (input.length <= 6 && input.all { it.isDigit() }) {
                    pin = input
                    error = ""
                    if (savedPin.isNotBlank() && input == savedPin) {
                        onUnlocked()
                    }
                }
            },
            label = { Text("PIN") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(10.dp))

        if (savedPin.isBlank()) {
            Button(
                onClick = {
                    if (pin.length >= 4) {
                        SettingsPrefs.setVaultPin(context, pin)
                        onUnlocked()
                    } else {
                        error = "Минимум 4 цифры"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) {
                Text("Сохранить PIN", color = Color.White, fontWeight = FontWeight.Bold)
            }
        } else if (bioAvailable && activity != null) {
            Button(
                onClick = {
                    BiometricAuth.authenticate(
                        activity = activity,
                        onSuccess = { onUnlocked() },
                        onError = { error = it }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent)
            ) {
                Text("Открыть по отпечатку", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (error.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = Color(0xFFEF4444), fontSize = 13.sp)
        }
    }
}