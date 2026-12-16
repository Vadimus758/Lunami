package com.vadimus.lunami

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val Void = Color(0xFF090713)
val Panel = Color(0xFF130E23)
val Raised = Color(0xFF1D1533)
val VioletColor = Color(0xFF8945FF)
val Lilac = Color(0xFFB985FF)

data class ChatMessage(
    val text: String = "",
    val senderId: String = "",
    val senderNickname: String = "",
    val senderName: String = "",
    val timestamp: Long = 0L
)

data class ChatItem(
    val chatId: String = "",
    val otherUserName: String = "",
    val lastMessage: String = "",
    val lastSenderName: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0,
    val lastSenderId: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = VioletColor,
                    background = Void,
                    surface = Panel,
                    onPrimary = Color.White,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                val gradientBrush = Brush.verticalGradient(
                    colors = listOf(Void, Panel, Color(0xFF2A1B4D))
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
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var myPublicId by remember { mutableStateOf("Загрузка...") }
    var myNickname by remember { mutableStateOf("@user") }
    var myRealName by remember { mutableStateOf("") }
    var myBio by remember { mutableStateOf("") }
    var totalUnread by remember { mutableStateOf(0) }
    var isAppForeground by remember { mutableStateOf(true) }

    var currentTab by remember { mutableStateOf("chats") }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatName by remember { mutableStateOf("") }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    fun handleScannedId(scannedId: String) {
        db.collection("users").whereEqualTo("publicId", scannedId).get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    viewUserProfileId = result.documents[0].id
                }
            }
    }

    val scanLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        if (result.contents != null) handleScannedId(result.contents)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val options = ScanOptions()
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            options.setPrompt("Наведите камеру на QR-код")
            options.setBeepEnabled(false)
            options.setOrientationLocked(true)
            scanLauncher.launch(options)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    isAppForeground = true
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("isOnline" to true, "lastSeen" to FieldValue.serverTimestamp()), SetOptions.merge())
                }
                Lifecycle.Event.ON_STOP -> {
                    isAppForeground = false
                    db.collection("users").document(myHardwareId)
                        .set(mapOf("isOnline" to false, "lastSeen" to FieldValue.serverTimestamp()), SetOptions.merge())
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        val userRef = db.collection("users").document(myHardwareId)
        userRef.get().addOnSuccessListener { document: DocumentSnapshot ->
            val existingPublicId = document.getString("publicId")
            if (existingPublicId != null) {
                myPublicId = existingPublicId
                myNickname = document.getString("nickname") ?: "@user"
                myRealName = document.getString("realName") ?: ""
                myBio = document.getString("bio") ?: ""
            } else {
                val newPrettyId = deviceAuth.generatePrettyId()
                val defaultNickname = "@user_${newPrettyId.take(4)}"
                val userData = hashMapOf(
                    "publicId" to newPrettyId,
                    "nickname" to defaultNickname,
                    "realName" to "",
                    "bio" to "",
                    "isInvisible" to false,
                    "isOnline" to true
                )
                userRef.set(userData, SetOptions.merge()).addOnSuccessListener {
                    myPublicId = newPrettyId
                    myNickname = defaultNickname
                }
            }
            userRef.set(mapOf("isOnline" to true, "lastSeen" to FieldValue.serverTimestamp()), SetOptions.merge())
        }
    }

    LaunchedEffect(myHardwareId) {
        val userRef = db.collection("users").document(myHardwareId)
        delay(1500)
        while (true) {
            userRef.set(mapOf("lastSeen" to FieldValue.serverTimestamp()), SetOptions.merge())
            delay(30_000)
        }
    }

    LaunchedEffect(myHardwareId) {
        db.collection("chats")
            .whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    var sum = 0
                    for (doc in snap.documents) {
                        val map = doc.get("unreadCounts") as? Map<*, *>
                        val raw = map?.get(myHardwareId) ?: doc.get("unreadCounts.$myHardwareId")
                        sum += readInt(raw)
                    }
                    totalUnread = sum
                }
            }
    }

    if (showCreateSheet) {
        ModalBottomSheet(onDismissRequest = { showCreateSheet = false }, containerColor = Panel) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Создать", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                Row(modifier = Modifier.fillMaxWidth().clickable { showCreateSheet = false; currentTab = "search" }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = Lilac); Spacer(Modifier.width(16.dp)); Text("Новый чат", color = Color.White)
                }
                Row(modifier = Modifier.fillMaxWidth().clickable { showCreateSheet = false }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Home, null, tint = Lilac); Spacer(Modifier.width(16.dp)); Text("Новая группа (в разработке)", color = Color.Gray)
                }
                Row(modifier = Modifier.fillMaxWidth().clickable {
                    showCreateSheet = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        val options = ScanOptions()
                        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                        options.setPrompt("Наведите камеру на QR-код")
                        options.setBeepEnabled(false)
                        options.setOrientationLocked(true)
                        scanLauncher.launch(options)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    LunveilQrIcon(modifier = Modifier.size(24.dp), color = Lilac); Spacer(Modifier.width(16.dp)); Text("Сканировать QR", color = Color.White)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (activeChatId != null) {
        ChatRoomScreen(
            myHardwareId = myHardwareId,
            myNickname = myNickname,
            myRealName = myRealName,
            chatRoomId = activeChatId!!,
            chatName = activeChatName,
            isAppForeground = isAppForeground,
            onBack = { activeChatId = null }
        )
        return
    }
    if (viewUserProfileId != null) {
        UserProfileScreen(
            targetUserId = viewUserProfileId!!,
            myHardwareId = myHardwareId,
            onBack = { viewUserProfileId = null },
            onStartChat = { id, name -> viewUserProfileId = null; activeChatId = id; activeChatName = name }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Panel) {
                AppDrawerContent(
                    myPublicId = myPublicId,
                    myNickname = myNickname,
                    myRealName = myRealName,
                    currentTab = currentTab,
                    totalUnread = totalUnread,
                    onItemClick = { tab ->
                        currentTab = tab
                        scope.launch { drawerState.close() }
                    },
                    onInvite = {
                        val shareText = "Присоединяйся в Lunveil! Мой ID: $myPublicId"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Пригласить друга"))
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lunveil", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Default.Menu, "Меню", tint = Color.White) } },
                    actions = { IconButton(onClick = { currentTab = "search" }) { Icon(Icons.Default.Search, "Поиск", tint = Color.White) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                BottomNavBar(
                    currentTab = currentTab,
                    onTabClick = { currentTab = it },
                    onCreateClick = { showCreateSheet = true }
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (currentTab) {
                    "chats" -> ChatListScreen(myHardwareId = myHardwareId, onChatClick = { id, name -> activeChatId = id; activeChatName = name })
                    "search" -> SearchScreen(onUserClick = { id -> viewUserProfileId = id })
                    "profile" -> MyProfileScreen(myHardwareId = myHardwareId, myPublicId = myPublicId, myNickname = myNickname, myRealName = myRealName, myBio = myBio, onSave = { n, r, b -> myNickname = n; myRealName = r; myBio = b })
                    "settings" -> SettingsScreen()
                    "activity" -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Нет новых уведомлений", color = Color.Gray) }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Настройки", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        Text("Здесь будут настройки приложения (темы, приватность, уведомления).", color = Color.Gray)
    }
}