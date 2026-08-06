package com.jcu.vocabuddy.data.repository

import com.jcu.vocabuddy.data.local.dao.DailyStatDao
import com.jcu.vocabuddy.data.local.dao.StudySessionDao
import com.jcu.vocabuddy.data.local.dao.WordProgressDao
import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.util.DateUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface StatsRepository {
    fun observeLearnedCount(): Flow<Int>
    fun observeTotalCount(): Flow<Int>
    fun observeRecentDailyStats(days: Int = 30): Flow<List<DailyStatEntity>>
    fun observeRecentSessions(limit: Int = 20): Flow<List<StudySessionEntity>>
    suspend fun recordSession(session: StudySessionEntity)
    suspend fun clearAllStats()
}

@Singleton
class StatsRepositoryImpl @Inject constructor(
    private val wordProgressDao: WordProgressDao,
    private val dailyStatDao: DailyStatDao,
    private val studySessionDao: StudySessionDao
) : StatsRepository {
    override fun observeLearnedCount(): Flow<Int> = wordProgressDao.observeLearnedCount()

    override fun observeTotalCount(): Flow<Int> = wordProgressDao.observeTotalCount()

    override fun observeRecentDailyStats(days: Int) = dailyStatDao.observeRecentDailyStats(days)

    override fun observeRecentSessions(limit: Int) = studySessionDao.observeRecentSessions(limit)

    override suspend fun recordSession(session: StudySessionEntity) {
        studySessionDao.insert(session)
        dailyStatDao.incrementSessions(DateUtils.today())
    }

    override suspend fun clearAllStats() {
        studySessionDao.clearAll()
        dailyStatDao.clearAll()
    }
}
