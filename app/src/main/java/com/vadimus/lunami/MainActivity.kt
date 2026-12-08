package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val senderNickname: String = "",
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
                    MainApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val deviceAuth = remember { DeviceAuth(context) }
    
    val myHardwareId = remember { deviceAuth.getHardwareId() }
    
    var myPublicId by remember { mutableStateOf("Загрузка...") }
    var myNickname by remember { mutableStateOf("@user") }
    
    var currentScreen by remember { mutableStateOf("chats") }
    var currentChatId by remember { mutableStateOf("") }
    var currentChatName by remember { mutableStateOf("") }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }

    // Загружаем или создаем профиль
    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    myPublicId = document.getString("publicId") ?: "Без ID"
                    myNickname = document.getString("nickname") ?: "@user"
                } else {
                    // Если профиля нет, создаем его
                    val newPrettyId = deviceAuth.generatePrettyId()
                    val defaultNickname = "@user_${newPrettyId.take(4)}"
                    val userData = hashMapOf(
                        "publicId" to newPrettyId,
                        "nickname" to defaultNickname,
                        "realName" to "",
                        "bio" to ""
                    )
                    db.collection("users").document(myHardwareId).set(userData)
                    myPublicId = newPrettyId
                    myNickname = defaultNickname
                }
            }
    }

    if (showProfileDialog) {
        ProfileDialog(
            myHardwareId = myHardwareId,
            myPublicId = myPublicId,
            myNickname = myNickname,
            onDismiss = { showProfileDialog = false },
            onSave = { newNick -> 
                myNickname = newNick
                showProfileDialog = false 
            }
        )
    }

    if (showSearchDialog) {
        SearchUserDialog(
            onDismiss = { showSearchDialog = false },
            onUserFound = { targetId, targetName ->
                val chatRoomId = if (myPublicId < targetId) "${myPublicId}_$targetId" else "${targetId}_$myPublicId"
                currentChatId = chatRoomId
                currentChatName = targetName
                currentScreen = "chat"
                showSearchDialog = false
            }
        )
    }
    
    if (viewUserProfileId != null) {
        UserProfileDialog(
            userId = viewUserProfileId!!,
            onDismiss = { viewUserProfileId = null }
        )
    }

    when (currentScreen) {
        "chats" -> ChatListScreen(
            onProfileClick = { showProfileDialog = true },
            onSearchClick = { showSearchDialog = true }
        )
        "chat" -> ChatRoomScreen(
            myHardwareId = myHardwareId,
            myNickname = myNickname,
            chatRoomId = currentChatId,
            chatName = currentChatName,
            onBack = { currentScreen = "chats" },
            onUserClick = { userId -> viewUserProfileId = userId }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSearchClick,
                containerColor = Color(0xFF9D4EDD),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Новый чат")
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Lunami", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onProfileClick) {
                    Icon(Icons.Default.AccountCircle, "Профиль", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("У вас пока нет чатов.\nНажмите +, чтобы найти друга.", color = Color.Gray, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRoomScreen(
    myHardwareId: String,
    myNickname: String,
    chatRoomId: String,
    chatName: String,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).collection("messages")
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
            }
            Text(text = chatName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                        text = if (isMine) "Вы" else message.senderNickname,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
                            .clickable { if (!isMine) onUserClick(message.senderId) }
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
                            "senderNickname" to myNickname,
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.collection("chats").document(chatRoomId).collection("messages").add(messageData)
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

@Composable
fun UserProfileDialog(userId: String, onDismiss: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    var name by remember { mutableStateOf("Загрузка...") }
    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        db.collection("users").document(userId).get().addOnSuccessListener { doc ->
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
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFF3A1C71)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(50.dp))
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
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть", color = Color(0xFF9D4EDD)) }
        },
        containerColor = Color(0xFF1E132B)
    )
}

@Composable
fun SearchUserDialog(
    onDismiss: () -> Unit,
    onUserFound: (String, String) -> Unit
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
                        .addOnSuccessListener { result ->
                            if (!result.isEmpty) {
                                val doc = result.documents[0]
                                onUserFound(doc.id, doc.getString("nickname") ?: searchId)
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
fun ProfileDialog(
    myHardwareId: String,
    myPublicId: String,
    myNickname: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    
    // Состояние загрузки
    var isLoading by remember { mutableStateOf(true) }
    
    var editNickname by remember { mutableStateOf("") }
    var editRealName by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get().addOnSuccessListener {
            editNickname = it.getString("nickname") ?: myNickname
            editRealName = it.getString("realName") ?: ""
            editBio = it.getString("bio") ?: ""
            isLoading = false // Данные загружены, показываем форму
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Мой профиль", color = Color.White) },
        text = { 
            if (isLoading) {
                // Пока грузится, показываем спиннер
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF9D4EDD))
                }
            } else {
                // Когда загрузилось, показываем поля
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
        dismissButton = { 
            TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } 
        },
        containerColor = Color(0xFF1E132B)
    )
}