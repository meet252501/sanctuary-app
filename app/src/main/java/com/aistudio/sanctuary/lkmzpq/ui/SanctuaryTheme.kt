package com.aistudio.sanctuary.lkmzpq.ui

import androidx.compose.ui.graphics.Color

enum class SanctuaryTheme(
    val displayName: String,
    val darkStartColor: Color, val darkEndColor: Color,
    val lightStartColor: Color, val lightEndColor: Color,
    val accentColorDark: Color, val accentColorLight: Color
) {
    CELESTIAL_DARK("Celestial", Color(0xFF0D1117), Color(0xFF161B22), Color(0xFFFDFCFB), Color(0xFFF3EDF7), Color(0xFFFCB973), Color(0xFFB57E3B)),
    ENCHANTED_FOREST("Forest", Color(0xFF05170E), Color(0xFF0C2B1C), Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFF81C784), Color(0xFF2E7D32)),
    DEEP_OCEAN("Ocean", Color(0xFF08101A), Color(0xFF0D1D30), Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color(0xFF64B5F6), Color(0xFF1565C0)),
    SUNSET_AURA("Sunset", Color(0xFF1A0A05), Color(0xFF33140A), Color(0xFFFFF3E0), Color(0xFFFFE0B2), Color(0xFFFFB74D), Color(0xFFE65100)),
    CHERRY_BLOSSOM("Blossom", Color(0xFF1F0B13), Color(0xFF3D1526), Color(0xFFFCE4EC), Color(0xFFF8BBD0), Color(0xFFF06292), Color(0xFFC2185B))
}
