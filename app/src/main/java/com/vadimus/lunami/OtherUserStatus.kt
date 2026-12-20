package com.vadimus.lunami

import androidx.compose.runtime.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

data class OtherUserUiState(
    val id: String? = null,
    val displayName: String = "",
    val statusText: String = "",
    val lastReadTime: Long = 0L,
    val avatarUrl: String = ""
)

@Composable
fun rememberOtherUserState(
    db: FirebaseFirestore,
    chatRoomId: String,
    myHardwareId: String,
    fallbackName: String
): OtherUserUiState {
    var otherId by remember { mutableStateOf<String?>(null) }
    var realName by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var isInvisible by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(false) }
    var lastSeen by remember { mutableStateOf(0L) }
    var lastReadTime by remember { mutableStateOf(0L) }
    var avatarUrl by remember { mutableStateOf("") }
    var tick by remember { mutableStateOf(0) }

    LaunchedEffect(chatRoomId) {
        db.collection("chats").document(chatRoomId).addSnapshotListener { doc, error ->
            if (error == null && doc != null && doc.exists()) {
                val participants = doc.get("participants") as? List<*>
                val oid = participants?.find { it != myHardwareId } as? String
                if (oid != null) {
                    otherId = oid
                    val readMap = doc.get("lastReadTime") as? Map<*, *>
                    val raw = readMap?.get(oid) ?: doc.get("lastReadTime.$oid")
                    lastReadTime = readLong(raw)
                }
            }
        }
    }

    DisposableEffect(otherId) {
        val oid = otherId ?: ""
        val reg = if (oid.isNotBlank()) {
            db.collection("users").document(oid).addSnapshotListener { userDoc, error ->
                if (error == null && userDoc != null && userDoc.exists()) {
                    realName = userDoc.getString("realName") ?: ""
                    nickname = userDoc.getString("nickname") ?: ""
                    isInvisible = userDoc.getBoolean("isInvisible") ?: false
                    isOnline = userDoc.getBoolean("isOnline") ?: false
                    lastSeen = readLong(userDoc.get("lastSeen"))
                    avatarUrl = userDoc.getString("avatarUrl") ?: ""
                }
            }
        } else null
        onDispose { reg?.remove() }
    }

    LaunchedEffect(otherId) {
        if (otherId == null) return@LaunchedEffect
        while (true) {
            delay(15_000)
            tick++
        }
    }

    val displayName = remember(realName, nickname, fallbackName) {
        realName.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() }
            ?: nickname.ifBlank { fallbackName }
    }
    val statusText = remember(otherId, isInvisible, isOnline, lastSeen, tick) {
        if (otherId == null) "" else getStatusText(isInvisible, lastSeen, isOnline)
    }
    return OtherUserUiState(otherId, displayName, statusText, lastReadTime, avatarUrl)
}