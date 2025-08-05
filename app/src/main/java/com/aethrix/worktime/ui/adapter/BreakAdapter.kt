package com.aethrix.worktime.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aethrix.worktime.databinding.ItemBreakBinding
import com.aethrix.worktime.model.Break
import java.time.format.DateTimeFormatter

class BreakAdapter(
    private val onDeleteBreak: (Break) -> Unit
) : ListAdapter<Break, BreakAdapter.BreakViewHolder>(BreakDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BreakViewHolder {
        val binding = ItemBreakBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BreakViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BreakViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BreakViewHolder(
        private val binding: ItemBreakBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(breakItem: Break) {
            binding.textBreakName.text = breakItem.name
            
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val startTime = breakItem.startTime.format(formatter)
            val endTime = breakItem.endTime.format(formatter)
            val duration = formatDuration(breakItem.durationMinutes)
            
            binding.textBreakTime.text = "$startTime - $endTime ($duration)"
            
            binding.btnDeleteBreak.setOnClickListener {
                onDeleteBreak(breakItem)
            }
        }
        
        private fun formatDuration(minutes: Int): String {
            val hours = minutes / 60
            val mins = minutes % 60
            return "${hours}h ${mins}m"
        }
    }
}

class BreakDiffCallback : DiffUtil.ItemCallback<Break>() {
    override fun areItemsTheSame(oldItem: Break, newItem: Break): Boolean {
        return oldItem.startTime == newItem.startTime && oldItem.endTime == newItem.endTime
    }

    override fun areContentsTheSame(oldItem: Break, newItem: Break): Boolean {
        return oldItem == newItem
    }
}