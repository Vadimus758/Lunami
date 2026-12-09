package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions

@Composable
fun MyProfileScreen(
    myHardwareId: String, myPublicId: String, myNickname: String, myRealName: String, myBio: String,
    onSave: (String, String, String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var editNickname by remember { mutableStateOf(myNickname) }
    var editRealName by remember { mutableStateOf(myRealName) }
    var editBio by remember { mutableStateOf(myBio) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Мой профиль", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        Box(modifier = Modifier.align(Alignment.CenterHorizontally).size(100.dp).clip(CircleShape).background(Raised), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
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
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                db.collection("users").document(myHardwareId)
                    .set(mapOf("nickname" to editNickname, "realName" to editRealName, "bio" to editBio), SetOptions.merge())
                    .addOnSuccessListener { onSave(editNickname, editRealName, editBio) }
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Введите ID или Никнейм") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (searchQuery.isNotBlank()) {
                        isSearching = true
                        searchResults.clear()
                        val queryTrimmed = searchQuery.trim()
                        
                        // Поиск по ID
                        db.collection("users").whereEqualTo("publicId", queryTrimmed).get().addOnSuccessListener { idResult ->
                            for (doc in idResult) {
                                searchResults.add(Pair(doc.id, doc.getString("nickname") ?: "Без имени"))
                            }
                            // Поиск по никнейму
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
                colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
            ) { Text("Найти") }
        }
        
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

    LaunchedEffect(targetUserId) {
        db.collection("users").document(targetUserId).get().addOnSuccessListener { doc: DocumentSnapshot ->
            if (doc.exists()) {
                name = doc.getString("realName").takeIf { !it.isNullOrBlank() } ?: "Без имени"
                nickname = doc.getString("nickname") ?: ""
                bio = doc.getString("bio") ?: ""
                publicId = doc.getString("publicId") ?: ""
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
        Text("ID: $publicId", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        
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
                        onStartChat(chatRoomId, nickname)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
        ) { Text("Написать сообщение", color = Color.White, fontSize = 16.sp) }
    }
}