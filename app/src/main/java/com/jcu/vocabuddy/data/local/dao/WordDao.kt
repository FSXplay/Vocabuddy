package com.jcu.vocabuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jcu.vocabuddy.data.local.entity.WordEntity

@Dao
interface WordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>): List<Long>

    @Query(
        """
        SELECT word.* FROM words AS word
        INNER JOIN word_progress AS progress ON word.id = progress.wordId
        WHERE (progress.isLearned = 0 OR progress.nextReviewAt <= :now) AND progress.savedToLearn = 0
        ORDER BY RANDOM()
        LIMIT :limit
        """
    )
    suspend fun getRandomUnlearnedWords(now: Long, limit: Int): List<WordEntity>

    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomWords(limit: Int): List<WordEntity>

    @Query(
        """
        SELECT word.* FROM words AS word
        INNER JOIN word_progress AS progress ON word.id = progress.wordId
        WHERE progress.savedToLearn = 1 AND (progress.isLearned = 0 OR progress.nextReviewAt <= :now) AND word.topicId = :topicId
        ORDER BY RANDOM()
        LIMIT :limit
        """
    )
    suspend fun getSavedWordsForTopic(topicId: Long, now: Long, limit: Int): List<WordEntity>

    @Query(
        """
        SELECT word.* FROM words AS word
        INNER JOIN word_progress AS progress ON word.id = progress.wordId
        WHERE (progress.isLearned = 0 OR progress.nextReviewAt <= :now) AND word.topicId = :topicId
        ORDER BY RANDOM()
        LIMIT :limit
        """
    )
    suspend fun getUnlearnedWordsForTopic(topicId: Long, now: Long, limit: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE topicId = :topicId")
    suspend fun getWordsForTopic(topicId: Long): List<WordEntity>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query("UPDATE words SET topicId = :topicId WHERE id = :wordId")
    suspend fun assignTopic(wordId: Long, topicId: Long)

    @Query("SELECT * FROM words WHERE LOWER(term) = LOWER(:term) LIMIT 1")
    suspend fun getWordByTerm(term: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWord(word: WordEntity): Long
}
