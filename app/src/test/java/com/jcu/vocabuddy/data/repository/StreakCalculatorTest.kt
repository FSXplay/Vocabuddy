package com.jcu.vocabuddy.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val today = LocalDate.of(2026, 8, 6)

    @Test
    fun `no active dates yields zero streak`() {
        val result = StreakCalculator.calculate(emptyList(), today)

        assertEquals(0, result.current)
        assertEquals(0, result.longest)
    }

    @Test
    fun `single day active today gives streak of one`() {
        val result = StreakCalculator.calculate(listOf("2026-08-06"), today)

        assertEquals(1, result.current)
        assertEquals(1, result.longest)
    }

    @Test
    fun `consecutive days ending today extend current streak`() {
        val dates = listOf("2026-08-04", "2026-08-05", "2026-08-06")

        val result = StreakCalculator.calculate(dates, today)

        assertEquals(3, result.current)
        assertEquals(3, result.longest)
    }

    @Test
    fun `last active date yesterday still counts as an active current streak`() {
        val dates = listOf("2026-08-04", "2026-08-05")

        val result = StreakCalculator.calculate(dates, today)

        assertEquals(2, result.current)
        assertEquals(2, result.longest)
    }

    @Test
    fun `gap before today resets current streak to zero but keeps longest`() {
        val dates = listOf("2026-08-01", "2026-08-02", "2026-08-03", "2026-08-04")

        val result = StreakCalculator.calculate(dates, today)

        assertEquals(0, result.current)
        assertEquals(4, result.longest)
    }

    @Test
    fun `longest streak can be earlier than the current streak`() {
        val dates = listOf(
            "2026-07-01", "2026-07-02", "2026-07-03", "2026-07-04", "2026-07-05",
            "2026-08-05", "2026-08-06"
        )

        val result = StreakCalculator.calculate(dates, today)

        assertEquals(2, result.current)
        assertEquals(5, result.longest)
    }

    @Test
    fun `duplicate dates are treated as a single active day`() {
        val dates = listOf("2026-08-06", "2026-08-06", "2026-08-05")

        val result = StreakCalculator.calculate(dates, today)

        assertEquals(2, result.current)
        assertEquals(2, result.longest)
    }
}
