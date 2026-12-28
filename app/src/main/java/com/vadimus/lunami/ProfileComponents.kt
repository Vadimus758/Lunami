package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun ProfileCoverHeader(
    avatarUrl: String,
    isUploading: Boolean,
    onAvatarClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(theme.gradient)
            .border(1.dp, theme.accent.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(theme.raised)
                .border(2.dp, theme.accent, CircleShape)
                .clickable { onAvatarClick() },
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Аватар",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Аватар",
                    tint = theme.accentLight,
                    modifier = Modifier.size(40.dp)
                )
            }
            if (isUploading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = theme.accent,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
fun ProfileStatusPill(
    statusText: String,
    dotColor: Color
) {
    val theme = ThemeManager.currentTheme
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(theme.raised.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = statusText,
            color = theme.textSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
fun ProfileIdCard(
    publicId: String,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(
            text = "Мой ID",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = publicId,
            color = theme.accentLight,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProfileBioCard(
    bio: String,
    onClick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(
            text = "О себе",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = bio.ifBlank { "Нажмите, чтобы добавить описание" },
            color = theme.textPrimary,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ProfilePhotosCard(
    avatarUrl: String,
    onPick: () -> Unit
) {
    val theme = ThemeManager.currentTheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.panel)
            .border(1.dp, theme.accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Мои фото",
            color = theme.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.raised)
                    .clickable { onPick() },
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = theme.accentLight,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.raised)
                    .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .clickable { onPick() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = theme.accentLight
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Фото", color = theme.textSecondary, fontSize = 11.sp)
                }
            }
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.raised.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text("Скоро", color = theme.textSecondary, fontSize = 11.sp)
            }
        }
    }
}