package com.jcu.vocabuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(topics: List<TopicEntity>): List<Long>

    @Query("SELECT * FROM topics ORDER BY name")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE slug = :slug")
    suspend fun getTopicBySlug(slug: String): TopicEntity?

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun countTopics(): Int
}
