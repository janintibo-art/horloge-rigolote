package com.example.funnyclock.alarm

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.example.funnyclock.databinding.ActivityAlarmRingBinding
import java.util.Calendar

/**
 * Full-screen ringing screen shown when an alarm fires. Plays the alarm
 * ringtone, vibrates, and offers Dismiss / Snooze.
 */
class AlarmRingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmRingBinding
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var alarmId: Int = -1

    companion object {
        private const val SNOOZE_MINUTES = 5
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockscreen()

        binding = ActivityAlarmRingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        alarmId = intent.getIntExtra(AlarmReceiver.EXTRA_ID, -1)
        val label = intent.getStringExtra(AlarmReceiver.EXTRA_LABEL) ?: ""
        binding.labelText.text = label

        binding.dismissButton.setOnClickListener { dismiss() }
        binding.snoozeButton.setOnClickListener { snooze() }

        startAlarmSound()
        startVibration()
    }

    private fun showOverLockscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }

    private fun startAlarmSound() {
        try {
            var uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
                play()
            }
        } catch (e: Exception) {
            // ignore playback errors
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 600, 600)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    private fun stopAlarm() {
        try {
            ringtone?.stop()
        } catch (e: Exception) {
            // ignore
        }
        ringtone = null
        vibrator?.cancel()
        vibrator = null

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (alarmId >= 0) nm.cancel(1000 + alarmId)
    }

    private fun dismiss() {
        stopAlarm()
        finish()
    }

    private fun snooze() {
        stopAlarm()
        val snoozeTime = Calendar.getInstance().apply {
            add(Calendar.MINUTE, SNOOZE_MINUTES)
        }
        val snoozeAlarm = Alarm(
            id = alarmId.takeIf { it >= 0 } ?: AlarmStore.nextId(this),
            hour = snoozeTime.get(Calendar.HOUR_OF_DAY),
            minute = snoozeTime.get(Calendar.MINUTE),
            label = binding.labelText.text.toString(),
            enabled = true,
            days = emptySet()
        )
        AlarmScheduler.schedule(this, snoozeAlarm)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }
}
