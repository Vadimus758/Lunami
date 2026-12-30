package com.vadimus.lunami

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    BiometricLockGate { MainAppContent() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppContent() {
    val context = LocalContext.current
    val deviceAuth = remember { DeviceAuth(context) }
    var storedId by remember { mutableStateOf<String?>(deviceAuth.getStoredId()) }
    var showRecoveryInput by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val theme = ThemeManager.currentTheme

    LaunchedEffect(Unit) {
        if (AuthManager.currentUser == null) {
            try { AuthManager.signInAnonymously() } catch (_: Exception) {}
        }
    }

    if (storedId == null) {
        BackHandler(enabled = showRecoveryInput) { showRecoveryInput = false }
        Box(Modifier.fillMaxSize().background(theme.background)) {
            if (showRecoveryInput) {
                RecoveryKeyInputScreen(onBack = { showRecoveryInput = false }, onRecovered = {
                    deviceAuth.saveId(it); storedId = it
                })
            } else {
                AuthScreen(onAnonymousLogin = {
                    val id = deviceAuth.generateHardwareId()
                    deviceAuth.saveId(id); storedId = id
                }, onRecovery = { showRecoveryInput = true })
            }
        }
        return
    }

    val myHardwareId = storedId!!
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
    var settingsSub by remember { mutableStateOf("main") }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var activeChatName by remember { mutableStateOf("") }
    var viewUserProfileId by remember { mutableStateOf<String?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showVault by remember { mutableStateOf(false) }
    var showArchivedChats by remember { mutableStateOf(false) }
    var mainMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        when {
            showVault -> showVault = false
            showArchivedChats -> showArchivedChats = false
            showRecoveryKey -> showRecoveryKey = false
            showCreateSheet -> showCreateSheet = false
            activeChatId != null -> activeChatId = null
            viewUserProfileId != null -> viewUserProfileId = null
            currentTab == "settings" -> currentTab = "chats"
            currentTab != "chats" -> currentTab = "chats"
            else -> Unit
        }
    }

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
                    db.collection("users").document(myHardwareId).set(
                        mapOf("isOnline" to true, "lastSeen" to FieldValue.serverTimestamp()),
                        SetOptions.merge()
                    )
                }
                Lifecycle.Event.ON_STOP -> {
                    isAppForeground = false
                    db.collection("users").document(myHardwareId).set(
                        mapOf("isOnline" to false, "lastSeen" to FieldValue.serverTimestamp()),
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
                val newId = deviceAuth.generatePrettyId()
                val defaultNick = "@user_${newId.take(4)}"
                userRef.set(
                    hashMapOf(
                        "publicId" to newId, "nickname" to defaultNick,
                        "realName" to "", "bio" to "", "avatarUrl" to "",
                        "isInvisible" to false, "isOnline" to true
                    ),
                    SetOptions.merge()
                ).addOnSuccessListener {
                    myPublicId = newId; myNickname = defaultNick
                }
            }
            userRef.set(
                mapOf("isOnline" to true, "lastSeen" to FieldValue.serverTimestamp()),
                SetOptions.merge()
            )
            ensureRecoveryKey()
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
        db.collection("chats").whereArrayContains("participants", myHardwareId)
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

    if (showVault) {
        VaultScreen(
            myHardwareId = myHardwareId,
            onBack = { showVault = false },
            onOpenChat = { id, name ->
                showVault = false
                activeChatId = id
                activeChatName = name
            }
        )
        return
    }

    if (showArchivedChats) {
        Column(Modifier.fillMaxSize().background(theme.background)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LunveilBackButton(onClick = { showArchivedChats = false })
                Spacer(Modifier.width(12.dp))
                Text("Архив чатов", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            ChatListScreen(
                myHardwareId = myHardwareId,
                showArchivedOnly = true,
                onChatClick = { id, name ->
                    showArchivedChats = false
                    activeChatId = id
                    activeChatName = name
                }
            )
        }
        return
    }

    if (showRecoveryKey) {
        Box(Modifier.fillMaxSize().background(theme.background)) {
            RecoveryKeyDisplayScreen(key = recoveryKey, onDone = { showRecoveryKey = false })
        }
        return
    }

    if (showCreateSheet) {
        CreateBottomSheet(
            onDismiss = { showCreateSheet = false },
            onNewChat = { showCreateSheet = false; currentTab = "search" },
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
                viewUserProfileId = null; activeChatId = id; activeChatName = name
            }
        )
        return
    }

    Box(Modifier.fillMaxSize().background(theme.background)) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(modifier = Modifier.width(300.dp), drawerContainerColor = theme.panel) {
                    AppDrawerContent(
                        myPublicId = myPublicId,
                        myNickname = myNickname,
                        myRealName = myRealName,
                        myAvatarUrl = myAvatarUrl,
                        currentTab = currentTab,
                        totalUnread = totalUnread,
                        onItemClick = { tab ->
                            currentTab = tab
                            if (tab == "settings") settingsSub = "main"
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
                        title = { Text("Lunveil", fontWeight = FontWeight.Bold, color = Color.White) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, "Меню", tint = Color.White)
                            }
                        },
                        actions = {
                            if (currentTab == "chats") {
                                IconButton(onClick = { showVault = true }) {
                                    VaultMoonLockIcon(
                                        modifier = Modifier.size(26.dp),
                                        color = Color.White
                                    )
                                }
                                Box {
                                    IconButton(onClick = { mainMenu = true }) {
                                        Icon(Icons.Default.MoreVert, "Ещё", tint = Color.White)
                                    }
                                    DropdownMenu(
                                        expanded = mainMenu,
                                        onDismissRequest = { mainMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Архив чатов") },
                                            onClick = {
                                                mainMenu = false
                                                showArchivedChats = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Отметить все прочитанными") },
                                            onClick = {
                                                mainMenu = false
                                                db.collection("chats")
                                                    .whereArrayContains("participants", myHardwareId)
                                                    .get()
                                                    .addOnSuccessListener { snap ->
                                                        val batch = db.batch()
                                                        snap.documents.forEach { doc ->
                                                            batch.update(
                                                                doc.reference,
                                                                "unreadCounts.$myHardwareId",
                                                                0
                                                            )
                                                        }
                                                        batch.commit()
                                                        Toast.makeText(
                                                            context,
                                                            "Все чаты отмечены прочитанными",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = theme.background,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White,
                            navigationIconContentColor = Color.White
                        )
                    )
                },
                bottomBar = {
                    BottomNavBar(
                        currentTab = currentTab,
                        onTabClick = {
                            currentTab = it
                            if (it == "settings") settingsSub = "main"
                        },
                        onCreateClick = { showCreateSheet = true }
                    )
                },
                containerColor = theme.background
            ) { padding ->
                Box(Modifier.padding(padding).fillMaxSize().background(theme.background)) {
                    when (currentTab) {
                        "chats" -> ChatListScreen(
                            myHardwareId = myHardwareId,
                            onChatClick = { id, name -> activeChatId = id; activeChatName = name }
                        )
                        "search" -> SearchScreen(onUserClick = { id -> viewUserProfileId = id })
                        "profile" -> MyProfileScreen(
                            myHardwareId = myHardwareId,
                            myPublicId = myPublicId,
                            myNickname = myNickname,
                            myRealName = myRealName,
                            myBio = myBio,
                            myAvatarUrl = myAvatarUrl,
                            onSave = { n, r, b -> myNickname = n; myRealName = r; myBio = b },
                            onAvatarUpdated = { url -> myAvatarUrl = url },
                            onOpenSettings = { section ->
                                settingsSub = section
                                currentTab = "settings"
                            }
                        )
                        "settings" -> AdvancedSettingsScreen(
                            myHardwareId = myHardwareId,
                            myPublicId = myPublicId,
                            onBack = { settingsSub = "main"; currentTab = "chats" },
                            initialSub = settingsSub,
                            onOpenChat = { id, name ->
                                settingsSub = "main"
                                currentTab = "chats"
                                activeChatId = id
                                activeChatName = name
                            }
                        )
                        "activity" -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Нет новых уведомлений", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}