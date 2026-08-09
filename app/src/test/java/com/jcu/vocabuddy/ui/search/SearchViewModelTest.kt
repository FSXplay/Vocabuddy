@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.search

import com.jcu.vocabuddy.MainDispatcherRule
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.fakes.FakeTopicRepository
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val topics = listOf(
        TopicEntity(id = 1, slug = "travel", name = "Travel", description = "Travel sets", iconKey = "flight"),
        TopicEntity(id = 2, slug = "food", name = "Food & Cooking", description = "Food sets", iconKey = "restaurant"),
        TopicEntity(id = 3, slug = "everyday", name = "Everyday Life", description = "Everyday sets", iconKey = "home")
    )

    @Test
    fun `initial state loads topics`() = runTest {
        val wordRepository = FakeWordRepository()
        val topicRepository = FakeTopicRepository(topics)
        val viewModel = SearchViewModel(wordRepository, topicRepository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.topics.size)
        assertNull(state.searchResults)
        assertTrue(!state.isLoading)
    }

    @Test
    fun `search empty query sets error`() = runTest {
        val wordRepository = FakeWordRepository()
        val topicRepository = FakeTopicRepository(topics)
        val viewModel = SearchViewModel(wordRepository, topicRepository)
        advanceUntilIdle()

        viewModel.onQueryChanged("   ")
        viewModel.searchWord()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Please enter a word to search", state.errorMessage)
        assertNull(state.searchResults)
    }

    @Test
    fun `search query returns definition and suggested topic`() = runTest {
        val wordRepository = FakeWordRepository()
        val topicRepository = FakeTopicRepository(topics)
        val viewModel = SearchViewModel(wordRepository, topicRepository)
        advanceUntilIdle()

        viewModel.onQueryChanged("passport")
        viewModel.searchWord()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.searchResults)
        assertEquals(1, state.searchResults?.size)
        assertEquals("passport", state.searchResults?.first()?.word)
        // suggested topic is travel (ID 1) since "passport" is in travel keywords
        assertEquals(1L, state.suggestedTopicId)
    }

    @Test
    fun `add word to topic calls repository`() = runTest {
        val wordRepository = FakeWordRepository()
        val topicRepository = FakeTopicRepository(topics)
        val viewModel = SearchViewModel(wordRepository, topicRepository)
        advanceUntilIdle()

        viewModel.onQueryChanged("soup")
        viewModel.searchWord()
        advanceUntilIdle()

        viewModel.addWordToTopic(2L) // Food & Cooking
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.successMessage != null && state.successMessage!!.contains("soup"))
        assertTrue(state.errorMessage == null)
    }

    @Test
    fun `create custom topic and add word works successfully`() = runTest {
        val wordRepository = FakeWordRepository()
        val topicRepository = FakeTopicRepository(topics)
        val viewModel = SearchViewModel(wordRepository, topicRepository)
        advanceUntilIdle()

        viewModel.onQueryChanged("banana")
        viewModel.searchWord()
        advanceUntilIdle()

        viewModel.createTopicAndAddWord("Fruits", "Fruit words")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.successMessage != null && state.successMessage!!.contains("Fruits"))
        val topicList = (topicRepository.observeTopics() as kotlinx.coroutines.flow.StateFlow).value
        assertEquals(4, topicList.size)
        assertEquals("Fruits", topicList.last().name)
    }
}
