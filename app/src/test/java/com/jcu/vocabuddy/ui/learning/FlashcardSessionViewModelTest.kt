@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.learning

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.jcu.vocabuddy.MainDispatcherRule
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.preferences.UserPreferences
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.fakes.FakePreferencesRepository
import com.jcu.vocabuddy.fakes.FakeStatsRepository
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Runs under Robolectric because [FlashcardSessionViewModel] reads its nav args via
 * `SavedStateHandle.toRoute()`, which internally builds a real `android.os.Bundle` —
 * unavailable on a plain JVM unit test without Robolectric's Android shadows.
 */
@RunWith(RobolectricTestRunner::class)
class FlashcardSessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val words = listOf(
        WordEntity(id = 1, topicId = 5, term = "hello", fallbackExample = "Hi there."),
        WordEntity(id = 2, topicId = 5, term = "world", fallbackExample = "Big world.")
    )

    private fun savedStateHandle(topicId: Long = 5L, topicName: String = "Travel") =
        SavedStateHandle(mapOf("topicId" to topicId, "topicName" to topicName))

    private suspend fun FakeWordRepository.saveAll() {
        words.forEach { saveWordToLearn(it) }
    }

    @Test
    fun `starts a session sized from preferences and preloads the first definition`() = runTest {
        val wordRepository = FakeWordRepository(words).apply {
            definitionResult = NetworkResult.Success(
                WordDefinitionCacheEntity(
                    wordId = 1, phonetic = "/h/", audioUrl = null,
                    partOfSpeech = "greeting", definition = "hi", example = null, fetchedAt = 0
                )
            )
        }
        wordRepository.saveAll()
        val preferencesRepository = FakePreferencesRepository(UserPreferences(sessionSize = 2))

        val viewModel = FlashcardSessionViewModel(
            savedStateHandle(), wordRepository, FakeStatsRepository(), preferencesRepository
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.cards.size)
        assertEquals("hi", state.currentDefinition?.definition)
        assertEquals("1 / 2", state.progressText)
    }

    @Test
    fun `completing every card records a session and marks it complete`() = runTest {
        val wordRepository = FakeWordRepository(words).apply {
            definitionResult = NetworkResult.Error("offline")
        }
        wordRepository.saveAll()
        val statsRepository = FakeStatsRepository()
        val preferencesRepository = FakePreferencesRepository(UserPreferences(sessionSize = 2))

        val viewModel = FlashcardSessionViewModel(
            savedStateHandle(), wordRepository, statsRepository, preferencesRepository
        )
        advanceUntilIdle()

        viewModel.onGotIt()
        advanceUntilIdle()
        viewModel.onStillLearning()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isSessionComplete)
        assertEquals(1, state.cardsCorrect)
        assertEquals(1, statsRepository.recordedSessions.size)
        assertEquals("Travel", statsRepository.recordedSessions.first().topicName)
        assertEquals(listOf(1L), wordRepository.markedLearned)
        assertEquals(listOf(2L), wordRepository.markedStillLearning)
    }

    @Test
    fun `a failed definition fetch surfaces an offline message instead of crashing`() = runTest {
        val wordRepository = FakeWordRepository(words).apply {
            definitionResult = NetworkResult.Error("No internet connection")
        }
        wordRepository.saveAll()
        val viewModel = FlashcardSessionViewModel(
            savedStateHandle(), wordRepository, FakeStatsRepository(), FakePreferencesRepository(UserPreferences(sessionSize = 2))
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.offlineMessage != null)
        assertNull(viewModel.uiState.value.currentDefinition)
    }
}
