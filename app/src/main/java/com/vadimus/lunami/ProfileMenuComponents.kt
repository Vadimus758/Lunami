package com.vadimus.lunami

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileMenuIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = VioletColor, modifier = Modifier.size(24.dp))
}

@Composable
fun ProfileMenuItem(
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Panel)
            .border(1.dp, Raised, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = Color.Gray, fontSize = 11.sp)
            }
        }
        Text("›", color = Lilac, fontSize = 22.sp)
    }
}

@Composable
fun InvisibleSwitchCard(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Panel)
            .border(1.dp, Raised, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Невидимка", color = Color.White, fontSize = 15.sp)
            Text("Скрыть статус «В сети»", color = Color.Gray, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = VioletColor,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Raised
            )
        )
    }
}

@Composable
fun EditProfileDialog(
    initialRealName: String,
    initialNickname: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var realName by remember { mutableStateOf(initialRealName) }
    var nickname by remember { mutableStateOf(initialNickname) }
    var bio by remember { mutableStateOf(initialBio) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VioletColor,
        unfocusedBorderColor = Raised,
        focusedLabelColor = VioletColor,
        unfocusedLabelColor = Color.Gray,
        cursorColor = VioletColor,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактировать профиль", color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = realName,
                    onValueChange = { realName = it },
                    label = { Text("Имя и Фамилия") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Никнейм") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("О себе") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = fieldColors
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nickname.isNotBlank()) {
                    onSave(realName.trim(), nickname.trim(), bio.trim())
                }
            }) { Text("Сохранить", color = VioletColor) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) }
        },
        containerColor = Panel
    )
}