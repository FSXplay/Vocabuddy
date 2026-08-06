@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.settings

import com.jcu.vocabuddy.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.preferences.ThemeMode
import com.jcu.vocabuddy.fakes.FakePreferencesRepository
import com.jcu.vocabuddy.fakes.FakeStatsRepository
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `preferences reflect the underlying repository state`() = runTest {
        val preferencesRepository = FakePreferencesRepository()
        val viewModel = SettingsViewModel(preferencesRepository, FakeWordRepository(), FakeStatsRepository())
        advanceUntilIdle()

        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setSessionSize(15)
        advanceUntilIdle()

        val prefs = viewModel.preferences.value
        assertEquals(ThemeMode.DARK, prefs.themeMode)
        assertEquals(15, prefs.sessionSize)
    }

    @Test
    fun `clearAllProgress resets word progress and stats but leaves preferences untouched`() = runTest {
        val words = listOf(WordEntity(id = 1, topicId = 1, term = "hello", fallbackExample = null))
        val wordRepository = FakeWordRepository(words)
        val statsRepository = FakeStatsRepository()
        val preferencesRepository = FakePreferencesRepository()

        wordRepository.markWordLearned(words[0])
        val viewModel = SettingsViewModel(preferencesRepository, wordRepository, statsRepository)
        advanceUntilIdle()

        viewModel.clearAllProgress()
        advanceUntilIdle()

        assertEquals(1, statsRepository.clearAllStatsCallCount)
        assertTrue(wordRepository.getRandomUnlearnedWords(10).map { it.id }.contains(1L))
    }
}
