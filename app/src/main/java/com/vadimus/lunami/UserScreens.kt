package com.vadimus.lunami

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun LunveilQrIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.1f
        val sqSize = w * 0.35f
        val innerPad = sqSize * 0.3f
        val strokeWidth = w * 0.12f

        fun drawSquareWithHole(x: Float, y: Float) {
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(x, y, x + sqSize, y + sqSize))
                addRect(Rect(x + innerPad, y + innerPad, x + sqSize - innerPad, y + sqSize - innerPad))
            }
            drawPath(path, color)
        }

        drawSquareWithHole(pad, pad)
        drawSquareWithHole(w - pad - sqSize, pad)
        drawSquareWithHole(pad, h - pad - sqSize)

        val lX = w - pad - sqSize
        val lY = h - pad - sqSize
        drawPath(
            path = Path().apply {
                moveTo(lX, lY)
                lineTo(lX + strokeWidth, lY)
                lineTo(lX + strokeWidth, lY + sqSize - strokeWidth)
                lineTo(lX + sqSize, lY + sqSize - strokeWidth)
                lineTo(lX + sqSize, lY + sqSize)
                lineTo(lX, lY + sqSize)
                close()
            },
            color = color
        )
    }
}

@Composable
fun MoonQrCode(text: String) {
    val bitmap = remember(text) {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        for (x in 0 until 512) {
            for (y in 0 until 512) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bmp
    }

    Box(
        modifier = Modifier.size(280.dp).padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val crescentPath = Path().apply {
                fillType = PathFillType.EvenOdd
                addOval(Rect(0f, 0f, size.width, size.height))
                addOval(Rect(size.width * 0.4f, -size.height * 0.2f, size.width * 1.4f, size.height * 0.8f))
            }
            drawPath(
                path = crescentPath,
                brush = Brush.radialGradient(listOf(VioletColor.copy(alpha = 0.6f), Color.Transparent)),
                style = Fill
            )
        }

        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(8.dp)
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "QR Code",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun MyProfileScreen(
    myHardwareId: String, myPublicId: String, myNickname: String, myRealName: String, myBio: String,
    onSave: (String, String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val context = LocalContext.current
    var editNickname by remember { mutableStateOf(myNickname) }
    var editRealName by remember { mutableStateOf(myRealName) }
    var editBio by remember { mutableStateOf(myBio) }
    var showQrCode by remember { mutableStateOf(false) }
    var isInvisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        db.collection("users").document(myHardwareId).get()
            .addOnSuccessListener { doc ->
                isInvisible = doc.getBoolean("isInvisible") ?: false
            }
    }

    if (showQrCode) {
        AlertDialog(
            onDismissRequest = { showQrCode = false },
            title = { Text("Мой QR-код", color = Color.White) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Покажите этот код другу", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    MoonQrCode(text = myPublicId)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(myPublicId, color = VioletColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrCode = false }) { Text("Закрыть", color = VioletColor) }
            },
            containerColor = Panel
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Мой профиль", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(100.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { showQrCode = true },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = VioletColor)
        ) {
            Text("Показать мой QR-код")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Имя и Фамилия (видят все):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editRealName, onValueChange = { editRealName = it }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(12.dp))

        Text("Никнейм (виден в чате):", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editNickname, onValueChange = { editNickname = it }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(12.dp))

        Text("О себе:", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(value = editBio, onValueChange = { editBio = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor))
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Невидимка (скрыть статус)",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = isInvisible,
                onCheckedChange = { checked ->
                    isInvisible = checked
                    db.collection("users").document(myHardwareId)
                        .update("isInvisible", checked)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = VioletColor,
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = Raised
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                db.collection("users").document(myHardwareId)
                    .set(mapOf("nickname" to editNickname, "realName" to editRealName, "bio" to editBio), SetOptions.merge())
                    .addOnSuccessListener {
                        onSave(editNickname, editRealName, editBio)
                        Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Сохранить изменения", color = Color.White) }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Ваш Lunveil ID: $myPublicId", color = VioletColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
fun SearchScreen(onUserClick: (String) -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember { mutableStateListOf<Pair<String, String>>() }
    var isSearching by remember { mutableStateOf(false) }

    val scanLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        if (result.contents != null) {
            val scannedId = result.contents
            isSearching = true
            db.collection("users").whereEqualTo("publicId", scannedId).get().addOnSuccessListener { idResult ->
                searchResults.clear()
                for (doc in idResult) {
                    searchResults.add(Pair(doc.id, doc.getString("nickname") ?: "Без имени"))
                }
                isSearching = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("ID или Никнейм") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor)
            )
            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    val options = ScanOptions()
                    options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    options.setPrompt("Наведите камеру на QR-код")
                    options.setBeepEnabled(false)
                    options.setOrientationLocked(true)
                    scanLauncher.launch(options)
                },
                modifier = Modifier.background(VioletColor, CircleShape).size(48.dp)
            ) {
                LunveilQrIcon(modifier = Modifier.size(24.dp), color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (searchQuery.isNotBlank()) {
                    isSearching = true
                    searchResults.clear()
                    val queryTrimmed = searchQuery.trim()

                    db.collection("users").whereEqualTo("publicId", queryTrimmed).get().addOnSuccessListener { idResult ->
                        for (doc in idResult) {
                            searchResults.add(Pair(doc.id, doc.getString("nickname") ?: "Без имени"))
                        }
                        db.collection("users").whereEqualTo("nickname", queryTrimmed).get().addOnSuccessListener { nickResult ->
                            for (doc in nickResult) {
                                if (searchResults.none { it.first == doc.id }) {
                                    searchResults.add(Pair(doc.id, doc.getString("nickname") ?: "Без имени"))
                                }
                            }
                            isSearching = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Найти по тексту") }

        Spacer(modifier = Modifier.height(16.dp))

        if (isSearching) {
            CircularProgressIndicator(color = VioletColor, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (searchResults.isEmpty() && searchQuery.isNotEmpty()) {
            Text("Ничего не найдено", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn {
                items(searchResults) { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onUserClick(result.first) },
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Lilac)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(result.second, color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserProfileScreen(targetUserId: String, myHardwareId: String, onBack: () -> Unit, onStartChat: (String, String) -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    var name by remember { mutableStateOf("Загрузка...") }
    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }
    var isInvisible by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }

    LaunchedEffect(targetUserId) {
        db.collection("users").document(targetUserId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            if (doc.exists()) {
                name = doc.getString("realName").takeIf { !it.isNullOrBlank() } ?: "Без имени"
                nickname = doc.getString("nickname") ?: ""
                bio = doc.getString("bio") ?: ""
                publicId = doc.getString("publicId") ?: ""
                isInvisible = doc.getBoolean("isInvisible") ?: false
                lastSeen = readLong(doc.get("lastSeen"))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        IconButton(onClick = onBack) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White) }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(120.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(70.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(nickname, color = VioletColor, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(getStatusText(isInvisible, lastSeen), color = Color.Gray, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("ID: $publicId", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(modifier = Modifier.height(24.dp))

        if (bio.isNotBlank()) {
            Text("О себе:", color = Color.Gray, fontSize = 12.sp)
            Text(bio, color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val chatRoomId = if (myHardwareId < targetUserId) "${myHardwareId}_$targetUserId" else "${targetUserId}_$myHardwareId"
                val chatRef = db.collection("chats").document(chatRoomId)
                chatRef.get().addOnSuccessListener { chatDoc: DocumentSnapshot ->
                    val initialUnread = hashMapOf<String, Long>(myHardwareId to 0L, targetUserId to 0L)
                    val chatData = hashMapOf<String, Any>("participants" to listOf(myHardwareId, targetUserId), "unreadCounts" to initialUnread)
                    if (!chatDoc.exists()) {
                        chatData["lastMessage"] = "Чат создан"
                        chatData["lastTimestamp"] = System.currentTimeMillis()
                    }
                    chatRef.set(chatData, SetOptions.merge()).addOnSuccessListener {
                        val display = name.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: nickname
                        onStartChat(chatRoomId, display)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Написать сообщение", color = Color.White, fontSize = 16.sp) }
    }
}