package com.vadimus.lunami

import androidx.compose.ui.graphics.Color

data class ThemePreset(
    val id: String,
    val name: String,
    val gradient: List<Color>,
    val accent: Color,
    val accentLight: Color,
    val panel: Color,
    val raised: Color
)

object ThemePresets {
    val list = listOf(
        ThemePreset(
            id = "violet",
            name = "Фиолетовая",
            gradient = listOf(Color(0xFF090713), Color(0xFF130E23), Color(0xFF2A1B4D)),
            accent = Color(0xFF8945FF),
            accentLight = Color(0xFFB985FF),
            panel = Color(0xFF130E23),
            raised = Color(0xFF1D1533)
        ),
        ThemePreset(
            id = "blue",
            name = "Синяя",
            gradient = listOf(Color(0xFF050B1A), Color(0xFF0A1A33), Color(0xFF1B3A6B)),
            accent = Color(0xFF3B82F6),
            accentLight = Color(0xFF60A5FA),
            panel = Color(0xFF0D1B2E),
            raised = Color(0xFF132743)
        ),
        ThemePreset(
            id = "red",
            name = "Красная",
            gradient = listOf(Color(0xFF1A0505), Color(0xFF2A0A0A), Color(0xFF4A1010)),
            accent = Color(0xFFEF4444),
            accentLight = Color(0xFFF87171),
            panel = Color(0xFF1F0B0B),
            raised = Color(0xFF2E1111)
        ),
        ThemePreset(
            id = "green",
            name = "Зелёная",
            gradient = listOf(Color(0xFF051A0F), Color(0xFF0A2E1A), Color(0xFF145A32)),
            accent = Color(0xFF22C55E),
            accentLight = Color(0xFF4ADE80),
            panel = Color(0xFF0B1F12),
            raised = Color(0xFF12301C)
        ),
        ThemePreset(
            id = "yellow",
            name = "Жёлтая",
            gradient = listOf(Color(0xFF1A1A05), Color(0xFF2E2E0A), Color(0xFF5A5A14)),
            accent = Color(0xFFEAB308),
            accentLight = Color(0xFFFACC15),
            panel = Color(0xFF1F1F0B),
            raised = Color(0xFF2E2E11)
        ),
        ThemePreset(
            id = "mono",
            name = "Чёрно-белая",
            gradient = listOf(Color(0xFF0A0A0A), Color(0xFF1A1A1A), Color(0xFF2A2A2A)),
            accent = Color(0xFF9CA3AF),
            accentLight = Color(0xFFD1D5DB),
            panel = Color(0xFF141414),
            raised = Color(0xFF222222)
        )
    )

    fun byId(id: String): ThemePreset = list.firstOrNull { it.id == id } ?: list.first()
}