package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun MyProfileScreen(
    myHardwareId: String, myPublicId: String, myNickname: String, myRealName: String, myBio: String,
    onSave: (String, String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val context = LocalContext.current
    var editNickname by remember { mutableStateOf(myNickname) }
    var editRealName by remember { mutableStateOf(myRealName) }
    var editBio by remember { mutableStateOf(myBio) }
    var showQrCode by remember { mutableStateOf(false) }
    var isInvisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc -> isInvisible = doc.getBoolean("isInvisible") ?: false }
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

        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(100.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = { showQrCode = true }, modifier = Modifier.align(Alignment.CenterHorizontally), colors = ButtonDefaults.outlinedButtonColors(contentColor = VioletColor)) {
            Text("Показать мой QR-код")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Имя и Фамилия (видят все):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editRealName, onValueChange = { editRealName = it }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(12.dp))

        Text("Никнейм (виден в чате):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editNickname, onValueChange = { editNickname = it }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(12.dp))

        Text("О себе:", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editBio, onValueChange = { editBio = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Невидимка (скрыть статус)", color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = isInvisible,
                onCheckedChange = { checked ->
                    isInvisible = checked
                    db.collection("users").document(myHardwareId).update("isInvisible", checked)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletColor, uncheckedThumbColor = Color.Gray, uncheckedTrackColor = Raised)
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
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Сохранить изменения", color = Color.White) }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Ваш Lunveil ID: $myPublicId", color = VioletColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}