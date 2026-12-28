package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ChatThemePickerSection(
    chatRoomId: String,
    currentThemeId: String?,
    onThemeChanged: (String?) -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val theme = ThemeManager.currentTheme

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(theme.panel)
                .border(
                    width = if (currentThemeId == null) 1.6.dp else 1.dp,
                    color = if (currentThemeId == null) theme.accent
                    else theme.accent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                    db.collection("chats").document(chatRoomId)
                        .update("chatTheme", FieldValue.delete())
                    onThemeChanged(null)
                }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(theme.accent.copy(alpha = 0.25f))
                    .border(1.dp, theme.accent, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "Как в приложении",
                color = theme.textPrimary,
                fontSize = 14.sp,
                fontWeight = if (currentThemeId == null) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (currentThemeId == null) {
                Text("✓", color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        ChatThemeManager.presets.forEach { chatTheme ->
            val selected = currentThemeId == chatTheme.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.panel)
                    .border(
                        width = if (selected) 1.6.dp else 1.dp,
                        color = if (selected) theme.accent else theme.accent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        db.collection("chats").document(chatRoomId)
                            .update("chatTheme", chatTheme.id)
                        onThemeChanged(chatTheme.id)
                    }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(chatTheme.background)
                        .border(1.dp, chatTheme.border, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(chatTheme.bubbleMine)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        chatTheme.title,
                        color = theme.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(chatTheme.bubbleMine))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(chatTheme.bubbleOther))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(chatTheme.accent))
                    }
                }
                if (selected) {
                    Text("✓", color = theme.accentLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}