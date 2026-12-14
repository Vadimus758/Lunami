package com.vadimus.lunami

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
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
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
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
                val gradientBrush =
                    Brush.verticalGradient(
                        colors = listOf(
                            Void,
                            Panel,
                            Color(0xFF2A1B4D)
                        )
                    )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradientBrush)
                ) {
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
    val db =
        remember { FirebaseFirestore.getInstance() }
    val deviceAuth =
        remember { DeviceAuth(context) }
    val myHardwareId =
        remember { deviceAuth.getHardwareId() }
    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val scope = rememberCoroutineScope()

    var myPublicId by remember {
        mutableStateOf("Загрузка...")
    }
    var myNickname by remember {
        mutableStateOf("@user")
    }
    var myRealName by remember {
        mutableStateOf("")
    }
    var myBio by remember {
        mutableStateOf("")
    }

    var currentTab by remember {
        mutableStateOf("chats")
    }
    var activeChatId by remember {
        mutableStateOf<String?>(null)
    }
    var activeChatName by remember {
        mutableStateOf("")
    }
    var viewUserProfileId by remember {
        mutableStateOf<String?>(null)
    }
    var showCreateSheet by remember {
        mutableStateOf(false)
    }

    fun handleScannedId(scannedId: String) {
        db.collection("users")
            .whereEqualTo("publicId", scannedId)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    viewUserProfileId =
                        result.documents[0].id
                }
            }
    }

    val scanLauncher =
        rememberLauncherForActivityResult(
            contract = ScanContract()
        ) { result ->
            if (result.contents != null) {
                handleScannedId(result.contents)
            }
        }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts
                .RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                val options = ScanOptions()
                options.setDesiredBarcodeFormats(
                    ScanOptions.QR_CODE
                )
                options.setPrompt(
                    "Наведите камеру на QR-код"
                )
                options.setBeepEnabled(false)
                options.setOrientationLocked(true)
                scanLauncher.launch(options)
            }
        }

    // --- АСИНХРОННЫЙ ВХОД В FIREBASE + ЗАГРУЗКА ПРОФИЛЯ ---
    LaunchedEffect(Unit) {
        deviceAuth.ensureAuth {
            val userRef = db.collection("users")
                .document(myHardwareId)
            userRef.get().addOnSuccessListener {
                    document: DocumentSnapshot ->
                if (document.exists()) {
                    myPublicId =
                        document.getString(
                            "publicId"
                        ) ?: "Без ID"
                    myNickname =
                        document.getString(
                            "nickname"
                        ) ?: "@user"
                    myRealName =
                        document.getString(
                            "realName"
                        ) ?: ""
                    myBio =
                        document.getString("bio")
                            ?: ""
                } else {
                    val newPrettyId =
                        deviceAuth.generatePrettyId()
                    val defaultNickname =
                        "@user_" +
                            newPrettyId.take(4)
                    val userData = hashMapOf(
                        "publicId" to newPrettyId,
                        "nickname" to defaultNickname,
                        "realName" to "",
                        "bio" to ""
                    )
                    userRef.set(userData)
                        .addOnSuccessListener {
                            myPublicId = newPrettyId
                            myNickname =
                                defaultNickname
                        }
                }
            }
        }
    }

    // --- МЕНЮ "СОЗДАТЬ" ---
    if (showCreateSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showCreateSheet = false
            },
            containerColor = Panel
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Создать",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showCreateSheet = false
                            currentTab = "search"
                        }
                        .padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Person,
                        null,
                        tint = Lilac
                    )
                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )
                    Text(
                        "Новый чат",
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showCreateSheet = false
                        }
                        .padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Home,
                        null,
                        tint = Lilac
                    )
                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )
                    Text(
                        "Новая группа (в разработке)",
                        color = Color.Gray
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showCreateSheet = false
                            val granted =
                                ContextCompat
                                    .checkSelfPermission(
                                        context,
                                        Manifest.permission
                                            .CAMERA
                                    ) ==
                                    PackageManager
                                        .PERMISSION_GRANTED
                            if (granted) {
                                val options =
                                    ScanOptions()
                                options
                                    .setDesiredBarcodeFormats(
                                        ScanOptions
                                            .QR_CODE
                                    )
                                options.setPrompt(
                                    "Наведите камеру на QR-код"
                                )
                                options
                                    .setBeepEnabled(false)
                                options
                                    .setOrientationLocked(
                                        true
                                    )
                                scanLauncher.launch(
                                    options
                                )
                            } else {
                                cameraPermissionLauncher
                                    .launch(
                                        Manifest.permission
                                            .CAMERA
                                    )
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    LunveilQrIcon(
                        modifier = Modifier
                            .size(24.dp),
                        color = Lilac
                    )
                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )
                    Text(
                        "Сканировать QR",
                        color = Color.White
                    )
                }

                Spacer(
                    modifier = Modifier.height(32.dp)
                )
            }
        }
    }

    if (activeChatId != null) {
        ChatRoomScreen(
            myHardwareId = myHardwareId,
            myNickname = myNickname,
            chatRoomId = activeChatId!!,
            chatName = activeChatName,
            onBack = { activeChatId = null }
        )
        return
    }

    if (viewUserProfileId != null) {
        UserProfileScreen(
            targetUserId = viewUserProfileId!!,
            myHardwareId = myHardwareId,
            onBack = {
                viewUserProfileId = null
            },
            onStartChat = { id, name ->
                viewUserProfileId = null
                activeChatId = id
                activeChatName = name
            }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Panel
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clickable {
                            currentTab = "profile"
                            scope.launch {
                                drawerState.close()
                            }
                        },
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Raised),
                        contentAlignment =
                            Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            null,
                            tint = Lilac,
                            modifier = Modifier
                                .size(40.dp)
                        )
                    }
                    Spacer(
                        modifier = Modifier.width(16.dp)
                    )
                    Column {
                        Text(
                            myRealName.ifBlank {
                                "Пользователь"
                            },
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight =
                                FontWeight.Bold
                        )
                        Text(
                            myNickname,
                            color = Lilac,
                            fontSize = 14.sp
                        )
                        Text(
                            "ID: $myPublicId",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
                HorizontalDivider(color = Raised)

                DrawerMenuItem(
                    "Чаты",
                    Icons.Default.Email
                ) {
                    currentTab = "chats"
                    scope.launch {
                        drawerState.close()
                    }
                }
                DrawerMenuItem(
                    "Поиск",
                    Icons.Default.Search
                ) {
                    currentTab = "search"
                    scope.launch {
                        drawerState.close()
                    }
                }
                DrawerMenuItem(
                    "Настройки",
                    Icons.Default.Settings
                ) {
                    currentTab = "settings"
                    scope.launch {
                        drawerState.close()
                    }
                }

                Spacer(
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Lunveil 1.0",
                    color = Color.DarkGray,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .padding(20.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Lunveil",
                            fontWeight =
                                FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription =
                                    "Меню",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                currentTab = "search"
                            }
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription =
                                    "Поиск",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults
                        .topAppBarColors(
                            containerColor =
                                Color.Transparent
                        )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Panel
                ) {
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Default.Email,
                                null
                            )
                        },
                        label = { Text("Чаты") },
                        selected =
                            currentTab == "chats",
                        onClick = {
                            currentTab = "chats"
                        },
                        colors =
                            NavigationBarItemDefaults
                                .colors(
                                    selectedIconColor =
                                        VioletColor
                                )
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Default.Search,
                                null
                            )
                        },
                        label = { Text("Поиск") },
                        selected =
                            currentTab == "search",
                        onClick = {
                            currentTab = "search"
                        },
                        colors =
                            NavigationBarItemDefaults
                                .colors(
                                    selectedIconColor =
                                        VioletColor
                                )
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Default.Add,
                                null,
                                modifier = Modifier
                                    .size(32.dp)
                            )
                        },
                        label = { Text("Создать") },

              