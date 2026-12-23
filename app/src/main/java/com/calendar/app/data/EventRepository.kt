
package com.calendar.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class CalendarEvent(
    val id: Int,
    val title: String,
    val date: LocalDate,
    val time: String,
    val description: String = "",
    val category: String = "Личное"
)

class EventRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "calendar_events",
        Context.MODE_PRIVATE
    )

    private val _events = MutableStateFlow(loadEvents())

    val events: StateFlow<List<CalendarEvent>> = _events

    private fun loadEvents(): List<CalendarEvent> {
        val json = preferences.getString("events", "[]") ?: "[]"

        return try {
            val array = JSONArray(json)
            val result = mutableListOf<CalendarEvent>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                result.add(
                    CalendarEvent(
                        id = item.getInt("id"),
                        title = item.getString("title"),
                        date = LocalDate.parse(item.getString("date")),
                        time = item.optString("time", "12:00"),
                        description = item.optString("description", ""),
                        category = item.optString("category", "Личное")
                    )
                )
            }

            result
        } catch (e: Exception) {
            // Keep the original payload for recovery instead of silently discarding it.
            preferences.edit().putString("events_corrupt_backup", json).apply()
            emptyList()
        }
    }

    private fun saveEvents(events: List<CalendarEvent>) {
        val array = JSONArray()

        events.forEach { event ->
            val item = JSONObject()

            item.put("id", event.id)
            item.put("title", event.title)
            item.put("date", event.date.toString())
            item.put("time", event.time)
            item.put("description", event.description)
            item.put("category", event.category)

            array.put(item)
        }

        preferences.edit()
            .putString("events", array.toString())
            .apply()
    }

    fun addEvent(event: CalendarEvent) {
        val updated = _events.value + event
        _events.value = updated
        saveEvents(updated)
    }

    fun deleteEvent(id: Int) {
        val updated = _events.value.filterNot { it.id == id }
        _events.value = updated
        saveEvents(updated)
    }

    fun updateEvent(event: CalendarEvent) {
        val updated = _events.value.map {
            if (it.id == event.id) event else it
        }

        _events.value = updated
        saveEvents(updated)
    }
}
