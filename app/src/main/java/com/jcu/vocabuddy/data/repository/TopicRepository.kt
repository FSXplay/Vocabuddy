package com.jcu.vocabuddy.data.repository

import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface TopicRepository {
    fun observeTopics(): Flow<List<TopicEntity>>
    suspend fun getTopic(topicId: Long): TopicEntity?
    suspend fun createTopic(name: String, description: String): Long
}

@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    override fun observeTopics(): Flow<List<TopicEntity>> = topicDao.observeTopics()

    override suspend fun getTopic(topicId: Long): TopicEntity? = topicDao.getTopicById(topicId)

    override suspend fun createTopic(name: String, description: String): Long {
        val slug = name.lowercase().trim().replace(Regex("[^a-z0-9]+"), "_")
        val topic = TopicEntity(
            slug = slug,
            name = name,
            description = description,
            iconKey = "school"
        )
        return topicDao.insertAll(listOf(topic)).first()
    }
}
