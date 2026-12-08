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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import java.text.SimpleDateFormat
import java.util.*

// --- КЛАССЫ ДАННЫХ ---
data class ChatMessage(
    val text: String = "",
    val senderId: String = "",
    val senderNickname: String = "",
    val timestamp: Long = 0L
)

data class ChatItem(
    val chatId: String = "",
    val otherUserName: String = "",
    val lastMessage: String = "",
    val lastSenderName: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0
)

// --- ГЛАВНАЯ АКТИВНОСТЬ ---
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

// --- НАВИГАЦИЯ ---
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

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { document: DocumentSnapshot ->
                if (document.exists()) {
                    myPublicId = document.getString("publicId") ?: "Без ID"
                    myNickname = document.getString("nickname") ?: "@user"
                }
            }
    }

    if (showProfileDialog) {
        ProfileDialog(
            myHardwareId = myHardwareId,
            myPublicId = myPublicId,
            myNickname = myNickname,
            onDismiss = { showProfileDialog = false },
            onSave = { newNick: String ->
                myNickname = newNick
                showProfileDialog = false
            }
        )
    }

    if (showSearchDialog) {
        SearchUserDialog(
            myHardwareId = myHardwareId,
            onDismiss = { showSearchDialog = false },
            onUserFound = { targetHardwareId: String, targetName: String, chatRoomId: String ->
                currentChatId = chatRoomId
                currentChatName = targetName
                currentScreen = "chat"
                showSearchDialog = false
            }
        )
    }

    if (viewUserProfileId != null) {
        UserProfileDialog(userId = viewUserProfileId!!, onDismiss = { viewUserProfileId = null })
    }

    when (currentScreen) {
        "chats" -> ChatListScreen(
            myHardwareId = myHardwareId,
            onProfileClick = { showProfileDialog = true },
            onSearchClick = { showSearchDialog = true },
            onChatClick = { chatId: String, chatName: String ->
                currentChatId = chatId
                currentChatName = chatName
                currentScreen = "chat"
            }
        )
        "chat" -> ChatRoomScreen(
            myHardwareId = myHardwareId,
            myNickname = myNickname,
            chatRoomId = currentChatId,
            chatName = currentChatName,
            onBack = { currentScreen = "chats" },
            onUserClick = { userId: String -> viewUserProfileId = userId }
        )
    }
}

// --- ЭКРАН СПИСКА ЧАТОВ ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    myHardwareId: String,
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit,
    onChatClick: (String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val chatList = remember { mutableStateListOf<ChatItem>() }

    fun formatTime(timestamp: Long): String {
        if (timestamp == 0L) return ""
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    LaunchedEffect(myHardwareId) {
        db.collection("chats")
            .whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: com.google.firebase.firestore.FirebaseFirestoreException? ->
                if (error == null && snapshot != null) {
                    chatList.clear()
                    for (doc: DocumentSnapshot in snapshot.documents) {
                        val participants = doc.get("participants") as? List<*>
                        val otherId = participants?.find { it != myHardwareId } as? String

                        if (otherId != null) {
                            val lastMsg = doc.getString("lastMessage") ?: "Нет сообщений"
                            val lastSender = doc.getString("lastSenderName") ?: ""
                            val lastTime = doc.getLong("lastTimestamp") ?: 0L

                            val unreadMap = doc.get("unreadCounts") as? Map<*, *>
                            val myUnread = (unreadMap?.get(myHardwareId) as? Long)?.toInt() ?: 0

                            db.collection("users").document(otherId).get().addOnSuccessListener { userDoc: DocumentSnapshot ->
                                val name = userDoc.getString("nickname") ?: "Неизвестный"
                                chatList.removeAll { it.chatId == doc.id }
                                chatList.add(ChatItem(doc.id, name, lastMsg, lastSender, lastTime, myUnread))
                                chatList.sortByDescending { it.lastTimestamp }
                            }
                        }
                    }
                }
            }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSearchClick,
                containerColor = Color(0xFF9D4EDD),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Новый чат"
                )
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
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Профиль",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            if (chatList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("У вас пока нет чатов.\nНажмите +, чтобы найти друга.", color = Color.Gray, fontSize = 16.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(chatList) { chat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onChatClick(chat.chatId, chat.otherUserName) },
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            border = BorderStroke(1.dp, Color(0xFF9D4EDD)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(50.dp).clip(CircleShape).background(Color(0xFF3A1C71)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(chat.otherUserName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(formatTime(chat.lastTimestamp), color = Color.Gray, fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val prefix = if (chat.lastSenderName == "Вы") "Вы: " else "${chat.lastSenderName}: "
                                        Text(
                                            text = "$prefix${chat.lastMessage}",
                                            color = if (chat.unreadCount > 0) Color.White else Color.Gray,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (chat.unreadCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(start = 8.dp)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF9D4EDD)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = chat.unreadCount.toString(),
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ЭКРАН ЛИЧНОГО ЧАТА ---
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
        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            val unreadMap = doc.get("unreadCounts") as? Map<*, *>
            if (unreadMap != null && unreadMap.containsKey(myHardwareId)) {
                db.collection("chats").document(chatRoomId)
                    .update("unreadCounts.$myHardwareId", 0L)
            }
        }
    }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: com.google.firebase.firestore.FirebaseFirestoreException? ->
                if (error == null && snapshot != null) {
                    messages.clear()
                    for (document: DocumentSnapshot in snapshot.documents) {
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
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White
                )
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

                        db.collection("chats").document(chatRoomId).get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                            val participants = chatDoc.get("participants") as? List<*>
                            val otherId = participants?.find { it != myHardwareId } as? String

                            if (otherId != null) {
                                val updates = hashMapOf<String, Any>(
                                    "lastMessage" to inputText,
                                    "lastSenderName" to "Вы",
                                    "lastTimestamp" to System.currentTimeMillis(),
                                    "unreadCounts.$otherId" to FieldValue.increment(1)
                                )
                                db.collection("chats").document(chatRoomId).update(updates)
                            }
       