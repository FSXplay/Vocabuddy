package com.jcu.vocabuddy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val topicId: Long,
    val topicName: String,
    val startedAt: Long,
    val endedAt: Long,
    val cardsShown: Int,
    val cardsCorrect: Int
)
