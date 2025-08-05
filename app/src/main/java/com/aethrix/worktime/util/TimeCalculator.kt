package com.aethrix.worktime.util

import com.aethrix.worktime.model.Break
import com.aethrix.worktime.model.WorkShift
import com.aethrix.worktime.model.WorkStats
import java.time.LocalTime

object TimeCalculator {
    
    fun calculateWorkStats(shift: WorkShift, currentTime: LocalTime = LocalTime.now()): WorkStats {
        val totalWorkSeconds = shift.totalWorkMinutes * 60
        
        android.util.Log.d("WorkTime", "Calculating stats for shift ${shift.startTime}-${shift.endTime} at $currentTime")
        
        // Check if we're currently on a break
        val currentBreak = shift.breaks.find { breakItem ->
            !currentTime.isBefore(breakItem.startTime) && currentTime.isBefore(breakItem.endTime)
        }
        
        // Calculate worked seconds (excluding break time)
        val workedSeconds = calculateWorkedSeconds(shift, currentTime)
        
        // Calculate remaining seconds
        val remainingSeconds = (totalWorkSeconds - workedSeconds).coerceAtLeast(0)
        
        // Calculate percentage complete
        val percentageComplete = if (totalWorkSeconds > 0) {
            (workedSeconds.toDouble() / totalWorkSeconds) * 100.0
        } else 0.0
        
        // Calculate earnings using fractional minutes
        val hourlyWage = shift.hourlyWage
        val workedMinutes = workedSeconds / 60.0
        val totalWorkMinutes = totalWorkSeconds / 60.0
        val currentEarnings = (workedMinutes / 60.0) * hourlyWage
        val totalPotentialEarnings = (totalWorkMinutes / 60.0) * hourlyWage
        
        return WorkStats(
            totalWorkSeconds = totalWorkSeconds,
            workedSeconds = workedSeconds,
            remainingSeconds = remainingSeconds,
            percentageComplete = percentageComplete,
            currentEarnings = currentEarnings,
            totalPotentialEarnings = totalPotentialEarnings,
            isOnBreak = currentBreak != null,
            currentBreakName = currentBreak?.name
        )
    }
    
    private fun calculateWorkedSeconds(shift: WorkShift, currentTime: LocalTime): Int {
        // If current time is before shift start, no work done
        if (currentTime.isBefore(shift.startTime)) return 0
        
        // Calculate elapsed time since shift start in seconds
        val elapsedSeconds = java.time.Duration.between(shift.startTime, currentTime).seconds.toInt()
        
        // Don't count time beyond shift end
        val cappedElapsedSeconds = minOf(elapsedSeconds, 
            java.time.Duration.between(shift.startTime, shift.endTime).seconds.toInt())
        
        // Subtract break time that has already occurred
        val elapsedBreakSeconds = shift.breaks.sumOf { breakItem ->
            when {
                // Break hasn't started yet
                currentTime.isBefore(breakItem.startTime) -> 0
                // Currently on this break
                currentTime.isBefore(breakItem.endTime) -> {
                    java.time.Duration.between(breakItem.startTime, currentTime).seconds.toInt()
                }
                // Break is complete
                else -> breakItem.durationMinutes * 60
            }
        }
        
        return cappedElapsedSeconds - elapsedBreakSeconds
    }
    
    fun formatTime(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return "${hours}h ${minutes}m ${secs}s"
    }
    
    fun formatPercentage(percentage: Double): String {
        return "%.3f%%".format(percentage)
    }
    
    fun formatCurrency(amount: Double): String {
        return "$%.2f".format(amount)
    }
}