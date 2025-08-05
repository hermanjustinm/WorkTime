package com.aethrix.worktime

import com.aethrix.worktime.model.Break
import com.aethrix.worktime.model.WorkShift
import com.aethrix.worktime.util.TimeCalculator
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalTime

class TimeCalculatorTest {

    @Test
    fun testBasicShiftCalculation() {
        // 9 AM to 5 PM shift at $15/hour
        val shift = WorkShift(
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(17, 0),
            hourlyWage = 15.0
        )
        
        // Test at noon (3 hours worked)
        val stats = TimeCalculator.calculateWorkStats(shift, LocalTime.of(12, 0))
        
        assertEquals(480, stats.totalWorkMinutes) // 8 hours * 60 minutes
        assertEquals(180, stats.workedMinutes) // 3 hours * 60 minutes
        assertEquals(300, stats.remainingMinutes) // 5 hours * 60 minutes
        assertEquals(37.5, stats.percentageComplete, 0.001) // 180/480 * 100
        assertEquals(45.0, stats.currentEarnings, 0.01) // 3 hours * $15
        assertFalse(stats.isOnBreak)
    }

    @Test
    fun testShiftWithBreak() {
        val lunchBreak = Break(
            startTime = LocalTime.of(12, 0),
            endTime = LocalTime.of(13, 0),
            name = "Lunch"
        )
        
        val shift = WorkShift(
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(17, 0),
            hourlyWage = 20.0,
            breaks = listOf(lunchBreak)
        )
        
        // Test at 2 PM (worked 9-12 and 1-2, so 4 hours total)
        val stats = TimeCalculator.calculateWorkStats(shift, LocalTime.of(14, 0))
        
        assertEquals(420, stats.totalWorkMinutes) // 8 hours - 1 hour break = 7 hours * 60
        assertEquals(240, stats.workedMinutes) // 4 hours * 60 minutes
        assertEquals(180, stats.remainingMinutes) // 3 hours * 60 minutes
        assertEquals(80.0, stats.currentEarnings, 0.01) // 4 hours * $20
        assertFalse(stats.isOnBreak)
    }

    @Test
    fun testCurrentlyOnBreak() {
        val lunchBreak = Break(
            startTime = LocalTime.of(12, 0),
            endTime = LocalTime.of(13, 0),
            name = "Lunch Break"
        )
        
        val shift = WorkShift(
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(17, 0),
            hourlyWage = 15.0,
            breaks = listOf(lunchBreak)
        )
        
        // Test at 12:30 (currently on lunch break)
        val stats = TimeCalculator.calculateWorkStats(shift, LocalTime.of(12, 30))
        
        assertEquals(180, stats.workedMinutes) // 3 hours worked before break
        assertTrue(stats.isOnBreak)
        assertEquals("Lunch Break", stats.currentBreakName)
    }

    @Test
    fun testFormatting() {
        assertEquals("2h 30m", TimeCalculator.formatTime(150))
        assertEquals("0h 45m", TimeCalculator.formatTime(45))
        assertEquals("45.123%", TimeCalculator.formatPercentage(45.123456))
        assertEquals("$67.89", TimeCalculator.formatCurrency(67.89123))
    }
}