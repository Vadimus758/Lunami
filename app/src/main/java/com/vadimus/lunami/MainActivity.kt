package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF9D4EDD),
                    background = Color(0xFF0F0B15),
                    surface = Color(0xFF1E132B)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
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
    
    // Секретный ID железа
    val hardwareId = remember { deviceAuth.getHardwareId() }
    
    // Состояние для нашего красивого ID
    var publicId by remember { mutableStateOf("Загрузка...") }

    val messages = remember { mutableStateListOf<String>() }
    var inputText by remember { mutableStateOf("") }

    // ПРИ ПЕРВОМ ЗАПУСКЕ: Проверяем или создаем профиль в базе
    LaunchedEffect(Unit) {
        db.collection("users").document(hardwareId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Пользователь уже есть, берем его ID
                    publicId = document.getString("publicId") ?: "Ошибка ID"
                } else {
                    // Новый пользователь, создаем ему профиль
                    val newPrettyId = deviceAuth.generatePrettyId()
                    val userData = hashMapOf(
                        "publicId" to newPrettyId,
                        "isIdHidden" to false // По умолчанию ID виден
                    )
                    db.collection("users").document(hardwareId).set(userData)
                        .addOnSuccessListener {
                            publicId = newPrettyId
                        }
                }
            }
    }

    // Слушаем сообщения
    LaunchedEffect(Unit) {
        db.collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (document in snapshot.documents) {
                        val text = document.getString("text")
                        if (text != null) {
                            messages.add(text)
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // ВЕРХНЯЯ ПАНЕЛЬ
        Text(
            text = "Мой Lunami ID: $publicId",
            color = Color(0xFF9D4EDD),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { message ->
                Card(
                    modifier = Modifier.padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(12.dp),
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...", color = Color.Gray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Gray
                )
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val messageData = hashMapOf(
                            "text" to inputText,
                            "senderPublicId" to publicId, // Теперь отправляем красивый ID
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.collection("messages").add(messageData)
                        inputText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Отправить", color = Color.White)
            }
        }
    }
}