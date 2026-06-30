package com.example.funnyclock.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.funnyclock.R

/**
 * Fires when an alarm goes off. Posts a full-screen, high-priority
 * notification that launches [AlarmRingActivity], then reschedules
 * (repeating) or disables (one-shot) the alarm.
 */
class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM = "com.example.funnyclock.ACTION_ALARM"
        const val EXTRA_ID = "extra_alarm_id"
        const val EXTRA_LABEL = "extra_alarm_label"
        const val CHANNEL_ID = "alarm_channel"
        private const val NOTIF_BASE = 1000
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val label = intent.getStringExtra(EXTRA_LABEL) ?: ""

        ensureChannel(context)
        showAlarmNotification(context, id, label)

        // Reschedule repeating alarms; disable one-shot alarms.
        if (id >= 0) {
            val alarm = AlarmStore.getAll(context).firstOrNull { it.id == id }
            if (alarm != null) {
                if (alarm.isRepeating) {
                    AlarmScheduler.schedule(context, alarm)
                } else {
                    AlarmStore.upsert(context, alarm.copy(enabled = false))
                }
            }
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.alarm_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.alarm_channel_desc)
                    setBypassDnd(true)
                    enableVibration(true)
                    setSound(null, null) // sound handled by AlarmRingActivity
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun showAlarmNotification(context: Context, id: Int, label: String) {
        val fullScreenIntent = Intent(context, AlarmRingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_LABEL, label)
        }
        val fullScreenPi = PendingIntent.getActivity(
            context,
            id,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = context.getString(R.string.alarm_title)
        val content = label.ifEmpty { context.getString(R.string.app_name) }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenPi, true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIF_BASE + id, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS not granted; full-screen intent may still show.
        }
    }
}
