package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RecoveryKeyInputScreen(
    onBack: () -> Unit,
    onRecovered: (String) -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var key by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF090713), Color(0xFF130E23), Color(0xFF2A1B4D))
                )
            )
            .padding(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = Color.White)
            }

            Spacer(Modifier.height(16.dp))
            Text("Восстановление", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Введите ключ восстановления, который вы сохранили при первом входе.",
                color = Color.Gray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = key,
                onValueChange = { key = it.uppercase() },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("XXXX-XXXX-XXXX", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VioletColor,
                    unfocusedBorderColor = Raised,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = VioletColor
                )
            )
            if (error.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFFF647D), fontSize = 12.sp)
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (key.isBlank() || loading) return@Button
                    loading = true
                    error = ""
                    val hash = RecoveryKey.hashKey(key)
                    db.collection("users").whereEqualTo("recoveryHash", hash).get()
                        .addOnSuccessListener { result ->
                            loading = false
                            if (!result.isEmpty) {
                                onRecovered(result.documents[0].id)
                            } else {
                                error = "Ключ не найден"
                            }
                        }
                        .addOnFailureListener {
                            loading = false
                            error = "Ошибка сети. Попробуйте ещё раз"
                        }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VioletColor)
            ) {
                Text(
                    if (loading) "Проверяем..." else "Восстановить",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}