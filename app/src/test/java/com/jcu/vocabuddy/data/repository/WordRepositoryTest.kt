package com.jcu.vocabuddy.data.repository

import com.jcu.vocabuddy.data.local.VocabuddyDatabase
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.data.remote.dto.DefinitionDto
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import com.jcu.vocabuddy.data.remote.dto.MeaningDto
import com.jcu.vocabuddy.data.repository.fakes.FakeDailyStatDao
import com.jcu.vocabuddy.data.repository.fakes.FakeDictionaryApiService
import com.jcu.vocabuddy.data.repository.fakes.FakeWordDao
import com.jcu.vocabuddy.data.repository.fakes.FakeWordDefinitionCacheDao
import com.jcu.vocabuddy.data.repository.fakes.FakeWordProgressDao
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WordRepositoryTest {

    private lateinit var words: MutableList<WordEntity>
    private lateinit var progress: MutableMap<Long, WordProgressEntity>
    private lateinit var progressDao: FakeWordProgressDao
    private lateinit var cacheDao: FakeWordDefinitionCacheDao
    private lateinit var apiService: FakeDictionaryApiService
    private lateinit var repository: WordRepository

    @Before
    fun setUp() {
        words = mutableListOf(
            WordEntity(id = 1, topicId = 1, term = "hello", fallbackExample = "Hello there."),
            WordEntity(id = 2, topicId = 1, term = "world", fallbackExample = "Around the world."),
            WordEntity(id = 3, topicId = 2, term = "cat", fallbackExample = "The cat sat.")
        )
        progress = mutableMapOf(
            1L to WordProgressEntity(wordId = 1),
            2L to WordProgressEntity(wordId = 2, isLearned = true),
            3L to WordProgressEntity(wordId = 3)
        )
        progressDao = FakeWordProgressDao(progress)
        cacheDao = FakeWordDefinitionCacheDao()
        apiService = FakeDictionaryApiService()

        repository = WordRepositoryImpl(
            database = mockk<VocabuddyDatabase>(relaxed = true),
            wordDao = FakeWordDao(words) { id -> progress[id]?.isLearned == true },
            wordProgressDao = progressDao,
            cacheDao = cacheDao,
            dailyStatDao = FakeDailyStatDao(),
            apiService = apiService
        )
    }

    @Test
    fun `getRandomUnlearnedWords excludes already-learned words`() = runTest {
        val result = repository.getRandomUnlearnedWords(10)

        assertEquals(setOf(1L, 3L), result.map { it.id }.toSet())
    }

    @Test
    fun `getUnlearnedWordsForTopic filters by both topic and learned state`() = runTest {
        val result = repository.getUnlearnedWordsForTopic(topicId = 1, limit = 10)

        assertEquals(listOf(1L), result.map { it.id })
    }

    @Test
    fun `getDefinition returns the cached entity without calling the API`() = runTest {
        val cached = WordDefinitionCacheEntity(
            wordId = 1, phonetic = "/h/", audioUrl = null,
            partOfSpeech = "x", definition = "cached def", example = "e", fetchedAt = 1L
        )
        cacheDao.upsert(cached)

        val result = repository.getDefinition(words[0])

        assertTrue(result is NetworkResult.Success)
        assertEquals(cached, (result as NetworkResult.Success).data)
        assertEquals(0, apiService.callCount)
    }

    @Test
    fun `getDefinition fetches from the API and caches the result on a cache miss`() = runTest {
        apiService.responses["hello"] = listOf(
            DictionaryEntryDto(
                word = "hello",
                meanings = listOf(MeaningDto(partOfSpeech = "greeting", definitions = listOf(DefinitionDto(definition = "hi"))))
            )
        )

        val result = repository.getDefinition(words[0])

        assertTrue(result is NetworkResult.Success)
        assertEquals("hi", (result as NetworkResult.Success).data.definition)
        assertEquals("hi", cacheDao.getForWord(1)?.definition)
    }

    @Test
    fun `getDefinition returns an error result when the network call fails`() = runTest {
        apiService.failures.add("hello")

        val result = repository.getDefinition(words[0])

        assertTrue(result is NetworkResult.Error)
        assertNull(cacheDao.getForWord(1))
    }

    @Test
    fun `prefetchDefinitions skips words that are already cached and fetches the rest`() = runTest {
        cacheDao.upsert(
            WordDefinitionCacheEntity(
                wordId = 1, phonetic = null, audioUrl = null,
                partOfSpeech = null, definition = "already cached", example = null, fetchedAt = 1L
            )
        )
        apiService.responses["world"] = listOf(
            DictionaryEntryDto(
                word = "world",
                meanings = listOf(MeaningDto(partOfSpeech = "noun", definitions = listOf(DefinitionDto(definition = "the earth"))))
            )
        )

        repository.prefetchDefinitions(listOf(words[0], words[1]))

        assertEquals("already cached", cacheDao.getForWord(1)?.definition)
        assertEquals("the earth", cacheDao.getForWord(2)?.definition)
        assertEquals(1, apiService.callCount)
    }

    @Test
    fun `markWordStillLearning bumps review metadata but does not mark the word learned`() = runTest {
        repository.markWordStillLearning(1)

        val updated = progressDao.getForWord(1)
        requireNotNull(updated)
        assertEquals(false, updated.isLearned)
        assertEquals(1, updated.timesShown)
    }

    @Test
    fun `resetAllProgress clears every learned flag`() = runTest {
        repository.resetAllProgress()

        assertTrue(progress.values.none { it.isLearned })
    }
}
