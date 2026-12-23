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
    val all: List<ThemePreset> = listOf(
        ThemePreset(
            id = "violet",
            name = "Фиолетовая",
            gradient = listOf(Color(0xFF0B0618), Color(0xFF1A0E3A), Color(0xFF2A145C)),
            accent = Color(0xFF7C4DFF),
            accentLight = Color(0xFFB388FF),
            panel = Color(0xFF17102B),
            raised = Color(0xFF24183F)
        ),
        ThemePreset(
            id = "blue",
            name = "Синяя",
            gradient = listOf(Color(0xFF04101F), Color(0xFF0A2440), Color(0xFF103A66)),
            accent = Color(0xFF3D8BFF),
            accentLight = Color(0xFF8FC2FF),
            panel = Color(0xFF0D1B2E),
            raised = Color(0xFF162B47)
        ),
        ThemePreset(
            id = "red",
            name = "Красная",
            gradient = listOf(Color(0xFF180608), Color(0xFF360C12), Color(0xFF5A121C)),
            accent = Color(0xFFFF4D5E),
            accentLight = Color(0xFFFF9AA5),
            panel = Color(0xFF230C10),
            raised = Color(0xFF3A141A)
        ),
        ThemePreset(
            id = "green",
            name = "Зелёная",
            gradient = listOf(Color(0xFF04140D), Color(0xFF0A2A1B), Color(0xFF114530)),
            accent = Color(0xFF2ECC71),
            accentLight = Color(0xFF8FF0B8),
            panel = Color(0xFF0C2017),
            raised = Color(0xFF143326)
        ),
        ThemePreset(
            id = "yellow",
            name = "Жёлтая",
            gradient = listOf(Color(0xFF1A1404), Color(0xFF33280A), Color(0xFF4D3C10)),
            accent = Color(0xFFFFC107),
            accentLight = Color(0xFFFFE082),
            panel = Color(0xFF211A09),
            raised = Color(0xFF362B12)
        ),
        ThemePreset(
            id = "mono",
            name = "Чёрно-белая",
            gradient = listOf(Color(0xFF080808), Color(0xFF121212), Color(0xFF1C1C1C)),
            accent = Color(0xFFE0E0E0),
            accentLight = Color(0xFFFFFFFF),
            panel = Color(0xFF141414),
            raised = Color(0xFF222222)
        ),
        ThemePreset(
            id = "lunveil_void",
            name = "Lunveil Void",
            gradient = listOf(Color(0xFF090713), Color(0xFF130E23), Color(0xFF1D1533)),
            accent = Color(0xFF8945FF),
            accentLight = Color(0xFFB985FF),
            panel = Color(0xFF130E23),
            raised = Color(0xFF1D1533)
        ),
        ThemePreset(
            id = "lunveil_cyan",
            name = "Lunveil Cyan",
            gradient = listOf(Color(0xFF050B10), Color(0xFF0A1620), Color(0xFF102333)),
            accent = Color(0xFF46DCE6),
            accentLight = Color(0xFF9BF0F5),
            panel = Color(0xFF0C1620),
            raised = Color(0xFF152736)
        ),
        ThemePreset(
            id = "lunveil_lilac",
            name = "Lunveil Lilac",
            gradient = listOf(Color(0xFF0B0714), Color(0xFF1A1030), Color(0xFF2A184D)),
            accent = Color(0xFFB985FF),
            accentLight = Color(0xFFD8B8FF),
            panel = Color(0xFF17102B),
            raised = Color(0xFF261A42)
        ),
        ThemePreset(
            id = "lunveil_mono",
            name = "Lunveil Mono",
            gradient = listOf(Color(0xFF090713), Color(0xFF101018), Color(0xFF171722)),
            accent = Color(0xFF8945FF),
            accentLight = Color(0xFFB985FF),
            panel = Color(0xFF11111A),
            raised = Color(0xFF1D1D2B)
        )
    )

    fun findById(id: String?): ThemePreset? = all.firstOrNull { it.id == id }
}