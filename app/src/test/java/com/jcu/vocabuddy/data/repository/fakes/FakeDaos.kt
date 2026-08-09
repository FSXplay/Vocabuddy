package com.jcu.vocabuddy.data.repository.fakes

import com.jcu.vocabuddy.data.local.dao.DailyStatDao
import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.dao.WordDao
import com.jcu.vocabuddy.data.local.dao.WordDefinitionCacheDao
import com.jcu.vocabuddy.data.local.dao.WordProgressDao
import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** In-memory [WordDao] double. [progress] mimics the join against word_progress the real query performs. */
class FakeWordDao(
    private val words: MutableList<WordEntity>,
    private val progress: Map<Long, WordProgressEntity>
) : WordDao {
    private var nextId = (words.maxOfOrNull { it.id } ?: 0) + 1

    override suspend fun insertAll(words: List<WordEntity>): List<Long> {
        val ids = mutableListOf<Long>()
        words.forEach { word ->
            val withId = word.copy(id = nextId++)
            this.words.add(withId)
            ids.add(withId.id)
        }
        return ids
    }

    private fun isDue(wordId: Long, now: Long): Boolean {
        val p = progress[wordId] ?: return true
        return !p.isLearned || (p.nextReviewAt != null && p.nextReviewAt <= now)
    }

    private fun isSaved(wordId: Long): Boolean = progress[wordId]?.savedToLearn == true

    override suspend fun getRandomUnlearnedWords(now: Long, limit: Int): List<WordEntity> =
        words.filter { isDue(it.id, now) && !isSaved(it.id) }.take(limit)

    override suspend fun getRandomWords(limit: Int): List<WordEntity> = words.take(limit)

    override suspend fun getUnlearnedWordsForTopic(topicId: Long, now: Long, limit: Int): List<WordEntity> =
        words.filter { it.topicId == topicId && isDue(it.id, now) }.take(limit)

    override suspend fun getSavedWordsForTopic(topicId: Long, now: Long, limit: Int): List<WordEntity> =
        words.filter { it.topicId == topicId && isSaved(it.id) && isDue(it.id, now) }.take(limit)

    override suspend fun getWordsForTopic(topicId: Long): List<WordEntity> =
        words.filter { it.topicId == topicId }

    override suspend fun countWords(): Int = words.size

    override suspend fun assignTopic(wordId: Long, topicId: Long) {
        val index = words.indexOfFirst { it.id == wordId }
        if (index != -1) words[index] = words[index].copy(topicId = topicId)
    }

    override suspend fun getWordByTerm(term: String): WordEntity? =
        words.find { it.term.equals(term, ignoreCase = true) }

    override suspend fun insertWord(word: WordEntity): Long {
        val existing = getWordByTerm(word.term)
        if (existing != null) return -1L
        val withId = word.copy(id = nextId++)
        words.add(withId)
        return withId.id
    }
}

class FakeTopicDao(
    private val topics: MutableList<TopicEntity> = mutableListOf()
) : TopicDao {
    override suspend fun insertAll(topics: List<TopicEntity>): List<Long> {
        this.topics.addAll(topics)
        return topics.map { it.id }
    }

    override fun observeTopics(): Flow<List<TopicEntity>> = flowOf(topics.sortedBy { it.name })

    override suspend fun getTopicById(topicId: Long): TopicEntity? = topics.find { it.id == topicId }

    override suspend fun getTopicBySlug(slug: String): TopicEntity? = topics.find { it.slug == slug }

    override suspend fun countTopics(): Int = topics.size
}

class FakeWordProgressDao(
    private val progress: MutableMap<Long, WordProgressEntity>
) : WordProgressDao {
    override suspend fun insertAll(progress: List<WordProgressEntity>) {
        progress.forEach { this.progress.putIfAbsent(it.wordId, it) }
    }

    override suspend fun update(progress: WordProgressEntity) {
        this.progress[progress.wordId] = progress
    }

    override suspend fun getForWord(wordId: Long): WordProgressEntity? = progress[wordId]

    override fun observeLearnedCount(): Flow<Int> = flowOf(progress.values.count { it.isLearned })

    override fun observeTotalCount(): Flow<Int> = flowOf(progress.size)

    override fun observeLearnedCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override fun observeTotalCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override fun observeSavedCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override suspend fun clearAll() {
        progress.clear()
    }

    override suspend fun resetAllProgress() {
        progress.replaceAll { _, value ->
            value.copy(isLearned = false, savedToLearn = false, timesShown = 0, timesCorrect = 0, lastReviewedAt = null, nextReviewAt = null)
        }
    }
}

class FakeWordDefinitionCacheDao(
    private val cache: MutableMap<Long, WordDefinitionCacheEntity> = mutableMapOf()
) : WordDefinitionCacheDao {
    override suspend fun upsert(cache: WordDefinitionCacheEntity) {
        this.cache[cache.wordId] = cache
    }

    override suspend fun getForWord(wordId: Long): WordDefinitionCacheEntity? = cache[wordId]

    override suspend fun getForWords(wordIds: List<Long>): List<WordDefinitionCacheEntity> =
        wordIds.mapNotNull { cache[it] }
}

class FakeDailyStatDao(
    private val stats: MutableMap<String, DailyStatEntity> = mutableMapOf()
) : DailyStatDao {
    override suspend fun getForDate(date: String): DailyStatEntity? = stats[date]

    override suspend fun incrementWordsLearned(date: String) {
        val existing = stats[date] ?: DailyStatEntity(date)
        stats[date] = existing.copy(wordsLearnedCount = existing.wordsLearnedCount + 1)
    }

    override suspend fun incrementSessions(date: String) {
        val existing = stats[date] ?: DailyStatEntity(date)
        stats[date] = existing.copy(sessionsCount = existing.sessionsCount + 1)
    }

    override fun observeRecentDailyStats(days: Int): Flow<List<DailyStatEntity>> =
        flowOf(stats.values.sortedByDescending { it.date }.take(days))

    override suspend fun getAllDailyStats(): List<DailyStatEntity> =
        stats.values.sortedByDescending { it.date }

    override suspend fun clearAll() {
        stats.clear()
    }
}
