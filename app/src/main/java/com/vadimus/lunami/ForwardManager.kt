package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class ForwardItem(
    val id: String,
    val senderName: String,
    val text: String,
    val fileName: String,
    val fileUrl: String,
    val timestamp: Long
)

@Composable
fun ForwardSelectionDialog(
    sourceChatId: String?,
    singleMessage: ForwardItem? = null,
    myHardwareId: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var items by remember { mutableStateOf(listOfNotNull(singleMessage)) }
    var selectedIds by remember { mutableStateOf(setOfNotNull(singleMessage?.id)) }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }
    var targetChatId by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(sourceChatId, singleMessage) {
        if (singleMessage == null && sourceChatId != null) {
            loading = true
            db.collection("chats").document(sourceChatId)
                .collection("messages")
                .orderBy("timestamp")
                .get()
                .addOnSuccessListener { snap ->
                    val list = snap.documents.map { doc ->
                        val d = doc.data ?: emptyMap()
                        ForwardItem(
                            id = doc.id,
                            senderName = d["senderName"] as? String ?: "",
                            text = d["text"] as? String ?: "",
                            fileName = d["fileName"] as? String ?: "",
                            fileUrl = d["fileUrl"] as? String ?: "",
                            timestamp = readLongSafeForward(d["timestamp"])
                        )
                    }
                    items = list
                    selectedIds = list.map { it.id }.toSet()
                    loading = false
                }
                .addOnFailureListener { loading = false }
        }
    }

    val filtered = items.filter { item ->
        val d = item.timestamp
        val fromOk = if (dateFrom.isBlank()) true else {
            val parts = dateFrom.split(".").mapNotNull { it.toIntOrNull() }
            if (parts.size == 3) d >= dateToMillis(parts[2], parts[1], parts[0]) else true
        }
        val toOk = if (dateTo.isBlank()) true else {
            val parts = dateTo.split(".").mapNotNull { it.toIntOrNull() }
            if (parts.size == 3) d <= dateToMillis(parts[2], parts[1], parts[0]) + 86_400_000L else true
        }
        fromOk && toOk
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пересылка сообщений", color = theme.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (sourceChatId != null && singleMessage == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateFrom,
                            onValueChange = { dateFrom = it },
                            label = { Text("С даты (дд.мм.гггг)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dateTo,
                            onValueChange = { dateTo = it },
                            label = { Text("По дату") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = targetChatId,
                    onValueChange = { targetChatId = it },
                    label = { Text("ID чата / собеседника") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                if (loading) {
                    Text("Загрузка сообщений...", color = theme.textSecondary)
                } else {
                    filtered.forEach { item ->
                        val checked = item.id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.raised.copy(alpha = 0.4f))
                                .clickable {
                                    selectedIds = if (checked) selectedIds - item.id else selectedIds + item.id
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { chk ->
                                    selectedIds = if (chk) selectedIds + item.id else selectedIds - item.id
                                }
                            )
                            Column(Modifier.weight(1f)) {
                                Text(item.senderName.ifBlank { "Сообщение" }, color = theme.textSecondary, fontSize = 11.sp)
                                Text(
                                    text = item.text.ifBlank { item.fileName.ifBlank { "[Медиа]" } },
                                    color = theme.textPrimary,
                                    fontSize = 13.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val target = targetChatId.trim()
                    if (target.isBlank() || selectedIds.isEmpty()) {
                        Toast.makeText(context, "Укажи чат и выбери сообщения", Toast.LENGTH_SHORT).show()
                        return@TextButton
                    }
                    val toSend = items.filter { it.id in selectedIds }
                    val chatRef = db.collection("chats").document(target)
                    toSend.forEach { msg ->
                        chatRef.collection("messages").add(
                            mapOf(
                                "senderId" to myHardwareId,
                                "senderName" to "Переслано",
                                "text" to msg.text,
                                "fileName" to msg.fileName,
                                "fileUrl" to msg.fileUrl,
                                "timestamp" to FieldValue.serverTimestamp(),
                                "forwarded" to true
                            )
                        )
                    }
                    Toast.makeText(context, "Переслано: ${toSend.size}", Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
            ) { Text("Переслать", color = theme.accentLight) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена", color = theme.textSecondary) }
        },
        containerColor = theme.panel
    )
}

private fun dateToMillis(year: Int, month: Int, day: Int): Long {
    return java.util.Calendar.getInstance().apply {
        set(year, month - 1, day, 0, 0, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun readLongSafeForward(value: Any?): Long = when (value) {
    is Long -> value
    is Int -> value.toLong()
    is com.google.firebase.Timestamp -> value.toDate().time
    is java.util.Date -> value.time
    else -> 0L
}