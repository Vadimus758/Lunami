package com.vadimus.lunami

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DesignPreviewScreen(onBack: () -> Unit) {
    BackHandler {
        onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LunveilColors.Void)
            .verticalScroll(rememberScrollState())
            .padding(LunveilDimens.ScreenPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "LUNVEIL",
                    color = LunveilColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
                Text(
                    "BLACK × VIOLET / NEON / QUIET UI",
                    color = LunveilColors.Lilac,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            }
            TextButton(onClick = onBack) {
                Text("Назад", color = LunveilColors.Cyan, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Палитра", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        PaletteRow()

        Spacer(Modifier.height(18.dp))
        Text("ID и типографика", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        PreviewCard {
            Text("Заголовок экрана", color = LunveilColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Обычный текст сообщения выглядит спокойно и читаемо.", color = LunveilColors.TextPrimary, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Text("5170-1614", color = LunveilColors.Cyan, fontSize = 20.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(18.dp))
        Text("Карточка диалога", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        PreviewCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(LunveilColors.Violet, LunveilColors.Cyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("L", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Lunami", color = LunveilColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("19:40", color = LunveilColors.TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Ты: проверил новый дизайн",
                            color = LunveilColors.TextSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier.size(20.dp).clip(CircleShape).background(LunveilColors.Violet),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("3", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Сообщения и статусы", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        IncomingBubble("Привет! Как тебе новая палитра?")
        Spacer(Modifier.height(8.dp))
        OutgoingBubble("Смотрится глубже и чище", "✓✓ прочитано")
        Spacer(Modifier.height(8.dp))
        OutgoingBubble("Ошибка отправки", "! повторить", isError = true)

        Spacer(Modifier.height(18.dp))
        Text("Поле ввода и кнопка +", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(LunveilDimens.ButtonRadius))
                    .background(LunveilColors.Panel).border(1.dp, LunveilColors.Raised, RoundedCornerShape(LunveilDimens.ButtonRadius))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("Сообщение...", color = LunveilColors.TextSecondary, fontSize = 14.sp)
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = LunveilColors.Violet),
                shape = RoundedCornerShape(LunveilDimens.ButtonRadius),
                modifier = Modifier.height(48.dp)
            ) {
                Text("+", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Нижняя навигация", color = LunveilColors.Lilac, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(LunveilColors.Panel).border(1.dp, LunveilColors.Raised, RoundedCornerShape(22.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavSample("Чаты", active = true)
            NavSample("Поиск", active = false)
            NavSample("+", active = false)
            NavSample("Активность", active = false)
            NavSample("Профиль", active = false)
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun PreviewCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LunveilColors.Panel),
        border = BorderStroke(1.dp, LunveilColors.Raised),
        shape = RoundedCornerShape(LunveilDimens.CardRadius)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun PaletteRow() {
    val items = listOf(
        "Void" to LunveilColors.Void,
        "Panel" to LunveilColors.Panel,
        "Raised" to LunveilColors.Raised,
        "Violet" to LunveilColors.Violet,
        "Lilac" to LunveilColors.Lilac,
        "Cyan" to LunveilColors.Cyan,
        "Online" to LunveilColors.Online,
        "Error" to LunveilColors.Error,
        "Warn" to LunveilColors.Warning
    )
    Column {
        items.chunked(5).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(8.dp))
                                .background(color).border(1.dp, LunveilColors.Raised, RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(name, color = LunveilColors.TextSecondary, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomingBubble(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp))
                .background(LunveilColors.Panel).border(1.dp, LunveilColors.Raised, RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(text, color = LunveilColors.TextPrimary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun OutgoingBubble(text: String, status: String, isError: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier.widthIn(max = 280.dp).clip(RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp))
                    .background(if (isError) LunveilColors.Error.copy(alpha = 0.22f) else LunveilColors.Violet.copy(alpha = 0.28f))
                    .border(1.dp, if (isError) LunveilColors.Error else LunveilColors.Violet, RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(text, color = LunveilColors.TextPrimary, fontSize = 14.sp)
            }
            Spacer(Modifier.height(3.dp))
            Text(status, color = if (isError) LunveilColors.Error else LunveilColors.Cyan, fontSize = 10.sp)
        }
    }
}

@Composable
private fun NavSample(label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            color = if (active) LunveilColors.Lilac else LunveilColors.TextSecondary,
            fontSize = if (label == "+") 22.sp else 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
        if (active) {
            Spacer(Modifier.height(3.dp))
            Box(modifier = Modifier.width(20.dp).height(2.dp).clip(CircleShape).background(LunveilColors.Violet))
        }
    }
}