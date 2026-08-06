package com.jcu.vocabuddy.fakes

import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeStatsRepository(
    initialLearnedCount: Int = 0,
    initialTotalCount: Int = 0,
    initialDailyStats: List<DailyStatEntity> = emptyList(),
    initialSessions: List<StudySessionEntity> = emptyList()
) : StatsRepository {
    private val learnedCountFlow = MutableStateFlow(initialLearnedCount)
    private val totalCountFlow = MutableStateFlow(initialTotalCount)
    private val dailyStatsFlow = MutableStateFlow(initialDailyStats)
    private val sessionsFlow = MutableStateFlow(initialSessions)

    val recordedSessions = mutableListOf<StudySessionEntity>()
    var clearAllStatsCallCount = 0
        private set

    override fun observeLearnedCount(): Flow<Int> = learnedCountFlow

    override fun observeTotalCount(): Flow<Int> = totalCountFlow

    override fun observeRecentDailyStats(days: Int): Flow<List<DailyStatEntity>> = dailyStatsFlow

    override fun observeRecentSessions(limit: Int): Flow<List<StudySessionEntity>> = sessionsFlow

    override suspend fun recordSession(session: StudySessionEntity) {
        recordedSessions.add(session)
        sessionsFlow.value = listOf(session) + sessionsFlow.value
    }

    override suspend fun clearAllStats() {
        clearAllStatsCallCount++
    }
}
