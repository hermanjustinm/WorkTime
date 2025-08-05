package com.aethrix.worktime.model

data class WorkStats(
    val totalWorkSeconds: Int,
    val workedSeconds: Int,
    val remainingSeconds: Int,
    val percentageComplete: Double,
    val currentEarnings: Double,
    val totalPotentialEarnings: Double,
    val isOnBreak: Boolean = false,
    val currentBreakName: String? = null
)