package com.aethrix.worktime.model

import java.time.LocalTime

data class Break(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val name: String = "Break"
) {
    val durationMinutes: Int
        get() = java.time.Duration.between(startTime, endTime).toMinutes().toInt()
}