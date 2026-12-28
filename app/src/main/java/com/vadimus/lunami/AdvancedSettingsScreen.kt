package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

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
        "recovery" -> RecoverySettingsSubScreen(myHardwareId, myPublicId, { sub = "main" })
        "notifications" -> NotificationsSettingsSubScreen { sub = "main" }
        "privacy" -> PrivacySettingsSubScreen(myHardwareId) { sub = "main" }
        "devices" -> DevicesSettingsSubScreen(myHardwareId, myPublicId) { sub = "main" }
        "about" -> AboutSettingsSubScreen { sub = "main" }
        else -> SettingsMainScreen(
            onBack = onBack,
            onThemeClick = { sub = "theme" },
            onRecoveryClick = { sub = "recovery" },
            onNotificationsClick = { sub = "notifications" },
            onPrivacyClick = { sub = "privacy" },
            onDevicesClick = { sub = "devices" },
            onAboutClick = { sub = "about" }
        )
    }
}

@Composable
fun SettingsHeader(title: String, onBack: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LunveilBackButton(onClick = onBack)
        Spacer(Modifier.size(12.dp))
        Text(title, color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsMainScreen(
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onRecoveryClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onDevicesClick: () -> Unit,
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
            SettingsRow("🎨", "Оформление и иконка", onThemeClick)
            SettingsRow("🔔", "Уведомления", onNotificationsClick)
            SettingsRow("🔒", "Конфиденциальность", onPrivacyClick)
            SettingsRow("🔑", "Ключ восстановления", onRecoveryClick)
            SettingsRow("📱", "Устройства", onDevicesClick)
            SettingsRow("ℹ️", "О приложении", onAboutClick)
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
fun SettingsRow(emoji: String, title: String, onClick: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$emoji  $title",
            color = theme.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text("›", color = theme.accentLight, fontSize = 22.sp)
    }
}

@Composable
fun RecoverySettingsSubScreen(myHardwareId: String, myPublicId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var hasKey by remember { mutableStateOf<Boolean?>(null) }
    var loading by remember { mutableStateOf(false) }
    var generatedKey by remember { mutableStateOf("") }
    var showKeyScreen by remember { mutableStateOf(false) }

    LaunchedEffect(myHardwareId) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { hasKey = !it.getString("recoveryHash").isNullOrBlank() }
            .addOnFailureListener { hasKey = false }
    }

    if (showKeyScreen && generatedKey.isNotBlank()) {
        RecoveryKeyDisplayScreen(key = generatedKey, onDone = {
            showKeyScreen = false
            generatedKey = ""
        })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Ключ восстановления", onBack)
        Spacer(Modifier.height(18.dp))
        Text(
            text = when (hasKey) {
                true -> "Ключ создан. В облаке хранится только его хэш, поэтому сам ключ нельзя показать повторно."
                false -> "Ключ восстановления ещё не создан."
                null -> "Проверка ключа..."
            },
            color = theme.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Если вы потеряли ключ или хотите заменить его, создайте новый. Старый ключ перестанет действовать.",
            color = theme.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (!loading) {
                    loading = true
                    val key = RecoveryKey.generateKey()
                    val hash = RecoveryKey.hashKey(key)
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("recoveryHash" to hash), SetOptions.merge())
                        .addOnSuccessListener {
                            generatedKey = key
                            showKeyScreen = true
                            hasKey = true
                            loading = false
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Ошибка: ${it.message}", Toast.LENGTH_LONG).show()
                            loading = false
                        }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(
                    text = if (hasKey == true) "Создать новый ключ" else "Создать ключ восстановления",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(theme.panel)
                .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                .clickable {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Lunveil ID", myPublicId))
                    Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
                }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Мой публичный ID", color = theme.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(myPublicId, color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text("Копировать", color = theme.accentLight, fontSize = 13.sp)
        }
    }
}