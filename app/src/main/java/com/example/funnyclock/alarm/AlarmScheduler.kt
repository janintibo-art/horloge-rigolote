package com.example.funnyclock.alarm

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import java.util.Calendar

/**
 * Schedules / cancels alarms with [AlarmManager].
 *
 * Each alarm gets a unique PendingIntent (distinct data Uri) so they don't
 * overwrite one another. Exact alarms are used when the OS allows them.
 */
object AlarmScheduler {

    private fun alarmManager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun pendingIntent(context: Context, alarm: Alarm): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            data = Uri.parse("funnyclock://alarm/${alarm.id}")
            putExtra(AlarmReceiver.EXTRA_ID, alarm.id)
            putExtra(AlarmReceiver.EXTRA_LABEL, alarm.label)
        }
        return PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun schedule(context: Context, alarm: Alarm) {
        if (!alarm.enabled) {
            cancel(context, alarm)
            return
        }
        val triggerAt = nextTriggerMillis(alarm)
        val pi = pendingIntent(context, alarm)
        val am = alarmManager(context)

        if (canScheduleExact(context)) {
            val showIntent = PendingIntent.getActivity(
                context, alarm.id,
                Intent(context, AlarmRingActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), pi)
        } else {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancel(context: Context, alarm: Alarm) {
        alarmManager(context).cancel(pendingIntent(context, alarm))
    }

    fun rescheduleAll(context: Context) {
        AlarmStore.getAll(context).forEach { alarm ->
            if (alarm.enabled) schedule(context, alarm) else cancel(context, alarm)
        }
    }

    fun canScheduleExact(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager(context).canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Computes the next epoch-millis this alarm should fire.
     * For repeating alarms, scans up to 7 days ahead for a matching weekday.
     */
    fun nextTriggerMillis(alarm: Alarm): Long {
        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (!alarm.isRepeating) {
            if (candidate.timeInMillis <= now.timeInMillis) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
            }
            return candidate.timeInMillis
        }

        // repeating: find the soonest matching weekday (today included)
        for (offset in 0..7) {
            val c = candidate.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, offset)
            val dow = c.get(Calendar.DAY_OF_WEEK)
            if (alarm.days.contains(dow) && c.timeInMillis > now.timeInMillis) {
                return c.timeInMillis
            }
        }
        // fallback (should not happen)
        candidate.add(Calendar.DAY_OF_YEAR, 1)
        return candidate.timeInMillis
    }
}
