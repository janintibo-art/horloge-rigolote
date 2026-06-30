package com.example.funnyclock.alarm

import android.content.Context
import com.example.funnyclock.R
import java.util.Calendar

/**
 * Helpers to display the repeat days of an alarm (Monday-first, localized).
 */
object DayLabels {

    /** Calendar.DAY_OF_WEEK values in Monday-first order. */
    val orderedMondayFirst = listOf(
        Calendar.MONDAY,
        Calendar.TUESDAY,
        Calendar.WEDNESDAY,
        Calendar.THURSDAY,
        Calendar.FRIDAY,
        Calendar.SATURDAY,
        Calendar.SUNDAY
    )

    private fun shortRes(day: Int): Int = when (day) {
        Calendar.MONDAY -> R.string.d_mon
        Calendar.TUESDAY -> R.string.d_tue
        Calendar.WEDNESDAY -> R.string.d_wed
        Calendar.THURSDAY -> R.string.d_thu
        Calendar.FRIDAY -> R.string.d_fri
        Calendar.SATURDAY -> R.string.d_sat
        else -> R.string.d_sun
    }

    fun shortName(context: Context, day: Int): String =
        context.getString(shortRes(day))

    /**
     * "Une fois", "Tous les jours", or "Lun, Mar, Ven" depending on [days].
     */
    fun summary(context: Context, days: Set<Int>): String {
        if (days.isEmpty()) return context.getString(R.string.once)
        if (days.size >= 7) return context.getString(R.string.everyday)
        return orderedMondayFirst
            .filter { days.contains(it) }
            .joinToString(", ") { shortName(context, it) }
    }
}
