@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.learning

import com.jcu.vocabuddy.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.fakes.FakeTopicRepository
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TopicSelectViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val topics = listOf(
        TopicEntity(id = 1, slug = "travel", name = "Travel", description = "Getting around", iconKey = "flight"),
        TopicEntity(id = 2, slug = "food", name = "Food", description = "Cooking words", iconKey = "restaurant")
    )

    private val words = listOf(
        WordEntity(id = 1, topicId = 1, term = "itinerary", fallbackExample = null),
        WordEntity(id = 2, topicId = 1, term = "layover", fallbackExample = null),
        WordEntity(id = 3, topicId = 2, term = "simmer", fallbackExample = null)
    )

    @Test
    fun `loading state clears and only topics with saved words are shown`() = runTest {
        val topicRepository = FakeTopicRepository(topics)
        val wordRepository = FakeWordRepository(words)
        wordRepository.saveWordToLearn(words[0])

        val viewModel = TopicSelectViewModel(topicRepository, wordRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(!state.isLoading)
        assertEquals(listOf(1L), state.topics.map { it.topicId })
    }

    @Test
    fun `topics with no saved words are hidden`() = runTest {
        val topicRepository = FakeTopicRepository(topics)
        val wordRepository = FakeWordRepository(words)

        val viewModel = TopicSelectViewModel(topicRepository, wordRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(!state.isLoading)
        assertTrue(state.topics.isEmpty())
    }

    @Test
    fun `a topic appears once a word in it is saved`() = runTest {
        val topicRepository = FakeTopicRepository(topics)
        val wordRepository = FakeWordRepository(words)
        val viewModel = TopicSelectViewModel(topicRepository, wordRepository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.topics.isEmpty())

        wordRepository.saveWordToLearn(words[1])
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(1L), state.topics.map { it.topicId })
        assertEquals(1, state.topics.first().savedCount)
    }

    @Test
    fun `each topic shows the size of its flashcard set`() = runTest {
        val topicRepository = FakeTopicRepository(topics)
        val wordRepository = FakeWordRepository(words)
        wordRepository.saveWordToLearn(words[0])
        wordRepository.saveWordToLearn(words[1])
        wordRepository.saveWordToLearn(words[2])

        val viewModel = TopicSelectViewModel(topicRepository, wordRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.topics.size)
        assertEquals(2, state.topics.first { it.topicId == 1L }.savedCount)
        assertEquals(1, state.topics.first { it.topicId == 2L }.savedCount)
    }

    @Test
    fun `no topics yields an empty but not loading state`() = runTest {
        val viewModel = TopicSelectViewModel(FakeTopicRepository(emptyList()), FakeWordRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(!state.isLoading)
        assertTrue(state.topics.isEmpty())
    }
}
