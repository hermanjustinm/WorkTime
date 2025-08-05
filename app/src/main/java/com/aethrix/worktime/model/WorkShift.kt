package com.aethrix.worktime.model

import java.time.LocalTime

data class WorkShift(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val hourlyWage: Double,
    val breaks: List<Break> = emptyList()
) {
    val totalWorkMinutes: Int
        get() {
            val shiftMinutes = java.time.Duration.between(startTime, endTime).toMinutes().toInt()
            val breakMinutes = breaks.sumOf { it.durationMinutes }
            return shiftMinutes - breakMinutes
        }
    
    val totalBreakMinutes: Int
        get() = breaks.sumOf { it.durationMinutes }
}