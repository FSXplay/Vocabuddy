@file:OptIn(ExperimentalCoroutinesApi::class)

package com.jcu.vocabuddy.ui.statistics

import com.jcu.vocabuddy.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.jcu.vocabuddy.data.local.entity.DailyStatEntity
import com.jcu.vocabuddy.data.local.entity.StudySessionEntity
import com.jcu.vocabuddy.data.local.entity.TopicEntity
import com.jcu.vocabuddy.data.local.entity.WordEntity
import com.jcu.vocabuddy.fakes.FakeStatsRepository
import com.jcu.vocabuddy.fakes.FakeTopicRepository
import com.jcu.vocabuddy.fakes.FakeWordRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class StatisticsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `combines counts, topic progress, streak and sessions into one state`() = runTest {
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        val topics = listOf(TopicEntity(id = 1, slug = "travel", name = "Travel", description = "d", iconKey = "flight"))
        val words = listOf(WordEntity(id = 1, topicId = 1, term = "itinerary", fallbackExample = null))
        val session = StudySessionEntity(
            id = 1, topicId = 1, topicName = "Travel",
            startedAt = 0L, endedAt = 1L, cardsShown = 5, cardsCorrect = 4
        )

        val statsRepository = FakeStatsRepository(
            initialLearnedCount = 4,
            initialTotalCount = 10,
            initialDailyStats = listOf(DailyStatEntity(yesterday, 2, 1), DailyStatEntity(today, 2, 1)),
            initialSessions = listOf(session)
        )
        val wordRepository = FakeWordRepository(words).apply { saveWordToLearn(words[0]) }

        val viewModel = StatisticsViewModel(
            statsRepository,
            FakeTopicRepository(topics),
            wordRepository
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(4, state.learnedCount)
        assertEquals(10, state.totalCount)
        assertEquals(2, state.currentStreak)
        assertEquals(2, state.longestStreak)
        assertEquals(listOf(session), state.recentSessions)
        assertEquals(1, state.topicProgress.size)
        assertEquals(1, state.topicProgress.first().savedCount)
    }

    @Test
    fun `topics with no saved words are excluded from topic progress`() = runTest {
        val topics = listOf(TopicEntity(id = 1, slug = "travel", name = "Travel", description = "d", iconKey = "flight"))
        val words = listOf(WordEntity(id = 1, topicId = 1, term = "itinerary", fallbackExample = null))

        val viewModel = StatisticsViewModel(
            FakeStatsRepository(),
            FakeTopicRepository(topics),
            FakeWordRepository(words)
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.topicProgress.isEmpty())
    }
}
