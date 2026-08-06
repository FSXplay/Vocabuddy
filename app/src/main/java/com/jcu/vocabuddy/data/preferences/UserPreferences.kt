package com.jcu.vocabuddy.data.preferences

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoplayAudio: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val sessionSize: Int = 10
)
