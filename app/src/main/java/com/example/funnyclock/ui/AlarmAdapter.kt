package com.example.funnyclock.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funnyclock.alarm.Alarm
import com.example.funnyclock.alarm.DayLabels
import com.example.funnyclock.databinding.ItemAlarmBinding

/**
 * RecyclerView adapter for the alarm list. Tapping a row edits the alarm.
 */
class AlarmAdapter(
    private val onClick: (Alarm) -> Unit,
    private val onToggle: (Alarm, Boolean) -> Unit,
    private val onDelete: (Alarm) -> Unit
) : RecyclerView.Adapter<AlarmAdapter.AlarmViewHolder>() {

    private val items = mutableListOf<Alarm>()

    fun submit(alarms: List<Alarm>) {
        items.clear()
        items.addAll(alarms)
        notifyDataSetChanged()
    }

    inner class AlarmViewHolder(val binding: ItemAlarmBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val binding = ItemAlarmBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AlarmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        val alarm = items[position]
        val context = holder.binding.root.context

        holder.binding.timeText.text =
            String.format("%02d:%02d", alarm.hour, alarm.minute)

        // Second line: label (if any) + repeat summary.
        val summary = DayLabels.summary(context, alarm.days)
        holder.binding.labelText.text = if (alarm.label.isNotBlank()) {
            "${alarm.label} · $summary"
        } else {
            summary
        }

        // Dim disabled alarms.
        holder.binding.root.alpha = if (alarm.enabled) 1f else 0.5f

        // Reset listener before setting state to avoid spurious callbacks.
        holder.binding.enabledSwitch.setOnCheckedChangeListener(null)
        holder.binding.enabledSwitch.isChecked = alarm.enabled
        holder.binding.enabledSwitch.setOnCheckedChangeListener { _, checked ->
            onToggle(alarm, checked)
        }

        holder.binding.deleteButton.setOnClickListener { onDelete(alarm) }
        holder.binding.root.setOnClickListener { onClick(alarm) }
    }

    override fun getItemCount(): Int = items.size
}
