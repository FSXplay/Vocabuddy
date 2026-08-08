package com.jcu.vocabuddy.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "word_progress",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("isLearned")]
)
data class WordProgressEntity(
    @PrimaryKey
    val wordId: Long,
    val isLearned: Boolean = false,
    val savedToLearn: Boolean = false,
    val timesShown: Int = 0,
    val timesCorrect: Int = 0,
    val lastReviewedAt: Long? = null,
    val nextReviewAt: Long? = null
)
