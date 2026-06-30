package com.example.funnyclock.alarm

import android.content.Context
import org.json.JSONArray

/**
 * Persists the list of alarms as a JSON array in SharedPreferences.
 */
object AlarmStore {

    private const val PREFS = "funny_clock_alarms"
    private const val KEY = "alarms"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<Alarm> {
        val raw = prefs(context).getString(KEY, null) ?: return emptyList()
        val list = mutableListOf<Alarm>()
        val array = JSONArray(raw)
        for (i in 0 until array.length()) {
            try {
                list.add(Alarm.fromJson(array.getJSONObject(i)))
            } catch (e: Exception) {
                // skip malformed entry
            }
        }
        return list.sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    fun saveAll(context: Context, alarms: List<Alarm>) {
        val array = JSONArray()
        alarms.forEach { array.put(it.toJson()) }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }

    fun nextId(context: Context): Int {
        val alarms = getAll(context)
        return (alarms.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun upsert(context: Context, alarm: Alarm) {
        val alarms = getAll(context).toMutableList()
        val index = alarms.indexOfFirst { it.id == alarm.id }
        if (index >= 0) alarms[index] = alarm else alarms.add(alarm)
        saveAll(context, alarms)
    }

    fun delete(context: Context, id: Int) {
        val alarms = getAll(context).filterNot { it.id == id }
        saveAll(context, alarms)
    }
}
