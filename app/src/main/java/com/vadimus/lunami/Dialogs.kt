package com.vadimus.lunami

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions

@Composable
fun SearchUserDialog(
    myHardwareId: String,
    onDismiss: () -> Unit,
    onUserFound: (String, String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var searchId by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Найти пользователя", color = Color.White) },
        text = {
            Column {
                Text("Введите ID друга:", color = Color.Gray)
                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it },
                    placeholder = { Text("XXXX-XXXX") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF9D4EDD))
                )
                if (errorMsg.isNotEmpty()) Text(errorMsg, color = Color.Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (searchId.isNotBlank()) {
                    db.collection("users").whereEqualTo("publicId", searchId.trim()).get()
                        .addOnSuccessListener { result: QuerySnapshot ->
                            if (!result.isEmpty) {
                                val doc = result.documents[0]
                                val targetHardwareId = doc.id
                                val targetNickname = doc.getString("nickname") ?: searchId

                                val chatRoomId = if (myHardwareId < targetHardwareId) "${myHardwareId}_$targetHardwareId" else "${targetHardwareId}_$myHardwareId"

                                val chatRef = db.collection("chats").document(chatRoomId)
                                chatRef.get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                                    val initialUnread = hashMapOf<String, Long>(myHardwareId to 0L, targetHardwareId to 0L)
                                    
                                    val chatData = hashMapOf<String, Any>(
                                        "participants" to listOf(myHardwareId, targetHardwareId),
                                        "unreadCounts" to initialUnread
                                    )
                                    
                                    if (!chatDoc.exists()) {
                                        chatData["lastMessage"] = "Чат создан"
                                        chatData["lastTimestamp"] = System.currentTimeMillis()
                                    }
                                    
                                    chatRef.set(chatData, SetOptions.merge()).addOnSuccessListener {
                                        onUserFound(targetHardwareId, targetNickname, chatRoomId)
                                    }
                                }
                            } else {
                                errorMsg = "Пользователь не найден"
                            }
                        }
                }
            }) { Text("Найти", color = Color(0xFF9D4EDD)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } },
        containerColor = Color(0xFF1E132B)
    )
}

@Composable
fun UserProfileDialog(userId: String, onDismiss: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    var name by remember { mutableStateOf("Загрузка...") }
    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        db.collection("users").document(userId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            if (doc.exists()) {
                name = doc.getString("realName").takeIf { !it.isNullOrBlank() } ?: "Не указано"
                nickname = doc.getString("nickname") ?: ""
                bio = doc.getString("bio") ?: ""
                publicId = doc.getString("publicId") ?: ""
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Профиль пользователя", color = Color.White) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFF3A1C71)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(nickname, color = Color(0xFF9D4EDD), fontSize = 14.sp)
                Text("ID: $publicId", color = Color.Gray, fontSize = 12.sp)
                if (bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(bio, color = Color.LightGray, fontSize = 14.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть", color = Color(0xFF9D4EDD)) } },
        containerColor = Color(0xFF1E132B)
    )
}

@Composable
fun ProfileDialog(
    myHardwareId: String,
    myPublicId: String,
    myNickname: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var isLoading by remember { mutableStateOf(true) }
    var editNickname by remember { mutableStateOf("") }
    var editRealName by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            editNickname = doc.getString("nickname") ?: myNickname
            editRealName = doc.getString("realName") ?: ""
            editBio = doc.getString("bio") ?: ""
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Мой профиль", color = Color.White) },
        text = {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF9D4EDD))
                }
            } else {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Имя и Фамилия (видят все):", color = Color.Gray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = editRealName,
                        onValueChange = { editRealName = it },
                        label = { Text("Имя и Фамилия") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF9D4EDD))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Никнейм (виден в чате):", color = Color.Gray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = editNickname,
                        onValueChange = { editNickname = it },
                        label = { Text("Никнейм") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF9D4EDD))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("О себе") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF9D4EDD))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Ваш ID: $myPublicId", color = Color(0xFF9D4EDD), fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            if (!isLoading) {
                TextButton(onClick = {
                    db.collection("users").document(myHardwareId)
                        .update(mapOf("nickname" to editNickname, "realName" to editRealName, "bio" to editBio))
                        .addOnSuccessListener { onSave(editNickname) }
                }) { Text("Сохранить", color = Color(0xFF9D4EDD)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } },
        containerColor = Color(0xFF1E132B)
    )
}