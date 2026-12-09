package com.vadimus.lunami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

// Классы данных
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

    var currentScreen by remember { mutableStateOf("chats") }
    var currentChatId by remember { mutableStateOf("") }
    var currentChatName by remember { mutableStateOf("") }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }

LaunchedEffect(Unit) {
    val userRef = db.collection("users").document(myHardwareId)
    userRef.get().addOnSuccessListener { document: DocumentSnapshot ->
        if (document.exists()) {
            myPublicId = document.getString("publicId") ?: "Без ID"
            myNickname = document.getString("nickname") ?: "@user"
        } else {
            // Если пользователя нет в базе, создаем его
            val newPrettyId = deviceAuth.generatePrettyId()
            val defaultNickname = "@user_${newPrettyId.take(4)}"
            val userData = hashMapOf(
                "publicId" to newPrettyId,
                "nickname" to defaultNickname,
                "realName" to "",
                "bio" to ""
            )
            userRef.set(userData).addOnSuccessListener {
                myPublicId = newPrettyId
                myNickname = defaultNickname
            }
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