package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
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
fun ProfileStatusPill(statusText: String, dotColor: Color) {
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
        Text(statusText, color = theme.textSecondary, fontSize = 12.sp)
    }
}

@Composable
fun ProfileIdCard(publicId: String, onClick: () -> Unit) {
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
        Text("Мой ID", color = theme.textSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(publicId, color = theme.accentLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProfileBioCard(bio: String, onClick: () -> Unit) {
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
        Text("О себе", color = theme.textSecondary, fontSize = 12.sp)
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
    photos: List<String>,
    isUploading: Boolean,
    onAddClick: () -> Unit,
    onPhotoClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit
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
        Text("Мои фото", color = theme.textSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            photos.forEach { url ->
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.raised)
                        .clickable { onPhotoClick(url) }
                ) {
                    AsyncImage(
                        model = url,
                        contentDescription = "Фото",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(86.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable { onRemoveClick(url) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Удалить",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.raised)
                    .border(1.dp, theme.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .clickable { onAddClick() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить фото",
                        tint = theme.accentLight
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isUploading) "..." else "Фото",
                        color = theme.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}