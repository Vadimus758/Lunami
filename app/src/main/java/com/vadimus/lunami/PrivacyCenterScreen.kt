package com.vadimus.lunami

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun PrivacyCenterScreen(myHardwareId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var publicId by remember { mutableStateOf("") }
    var statusMode by remember { mutableStateOf("online") }
    var avatarUrl by remember { mutableStateOf("") }
    var discoverable by remember { mutableStateOf(true) }
    var allowMessages by remember { mutableStateOf(true) }
    var showAvatar by remember { mutableStateOf(true) }
    var showId by remember { mutableStateOf(true) }
    var showActivity by remember { mutableStateOf(true) }

    DisposableEffect(myHardwareId) {
        val reg = db.collection("users").document(myHardwareId)
            .addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    publicId = doc.getString("publicId") ?: ""
                    statusMode = doc.getString("statusMode") ?: "online"
                    avatarUrl = doc.getString("avatarUrl") ?: ""
                    discoverable = doc.getBoolean("discoverable") ?: true
                    allowMessages = doc.getBoolean("allowMessages") ?: true
                    showAvatar = doc.getBoolean("showAvatar") ?: true
                    showId = doc.getBoolean("showId") ?: true
                    showActivity = doc.getBoolean("showActivity") ?: true
                }
            }
        onDispose { reg.remove() }
    }

    fun update(key: String, value: Boolean) {
        db.collection("users").document(myHardwareId)
            .set(mapOf(key to value), SetOptions.merge())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        SettingsHeader("Центр приватности", onBack)
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(theme.panel)
                .padding(14.dp)
        ) {
            Text("Что видят другие", color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Статус: ${if (statusMode == "hidden") "Скрыто" else if (statusMode == "recent") "Недавно" else "В сети"}", color = theme.textSecondary, fontSize = 13.sp)
            Text("ID: ${if (showId) publicId else "скрыт"}", color = theme.textSecondary, fontSize = 13.sp)
            Text("Аватар: ${if (showAvatar && avatarUrl.isNotBlank()) "виден" else "скрыт"}", color = theme.textSecondary, fontSize = 13.sp)
            Text("Активность: ${if (showActivity) "видна" else "скрыта"}", color = theme.textSecondary, fontSize = 13.sp)
        }

        Spacer(Modifier.height(18.dp))
        Text("Разрешения", color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))

        SettingsSwitchRow("Можно найти по ID", "Другие могут искать вас по ID и QR", discoverable) {
            discoverable = it
            update("discoverable", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Разрешить сообщения", "Другие могут писать вам первыми", allowMessages) {
            allowMessages = it
            update("allowMessages", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Показывать аватар", "Другие видят вашу аватарку", showAvatar) {
            showAvatar = it
            update("showAvatar", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Показывать ID", "Другие видят ваш публичный ID", showId) {
            showId = it
            update("showId", it)
        }
        Spacer(Modifier.height(10.dp))
        SettingsSwitchRow("Показывать активность", "Другие видят статус «В сети» и «Был недавно»", showActivity) {
            showActivity = it
            update("showActivity", it)
        }
        Spacer(Modifier.height(24.dp))
    }
}