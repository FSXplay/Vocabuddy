package com.jcu.vocabuddy.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "word_definition_cache",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WordDefinitionCacheEntity(
    @PrimaryKey
    val wordId: Long,
    val phonetic: String?,
    val audioUrl: String?,
    val partOfSpeech: String?,
    val definition: String?,
    val example: String?,
    val fetchedAt: Long
)
