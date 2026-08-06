package com.jcu.vocabuddy.ui.statistics

import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.repository.TopicProgress

data class StatisticsUiState(
    val learnedCount: Int = 0,
    val totalCount: Int = 0,
    val topicProgress: List<TopicProgress> = emptyList(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val recentSessions: List<StudySessionEntity> = emptyList(),
    val isLoading: Boolean = true
)
