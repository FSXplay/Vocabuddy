package com.jcu.vocabuddy.fakes

import com.jcu.vocabuddy.data.preferences.PreferencesRepository
import com.jcu.vocabuddy.data.preferences.ThemeMode
import com.jcu.vocabuddy.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePreferencesRepository(
    initial: UserPreferences = UserPreferences()
) : PreferencesRepository {
    private val state = MutableStateFlow(initial)

    override val userPreferences: Flow<UserPreferences> = state

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = state.value.copy(themeMode = mode)
    }

    override suspend fun setAutoplayAudio(enabled: Boolean) {
        state.value = state.value.copy(autoplayAudio = enabled)
    }

    override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        state.value = state.value.copy(soundEffectsEnabled = enabled)
    }

    override suspend fun setSessionSize(size: Int) {
        state.value = state.value.copy(sessionSize = size)
    }

    override suspend fun clearAll() {
        state.value = UserPreferences()
    }
}
