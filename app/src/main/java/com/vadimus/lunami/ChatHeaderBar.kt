package com.vadimus.lunami

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatHeaderBar(
    chatName: String,
    otherStatus: String,
    chatRoomId: String,
    chatTheme: ChatTheme?,
    globalTheme: ThemePreset,
    selectionMode: Boolean,
    selectedCount: Int,
    searchMode: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onOpenInfo: () -> Unit,
    onStartSearch: () -> Unit,
    onStartTheme: () -> Unit,
    onStartManage: () -> Unit
) {
    val context = LocalContext.current
    val panelColor = chatTheme?.panel ?: globalTheme.panel
    val textPrimary = chatTheme?.textPrimary ?: globalTheme.textPrimary
    val textSecondary = chatTheme?.textSecondary ?: globalTheme.textSecondary
    val accentLight = chatTheme?.accentLight ?: globalTheme.accentLight
    val borderColor = chatTheme?.border ?: globalTheme.accent.copy(alpha = 0.15f)
    var headerMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(panelColor)
            .border(1.dp, borderColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LunveilBackButton(onClick = onBackClick, chatTheme = chatTheme)
        Spacer(Modifier.width(10.dp))

        if (selectionMode) {
            Text(
                "Выбрано: $selectedCount",
                color = textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        } else if (searchMode) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(panelColor)
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = textSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                    textStyle = TextStyle(color = textPrimary, fontSize = 14.sp),
                    singleLine = true,
                    cursorBrush = SolidColor(accentLight),
                    decorationBox = { inner ->
                        if (searchQuery.isEmpty()) {
                            Text("Поиск по сообщениям...", color = textSecondary, fontSize = 14.sp)
                        }
                        inner()
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, "Очистить", tint = textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(chatTheme?.bubbleOther ?: globalTheme.raised),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = accentLight)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickable { onOpenInfo() }) {
                Text(
                    chatName.ifBlank { "@user" },
                    color = textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (otherStatus.isNotBlank()) {
                    Text(otherStatus, color = textSecondary, fontSize = 11.sp)
                }
            }
            Box {
                IconButton(onClick = { headerMenu = true }) {
                    Icon(Icons.Default.MoreVert, "Меню чата", tint = textPrimary)
                }
                DropdownMenu(expanded = headerMenu, onDismissRequest = { headerMenu = false }) {
                    DropdownMenuItem(text = { Text("Поиск") }, onClick = { headerMenu = false; onStartSearch() })
                    DropdownMenuItem(text = { Text("Тема чата") }, onClick = { headerMenu = false; onStartTheme() })
                    DropdownMenuItem(text = { Text("Управление чатом") }, onClick = { headerMenu = false; onStartManage() })
                    DropdownMenuItem(text = { Text("Закрепить / открепить") }, onClick = {
                        headerMenu = false
                        SettingsPrefs.togglePinnedChat(context, chatRoomId)
                        Toast.makeText(context, "Закрепление переключено", Toast.LENGTH_SHORT).show()
                    })
                    DropdownMenuItem(text = { Text("В архив / из архива") }, onClick = {
                        headerMenu = false
                        SettingsPrefs.toggleArchivedChat(context, chatRoomId)
                        Toast.makeText(context, "Архив переключён", Toast.LENGTH_SHORT).show()
                    })
                }
            }
        }
    }
}