package com.jcu.vocabuddy.data.repository

import androidx.room.withTransaction
import com.jcu.vocabuddy.data.local.VocabuddyDatabase
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.data.remote.dto.DefinitionDto
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import com.jcu.vocabuddy.data.remote.dto.MeaningDto
import com.jcu.vocabuddy.data.repository.fakes.FakeDailyStatDao
import com.jcu.vocabuddy.data.repository.fakes.FakeDictionaryApiService
import com.jcu.vocabuddy.data.repository.fakes.FakeTopicDao
import com.jcu.vocabuddy.data.repository.fakes.FakeWordDao
import com.jcu.vocabuddy.data.repository.fakes.FakeWordDefinitionCacheDao
import com.jcu.vocabuddy.data.repository.fakes.FakeWordProgressDao
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val ONE_DAY_MS = 24L * 60 * 60 * 1000

class WordRepositoryTest {

    private lateinit var words: MutableList<WordEntity>
    private lateinit var progress: MutableMap<Long, WordProgressEntity>
    private lateinit var progressDao: FakeWordProgressDao
    private lateinit var cacheDao: FakeWordDefinitionCacheDao
    private lateinit var apiService: FakeDictionaryApiService
    private lateinit var wordDao: FakeWordDao
    private lateinit var topicDao: FakeTopicDao
    private lateinit var repository: WordRepository

    @Before
    fun setUp() {
        // withTransaction is a real extension needing live transaction machinery; stub it to just
        // run the block, since the mocked VocabuddyDatabase has none.
        mockkStatic("androidx.room.RoomDatabaseKt")
        coEvery { any<VocabuddyDatabase>().withTransaction<Any?>(any()) } coAnswers {
            secondArg<suspend () -> Any?>().invoke()
        }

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
        wordDao = FakeWordDao(words, progress)
        topicDao = FakeTopicDao(
            mutableListOf(
                TopicEntity(id = 1, slug = "travel", name = "Travel", description = "", iconKey = "flight"),
                TopicEntity(id = 2, slug = "food", name = "Food", description = "", iconKey = "restaurant")
            )
        )

        repository = WordRepositoryImpl(
            database = mockk<VocabuddyDatabase>(relaxed = true),
            wordDao = wordDao,
            topicDao = topicDao,
            wordProgressDao = progressDao,
            cacheDao = cacheDao,
            dailyStatDao = FakeDailyStatDao(),
            apiService = apiService
        )
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.room.RoomDatabaseKt")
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
        repository.markWordStillLearning(words[0])

        val updated = progressDao.getForWord(1)
        requireNotNull(updated)
        assertEquals(false, updated.isLearned)
        assertEquals(1, updated.timesShown)
    }

    @Test
    fun `markWordLearned schedules the word to resurface in roughly 30 days`() = runTest {
        val before = System.currentTimeMillis()

        repository.markWordLearned(words[0])

        val updated = requireNotNull(progressDao.getForWord(1))
        val nextReviewAt = requireNotNull(updated.nextReviewAt)
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
        assertTrue(nextReviewAt >= before + thirtyDaysMs - ONE_DAY_MS)
        assertTrue(nextReviewAt <= before + thirtyDaysMs + ONE_DAY_MS)
    }

    @Test
    fun `saveWordToLearn marks the word saved, unlearned, and due immediately`() = runTest {
        repository.saveWordToLearn(words[0])

        val updated = requireNotNull(progressDao.getForWord(1))
        assertEquals(true, updated.savedToLearn)
        assertEquals(false, updated.isLearned)
        assertNull(updated.nextReviewAt)
    }

    @Test
    fun `markWordLearned clears the saved flag`() = runTest {
        repository.saveWordToLearn(words[0])
        repository.markWordLearned(words[0])

        val updated = requireNotNull(progressDao.getForWord(1))
        assertEquals(false, updated.savedToLearn)
        assertEquals(true, updated.isLearned)
    }

    @Test
    fun `getRandomUnlearnedWords excludes saved words`() = runTest {
        repository.saveWordToLearn(words[0])

        val result = repository.getRandomUnlearnedWords(10)

        assertEquals(setOf(3L), result.map { it.id }.toSet())
    }

    @Test
    fun `getRandomWords returns words regardless of state`() = runTest {
        val result = repository.getRandomWords(10)

        assertEquals(setOf(1L, 2L, 3L), result.map { it.id }.toSet())
    }

    @Test
    fun `getSavedWordsForTopic returns only saved words in the topic`() = runTest {
        repository.saveWordToLearn(words[0])

        val result = repository.getSavedWordsForTopic(topicId = 1, limit = 10)

        assertEquals(listOf(1L), result.map { it.id })
    }

    @Test
    fun `getSavedWordsForTopic excludes words saved in another topic`() = runTest {
        repository.saveWordToLearn(words[2])

        val result = repository.getSavedWordsForTopic(topicId = 1, limit = 10)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getSavedWordsForTopic excludes saved words that have been learned`() = runTest {
        repository.saveWordToLearn(words[0])
        repository.markWordLearned(words[0])

        val result = repository.getSavedWordsForTopic(topicId = 1, limit = 10)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getRandomUnlearnedWords excludes a dormant word whose review date is still in the future`() = runTest {
        progress[2L] = WordProgressEntity(
            wordId = 2, isLearned = true, nextReviewAt = System.currentTimeMillis() + ONE_DAY_MS
        )

        val result = repository.getRandomUnlearnedWords(10)

        assertTrue(result.none { it.id == 2L })
    }

    @Test
    fun `getRandomUnlearnedWords resurfaces a dormant word once its review date has passed`() = runTest {
        progress[2L] = WordProgressEntity(
            wordId = 2, isLearned = true, nextReviewAt = System.currentTimeMillis() - ONE_DAY_MS
        )

        val result = repository.getRandomUnlearnedWords(10)

        assertTrue(result.any { it.id == 2L })
    }

    @Test
    fun `getUnlearnedWordsForTopic resurfaces a due dormant word scoped to its topic`() = runTest {
        progress[2L] = WordProgressEntity(
            wordId = 2, isLearned = true, nextReviewAt = System.currentTimeMillis() - ONE_DAY_MS
        )

        val result = repository.getUnlearnedWordsForTopic(topicId = 1, limit = 10)

        assertTrue(result.any { it.id == 2L })
    }

    @Test
    fun `markWordStillLearning resets a dormant word back to actively-learning`() = runTest {
        progress[2L] = WordProgressEntity(
            wordId = 2,
            isLearned = true,
            nextReviewAt = System.currentTimeMillis() + ONE_DAY_MS,
            timesCorrect = 1
        )

        repository.markWordStillLearning(words[1])

        val updated = requireNotNull(progressDao.getForWord(2))
        assertEquals(false, updated.isLearned)
        assertNull(updated.nextReviewAt)
        assertEquals(1, updated.timesCorrect)
    }

    @Test
    fun `swiping an unassigned word assigns it to the topic matching its tag`() = runTest {
        val unassigned = WordEntity(id = 4, topicId = null, term = "stopover", fallbackExample = null, tag = "travel")
        words.add(unassigned)
        progress[4L] = WordProgressEntity(wordId = 4)

        repository.markWordStillLearning(unassigned)

        assertEquals(1L, words.first { it.id == 4L }.topicId)
    }

    @Test
    fun `swiping an already-assigned word does not change its topicId`() = runTest {
        repository.markWordStillLearning(words[0])

        assertEquals(1L, words.first { it.id == 1L }.topicId)
    }

    @Test
    fun `swiping a word whose tag matches no topic leaves it unassigned`() = runTest {
        val unassigned = WordEntity(id = 4, topicId = null, term = "mystery", fallbackExample = null, tag = "unknown")
        words.add(unassigned)
        progress[4L] = WordProgressEntity(wordId = 4)

        repository.markWordStillLearning(unassigned)

        assertNull(words.first { it.id == 4L }.topicId)
    }

    @Test
    fun `an unassigned word appears in getRandomUnlearnedWords`() = runTest {
        words.add(WordEntity(id = 4, topicId = null, term = "stopover", fallbackExample = null, tag = "travel"))
        progress[4L] = WordProgressEntity(wordId = 4)

        val result = repository.getRandomUnlearnedWords(10)

        assertTrue(result.map { it.id }.contains(4L))
    }

    @Test
    fun `an unassigned word does not appear in getUnlearnedWordsForTopic until assigned`() = runTest {
        words.add(WordEntity(id = 4, topicId = null, term = "stopover", fallbackExample = null, tag = "travel"))
        progress[4L] = WordProgressEntity(wordId = 4)

        assertTrue(repository.getUnlearnedWordsForTopic(topicId = 1, limit = 10).none { it.id == 4L })
    }

    @Test
    fun `resetAllProgress clears every learned flag`() = runTest {
        repository.resetAllProgress()

        assertTrue(progress.values.none { it.isLearned })
    }

    @Test
    fun `resetAllProgress also clears nextReviewAt`() = runTest {
        progress[2L] = WordProgressEntity(
            wordId = 2, isLearned = true, nextReviewAt = System.currentTimeMillis() + ONE_DAY_MS
        )

        repository.resetAllProgress()

        assertTrue(progress.values.all { it.nextReviewAt == null })
    }
}
