package com.vadimus.lunami

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun generatePrettyId(): String {
    val part1 = (1000..9999).random()
    val part2 = (1000..9999).random()
    return "$part1-$part2"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser = AuthManager.currentUserState.value

    LaunchedEffect(Unit) {
        if (AuthManager.currentUser == null) {
            try {
                AuthManager.signInAnonymously()
            } catch (_: Exception) {
            }
        }
    }

    if (currentUser == null) {
        AuthScreen(
            onAnonymousLogin = {
                scope.launch {
                    try {
                        AuthManager.signInAnonymously()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Ошибка входа: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onRecovery = {
                scope.launch {
                    try {
                        AuthManager.signInAnonymously()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Ошибка входа: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        )
        return
    }

    val uid = currentUser.uid
    val myHardwareId = remember(uid) { uid }

    val db = remember { FirebaseFirestore.getInstance() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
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
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatName by remember { mutableStateOf("") }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    fun ensureRecoveryKey() {
        val ref = db.collection("users").document(myHardwareId)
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
        db.collection("users").whereEqualTo("publicId", scannedId).get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) viewUserProfileId = result.documents[0].id
            }
    }

    val scanLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        if (result.contents != null) handleScannedId(result.contents)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                setPrompt("Наведите камеру на QR-код")
                setBeepEnabled(false)
                setOrientationLocked(true)
            }
            scanLauncher.launch(options)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    isAppForeground = true
                    db.collection("users").document(myHardwareId)
                        .set(
                            mapOf(
                                "isOnline" to true,
                                "lastSeen" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )
                }
                Lifecycle.Event.ON_STOP -> {
                    isAppForeground = false
                    db.collection("users").document(myHardwareId)
                        .set(
                            mapOf(
                                "isOnline" to false,
                                "lastSeen" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(myHardwareId) {
        val userRef = db.collection("users").document(myHardwareId)
        userRef.get().addOnSuccessListener { document: DocumentSnapshot ->
            val existing = document.getString("publicId")
            if (existing != null) {
                myPublicId = existing
                myNickname = document.getString("nickname") ?: "@user"
                myRealName = document.getString("realName") ?: ""
                myBio = document.getString("bio") ?: ""
                myAvatarUrl = document.getString("avatarUrl") ?: ""
            } else {
                val newId = generatePrettyId()
                val defaultNick = "@user_${newId.take(4)}"
                userRef.set(
                    hashMapOf(
                        "publicId" to newId,
                        "nickname" to defaultNick,
                        "realName" to "",
                        "bio" to "",
                        "avatarUrl" to "",
                        "isInvisible" to false,
                        "isOnline" to true
                    ),
                    SetOptions.merge()
                ).addOnSuccessListener {
                    myPublicId = newId
                    myNickname = defaultNick
                }
            }
            userRef.set(
                mapOf(
                    "isOnline" to true,
                    "lastSeen" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            ensureRecoveryKey()
        }
    }

    LaunchedEffect(myHardwareId) {
        val userRef = db.collection("users").document(myHardwareId)
        delay(1500)
        while (true) {
            userRef.set(
                mapOf("lastSeen" to FieldValue.serverTimestamp()),
                SetOptions.merge()
            )
            delay(30_000)
        }
    }

    LaunchedEffect(myHardwareId) {
        db.collection("chats").whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    var sum = 0
                    for (doc in snap.documents) {
                        val map = doc.get("unreadCounts") as? Map<*, *>
                        val raw = map?.get(myHardwareId)
                            ?: doc.get("unreadCounts.$myHardwareId")
                        sum += readInt(raw)
                    }
                    totalUnread = sum
                }
            }
    }

    if (showRecoveryKey) {
        RecoveryKeyDisplayScreen(
            key = recoveryKey,
            onDone = { showRecoveryKey = false }
        )
        return
    }

    if (showCreateSheet) {
        CreateBottomSheet(
            onDismiss = { showCreateSheet = false },
            onNewChat = {
                showCreateSheet = false
                currentTab = "search"
            },
            scanLauncher = scanLauncher,
            cameraPermissionLauncher = cameraPermissionLauncher
        )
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
            ModalDrawerSheet(drawerContainerColor = Panel) {
                AppDrawerContent(
                    myPublicId = myPublicId,
                    myNickname = myNickname,
                    myRealName = myRealName,
                    myAvatarUrl = myAvatarUrl,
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
                        context.startActivity(
                            Intent.createChooser(intent, "Пригласить друга")
                        )
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lunveil", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "Меню", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { currentTab = "search" }) {
                            Icon(Icons.Default.Search, "Поиск", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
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
                    "chats" -> ChatListScreen(
                        myHardwareId = myHardwareId,
                        onChatClick = { id, name ->
                            activeChatId = id
                            activeChatName = name
                        }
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
                        myAvatarUrl = myAvatarUrl,
                        onSave = { n, r, b ->
                            myNickname = n
                            myRealName = r
                            myBio = b
                        },
                        onAvatarUpdated = { url -> myAvatarUrl = url }
                    )
                    "settings" -> SettingsScreen()
                    "activity" -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Нет новых уведомлений", color = Color.Gray)
                    }
                }
            }
        }
    }
}