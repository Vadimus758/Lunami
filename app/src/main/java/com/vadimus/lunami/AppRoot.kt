package com.vadimus.lunami

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val context = LocalContext.current
    val deviceAuth = remember { DeviceAuth() }
    val currentUser = AuthManager.currentUser

    // Если пользователь ещё не вошёл (например, вход не успел завершиться) —
    // показываем экран ожидания/повторного входа.
    if (currentUser == null) {
        AuthScreen(
            onAnonymousLogin = {
                // Повторная попытка входа
            },
            onRecovery = {
                // Восстановление по ключу теперь не требуется, т.к. uid выдаётся автоматически.
                // Можно оставить заглушку или убрать кнопку.
            }
        )
        return
    }

    val uid = currentUser.uid
    val db = remember { FirebaseFirestore.getInstance() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var myPublicId by remember { mutableStateOf("Загрузка...") }
    var myNickname by remember { mutableStateOf("@user") }
    var myRealName by remember { mutableStateOf("") }
    var myBio by remember { mutableStateOf("") }
    var myAvatarUrl by remember { mutableStateOf("") }
    var totalUnread by remember { mutableStateOf(0) }
    var isAppForeground by remember { mutableStateOf(true) }
    var showRecoveryKey by remember { mutableStateOf(false) }
    var recoveryKey by remember { mutableStateOf("") }
    var currentTab by remember { mutableStateOf("chats") }
    var activeChatId by remember { mutableStateOf(null) }
    var activeChatName by remember { mutableStateOf("") }
    var viewUserProfileId by remember { mutableStateOf(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    fun ensureRecoveryKey() {
        val ref = db.collection("users").document(uid)
        ref.get().addOnSuccessListener { doc ->
            if (doc.getString("recoveryHash").isNullOrBlank()) {
                val key = RecoveryKey.generateKey()
                val hash = RecoveryKey.hashKey(key)
                ref.set(mapOf("recoveryHash" to hash), SetOptions.merge())
                recoveryKey = key
                showRecoveryKey = true
            }
        }
    }

    fun handleScannedId(scannedId: String) {
        // ... (ваша логика сканирования QR — оставьте без изменений, только используйте uid вместо myHardwareId)
    }

    // ... остальная часть вашего AppRoot (BottomNavBar, ChatListScreen, ChatRoomScreen и т.д.)
    // Везде, где раньше использовался myHardwareId, теперь используйте uid.
    // Например:
    // ChatListScreen(myUid = uid, onChatClick = { chatId, chatName -> ... })
    // ChatRoomScreen(myUid = uid, ...)

    // Ниже — пример минимальной оболочки, чтобы файл компилировался.
    // Замените содержимое на ваш существующий UI, подставив uid.
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Lunami (UID: $uid)", color = Color.White)
    }
}