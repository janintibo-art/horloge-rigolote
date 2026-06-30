package com.example.funnyclock.alarm

import org.json.JSONArray
import org.json.JSONObject

/**
 * A single alarm.
 *
 * @param days set of [java.util.Calendar] DAY_OF_WEEK values (1=Sunday..7=Saturday).
 *             Empty == fire once at the next matching time.
 */
data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val enabled: Boolean = true,
    val days: Set<Int> = emptySet()
) {
    val isRepeating: Boolean get() = days.isNotEmpty()

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("hour", hour)
        put("minute", minute)
        put("label", label)
        put("enabled", enabled)
        put("days", JSONArray(days.toList()))
    }

    companion object {
        fun fromJson(obj: JSONObject): Alarm {
            val daysArray = obj.optJSONArray("days") ?: JSONArray()
            val days = mutableSetOf<Int>()
            for (i in 0 until daysArray.length()) {
                days.add(daysArray.getInt(i))
            }
            return Alarm(
                id = obj.getInt("id"),
                hour = obj.getInt("hour"),
                minute = obj.getInt("minute"),
                label = obj.optString("label", ""),
                enabled = obj.optBoolean("enabled", true),
                days = days
            )
        }
    }
}
