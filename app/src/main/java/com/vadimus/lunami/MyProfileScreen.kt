package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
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
    onAvatarUpdated: (String) -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    val theme = ThemeManager.currentTheme

    var showEditDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var isUploadingAvatar by remember { mutableStateOf(false) }

    val pickAvatarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null && !isUploadingAvatar) {
            isUploadingAvatar = true
            scope.launch {
                try {
                    val uploaded = uploadToCloudinary(context, uri)
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("avatarUrl" to uploaded.url), SetOptions.merge())
                    onAvatarUpdated(uploaded.url)
                } catch (e: Exception) {
                    Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    isUploadingAvatar = false
                }
            }
        }
    }

    if (showSettings) {
        Box(modifier = Modifier.fillMaxSize()) {
            AdvancedSettingsScreen(
                myHardwareId = myHardwareId,
                myPublicId = myPublicId
            )
            IconButton(
                onClick = { showSettings = false },
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Шапка профиля
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = theme.panel),
            border = BorderStroke(1.dp, theme.raised),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(theme.accent, theme.accentLight)))
                        .clickable(enabled = !isUploadingAvatar) {
                            pickAvatarLauncher.launch("image/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (myAvatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = myAvatarUrl,
                            contentDescription = "Аватар",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = (myRealName.ifBlank { myNickname }).take(1).uppercase(),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = myRealName.ifBlank { "Без имени" },
                        color = Color(0xFFF5F1FF),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = myNickname,
                        color = theme.accentLight,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ID: $myPublicId",
                        color = Color(0xFF9E95B8),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (myBio.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = myBio,
                            color = Color(0xFF9E95B8),
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ProfileActionCard(
            icon = Icons.Default.Edit,
            title = "Редактировать профиль",
            subtitle = "Имя, никнейм, о себе",
            accent = theme.accentLight,
            panel = theme.panel,
            border = theme.raised,
            onClick = { showEditDialog = true }
        )

        ProfileActionCard(
            icon = Icons.Default.QrCode2,
            title = "QR-код",
            subtitle = "Поделиться профилем",
            accent = theme.accentLight,
            panel = theme.panel,
            border = theme.raised,
            onClick = { showQrDialog = true }
        )

        ProfileActionCard(
            icon = Icons.Default.PhoneAndroid,
            title = "Мой ID",
            subtitle = myPublicId,
            accent = theme.accentLight,
            panel = theme.panel,
            border = theme.raised,
            onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("ID", myPublicId))
                Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
            }
        )

        ProfileActionCard(
            icon = Icons.Default.Settings,
            title = "Настройки",
            subtitle = "Тема, приватность, безопасность",
            accent = theme.accentLight,
            panel = theme.panel,
            border = theme.raised,
            onClick = { showSettings = true }
        )

        ProfileActionCard(
            icon = Icons.Default.Info,
            title = "О приложении",
            subtitle = "Версия 1.0.0",
            accent = theme.accentLight,
            panel = theme.panel,
            border = theme.raised,
            onClick = { showAboutDialog = true }
        )

        Spacer(Modifier.height(90.dp))
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = myRealName,
            initialNickname = myNickname,
            initialBio = myBio,
            onDismiss = { showEditDialog = false },
            onSave = { name, nick, bio ->
                showEditDialog = false
                db.collection("users").document(myHardwareId)
                    .set(
                        mapOf(
                            "realName" to name,
                            "nickname" to nick,
                            "bio" to bio
                        ),
                        SetOptions.merge()
                    )
                onSave(name, nick, bio)
            }
        )
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = {
                Text("Мой QR-код", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Покажите этот код другу",
                        color = Color(0xFF9E95B8),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    val qrBitmap = remember(myPublicId) { generateQrBitmap(myPublicId) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = qrBitmap,
                            contentDescription = "QR-код",
                            modifier = Modifier.size(200.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = myPublicId,
                        color = theme.accentLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrDialog = false }) {
                    Text("Закрыть", color = theme.accentLight)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Lunveil", fontWeight = FontWeight.Bold) },
            text = {
                Text("Версия 1.0.0\nАнонимный мессенджер без регистрации.")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Закрыть", color = theme.accentLight)
                }
            }
        )
    }
}

@Composable
private fun ProfileActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    panel: Color,
    border: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = panel),
        border = BorderStroke(1.dp, border),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color(0xFFF5F1FF),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF9E95B8),
                        fontSize = 12.sp
                    )
                }
            }
            Text("›", color = accent, fontSize = 20.sp)
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialNickname: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val theme = ThemeManager.currentTheme
    var name by remember { mutableStateOf(initialName) }
    var nickname by remember { mutableStateOf(initialNickname) }
    var bio by remember { mutableStateOf(initialBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать профиль", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя и фамилия") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accent,
                        cursorColor = theme.accent
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Никнейм") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accent,
                        cursorColor = theme.accent
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("О себе") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accent,
                        cursorColor = theme.accent
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), nickname.trim(), bio.trim()) }) {
                Text("Сохранить", color = theme.accentLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.Gray)
            }
        }
    )
}

private fun generateQrBitmap(text: String, size: Int = 512): ImageBitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        for (x in 0 until size) {
            pixels[y * size + x] = if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
    }
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    bmp.setPixels(pixels, 0, size, 0, 0, size, size)
    return bmp.asImageBitmap()
}