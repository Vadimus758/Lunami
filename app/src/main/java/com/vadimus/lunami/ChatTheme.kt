package com.vadimus.lunami

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class ChatTheme(
    val id: String,
    val title: String,
    val background: Brush,
    val panel: Color,
    val bubbleMine: Color,
    val bubbleOther: Color,
    val bubbleMineText: Color,
    val bubbleOtherText: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentLight: Color
)

object ChatThemeManager {
    val presets: List<ChatTheme> = listOf(
        ChatTheme(
            id = "midnight",
            title = "Полночь",
            background = Brush.verticalGradient(listOf(Color(0xFF0B0B12), Color(0xFF14141F))),
            panel = Color(0xFF1A1A26),
            bubbleMine = Color(0xFF4F46E5),
            bubbleOther = Color(0xFF262636),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFF5F5FF),
            border = Color(0xFF3A3A55),
            textPrimary = Color(0xFFF5F5FF),
            textSecondary = Color(0xFF9E9EB8),
            accent = Color(0xFF818CF8),
            accentLight = Color(0xFFA5B4FC)
        ),
        ChatTheme(
            id = "violet_night",
            title = "Фиолетовая ночь",
            background = Brush.verticalGradient(listOf(Color(0xFF120A24), Color(0xFF07030F))),
            panel = Color(0xFF1C1035),
            bubbleMine = Color(0xFF7C3AED),
            bubbleOther = Color(0xFF2A1A4A),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFF5F1FF),
            border = Color(0xFF5B21B6),
            textPrimary = Color(0xFFF5F1FF),
            textSecondary = Color(0xFFB8A8E0),
            accent = Color(0xFFC9A6FF),
            accentLight = Color(0xFFE0CCFF)
        ),
        ChatTheme(
            id = "ocean",
            title = "Океан",
            background = Brush.verticalGradient(listOf(Color(0xFF03121F), Color(0xFF062033))),
            panel = Color(0xFF0B2A40),
            bubbleMine = Color(0xFF0284C7),
            bubbleOther = Color(0xFF123A55),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFE0F2FE),
            border = Color(0xFF0369A1),
            textPrimary = Color(0xFFE0F2FE),
            textSecondary = Color(0xFF7FB8D9),
            accent = Color(0xFF38BDF8),
            accentLight = Color(0xFF7DD3FC)
        ),
        ChatTheme(
            id = "forest",
            title = "Лес",
            background = Brush.verticalGradient(listOf(Color(0xFF06140C), Color(0xFF0A2114))),
            panel = Color(0xFF0F2C1B),
            bubbleMine = Color(0xFF16A34A),
            bubbleOther = Color(0xFF1B3D2A),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFE8F5EC),
            border = Color(0xFF166534),
            textPrimary = Color(0xFFE8F5EC),
            textSecondary = Color(0xFF8CB89D),
            accent = Color(0xFF4ADE80),
            accentLight = Color(0xFF86EFAC)
        ),
        ChatTheme(
            id = "sunset",
            title = "Закат",
            background = Brush.verticalGradient(listOf(Color(0xFF1A0B14), Color(0xFF2A1220))),
            panel = Color(0xFF3A1A2A),
            bubbleMine = Color(0xFFF97316),
            bubbleOther = Color(0xFF4A2235),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFFFF1E6),
            border = Color(0xFFC2410C),
            textPrimary = Color(0xFFFFF1E6),
            textSecondary = Color(0xFFD9A88C),
            accent = Color(0xFFFB923C),
            accentLight = Color(0xFFFDBA74)
        ),
        ChatTheme(
            id = "rose",
            title = "Роза",
            background = Brush.verticalGradient(listOf(Color(0xFF1A0A12), Color(0xFF2A0F1C))),
            panel = Color(0xFF3A1528),
            bubbleMine = Color(0xFFEC4899),
            bubbleOther = Color(0xFF4A1C35),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFFFEAF4),
            border = Color(0xFFBE185D),
            textPrimary = Color(0xFFFFEAF4),
            textSecondary = Color(0xFFD9A0BC),
            accent = Color(0xFFF472B6),
            accentLight = Color(0xFFF9A8D4)
        ),
        ChatTheme(
            id = "amber",
            title = "Янтарь",
            background = Brush.verticalGradient(listOf(Color(0xFF1A1206), Color(0xFF2A1E0A))),
            panel = Color(0xFF3A2A10),
            bubbleMine = Color(0xFFF59E0B),
            bubbleOther = Color(0xFF4A3618),
            bubbleMineText = Color(0xFF1A1206),
            bubbleOtherText = Color(0xFFFFF8E1),
            border = Color(0xFFB45309),
            textPrimary = Color(0xFFFFF8E1),
            textSecondary = Color(0xFFD9B87C),
            accent = Color(0xFFFBBF24),
            accentLight = Color(0xFFFDE047)
        ),
        ChatTheme(
            id = "graphite",
            title = "Графит",
            background = Brush.verticalGradient(listOf(Color(0xFF0A0A0A), Color(0xFF151515))),
            panel = Color(0xFF1F1F1F),
            bubbleMine = Color(0xFF525252),
            bubbleOther = Color(0xFF2A2A2A),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFE5E5E5),
            border = Color(0xFF404040),
            textPrimary = Color(0xFFE5E5E5),
            textSecondary = Color(0xFF9E9E9E),
            accent = Color(0xFFA3A3A3),
            accentLight = Color(0xFFD4D4D4)
        ),
        ChatTheme(
            id = "ember",
            title = "Уголь",
            background = Brush.verticalGradient(listOf(Color(0xFF1A0808), Color(0xFF2A0F0F))),
            panel = Color(0xFF3A1515),
            bubbleMine = Color(0xFFDC2626),
            bubbleOther = Color(0xFF4A1C1C),
            bubbleMineText = Color.White,
            bubbleOtherText = Color(0xFFFEE2E2),
            border = Color(0xFF991B1B),
            textPrimary = Color(0xFFFEE2E2),
            textSecondary = Color(0xFFD9A0A0),
            accent = Color(0xFFF87171),
            accentLight = Color(0xFFFCA5A5)
        ),
        ChatTheme(
            id = "mono",
            title = "Моно",
            background = Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF0A0A0A))),
            panel = Color(0xFF111111),
            bubbleMine = Color(0xFFE5E5E5),
            bubbleOther = Color(0xFF262626),
            bubbleMineText = Color(0xFF111111),
            bubbleOtherText = Color(0xFFF5F5F5),
            border = Color(0xFF3A3A3A),
            textPrimary = Color(0xFFF5F5F5),
            textSecondary = Color(0xFF9E9E9E),
            accent = Color(0xFFD4D4D4),
            accentLight = Color(0xFFFFFFFF)
        )
    )

    fun get(id: String?): ChatTheme = presets.firstOrNull { it.id == id } ?: presets.first()
}