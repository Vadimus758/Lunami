package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class ChatMessage(
    val text: String = "",
    val senderId: String = "",
    val senderPublicId: String = "",
    val timestamp: Long = 0L
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF9D4EDD),
                    background = Color.Black,
                    surface = Color(0xFF1E132B)
                )
            ) {
                val gradientBrush = Brush.verticalGradient(
                    colors = listOf(Color.Black, Color(0xFF1A0B2E), Color(0xFF3A1C71))
                )
                Box(modifier = Modifier.fillMaxSize().background(gradientBrush)) {
                    ChatScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen() {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val deviceAuth = remember { DeviceAuth(context) }
    
    val myHardwareId = remember { deviceAuth.getHardwareId() }
    var myPublicId by remember { mutableStateOf("Загрузка...") }
    var showProfileDialog by remember { mutableStateOf(false) }
    
    // Состояния для изменения ID
    var isEditingId by remember { mutableStateOf(false) }
    var newIdInput by remember { mutableStateOf("") }

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    myPublicId = document.getString("publicId") ?: "Без ID"
                } else {
                    val newPrettyId = deviceAuth.generatePrettyId()
                    val userData = hashMapOf("publicId" to newPrettyId, "isIdHidden" to false)
                    db.collection("users").document(myHardwareId).set(userData)
                    myPublicId = newPrettyId
                }
            }
    }

    LaunchedEffect(Unit) {
        db.collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (document in snapshot.documents) {
                        val msg = document.toObject(ChatMessage::class.java)
                        if (msg != null) messages.add(msg)
                    }
                }
            }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { 
                showProfileDialog = false 
                isEditingId = false // Сбрасываем режим редактирования при закрытии
            },
            title = { Text("Мой профиль", color = Color.White) },
            text = { 
                Column {
                    if (isEditingId) {
                        // РЕЖИМ РЕДАКТИРОВАНИЯ
                        Text("Введите новый ID:", color = Color.Gray)
                        OutlinedTextField(
                            value = newIdInput,
                            onValueChange = { newIdInput = it },
                            placeholder = { Text("Например, 1111-1111") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF9D4EDD),
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    } else {
                        // РЕЖИМ ПРОСМОТРА
                        Text("Ваш Lunami ID:", color = Color.Gray)
                        Text(myPublicId, color = Color(0xFF9D4EDD), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        TextButton(onClick = { 
                            newIdInput = myPublicId
                            isEditingId = true 
                        }) {
                            Text("Изменить ID (Premium)", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                if (isEditingId) {
                    TextButton(onClick = {
                        if (newIdInput.isNotBlank()) {
                            // Сохраняем новый ID в Firebase
                            db.collection("users").document(myHardwareId)
                                .update("publicId", newIdInput)
                                .addOnSuccessListener {
                                    myPublicId = newIdInput
                                    isEditingId = false
                                    showProfileDialog = false
                                }
                        }
                    }) {
                        Text("Сохранить", color = Color(0xFF9D4EDD))
                    }
                } else {
                    TextButton(onClick = { showProfileDialog = false }) {
                        Text("Закрыть", color = Color(0xFF9D4EDD))
                    }
                }
            },
            dismissButton = {
                if (isEditingId) {
                    TextButton(onClick = { isEditingId = false }) {
                        Text("Отмена", color = Color.Gray)
                    }
                }
            },
            containerColor = Color(0xFF1E132B)
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lunami Чат", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showProfileDialog = true }) {
                Icon(Icons.Default.AccountCircle, "Профиль", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(messages) { message ->
                val isMine = message.senderId == myHardwareId
                val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                val bubbleColor = if (isMine) Color.Black else Color(0xFF2A1544) 
                val shape = if (isMine) RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp) else RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)

                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = if (isMine) "Вы" else (message.senderPublicId.ifEmpty { "Неизвестный" }),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
                    )
                    Card(
                        shape = shape,
                        colors = CardDefaults.cardColors(containerColor = bubbleColor),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(message.text, modifier = Modifier.padding(12.dp), color = Color.White)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...", color = Color.Gray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color(0xFF9D4EDD),
                    focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.5f)
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val messageData = hashMapOf(
                            "text" to inputText,
                            "senderId" to myHardwareId,
                            "senderPublicId" to myPublicId,
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.collection("messages").add(messageData)
                        inputText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D4EDD))
            ) {
                Text("Отправить", color = Color.White)
            }
        }
    }
}