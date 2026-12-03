package com.kuputok.data.preferences.models

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColors: Boolean = true,
    val amoledTheme: Boolean = false,
    val accentColorName: String = "Purple",
    val accentColorValue: Long = 0xFF9C27B0,
    val iconPack: String = "Default",
    val transparencyLevel: Float = 1.0f,
    val oledBurnInProtection: Boolean = false,
    val uiScale: Float = 1.0f,
    val animationsEnabled: Boolean = true
) {
    companion object {
        data class AccentColor(val name: String, val value: Long)

        val ACCENT_COLORS = listOf(
            AccentColor("Purple", 0xFF9C27B0),
            AccentColor("Blue", 0xFF2196F3),
            AccentColor("Green", 0xFF4CAF50),
            AccentColor("Orange", 0xFFFF9800),
            AccentColor("Red", 0xFFF44336),
            AccentColor("Pink", 0xFFE91E63),
            AccentColor("Teal", 0xFF009688),
            AccentColor("Indigo", 0xFF3F51B5)
        )

        val ICON_PACKS = listOf("Default", "Rounded", "Sharp", "Outline")
    }
}