package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

private data class ChatListEntry(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: Long,
    val unread: Int
)

private fun readIntSafe(value: Any?): Int = when (value) {
    is Int -> value
    is Long -> value.toInt()
    is Double -> value.toInt()
    else -> 0
}

@Composable
fun ChatListScreen(
    myHardwareId: String,
    onChatClick: (String, String) -> Unit,
    showArchivedOnly: Boolean = false
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val theme = ThemeManager.currentTheme

    var chats by remember { mutableStateOf<List<ChatListEntry>>(emptyList()) }
    var namesCache by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val vault = SettingsPrefs.getVaultChats(context)
    val archived = SettingsPrefs.getArchivedChats(context)
    val pinned = SettingsPrefs.getPinnedChats(context)
    val displayMode = SettingsPrefs.getChatDisplayMode(context)

    DisposableEffect(myHardwareId, showArchivedOnly) {
        val reg = db.collection("chats")
            .whereArrayContains("participants", myHardwareId)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val raw = snap.documents.map { doc ->
                        val d = doc.data ?: emptyMap()
                        val participants = (d["participants"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                        val otherId = participants.firstOrNull { it != myHardwareId }
                        val unreadMap = d["unreadCounts"] as? Map<*, *>
                        val storedName = (d["name"] as? String)?.takeIf { it.isNotBlank() }
                            ?: (d["chatName"] as? String)?.takeIf { it.isNotBlank() }
                        val entry = ChatListEntry(
                            id = doc.id,
                            name = storedName ?: namesCache[otherId] ?: otherId ?: doc.id,
                            lastMessage = d["lastMessage"] as? String ?: "",
                            time = readLongSafeInfo(d["lastMessageTime"]),
                            unread = readIntSafe(unreadMap?.get(myHardwareId))
                        )
                        Triple(otherId, storedName, entry)
                    }
                    chats = raw.map { it.third }

                    raw.forEach { (otherId, storedName, _) ->
                        if (storedName == null && otherId != null && namesCache[otherId] == null) {
                            db.collection("users").document(otherId).get()
                                .addOnSuccessListener { u ->
                                    val nick = u.getString("nickname") ?: ""
                                    val real = u.getString("realName") ?: ""
                                    val pub = u.getString("publicId") ?: ""
                                    val resolved = real.ifBlank { nick }.ifBlank { pub }
                                    if (resolved.isNotBlank()) {
                                        namesCache = namesCache + (otherId to resolved)
                                        chats = chats.map {
                                            if (it.name == otherId) it.copy(name = resolved) else it
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        onDispose { reg.remove() }
    }

    val visible = if (showArchivedOnly) {
        chats.filter { it.id in archived && it.id !in vault }
    } else {
        chats.filter { it.id !in vault && it.id !in archived }
    }.sortedWith(
        compareByDescending<ChatListEntry> { it.id in pinned }
            .thenByDescending { it.time }
    )

    if (visible.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                if (showArchivedOnly) "Архив пуст" else "Нет чатов",
                color = theme.textSecondary,
                fontSize = 14.sp
            )
        }
        return
    }

    if (displayMode == "standard" || showArchivedOnly) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            items(visible, key = { it.id }) { chat ->
                ChatListRow(chat, theme) { onChatClick(chat.id, chat.name) }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            items(visible.chunked(2)) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { chat ->
                        ChatGridCard(
                            chat = chat,
                            theme = theme,
                            square = displayMode == "grid_square",
                            modifier = Modifier.weight(1f)
                        ) { onChatClick(chat.id, chat.name) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ChatListRow(
    chat: ChatListEntry,
    theme: ThemePreset,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(theme.raised),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.name.take(1).uppercase(), color = theme.accentLight, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                chat.name,
                color = theme.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                chat.lastMessage.ifBlank { "Нет сообщений" },
                color = theme.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            if (chat.time > 0L) {
                Text(chatFormatTime(chat.time), color = theme.textSecondary, fontSize = 10.sp)
            }
            if (chat.unread > 0) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(theme.accent)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(chat.unread.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChatGridCard(
    chat: ChatListEntry,
    theme: ThemePreset,
    square: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardModifier = if (square) modifier.aspectRatio(1f) else modifier.height(96.dp)
    Column(
        modifier = cardModifier
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = if (square) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (square) 48.dp else 36.dp)
                .clip(CircleShape)
                .background(theme.raised),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.name.take(1).uppercase(), color = theme.accentLight, fontWeight = FontWeight.Bold)
        }
        Column {
            Text(
                chat.name,
                color = theme.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!square) {
                Text(
                    chat.lastMessage.ifBlank { "Нет сообщений" },
                    color = theme.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}