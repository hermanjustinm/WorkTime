package com.aethrix.worktime.ui.home

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aethrix.worktime.databinding.FragmentHomeBinding
import com.aethrix.worktime.ui.adapter.BreakAdapter
import com.aethrix.worktime.util.TimeCalculator

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var breakAdapter: BreakAdapter
    
    private var currentStartTime = LocalTime.of(9, 0)
    private var currentEndTime = LocalTime.of(17, 0)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        
        setupRecyclerView()
        setupInputListeners()
        observeViewModel()
        initializeUI()
        
        return binding.root
    }

    private fun setupRecyclerView() {
        breakAdapter = BreakAdapter { breakToDelete ->
            homeViewModel.removeBreak(breakToDelete)
        }
        
        binding.recyclerBreaks.apply {
            adapter = breakAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupInputListeners() {
        // Set up time picker buttons
        binding.btnStartTime.setOnClickListener {
            showTimePickerDialog(currentStartTime) { time ->
                currentStartTime = time
                binding.btnStartTime.text = time.format(timeFormatter)
                updateShiftFromInputs()
            }
        }
        
        binding.btnEndTime.setOnClickListener {
            showTimePickerDialog(currentEndTime) { time ->
                currentEndTime = time
                binding.btnEndTime.text = time.format(timeFormatter)
                updateShiftFromInputs()
            }
        }
        
        // Set up hourly wage listener
        binding.editHourlyWage.addTextChangedListener { updateShiftFromInputs() }
        
        // Add break button
        binding.btnAddBreak.setOnClickListener {
            showAddBreakDialog()
        }
    }

    private fun updateShiftFromInputs() {
        try {
            val hourlyWage = binding.editHourlyWage.text.toString().toDoubleOrNull() ?: 15.0
            
            android.util.Log.d("WorkTime", "Updating shift: ${currentStartTime}-${currentEndTime}, wage: $hourlyWage")
            
            homeViewModel.updateShift(
                currentStartTime.hour, 
                currentStartTime.minute, 
                currentEndTime.hour, 
                currentEndTime.minute, 
                hourlyWage
            )
        } catch (e: Exception) {
            android.util.Log.e("WorkTime", "Error updating shift: ${e.message}")
        }
    }

    private fun observeViewModel() {
        homeViewModel.workStats.observe(viewLifecycleOwner) { stats ->
            updateStatsDisplay(stats)
        }
        
        homeViewModel.breaks.observe(viewLifecycleOwner) { breaks ->
            breakAdapter.submitList(breaks)
        }
        
        homeViewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStatsDisplay(stats: com.aethrix.worktime.model.WorkStats) {
        android.util.Log.d("WorkTime", "Fragment updating UI: ${stats.workedSeconds}s, ${TimeCalculator.formatCurrency(stats.currentEarnings)}")
        
        // Update percentage displays
        binding.textPercentageComplete.text = TimeCalculator.formatPercentage(stats.percentageComplete)
        val percentageRemaining = 100.0 - stats.percentageComplete
        binding.textPercentageRemaining.text = TimeCalculator.formatPercentage(percentageRemaining)
        
        binding.textEarnings.text = TimeCalculator.formatCurrency(stats.currentEarnings)
        binding.textWorkedTime.text = TimeCalculator.formatTime(stats.workedSeconds)
        binding.textRemainingTime.text = TimeCalculator.formatTime(stats.remainingSeconds)
        
        // Show break status if on break
        if (stats.isOnBreak && stats.currentBreakName != null) {
            binding.textBreakStatus.text = "Currently on: ${stats.currentBreakName}"
            binding.textBreakStatus.visibility = View.VISIBLE
        } else {
            binding.textBreakStatus.visibility = View.GONE
        }
    }

    private fun showTimePickerDialog(initialTime: LocalTime, onTimeSet: (LocalTime) -> Unit) {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                onTimeSet(LocalTime.of(hourOfDay, minute))
            },
            initialTime.hour,
            initialTime.minute,
            true // 24-hour format
        ).show()
    }

    private fun showAddBreakDialog() {
        // Create custom dialog layout
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
        }
        
        val nameEdit = EditText(requireContext()).apply {
            hint = "Break Name"
            setText("Lunch Break")
        }
        
        var breakStartTime = LocalTime.of(12, 0)
        var breakEndTime = LocalTime.of(13, 0)
        
        val startTimeButton = Button(requireContext()).apply {
            text = breakStartTime.format(timeFormatter)
            setOnClickListener {
                showTimePickerDialog(breakStartTime) { time ->
                    breakStartTime = time
                    this.text = time.format(timeFormatter)
                }
            }
        }
        
        val endTimeButton = Button(requireContext()).apply {
            text = breakEndTime.format(timeFormatter)
            setOnClickListener {
                showTimePickerDialog(breakEndTime) { time ->
                    breakEndTime = time
                    this.text = time.format(timeFormatter)
                }
            }
        }
        
        layout.apply {
            addView(nameEdit)
            addView(android.widget.TextView(requireContext()).apply { 
                text = "Start Time:"
            })
            addView(startTimeButton)
            addView(android.widget.TextView(requireContext()).apply { 
                text = "End Time:"
            })
            addView(endTimeButton)
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Add Break")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEdit.text.toString().ifEmpty { "Break" }
                
                val success = homeViewModel.addBreak(
                    name, 
                    breakStartTime.hour, 
                    breakStartTime.minute, 
                    breakEndTime.hour, 
                    breakEndTime.minute
                )
                if (success) {
                    Toast.makeText(context, "Break added successfully", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun initializeUI() {
        android.util.Log.d("WorkTime", "Initializing UI")
        
        // Set initial button text
        binding.btnStartTime.text = currentStartTime.format(timeFormatter)
        binding.btnEndTime.text = currentEndTime.format(timeFormatter)
        
        // Trigger initial update
        android.util.Log.d("WorkTime", "Calling updateShiftFromInputs")
        updateShiftFromInputs()
        
        // Force start real-time updates
        homeViewModel.ensureRealTimeUpdates()
    }

    override fun onResume() {
        super.onResume()
        // Ensure updates continue when fragment resumes
        homeViewModel.ensureRealTimeUpdates()
        updateShiftFromInputs()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}