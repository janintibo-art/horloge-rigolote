package com.example.funnyclock.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Reschedules all enabled alarms after the device reboots, since pending
 * AlarmManager alarms are cleared on shutdown.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AlarmScheduler.rescheduleAll(context)
        }
    }
}
