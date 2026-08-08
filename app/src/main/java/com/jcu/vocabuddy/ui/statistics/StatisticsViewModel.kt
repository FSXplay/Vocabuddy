package com.jcu.vocabuddy.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcu.vocabuddy.data.repository.StatsRepository
import com.jcu.vocabuddy.data.repository.StreakCalculator
import com.jcu.vocabuddy.data.repository.TopicRepository
import com.jcu.vocabuddy.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val DAILY_STATS_WINDOW_DAYS = 60
private const val RECENT_SESSIONS_LIMIT = 10

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    statsRepository: StatsRepository,
    topicRepository: TopicRepository,
    wordRepository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val topicProgressFlow = topicRepository.observeTopics()
                .flatMapLatest(wordRepository::observeProgressForTopics)

            combine(
                statsRepository.observeLearnedCount(),
                statsRepository.observeTotalCount(),
                topicProgressFlow,
                statsRepository.observeRecentDailyStats(DAILY_STATS_WINDOW_DAYS),
                statsRepository.observeRecentSessions(RECENT_SESSIONS_LIMIT)
            ) { learned, total, topics, dailyStats, sessions ->
                val streak = StreakCalculator.calculate(dailyStats.map { it.date })
                StatisticsUiState(
                    learnedCount = learned,
                    totalCount = total,
                    topicProgress = topics.filter { it.savedCount > 0 },
                    currentStreak = streak.current,
                    longestStreak = streak.longest,
                    recentSessions = sessions,
                    isLoading = false
                )
            }.collect { state -> _uiState.update { state } }
        }
    }
}
