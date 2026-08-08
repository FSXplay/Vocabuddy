package com.jcu.vocabuddy.fakes

import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.data.remote.NetworkResult
import com.jcu.vocabuddy.data.repository.TopicProgress
import com.jcu.vocabuddy.data.repository.WordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeWordRepository(
    initialWords: List<WordEntity> = emptyList()
) : WordRepository {
    private val words = initialWords.toMutableList()
    private val learned = initialWords.associateTo(mutableMapOf()) { it.id to false }
    private val saved = initialWords.associateTo(mutableMapOf()) { it.id to false }

    val markedLearned = mutableListOf<Long>()
    val markedStillLearning = mutableListOf<Long>()
    val savedToLearn = mutableListOf<Long>()
    var definitionResult: NetworkResult<WordDefinitionCacheEntity> = NetworkResult.Error("not configured")
    var prefetchCallCount = 0
        private set

    private val learnedCountFlow = MutableStateFlow(learned.values.count { it })
    private val totalCountFlow = MutableStateFlow(words.size)
    private val topicsProgressFlow = MutableStateFlow<List<TopicProgress>>(emptyList())
    private var observedTopics: List<TopicEntity> = emptyList()

    override suspend fun getRandomUnlearnedWords(limit: Int): List<WordEntity> =
        words.filter { learned[it.id] != true && saved[it.id] != true }.take(limit)

    override suspend fun getRandomWords(limit: Int): List<WordEntity> = words.take(limit)

    override suspend fun getUnlearnedWordsForTopic(topicId: Long, limit: Int): List<WordEntity> =
        words.filter { it.topicId == topicId && learned[it.id] != true }.take(limit)

    override suspend fun getSavedWordsForTopic(topicId: Long, limit: Int): List<WordEntity> =
        words.filter { it.topicId == topicId && saved[it.id] == true && learned[it.id] != true }.take(limit)

    override fun observeLearnedCount(): Flow<Int> = learnedCountFlow

    override fun observeTotalCount(): Flow<Int> = totalCountFlow

    override fun observeLearnedCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override fun observeTotalCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override fun observeSavedCountForTopic(topicId: Long): Flow<Int> = flowOf(0)

    override fun observeProgressForTopics(topics: List<TopicEntity>): Flow<List<TopicProgress>> {
        observedTopics = topics
        emitTopicProgress()
        return topicsProgressFlow
    }

    private fun emitTopicProgress() {
        topicsProgressFlow.value = observedTopics.map { topic ->
            val topicWords = words.filter { it.topicId == topic.id }
            TopicProgress(
                topicId = topic.id,
                name = topic.name,
                description = topic.description,
                learnedCount = topicWords.count { learned[it.id] == true },
                totalCount = topicWords.size,
                savedCount = topicWords.count { saved[it.id] == true }
            )
        }
    }

    override suspend fun saveWordToLearn(word: WordEntity) {
        saved[word.id] = true
        learned[word.id] = false
        savedToLearn.add(word.id)
        learnedCountFlow.value = learned.values.count { it }
        emitTopicProgress()
    }

    override suspend fun markWordLearned(word: WordEntity) {
        learned[word.id] = true
        saved[word.id] = false
        markedLearned.add(word.id)
        learnedCountFlow.value = learned.values.count { it }
        emitTopicProgress()
    }

    override suspend fun markWordStillLearning(word: WordEntity) {
        markedStillLearning.add(word.id)
        learned[word.id] = false
        learnedCountFlow.value = learned.values.count { it }
        emitTopicProgress()
    }

    override suspend fun getDefinition(word: WordEntity): NetworkResult<WordDefinitionCacheEntity> = definitionResult

    override suspend fun prefetchDefinitions(words: List<WordEntity>) {
        prefetchCallCount++
    }

    override suspend fun resetAllProgress() {
        learned.keys.forEach { learned[it] = false }
        saved.keys.forEach { saved[it] = false }
        learnedCountFlow.value = 0
        emitTopicProgress()
    }
}
