package com.vadimus.lunami

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BottomNavBar(
    currentTab: String,
    onTabClick: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        NavigationBar(
            containerColor = Panel.copy(alpha = 0.92f),
            tonalElevation = 8.dp,
            modifier = Modifier.clip(RoundedCornerShape(28.dp))
        ) {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Email, null) },
                label = { NavLabel("Чаты") },
                selected = currentTab == "chats",
                onClick = { onTabClick("chats") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = VioletColor)
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Search, null) },
                label = { NavLabel("Поиск") },
                selected = currentTab == "search",
                onClick = { onTabClick("search") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = VioletColor)
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(32.dp)) },
                label = { NavLabel("Создать") },
                selected = false,
                onClick = onCreateClick,
                colors = NavigationBarItemDefaults.colors(selectedIconColor = VioletColor)
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Notifications, null) },
                label = { NavLabel("Активность") },
                selected = currentTab == "activity",
                onClick = { onTabClick("activity") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = VioletColor)
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.AccountCircle, null) },
                label = { NavLabel("Профиль") },
                selected = currentTab == "profile",
                onClick = { onTabClick("profile") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = VioletColor)
            )
        }
    }
}

@Composable
private fun NavLabel(text: String) {
    Text(
        text = text,
        fontSize = 9.sp,
        maxLines = 1,
        softWrap = false,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Center
    )
}