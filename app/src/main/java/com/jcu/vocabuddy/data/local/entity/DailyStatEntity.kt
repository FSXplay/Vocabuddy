package com.jcu.vocabuddy.data.local.entity

import androidx.room.Entity

@Entity(tableName = "daily_stats", primaryKeys = ["date"])
data class DailyStatEntity(
    val date: String,
    val wordsLearnedCount: Int = 0,
    val sessionsCount: Int = 0
)
