package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
    onOpenSettings: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val theme = ThemeManager.currentTheme

    var avatarUrl by remember { mutableStateOf(myAvatarUrl) }
    var photos by remember { mutableStateOf<List<String>>(emptyList()) }

    var isOnline by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }
    var statusMode by remember { mutableStateOf("online") }
    var tick by remember { mutableStateOf(0) }
    var isUploadingAvatar by remember { mutableStateOf(false) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var showQrCode by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<String?>(null) }

    DisposableEffect(myHardwareId) {
        val reg = db.collection("users").document(myHardwareId)
            .addSnapshotListener { doc, error ->
                if (error == null && doc != null && doc.exists()) {
                    isOnline = doc.getBoolean("isOnline") ?: false
                    lastSeen = readLong(doc.get("lastSeen"))
                    val savedAvatar = doc.getString("avatarUrl") ?: ""
                    if (savedAvatar.isNotBlank()) avatarUrl = savedAvatar
                    val savedPhotos = doc.get("photos") as? List<*>
                    photos = savedPhotos?.mapNotNull { it as? String } ?: emptyList()
                    val mode = doc.getString("statusMode")
                    statusMode = mode ?: if (doc.getBoolean("isInvisible") == true) "hidden" else "online"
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

    val avatarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && !isUploadingAvatar) {
            isUploadingAvatar = true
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
                    isUploadingAvatar = false
                }
            }
        }
    }

    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && !isUploadingPhoto) {
            isUploadingPhoto = true
            scope.launch {
                try {
                    val uploaded = uploadToCloudinary(context, uri)
                    val updated = photos + uploaded.url
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("photos" to updated), SetOptions.merge())
                        .addOnSuccessListener {
                            photos = updated
                            Toast.makeText(context, "Фото добавлено", Toast.LENGTH_SHORT).show()
                        }
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isUploadingPhoto = false
                }
            }
        }
    }

    fun removePhoto(url: String) {
        val updated = photos.filterNot { it == url }
        photos = updated
        db.collection("users").document(myHardwareId)
            .set(mapOf("photos" to updated), SetOptions.merge())
    }

    fun setStatus(mode: String) {
        statusMode = mode
        db.collection("users").document(myHardwareId)
            .set(mapOf("statusMode" to mode, "isInvisible" to (mode == "hidden")), SetOptions.merge())
    }

    val myStatusText = when (statusMode) {
        "hidden" -> "Скрыто"
        "recent" -> "Недавно"
        else -> if (isOnline) "В сети" else getStatusText(false, lastSeen, false)
    }
    val myDotColor = when (statusMode) {
        "hidden", "recent" -> theme.textSecondary
        else -> if (isOnline) Color(0xFF43DD91) else theme.textSecondary
    }

    val displayName = myRealName.ifBlank { myNickname }

    if (previewPhoto != null) {
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
            title = { Text("Фото", color = theme.textPrimary) },
            text = {
                AsyncImage(
                    model = previewPhoto,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(320.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { previewPhoto = null }) {
                    Text("Закрыть", color = theme.accentLight)
                }
            },
            containerColor = theme.panel
        )
    }

    if (showQrCode) {
        AlertDialog(
            onDismissRequest = { showQrCode = false },
            title = { Text("Мой QR-код", color = theme.textPrimary) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Покажите этот код другу", color = theme.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    MoonQrCode(text = myPublicId)
                    Spacer(Modifier.height(8.dp))
                    Text(myPublicId, color = theme.accentLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrCode = false }) {
                    Text("Закрыть", color = theme.accentLight)
                }
            },
            containerColor = theme.panel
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
                    .set(mapOf("realName" to real, "nickname" to nick, "bio" to bio), SetOptions.merge())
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
        Spacer(Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(theme.raised)
                    .border(2.dp, theme.accent, CircleShape)
                    .clickable { avatarLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Аватар",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Аватар",
                        tint = theme.accentLight,
                        modifier = Modifier.size(46.dp)
                    )
                }
                if (isUploadingAvatar) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = theme.accent,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(displayName, color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = { showEditDialog = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Edit, "Редактировать", tint = theme.accentLight, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            ProfileStatusPill(statusText = myStatusText, dotColor = myDotColor)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusModeChip("В сети", statusMode == "online") { setStatus("online") }
            StatusModeChip("Недавно", statusMode == "recent") { setStatus("recent") }
            StatusModeChip("Скрыто", statusMode == "hidden") { setStatus("hidden") }
        }

        Spacer(Modifier.height(16.dp))
        ProfilePhotosCard(
            photos = photos,
            isUploading = isUploadingPhoto,
            onAddClick = { photoLauncher.launch("image/*") },
            onPhotoClick = { previewPhoto = it },
            onRemoveClick = { removePhoto(it) }
        )

        Spacer(Modifier.height(10.dp))
        ProfileIdCard(publicId = myPublicId) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Lunveil ID", myPublicId))
            Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
        }

        Spacer(Modifier.height(10.dp))
        ProfileBioCard(bio = myBio) { showEditDialog = true }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = { showEditDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary)
        ) {
            Text("Редактировать профиль")
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { showQrCode = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary)
            ) {
                Text("QR-код")
            }
            OutlinedButton(
                onClick = { onOpenSettings("main") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary)
            ) {
                Text("Настройки")
            }
        }
    }
}

@Composable
private fun RowScope.StatusModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val theme = ThemeManager.currentTheme
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) theme.accent.copy(alpha = 0.18f) else theme.raised.copy(alpha = 0.5f))
            .border(1.dp, if (selected) theme.accent else theme.accent.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) theme.textPrimary else theme.textSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}