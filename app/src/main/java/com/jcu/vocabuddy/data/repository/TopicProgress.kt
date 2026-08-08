package com.jcu.vocabuddy.data.repository

data class TopicProgress(
    val topicId: Long,
    val name: String,
    val description: String,
    val learnedCount: Int,
    val totalCount: Int,
    val savedCount: Int = 0
)
