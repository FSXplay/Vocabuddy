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
        assertTrue(!state.isQueueEmpty)
    }

    @Test
    fun `onGotIt marks the current word learned and advances the queue`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        viewModel.onGotIt()
        advanceUntilIdle()

        assertEquals(listOf(1L), repository.markedLearned)
        assertEquals(words[1], viewModel.uiState.value.currentWord)
        assertEquals(1, viewModel.uiState.value.learnedCount)
    }

    @Test
    fun `onStillLearning does not mark the word learned but advances the queue`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        viewModel.onStillLearning()
        advanceUntilIdle()

        assertEquals(listOf(1L), repository.markedStillLearning)
        assertTrue(repository.markedLearned.isEmpty())
        assertEquals(words[1], viewModel.uiState.value.currentWord)
    }

    @Test
    fun `queue refills once every word has been swiped away`() = runTest {
        val repository = FakeWordRepository(words)
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        repeat(3) {
            viewModel.onGotIt()
            advanceUntilIdle()
        }

        assertTrue(viewModel.uiState.value.isQueueEmpty)
        assertEquals(3, viewModel.uiState.value.learnedCount)
    }

    @Test
    fun `empty word pool surfaces the empty state`() = runTest {
        val repository = FakeWordRepository(emptyList())
        val viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isQueueEmpty)
        assertTrue(!viewModel.uiState.value.isLoading)
    }
}
