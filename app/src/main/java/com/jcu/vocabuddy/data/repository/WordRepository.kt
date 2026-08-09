package com.jcu.vocabuddy.data.repository

import androidx.room.withTransaction
import com.jcu.vocabuddy.data.local.VocabuddyDatabase
import com.jcu.vocabuddy.data.local.dao.DailyStatDao
import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.dao.WordDao
import com.jcu.vocabuddy.data.local.dao.WordDefinitionCacheDao
import com.jcu.vocabuddy.data.local.dao.WordProgressDao
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.remote.DictionaryApiService
import com.jcu.vocabuddy.data.remote.DictionaryDtoMapper
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.util.DateUtils
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import retrofit2.HttpException
import java.io.IOException
import com.jcu.vocabuddy.data.remote.dto.DictionaryEntryDto
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import javax.inject.Inject
import javax.inject.Singleton

private const val DORMANT_INTERVAL_MS = 30L * 24 * 60 * 60 * 1000

interface WordRepository {
    suspend fun getRandomUnlearnedWords(limit: Int): List<WordEntity>
    suspend fun getRandomWords(limit: Int): List<WordEntity>
    suspend fun getUnlearnedWordsForTopic(topicId: Long, limit: Int): List<WordEntity>
    suspend fun getSavedWordsForTopic(topicId: Long, limit: Int): List<WordEntity>
    fun observeLearnedCount(): Flow<Int>
    fun observeTotalCount(): Flow<Int>
    fun observeLearnedCountForTopic(topicId: Long): Flow<Int>
    fun observeTotalCountForTopic(topicId: Long): Flow<Int>
    fun observeSavedCountForTopic(topicId: Long): Flow<Int>
    fun observeProgressForTopics(topics: List<TopicEntity>): Flow<List<TopicProgress>>
    suspend fun saveWordToLearn(word: WordEntity)
    suspend fun markWordLearned(word: WordEntity)
    suspend fun markWordStillLearning(word: WordEntity)
    suspend fun getDefinition(word: WordEntity): NetworkResult<WordDefinitionCacheEntity>
    suspend fun prefetchDefinitions(words: List<WordEntity>)
    suspend fun resetAllProgress()
    suspend fun getWordByTerm(term: String): WordEntity?
    suspend fun searchOnline(term: String): NetworkResult<List<DictionaryEntryDto>>
    suspend fun addCustomWordWithDefinition(term: String, topicId: Long, entries: List<DictionaryEntryDto>, saveToLearn: Boolean = true): WordEntity
}

@Singleton
class WordRepositoryImpl @Inject constructor(
    private val database: VocabuddyDatabase,
    private val wordDao: WordDao,
    private val topicDao: TopicDao,
    private val wordProgressDao: WordProgressDao,
    private val cacheDao: WordDefinitionCacheDao,
    private val dailyStatDao: DailyStatDao,
    private val apiService: DictionaryApiService
) : WordRepository {
    override suspend fun getRandomUnlearnedWords(limit: Int): List<WordEntity> =
        wordDao.getRandomUnlearnedWords(now = System.currentTimeMillis(), limit = limit)

    override suspend fun getRandomWords(limit: Int): List<WordEntity> =
        wordDao.getRandomWords(limit)

    override suspend fun getUnlearnedWordsForTopic(topicId: Long, limit: Int): List<WordEntity> =
        wordDao.getUnlearnedWordsForTopic(topicId, now = System.currentTimeMillis(), limit = limit)

    override suspend fun getSavedWordsForTopic(topicId: Long, limit: Int): List<WordEntity> =
        wordDao.getSavedWordsForTopic(topicId, now = System.currentTimeMillis(), limit = limit)

    override fun observeLearnedCount(): Flow<Int> = wordProgressDao.observeLearnedCount()

    override fun observeTotalCount(): Flow<Int> = wordProgressDao.observeTotalCount()

    override fun observeLearnedCountForTopic(topicId: Long): Flow<Int> =
        wordProgressDao.observeLearnedCountForTopic(topicId)

    override fun observeTotalCountForTopic(topicId: Long): Flow<Int> =
        wordProgressDao.observeTotalCountForTopic(topicId)

    override fun observeSavedCountForTopic(topicId: Long): Flow<Int> =
        wordProgressDao.observeSavedCountForTopic(topicId)

    /** Reactive learned/total/saved word counts per topic, used by the topic list and Statistics screen. */
    override fun observeProgressForTopics(topics: List<TopicEntity>): Flow<List<TopicProgress>> {
        if (topics.isEmpty()) return flowOf(emptyList())
        return combine(
            topics.map { topic ->
                combine(
                    observeLearnedCountForTopic(topic.id),
                    observeTotalCountForTopic(topic.id),
                    observeSavedCountForTopic(topic.id)
                ) { learned, total, saved ->
                    TopicProgress(
                        topicId = topic.id,
                        name = topic.name,
                        description = topic.description,
                        learnedCount = learned,
                        totalCount = total,
                        savedCount = saved
                    )
                }
            }
        ) { it.toList() }
    }

    /** Home right-swipe: the user is interested in this word, so it joins the flashcard review sets and leaves the home feed. */
    override suspend fun saveWordToLearn(word: WordEntity) {
        database.withTransaction {
            assignTopicIfUnassigned(word)
            val existing = wordProgressDao.getForWord(word.id) ?: return@withTransaction
            wordProgressDao.update(
                existing.copy(
                    savedToLearn = true,
                    isLearned = false,
                    timesShown = existing.timesShown + 1,
                    lastReviewedAt = System.currentTimeMillis(),
                    nextReviewAt = null
                )
            )
        }
    }

    /** Marks a word learned, schedules it to resurface in 30 days, and bumps today's daily aggregate atomically. */
    override suspend fun markWordLearned(word: WordEntity) {
        database.withTransaction {
            assignTopicIfUnassigned(word)
            val existing = wordProgressDao.getForWord(word.id) ?: return@withTransaction
            val now = System.currentTimeMillis()
            wordProgressDao.update(
                existing.copy(
                    isLearned = true,
                    savedToLearn = false,
                    timesShown = existing.timesShown + 1,
                    timesCorrect = existing.timesCorrect + 1,
                    lastReviewedAt = now,
                    nextReviewAt = now + DORMANT_INTERVAL_MS
                )
            )
            dailyStatDao.incrementWordsLearned(DateUtils.today())
        }
    }

    /** Word stays (or re-enters, if it had resurfaced from dormancy) the unlearned pool. */
    override suspend fun markWordStillLearning(word: WordEntity) {
        database.withTransaction {
            assignTopicIfUnassigned(word)
            val existing = wordProgressDao.getForWord(word.id) ?: return@withTransaction
            wordProgressDao.update(
                existing.copy(
                    isLearned = false,
                    timesShown = existing.timesShown + 1,
                    lastReviewedAt = System.currentTimeMillis(),
                    nextReviewAt = null
                )
            )
        }
    }

    /** Resolves a not-yet-assigned word's tag to a topic slug and assigns it, if a match exists. */
    private suspend fun assignTopicIfUnassigned(word: WordEntity) {
        if (word.topicId != null) return
        val topic = topicDao.getTopicBySlug(word.tag) ?: return
        wordDao.assignTopic(word.id, topic.id)
    }

    /** Cache-aside: returns the cached definition if present, otherwise fetches and stores it. */
    override suspend fun getDefinition(word: WordEntity): NetworkResult<WordDefinitionCacheEntity> {
        cacheDao.getForWord(word.id)?.let { return NetworkResult.Success(it) }

        return try {
            val response = apiService.getDefinition(word.term)
            val entity = DictionaryDtoMapper.toCacheEntity(word.id, response, System.currentTimeMillis())
                ?: return NetworkResult.Error("No definition found for \"${word.term}\"")
            cacheDao.upsert(entity)
            NetworkResult.Success(entity)
        } catch (e: IOException) {
            NetworkResult.Error(e.message ?: "No internet connection")
        } catch (e: HttpException) {
            NetworkResult.Error(e.message ?: "Server error")
        }
    }

    /** Fetches definitions for a batch of words in parallel, skipping already-cached ones. */
    override suspend fun prefetchDefinitions(words: List<WordEntity>) = coroutineScope {
        words.map { word -> async { getDefinition(word) } }.forEach { it.await() }
    }

    override suspend fun resetAllProgress() {
        wordProgressDao.resetAllProgress()
    }

    override suspend fun getWordByTerm(term: String): WordEntity? =
        wordDao.getWordByTerm(term)

    override suspend fun searchOnline(term: String): NetworkResult<List<DictionaryEntryDto>> {
        return try {
            val response = apiService.getDefinition(term)
            NetworkResult.Success(response)
        } catch (e: IOException) {
            NetworkResult.Error(e.message ?: "No internet connection")
        } catch (e: HttpException) {
            NetworkResult.Error(e.message ?: "Server error")
        }
    }

    override suspend fun addCustomWordWithDefinition(
        term: String,
        topicId: Long,
        entries: List<DictionaryEntryDto>,
        saveToLearn: Boolean
    ): WordEntity = database.withTransaction {
        val existing = wordDao.getWordByTerm(term)
        if (existing != null) {
            if (existing.topicId != topicId) {
                wordDao.assignTopic(existing.id, topicId)
            }
            val progress = wordProgressDao.getForWord(existing.id)
            if (progress != null) {
                wordProgressDao.update(
                    progress.copy(
                        savedToLearn = saveToLearn || progress.savedToLearn,
                        isLearned = if (saveToLearn) false else progress.isLearned
                    )
                )
            } else {
                wordProgressDao.insertAll(
                    listOf(
                        WordProgressEntity(
                            wordId = existing.id,
                            savedToLearn = saveToLearn
                        )
                    )
                )
            }
            return@withTransaction existing.copy(topicId = topicId)
        }

        val entry = entries.firstOrNull()
        val fallbackExample = entry?.meanings?.firstOrNull()?.definitions?.firstOrNull()?.example

        val topic = topicDao.getTopicById(topicId)
        val word = WordEntity(
            topicId = topicId,
            term = term.trim(),
            fallbackExample = fallbackExample,
            tag = topic?.slug ?: ""
        )
        val wordId = wordDao.insertWord(word)
        val finalWordId = if (wordId == -1L) {
            wordDao.getWordByTerm(term)?.id ?: throw IllegalStateException("Failed to insert word")
        } else {
            wordId
        }

        val progress = WordProgressEntity(
            wordId = finalWordId,
            savedToLearn = saveToLearn
        )
        wordProgressDao.insertAll(listOf(progress))

        val cacheEntity = DictionaryDtoMapper.toCacheEntity(finalWordId, entries, System.currentTimeMillis())
        if (cacheEntity != null) {
            cacheDao.upsert(cacheEntity)
        }

        word.copy(id = finalWordId)
    }
}
