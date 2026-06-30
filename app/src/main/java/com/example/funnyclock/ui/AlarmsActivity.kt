package com.example.funnyclock.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.funnyclock.R
import com.example.funnyclock.alarm.Alarm
import com.example.funnyclock.alarm.AlarmScheduler
import com.example.funnyclock.alarm.AlarmStore
import com.example.funnyclock.databinding.ActivityAlarmsBinding
import com.example.funnyclock.databinding.DialogEditAlarmBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

/**
 * Lists alarms and lets the user add, edit, toggle and delete them.
 * Each alarm supports a label and repeat-by-weekday.
 */
class AlarmsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmsBinding
    private lateinit var adapter: AlarmAdapter

    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored; alarm still scheduled */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlarmsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = AlarmAdapter(
            onClick = { alarm -> showAlarmDialog(alarm) },
            onToggle = { alarm, enabled ->
                val updated = alarm.copy(enabled = enabled)
                AlarmStore.upsert(this, updated)
                if (enabled) AlarmScheduler.schedule(this, updated)
                else AlarmScheduler.cancel(this, updated)
                refresh()
            },
            onDelete = { alarm ->
                AlarmScheduler.cancel(this, alarm)
                AlarmStore.delete(this, alarm.id)
                refresh()
            }
        )
        binding.alarmList.layoutManager = LinearLayoutManager(this)
        binding.alarmList.adapter = adapter

        binding.addAlarmButton.setOnClickListener { showAlarmDialog(null) }

        ensurePermissions()
        refresh()
    }

    private fun refresh() {
        val alarms = AlarmStore.getAll(this)
        adapter.submit(alarms)
        binding.emptyText.visibility = if (alarms.isEmpty()) View.VISIBLE else View.GONE
    }

    /** Opens the add/edit dialog. Pass null to create a new alarm. */
    private fun showAlarmDialog(existing: Alarm?) {
        val dialogBinding = DialogEditAlarmBinding.inflate(layoutInflater)
        dialogBinding.timePicker.setIs24HourView(true)

        val now = Calendar.getInstance()
        dialogBinding.timePicker.hour = existing?.hour ?: now.get(Calendar.HOUR_OF_DAY)
        dialogBinding.timePicker.minute = existing?.minute ?: now.get(Calendar.MINUTE)
        dialogBinding.labelInput.setText(existing?.label ?: "")

        // Map each day chip to its Calendar.DAY_OF_WEEK value.
        val dayChips: List<Pair<Chip, Int>> = listOf(
            dialogBinding.chipMon to Calendar.MONDAY,
            dialogBinding.chipTue to Calendar.TUESDAY,
            dialogBinding.chipWed to Calendar.WEDNESDAY,
            dialogBinding.chipThu to Calendar.THURSDAY,
            dialogBinding.chipFri to Calendar.FRIDAY,
            dialogBinding.chipSat to Calendar.SATURDAY,
            dialogBinding.chipSun to Calendar.SUNDAY
        )
        existing?.days?.let { selected ->
            dayChips.forEach { (chip, day) -> chip.isChecked = selected.contains(day) }
        }

        val titleRes = if (existing == null) R.string.new_alarm else R.string.edit_alarm

        MaterialAlertDialogBuilder(this)
            .setTitle(titleRes)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                val days = dayChips.filter { it.first.isChecked }.map { it.second }.toSet()
                val alarm = Alarm(
                    id = existing?.id ?: AlarmStore.nextId(this),
                    hour = dialogBinding.timePicker.hour,
                    minute = dialogBinding.timePicker.minute,
                    label = dialogBinding.labelInput.text?.toString()?.trim().orEmpty(),
                    enabled = existing?.enabled ?: true,
                    days = days
                )
                AlarmStore.upsert(this, alarm)
                AlarmScheduler.schedule(this, alarm)
                refresh()
            }
            .show()
    }

    private fun ensurePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (!AlarmScheduler.canScheduleExact(this)) {
            Toast.makeText(this, R.string.exact_alarm_hint, Toast.LENGTH_LONG).show()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:$packageName")
                        }
                    )
                } catch (e: Exception) {
                    // settings screen not available on this device
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }
}
