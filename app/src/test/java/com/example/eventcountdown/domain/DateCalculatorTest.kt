package com.example.eventcountdown.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DateCalculatorTest {

    private val today = LocalDate.of(2026, 11, 29)

    @Test
    fun testSameDayIsToday() {
        val days = DateCalculator.calculateDaysRemaining(today, today)
        assertEquals(0L, days)
        assertEquals("今日", DateCalculator.formatDaysRemaining(days))
    }

    @Test
    fun testFutureDaysRemaining() {
        val tomorrow = today.plusDays(1)
        val twoDaysLater = today.plusDays(2)
        val eightyFourDaysLater = today.plusDays(84)

        assertEquals(1L, DateCalculator.calculateDaysRemaining(tomorrow, today))
        assertEquals("あと1日", DateCalculator.formatDaysRemaining(1L))

        assertEquals(2L, DateCalculator.calculateDaysRemaining(twoDaysLater, today))
        assertEquals("あと2日", DateCalculator.formatDaysRemaining(2L))

        assertEquals(84L, DateCalculator.calculateDaysRemaining(eightyFourDaysLater, today))
        assertEquals("あと84日", DateCalculator.formatDaysRemaining(84L))
    }

    @Test
    fun testUrgentThreshold() {
        // 0〜7日以内はUrgent（濃い赤）
        assertTrue(DateCalculator.isUrgent(0L))
        assertTrue(DateCalculator.isUrgent(1L))
        assertTrue(DateCalculator.isUrgent(2L))
        assertTrue(DateCalculator.isUrgent(7L))

        // 8日以上は通常テラコッタ
        assertFalse(DateCalculator.isUrgent(8L))
        assertFalse(DateCalculator.isUrgent(30L))
        assertFalse(DateCalculator.isUrgent(84L))
    }

    @Test
    fun testPastEventDetection() {
        val yesterday = today.minusDays(1)
        assertTrue(DateCalculator.isPast(yesterday, today))
        assertFalse(DateCalculator.isPast(today, today))
        assertFalse(DateCalculator.isPast(today.plusDays(1), today))
    }

    @Test
    fun testDateFormatting() {
        val testDate = LocalDate.of(2026, 12, 1) // 2026年12月1日は火曜日
        assertEquals("12月1日（火）", DateCalculator.formatForList(testDate))
        assertEquals("12月1日", DateCalculator.formatForWidget(testDate))
    }
}
