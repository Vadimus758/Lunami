package com.vadimus.lunami

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun AppDrawerContent(
    myPublicId: String,
    myNickname: String,
    myRealName: String,
    myAvatarUrl: String,
    currentTab: String,
    totalUnread: Int,
    onItemClick: (String) -> Unit,
    onInvite: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(60.dp).clip(CircleShape).background(Raised),
                contentAlignment = Alignment.Center
            ) {
                if (myAvatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = myAvatarUrl,
                        contentDescription = "Аватар",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, null, tint = Lilac, modifier = Modifier.size(40.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(myRealName.ifBlank { "Пользователь" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(myNickname, color = Lilac, fontSize = 14.sp)
                Text(
                    text = "ID: $myPublicId",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Lunveil ID", myPublicId))
                        Toast.makeText(context, "ID скопирован", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        HorizontalDivider(color = Raised)

        SectionTitle("Основное")
        DrawerMenuItem("Чаты", Icons.Default.Email, currentTab == "chats", { onItemClick("chats") }, badge = totalUnread)
        DrawerMenuItem("Поиск", Icons.Default.Search, currentTab == "search", { onItemClick("search") })
        DrawerMenuItem("Активность", Icons.Default.Notifications, currentTab == "activity", { onItemClick("activity") })

        SectionTitle("Сообщество")
        DrawerMenuItem("Группы", Icons.Default.Home, false, { }, subtitle = "скоро", enabled = false)
        DrawerMenuItem("Каналы", Icons.Default.Star, false, { }, subtitle = "скоро", enabled = false)

        SectionTitle("Система")
        DrawerMenuItem("Настройки", Icons.Default.Settings, currentTab == "settings", { onItemClick("settings") })
        DrawerMenuItem("Помощь", Icons.Default.Info, false, { }, enabled = false)

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onInvite,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = VioletColor)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Пригласить друзей")
        }

        Text("Lunveil 1.0", color = Color.DarkGray, fontSize = 12.sp, modifier = Modifier.padding(20.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 24.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
fun DrawerMenuItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    badge: Int = 0,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    NavigationDrawerItem(
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = if (enabled) Color.White else Color.Gray,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
                if (subtitle != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(subtitle, color = Color.DarkGray, fontSize = 11.sp)
                }
            }
        },
        icon = { Icon(icon, contentDescription = null, tint = if (enabled) Lilac else Color.Gray) },
        selected = selected,
        onClick = if (enabled) onClick else { {} },
        badge = if (badge > 0) {
            {
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(VioletColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badge > 99) "99+" else badge.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else null,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Raised,
            selectedIconColor = VioletColor,
            selectedTextColor = Color.White,
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}