package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatMessagesList(
    messages: List<ChatMessageUi>,
    myHardwareId: String,
    chatTheme: ChatTheme?,
    globalTheme: ThemePreset,
    favorites: Set<String>,
    menuMessageId: String?,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    tickStyle: String,
    listState: LazyListState,
    onMenuOpen: (String) -> Unit,
    onMenuDismiss: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onStartSelection: (String) -> Unit,
    onReply: (ChatMessageUi) -> Unit,
    onForward: (ChatMessageUi) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val panelColor = chatTheme?.panel ?: globalTheme.panel
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        itemsIndexed(messages, key = { _, m -> m.id.ifBlank { m.hashCode().toString() } }) { index, msg ->
            val prevTs = if (index > 0) messages[index - 1].timestamp else 0L
            val showDate = index == 0 || chatFormatDate(prevTs) != chatFormatDate(msg.timestamp)
            Column {
                if (showDate && msg.timestamp > 0L) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chatFormatDate(msg.timestamp),
                            color = textSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(panelColor.copy(alpha = 0.8f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                ChatMessageBubble(
                    msg = msg,
                    isMine = msg.senderId == myHardwareId,
                    chatTheme = chatTheme,
                    globalTheme = globalTheme,
                    isFavorite = msg.id in favorites,
                    menuExpanded = menuMessageId == msg.id,
                    selectionMode = selectionMode,
                    selected = msg.id in selectedIds,
                    tickStyle = tickStyle,
                    onDismissMenu = onMenuDismiss,
                    onOpenMenu = { onMenuOpen(msg.id) },
                    onToggleSelect = { onToggleSelect(msg.id) },
                    onStartSelection = { onStartSelection(msg.id) },
                    onReply = { onReply(msg) },
                    onForward = { onForward(msg) },
                    onToggleFavorite = { onToggleFavorite(msg.id) }
                )
            }
        }
    }
}