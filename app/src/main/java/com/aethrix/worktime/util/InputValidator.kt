package com.aethrix.worktime.util

import java.time.LocalTime

object InputValidator {
    
    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )
    
    fun validateTime(hour: Int, minute: Int): ValidationResult {
        return when {
            hour < 0 || hour > 23 -> ValidationResult(false, "Hour must be between 0 and 23")
            minute < 0 || minute > 59 -> ValidationResult(false, "Minute must be between 0 and 59")
            else -> ValidationResult(true)
        }
    }
    
    fun validateShift(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int): ValidationResult {
        val startValidation = validateTime(startHour, startMinute)
        if (!startValidation.isValid) return startValidation
        
        val endValidation = validateTime(endHour, endMinute)
        if (!endValidation.isValid) return endValidation
        
        val startTime = LocalTime.of(startHour, startMinute)
        val endTime = LocalTime.of(endHour, endMinute)
        
        return when {
            !endTime.isAfter(startTime) -> ValidationResult(false, "End time must be after start time")
            else -> ValidationResult(true)
        }
    }
    
    fun validateHourlyWage(wage: Double): ValidationResult {
        return when {
            wage < 0 -> ValidationResult(false, "Hourly wage cannot be negative")
            wage > 1000 -> ValidationResult(false, "Hourly wage seems too high (max $1000)")
            else -> ValidationResult(true)
        }
    }
    
    fun validateBreak(
        name: String, 
        startHour: Int, 
        startMinute: Int, 
        endHour: Int, 
        endMinute: Int,
        shiftStartTime: LocalTime? = null,
        shiftEndTime: LocalTime? = null
    ): ValidationResult {
        if (name.isBlank()) {
            return ValidationResult(false, "Break name cannot be empty")
        }
        
        val timeValidation = validateShift(startHour, startMinute, endHour, endMinute)
        if (!timeValidation.isValid) return timeValidation
        
        // Validate break is within shift hours if provided
        if (shiftStartTime != null && shiftEndTime != null) {
            val breakStart = LocalTime.of(startHour, startMinute)
            val breakEnd = LocalTime.of(endHour, endMinute)
            
            when {
                breakStart.isBefore(shiftStartTime) -> 
                    return ValidationResult(false, "Break cannot start before shift begins")
                breakEnd.isAfter(shiftEndTime) -> 
                    return ValidationResult(false, "Break cannot end after shift ends")
            }
        }
        
        return ValidationResult(true)
    }
}