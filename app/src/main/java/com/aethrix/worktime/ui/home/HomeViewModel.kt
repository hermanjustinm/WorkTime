package com.aethrix.worktime.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aethrix.worktime.model.Break
import com.aethrix.worktime.model.WorkShift
import com.aethrix.worktime.model.WorkStats
import com.aethrix.worktime.util.TimeCalculator
import com.aethrix.worktime.util.InputValidator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.time.LocalTime
import android.os.Handler
import android.os.Looper

class HomeViewModel : ViewModel() {

    private val _workStats = MutableLiveData<WorkStats>()
    val workStats: LiveData<WorkStats> = _workStats

    private val _breaks = MutableLiveData<List<Break>>(emptyList())
    val breaks: LiveData<List<Break>> = _breaks

    private val _currentShift = MutableLiveData<WorkShift>()
    val currentShift: LiveData<WorkShift> = _currentShift

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private var updateJob: Job? = null
    private val handler = Handler(Looper.getMainLooper())
    private var updateRunnable: Runnable? = null

    init {
        // Initialize with default shift
        updateShift(
            startHour = 9,
            startMinute = 0,
            endHour = 17,
            endMinute = 0,
            hourlyWage = 15.0
        )
        startRealTimeUpdates()
    }

    fun updateShift(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, hourlyWage: Double) {
        // Validate inputs
        val shiftValidation = InputValidator.validateShift(startHour, startMinute, endHour, endMinute)
        if (!shiftValidation.isValid) {
            _errorMessage.value = shiftValidation.errorMessage
            return
        }
        
        val wageValidation = InputValidator.validateHourlyWage(hourlyWage)
        if (!wageValidation.isValid) {
            _errorMessage.value = wageValidation.errorMessage
            return
        }
        
        try {
            val startTime = LocalTime.of(startHour, startMinute)
            val endTime = LocalTime.of(endHour, endMinute)
            
            val shift = WorkShift(
                startTime = startTime,
                endTime = endTime,
                hourlyWage = hourlyWage,
                breaks = _breaks.value ?: emptyList()
            )
            
            _currentShift.value = shift
            _errorMessage.value = null // Clear any previous errors
            updateWorkStats()
            startRealTimeUpdates()
        } catch (e: Exception) {
            _errorMessage.value = "Invalid time input"
        }
    }

    fun addBreak(name: String, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int): Boolean {
        // Validate break input
        val currentShift = _currentShift.value
        val breakValidation = InputValidator.validateBreak(
            name, startHour, startMinute, endHour, endMinute,
            currentShift?.startTime, currentShift?.endTime
        )
        
        if (!breakValidation.isValid) {
            _errorMessage.value = breakValidation.errorMessage
            return false
        }
        
        try {
            val startTime = LocalTime.of(startHour, startMinute)
            val endTime = LocalTime.of(endHour, endMinute)
            
            val newBreak = Break(
                startTime = startTime,
                endTime = endTime,
                name = name
            )
            
            val currentBreaks = _breaks.value?.toMutableList() ?: mutableListOf()
            currentBreaks.add(newBreak)
            currentBreaks.sortBy { it.startTime }
            
            _breaks.value = currentBreaks
            
            // Update shift with new breaks
            currentShift?.let { shift ->
                val updatedShift = shift.copy(breaks = currentBreaks)
                _currentShift.value = updatedShift
                updateWorkStats()
            }
            
            _errorMessage.value = null // Clear any previous errors
            return true
        } catch (e: Exception) {
            _errorMessage.value = "Invalid time input"
            return false
        }
    }

    fun removeBreak(breakToRemove: Break) {
        val currentBreaks = _breaks.value?.toMutableList() ?: mutableListOf()
        currentBreaks.remove(breakToRemove)
        _breaks.value = currentBreaks
        
        // Update shift with new breaks
        _currentShift.value?.let { shift ->
            val updatedShift = shift.copy(breaks = currentBreaks)
            _currentShift.value = updatedShift
            updateWorkStats()
        }
    }

    private fun startRealTimeUpdates() {
        // Cancel existing updates
        updateJob?.cancel()
        updateRunnable?.let { handler.removeCallbacks(it) }
        
        android.util.Log.d("WorkTime", "Starting real-time updates with Handler")
        
        var counter = 0
        updateRunnable = object : Runnable {
            override fun run() {
                try {
                    counter++
                    android.util.Log.d("WorkTime", "Handler update cycle #$counter")
                    updateWorkStats()
                    handler.postDelayed(this, 1000) // Update every second
                } catch (e: Exception) {
                    android.util.Log.e("WorkTime", "Error in handler update cycle: ${e.message}")
                    handler.postDelayed(this, 1000) // Continue even on error
                }
            }
        }
        
        // Start the updates
        updateRunnable?.let { handler.post(it) }
    }

    private fun updateWorkStats() {
        _currentShift.value?.let { shift ->
            val stats = TimeCalculator.calculateWorkStats(shift)
            _workStats.value = stats
            
            // Debug logging
            android.util.Log.d("WorkTime", "Updated stats: ${stats.workedSeconds}s worked, ${TimeCalculator.formatCurrency(stats.currentEarnings)} earned, ${TimeCalculator.formatPercentage(stats.percentageComplete)} complete")
        }
    }

    fun ensureRealTimeUpdates() {
        startRealTimeUpdates()
    }

    override fun onCleared() {
        super.onCleared()
        updateJob?.cancel()
        updateRunnable?.let { handler.removeCallbacks(it) }
    }
}