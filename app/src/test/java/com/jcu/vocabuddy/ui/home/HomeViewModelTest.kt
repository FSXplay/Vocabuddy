@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.home

import com.jcu.vocabuddy.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val words = listOf(
        WordEntity(id = 1, topicId = 1, term = "hello", fallbackExample = null),
        WordEntity(id = 2, topicId = 1, term = "world", fallbackExample = null),
        WordEntity(id = 3, topicId = 1, term = "cat", fallbackExample = null)
    )

    @Test
    fun `initial state loads the unlearned word queue`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.queue.size)
        assertEquals(words[0], state.currentWord)
        assertTrue(!state.isLoading)
    }

    @Test
    fun `onSaveToLearn adds the current word to the flashcard sets and advances the queue`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        viewModel.onSaveToLearn()
        advanceUntilIdle()

        assertEquals(listOf(1L), repository.savedToLearn)
        assertEquals(words[1], viewModel.uiState.value.currentWord)
        assertEquals(0, viewModel.uiState.value.learnedCount)
    }

    @Test
    fun `onSkip advances the queue without marking the word`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        viewModel.onSkip()
        advanceUntilIdle()

        assertEquals(words[1], viewModel.uiState.value.currentWord)
        assertTrue(repository.savedToLearn.isEmpty())
        assertTrue(repository.markedLearned.isEmpty())
    }

    @Test
    fun `queue refills once every word has been swiped away`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        repeat(3) {
            viewModel.onSkip()
            advanceUntilIdle()
        }

        assertTrue(viewModel.uiState.value.queue.isNotEmpty())
        assertEquals(0, viewModel.uiState.value.learnedCount)
    }

    @Test
    fun `fallback shows a random word when every word is saved`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        repeat(3) {
            viewModel.onSaveToLearn()
            advanceUntilIdle()
        }

        assertEquals(3, viewModel.uiState.value.queue.size)
    }

    @Test
    fun `empty word pool leaves the queue empty without loading`() = runTest {
        val repository = FakeWordRepository(emptyList())
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.queue.isEmpty())
        assertTrue(!viewModel.uiState.value.isLoading)
    }
}
