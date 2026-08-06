package com.jcu.vocabuddy.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "vocabuddy_preferences")

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAutoplayAudio(enabled: Boolean)
    suspend fun setSoundEffectsEnabled(enabled: Boolean)
    suspend fun setSessionSize(size: Int)
    suspend fun clearAll()
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTOPLAY_AUDIO = booleanPreferencesKey("autoplay_audio")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val SESSION_SIZE = intPreferencesKey("session_size")
    }

    override val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            autoplayAudio = prefs[Keys.AUTOPLAY_AUDIO] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            sessionSize = prefs[Keys.SESSION_SIZE] ?: 10
        )
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setAutoplayAudio(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTOPLAY_AUDIO] = enabled }
    }

    override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_EFFECTS_ENABLED] = enabled }
    }

    override suspend fun setSessionSize(size: Int) {
        context.dataStore.edit { it[Keys.SESSION_SIZE] = size }
    }

    override suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
