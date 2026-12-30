package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ForwardTargetDialog(
    items: List<ForwardItem>,
    myHardwareId: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var chats by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("chats").whereArrayContains("participants", myHardwareId).get()
            .addOnSuccessListener { snap ->
                chats = snap.documents.map { doc ->
                    val id = doc.id
                    val name = doc.getString("name") ?: id
                    id to name
                }
                loading = false
            }
            .addOnFailureListener { loading = false }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Куда переслать?", color = theme.textPrimary) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                if (loading) {
                    Text("Загрузка чатов...", color = theme.textSecondary)
                } else if (chats.isEmpty()) {
                    Text("Нет доступных чатов", color = theme.textSecondary)
                } else {
                    chats.forEach { (id, name) ->
                        Text(
                            text = name,
                            color = theme.textPrimary,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                .background(theme.raised.copy(alpha = 0.4f))
                                .clickable {
                                    val targetRef = db.collection("chats").document(id).collection("messages")
                                    items.forEach { item ->
                                        targetRef.add(
                                            mapOf(
                                                "senderId" to myHardwareId,
                                                "senderName" to "Переслано",
                                                "text" to item.text,
                                                "fileName" to item.fileName,
                                                "fileUrl" to item.fileUrl,
                                                "timestamp" to FieldValue.serverTimestamp(),
                                                "forwarded" to true,
                                                "readBy" to emptyList<String>()
                                            )
                                        )
                                    }
                                    Toast.makeText(context, "Переслано: ${items.size}", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = theme.textSecondary) } },
        containerColor = theme.panel
    )
}