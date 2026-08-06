package com.jcu.vocabuddy.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyStatDao {
    @Query("SELECT * FROM daily_stats WHERE date = :date")
    suspend fun getForDate(date: String): DailyStatEntity?

    @Query(
        """
        INSERT INTO daily_stats (date, wordsLearnedCount, sessionsCount) VALUES (:date, 1, 0)
        ON CONFLICT(date) DO UPDATE SET wordsLearnedCount = wordsLearnedCount + 1
        """
    )
    suspend fun incrementWordsLearned(date: String)

    @Query(
        """
        INSERT INTO daily_stats (date, wordsLearnedCount, sessionsCount) VALUES (:date, 0, 1)
        ON CONFLICT(date) DO UPDATE SET sessionsCount = sessionsCount + 1
        """
    )
    suspend fun incrementSessions(date: String)

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT :days")
    fun observeRecentDailyStats(days: Int): Flow<List<DailyStatEntity>>

    @Query("SELECT * FROM daily_stats ORDER BY date DESC")
    suspend fun getAllDailyStats(): List<DailyStatEntity>

    @Query("DELETE FROM daily_stats")
    suspend fun clearAll()
}
