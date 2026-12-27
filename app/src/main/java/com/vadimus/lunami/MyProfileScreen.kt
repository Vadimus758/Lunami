package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MyProfileScreen(
    myHardwareId: String,
    myPublicId: String,
    myNickname: String,
    myRealName: String,
    myBio: String,
    myAvatarUrl: String,
    onSave: (String, String, String) -> Unit,
    onAvatarUpdated: (String) -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    var avatarUrl by remember { mutableStateOf(myAvatarUrl) }
    LaunchedEffect(myAvatarUrl) {
        if (myAvatarUrl.isNotBlank()) avatarUrl = myAvatarUrl
    }

    var isInvisible by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }
    var tick by remember { mutableStateOf(0) }
    var isUploading by remember { mutableStateOf(false) }
    var showQrCode by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val soon: () -> Unit = {
        Toast.makeText(context, "Раздел в разработке", Toast.LENGTH_SHORT).show()
    }

    DisposableEffect(myHardwareId) {
        val reg = db.collection("users").document(myHardwareId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    isInvisible = doc.getBoolean("isInvisible") ?: false
                    isOnline = doc.getBoolean("isOnline") ?: false
                    lastSeen = readLong(doc.get("lastSeen"))
                    val savedAvatar = doc.getString("avatarUrl") ?: ""
                    if (savedAvatar.isNotBlank()) avatarUrl = savedAvatar
                }
            }
        onDispose { reg.remove() }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            tick++
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && !isUploading) {
            isUploading = true
            scope.launch {
                try {
                    val uploaded = uploadToCloudinary(context, uri)
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("avatarUrl" to uploaded.url), SetOptions.merge())
                        .addOnSuccessListener {
                            avatarUrl = uploaded.url
                            onAvatarUpdated(uploaded.url)
                            Toast.makeText(context, "Аватар обновлён", Toast.LENGTH_SHORT).show()
                        }
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isUploading = false
                }
            }
        }
    }

    val statusText = remember(isInvisible, isOnline, lastSeen, tick) {
        getStatusText(isInvisible, lastSeen, isOnline)
    }
    val dotColor = when {
        isInvisible -> VioletColor
        statusText == "В сети" -> Color(0xFF43DD91)
        else -> Color.Gray
    }
    val displayName = myRealName.ifBlank { myNickname }

    if (showQrCode) {
        AlertDialog(
            onDismissRequest = { showQrCode = false },
            title = { Text("Мой QR-код", color = Color.White) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Покажите этот код другу", color = Color.Gray, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    MoonQrCode(text = myPublicId)
                    Spacer(Modifier.height(8.dp))
                    Text(myPublicId, color = VioletColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrCode = false }) { Text("Закрыть", color = VioletColor) }
            },
            containerColor = Panel
        )
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialRealName = myRealName,
            initialNickname = myNickname,
            initialBio = myBio,
            onDismiss = { showEditDialog = false },
            onSave = { real, nick, bio ->
                db.collection("users").document(myHardwareId)
                    .set(
                        mapOf("realName" to real, "nickname" to nick, "bio" to bio),
                        SetOptions.merge()
                    )
                    .addOnSuccessListener {
                        onSave(nick, real, bio)
                        showEditDialog = false
                        Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                    }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        ProfileCoverHeader(
            avatarUrl = avatarUrl,
            isUploading = isUploading,
            onAvatarClick = { pickImageLauncher.launch("image/*") }
        )

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(displayName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { showEditDialog = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Edit, "Редактировать", tint = Lilac, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            ProfileStatusPill(statusText = statusText, dotColor = dotColor)
        }

        Spacer(Modifier.height(20.dp))
        ProfileIdCard(publicId = myPublicId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Lunveil ID", myPublicId))
            Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
        }

        Spacer(Modifier.height(10.dp))
        ProfileBioCard(bio = myBio) { showEditDialog = true }

        Spacer(Modifier.height(16.dp))
        InvisibleSwitchCard(checked = isInvisible) { checked ->
            isInvisible = checked
            db.collection("users").document(myHardwareId).update("isInvisible", checked)
        }

        Spacer(Modifier.height(8.dp))
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Edit) },
            title = "Редактировать профиль",
            onClick = { showEditDialog = true }
        )
        ProfileMenuItem(
            leading = { LunveilQrIcon(modifier = Modifier.size(24.dp), color = VioletColor) },
            title = "QR-код",
            subtitle = "Поделиться профилем",
            onClick = { showQrCode = true }
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Settings) },
            title = "Настройки",
            onClick = onOpenSettings
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Notifications) },
            title = "Уведомления",
            subtitle = "Звуки, вибрация, уведомления",
            onClick = onOpenSettings
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Lock) },
            title = "Конфиденциальность",
            onClick = onOpenSettings
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Lock) },
            title = "Безопасность",
            onClick = onOpenSettings
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.List) },
            title = "Устройства",
            subtitle = "Управление сессиями",
            onClick = onOpenSettings
        )
        ProfileMenuItem(
            leading = { ProfileMenuIcon(Icons.Default.Info) },
            title = "О приложении",
            subtitle = "Версия 1.0.0",
            onClick = onOpenSettings
        )
    }
}