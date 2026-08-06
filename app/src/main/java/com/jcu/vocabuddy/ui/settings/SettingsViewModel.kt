package com.jcu.vocabuddy.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcu.vocabuddy.data.preferences.PreferencesRepository
import com.jcu.vocabuddy.data.preferences.ThemeMode
import com.jcu.vocabuddy.data.preferences.UserPreferences
import com.jcu.vocabuddy.data.repository.StatsRepository
import com.jcu.vocabuddy.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val wordRepository: WordRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAutoplayAudio(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoplayAudio(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEffectsEnabled(enabled) }
    }

    fun setSessionSize(size: Int) {
        viewModelScope.launch { preferencesRepository.setSessionSize(size) }
    }

    /** Resets learning progress and history but keeps the user's app preferences. */
    fun clearAllProgress() {
        viewModelScope.launch {
            wordRepository.resetAllProgress()
            statsRepository.clearAllStats()
        }
    }
}
