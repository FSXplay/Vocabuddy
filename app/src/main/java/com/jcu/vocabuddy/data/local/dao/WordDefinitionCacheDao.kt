package com.jcu.vocabuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jcu.vocabuddy.data.local.entity.WordDefinitionCacheEntity

@Dao
interface WordDefinitionCacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cache: WordDefinitionCacheEntity)

    @Query("SELECT * FROM word_definition_cache WHERE wordId = :wordId")
    suspend fun getForWord(wordId: Long): WordDefinitionCacheEntity?

    @Query("SELECT * FROM word_definition_cache WHERE wordId IN (:wordIds)")
    suspend fun getForWords(wordIds: List<Long>): List<WordDefinitionCacheEntity>
}
