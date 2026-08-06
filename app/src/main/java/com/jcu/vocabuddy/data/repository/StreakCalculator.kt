package com.jcu.vocabuddy.data.repository

import java.time.LocalDate

data class StreakResult(val current: Int, val longest: Int)

object StreakCalculator {
    fun calculate(activeDates: List<String>, today: LocalDate = LocalDate.now()): StreakResult {
        if (activeDates.isEmpty()) return StreakResult(current = 0, longest = 0)

        val sortedDates = activeDates.toSortedSet().map(LocalDate::parse)

        var longest = 1
        var runningStreak = 1
        for (i in 1 until sortedDates.size) {
            runningStreak = if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) runningStreak + 1 else 1
            longest = maxOf(longest, runningStreak)
        }

        val lastActiveDate = sortedDates.last()
        val current = when (lastActiveDate) {
            today, today.minusDays(1) -> runningStreak
            else -> 0
        }

        return StreakResult(current = current, longest = longest)
    }
}
