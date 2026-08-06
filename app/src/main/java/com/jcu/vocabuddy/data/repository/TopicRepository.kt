package com.jcu.vocabuddy.data.repository

import com.jcu.vocabuddy.data.local.dao.TopicDao
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface TopicRepository {
    fun observeTopics(): Flow<List<TopicEntity>>
    suspend fun getTopic(topicId: Long): TopicEntity?
}

@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    override fun observeTopics(): Flow<List<TopicEntity>> = topicDao.observeTopics()

    override suspend fun getTopic(topicId: Long): TopicEntity? = topicDao.getTopicById(topicId)
}
