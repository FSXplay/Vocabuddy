package com.jcu.vocabuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jcu.vocabuddy.data.local.entity.WordProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WordProgressDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(progress: List<WordProgressEntity>)

    @Update
    suspend fun update(progress: WordProgressEntity)

    @Query("SELECT * FROM word_progress WHERE wordId = :wordId")
    suspend fun getForWord(wordId: Long): WordProgressEntity?

    @Query("SELECT COUNT(*) FROM word_progress WHERE isLearned = 1")
    fun observeLearnedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM word_progress")
    fun observeTotalCount(): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM word_progress AS progress
        INNER JOIN words AS word ON word.id = progress.wordId
        WHERE word.topicId = :topicId AND progress.isLearned = 1
        """
    )
    fun observeLearnedCountForTopic(topicId: Long): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM word_progress AS progress
        INNER JOIN words AS word ON word.id = progress.wordId
        WHERE word.topicId = :topicId AND progress.savedToLearn = 1
        """
    )
    fun observeSavedCountForTopic(topicId: Long): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM word_progress AS progress
        INNER JOIN words AS word ON word.id = progress.wordId
        WHERE word.topicId = :topicId
        """
    )
    fun observeTotalCountForTopic(topicId: Long): Flow<Int>

    @Query("DELETE FROM word_progress")
    suspend fun clearAll()

    @Query(
        """
        UPDATE word_progress SET isLearned = 0, savedToLearn = 0, timesShown = 0, timesCorrect = 0, lastReviewedAt = NULL, nextReviewAt = NULL
        """
    )
    suspend fun resetAllProgress()
}
