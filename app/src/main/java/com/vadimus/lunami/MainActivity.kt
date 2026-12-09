package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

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

@Composable
fun MainApp() {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val deviceAuth = remember { DeviceAuth(context) }
    val myHardwareId = remember { deviceAuth.getHardwareId() }

    var myPublicId by remember { mutableStateOf("Загрузка...") }
    var myNickname by remember { mutableStateOf("@user") }
    var myRealName by remember { mutableStateOf("") }
    var myBio by remember { mutableStateOf("") }

    // Навигация
    var currentTab by remember { mutableStateOf("chats") } // "chats", "search", "profile"
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatName by remember { mutableStateOf("") }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val userRef = db.collection("users").document(myHardwareId)
        userRef.get().addOnSuccessListener { document: DocumentSnapshot ->
            if (document.exists()) {
                myPublicId = document.getString("publicId") ?: "Без ID"
                myNickname = document.getString("nickname") ?: "@user"
                myRealName = document.getString("realName") ?: ""
                myBio = document.getString("bio") ?: ""
            } else {
                val newPrettyId = deviceAuth.generatePrettyId()
                val defaultNickname = "@user_${newPrettyId.take(4)}"
                val userData = hashMapOf(
                    "publicId" to newPrettyId, "nickname" to defaultNickname,
                    "realName" to "", "bio" to ""
                )
                userRef.set(userData).addOnSuccessListener {
                    myPublicId = newPrettyId
                    myNickname = defaultNickname
                }
            }
        }
    }

    // Если открыт чат - показываем его на весь экран
    if (activeChatId != null) {
        ChatRoomScreen(
            myHardwareId = myHardwareId, myNickname = myNickname,
            chatRoomId = activeChatId!!, chatName = activeChatName,
            onBack = { activeChatId = null }
        )
        return
    }

    // Если открыт чужой профиль - показываем его
    if (viewUserProfileId != null) {
        UserProfileScreen(
            targetUserId = viewUserProfileId!!,
            myHardwareId = myHardwareId,
            onBack = { viewUserProfileId = null },
            onStartChat = { chatId, chatName ->
                viewUserProfileId = null
                activeChatId = chatId
                activeChatName = chatName
            }
        )
        return
    }

    // Основной экран с нижним меню
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1E132B)) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Email, contentDescription = "Чаты") },
                    label = { Text("Чаты") },
                    selected = currentTab == "chats",
                    onClick = { currentTab = "chats" },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF9D4EDD), selectedTextColor = Color(0xFF9D4EDD))
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
                    label = { Text("Поиск") },
                    selected = currentTab == "search",
                    onClick = { currentTab = "search" },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF9D4EDD), selectedTextColor = Color(0xFF9D4EDD))
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Профиль") },
                    label = { Text("Профиль") },
                    selected = currentTab == "profile",
                    onClick = { currentTab = "profile" },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF9D4EDD), selectedTextColor = Color(0xFF9D4EDD))
                )
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (currentTab) {
                "chats" -> ChatListScreen(
                    myHardwareId = myHardwareId,
                    onChatClick = { id, name -> activeChatId = id; activeChatName = name }
                )
                "search" -> SearchScreen(
                    onUserClick = { id -> viewUserProfileId = id }
                )
                "profile" -> MyProfileScreen(
                    myHardwareId = myHardwareId,
                    myPublicId = myPublicId,
                    myNickname = myNickname,
                    myRealName = myRealName,
                    myBio = myBio,
                    onSave = { newNick, newReal, newBio ->
                        myNickname = newNick; myRealName = newReal; myBio = newBio
                    }
                )
            }
        }
    }
}