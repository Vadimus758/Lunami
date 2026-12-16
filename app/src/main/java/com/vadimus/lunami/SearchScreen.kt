package com.vadimus.lunami

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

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