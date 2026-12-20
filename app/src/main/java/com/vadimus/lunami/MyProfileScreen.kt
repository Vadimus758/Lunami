package com.vadimus.lunami

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    val db = remember { FirebaseFirestore.getInstance() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var editNickname by remember { mutableStateOf(myNickname) }
    var editRealName by remember { mutableStateOf(myRealName) }
    var editBio by remember { mutableStateOf(myBio) }
    var avatarUrl by remember { mutableStateOf(myAvatarUrl) }
    var showQrCode by remember { mutableStateOf(false) }
    var isInvisible by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc ->
                isInvisible = doc.getBoolean("isInvisible") ?: false
                val savedAvatar = doc.getString("avatarUrl") ?: ""
                if (savedAvatar.isNotBlank()) avatarUrl = savedAvatar
            }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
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

    if (showQrCode) {
        AlertDialog(
            onDismissRequest = { showQrCode = false },
            title = { Text("Мой QR-код", color = Color.White) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Покажите этот код другу", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    MoonQrCode(text = myPublicId)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(myPublicId, color = VioletColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = { TextButton(onClick = { showQrCode = false }) { Text("Закрыть", color = VioletColor) } },
            containerColor = Panel
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Мой профиль", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(100.dp)
                .clip(CircleShape)
                .background(Raised)
                .clickable(enabled = !isUploading) { pickImageLauncher.launch("image/*") },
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
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(60.dp))
            }
            if (isUploading) {
                CircularProgressIndicator(color = VioletColor, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isUploading) "Загрузка..." else "Нажмите, чтобы сменить фото",
            color = Color.Gray,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { showQrCode = true },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = VioletColor)
        ) {
            Text("Показать мой QR-код")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Имя и Фамилия (видят все):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(
            value = editRealName,
            onValueChange = { editRealName = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Никнейм (виден в чате):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(
            value = editNickname,
            onValueChange = { editNickname = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("О себе:", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(
            value = editBio,
            onValueChange = { editBio = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Невидимка (скрыть статус)", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = isInvisible,
                onCheckedChange = { checked ->
                    isInvisible = checked
                    db.collection("users").document(myHardwareId).update("isInvisible", checked)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = VioletColor,
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = Raised
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                db.collection("users").document(myHardwareId)
                    .set(mapOf("nickname" to editNickname, "realName" to editRealName, "bio" to editBio), SetOptions.merge())
                    .addOnSuccessListener {
                        onSave(editNickname, editRealName, editBio)
                        Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Сохранить изменения", color = Color.White) }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Ваш Lunveil ID: $myPublicId", color = VioletColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}