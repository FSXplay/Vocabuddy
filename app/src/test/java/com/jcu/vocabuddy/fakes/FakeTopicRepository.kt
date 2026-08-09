package com.jcu.vocabuddy.fakes

import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.repository.TopicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTopicRepository(
    initialTopics: List<TopicEntity> = emptyList()
) : TopicRepository {
    private val topicsFlow = MutableStateFlow(initialTopics)

    override fun observeTopics(): Flow<List<TopicEntity>> = topicsFlow

    override suspend fun getTopic(topicId: Long): TopicEntity? =
        topicsFlow.value.firstOrNull { it.id == topicId }

    override suspend fun createTopic(name: String, description: String): Long {
        val nextId = (topicsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1
        val slug = name.lowercase().trim().replace(Regex("[^a-z0-9]+"), "_")
        val topic = TopicEntity(
            id = nextId,
            slug = slug,
            name = name,
            description = description,
            iconKey = "school"
        )
        topicsFlow.value = topicsFlow.value + topic
        return nextId
    }
}
