package com.calendar.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(
    name = "calendar_settings"
)

data class CalendarSettings(
    val theme: String = "SYSTEM",
    val accentColor: Int = 0xFF6750A4.toInt(),
    val transparency: Float = 1f,
    val cardRadius: Int = 24,
    val cardSize: String = "NORMAL",
    val navigationStyle: String = "PILL",
    val gridStyle: String = "MODERN",
    val density: String = "NORMAL",
    val animationStyle: String = "SPRING",
    val animationSpeed: Float = 1f,
    val fabSize: String = "NORMAL",
    val timeFormat: String = "24H",
    val firstDayOfWeek: String = "MONDAY",
    val showWeekends: Boolean = true,
    val language: String = "SYSTEM",
    val showEventDescriptions: Boolean = true,
    val showEventCategories: Boolean = true,
    val hidePastEvents: Boolean = false,
    val defaultView: String = "MONTH",
    val hapticFeedback: Boolean = true,
    val confirmDelete: Boolean = true,
    val defaultCategory: String = "Личное",
    val showEventTime: Boolean = true,
    val showEventDate: Boolean = true,
    val showCompletedTasks: Boolean = true,
    val sortEventsBy: String = "TIME",
    val defaultEventTime: String = "12:00"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val accentColor = intPreferencesKey("accent_color")
        val transparency = floatPreferencesKey("transparency")
        val cardRadius = intPreferencesKey("card_radius")
        val cardSize = stringPreferencesKey("card_size")
        val navigationStyle = stringPreferencesKey("navigation_style")
        val gridStyle = stringPreferencesKey("grid_style")
        val density = stringPreferencesKey("density")
        val animationStyle = stringPreferencesKey("animation_style")
        val animationSpeed = floatPreferencesKey("animation_speed")
        val fabSize = stringPreferencesKey("fab_size")
        val timeFormat = stringPreferencesKey("time_format")
        val firstDayOfWeek = stringPreferencesKey("first_day_of_week")
        val showWeekends = booleanPreferencesKey("show_weekends")
        val language = stringPreferencesKey("language")
        val showEventDescriptions = booleanPreferencesKey("show_event_descriptions")
        val showEventCategories = booleanPreferencesKey("show_event_categories")
        val hidePastEvents = booleanPreferencesKey("hide_past_events")
        val defaultView = stringPreferencesKey("default_view")
        val hapticFeedback = booleanPreferencesKey("haptic_feedback")
        val confirmDelete = booleanPreferencesKey("confirm_delete")
        val defaultCategory = stringPreferencesKey("default_category")
        val showEventTime = booleanPreferencesKey("show_event_time")
        val showEventDate = booleanPreferencesKey("show_event_date")
        val showCompletedTasks = booleanPreferencesKey("show_completed_tasks")
        val sortEventsBy = stringPreferencesKey("sort_events_by")
        val defaultEventTime = stringPreferencesKey("default_event_time")
    }

    val settings: Flow<CalendarSettings> =
        context.settingsDataStore.data.map { preferences ->
            CalendarSettings(
                theme = preferences[Keys.theme] ?: "SYSTEM",
                accentColor = preferences[Keys.accentColor]
                    ?: 0xFF6750A4.toInt(),
                transparency = preferences[Keys.transparency] ?: 1f,
                cardRadius = preferences[Keys.cardRadius] ?: 24,
                cardSize = preferences[Keys.cardSize] ?: "NORMAL",
                navigationStyle = preferences[Keys.navigationStyle] ?: "PILL",
                gridStyle = preferences[Keys.gridStyle] ?: "MODERN",
                density = preferences[Keys.density] ?: "NORMAL",
                animationStyle = preferences[Keys.animationStyle] ?: "SPRING",
                animationSpeed = preferences[Keys.animationSpeed] ?: 1f,
                fabSize = preferences[Keys.fabSize] ?: "NORMAL",
                timeFormat = preferences[Keys.timeFormat] ?: "24H",
                firstDayOfWeek = preferences[Keys.firstDayOfWeek] ?: "MONDAY",
                showWeekends = preferences[Keys.showWeekends] ?: true,
                language = preferences[Keys.language] ?: "SYSTEM",
                showEventDescriptions = preferences[Keys.showEventDescriptions] ?: true,
                showEventCategories = preferences[Keys.showEventCategories] ?: true,
                hidePastEvents = preferences[Keys.hidePastEvents] ?: false,
                defaultView = preferences[Keys.defaultView] ?: "MONTH",
                hapticFeedback = preferences[Keys.hapticFeedback] ?: true,
                confirmDelete = preferences[Keys.confirmDelete] ?: true,
                defaultCategory = preferences[Keys.defaultCategory] ?: "Личное",
                showEventTime = preferences[Keys.showEventTime] ?: true,
                showEventDate = preferences[Keys.showEventDate] ?: true,
                showCompletedTasks = preferences[Keys.showCompletedTasks] ?: true,
                sortEventsBy = preferences[Keys.sortEventsBy] ?: "TIME",
                defaultEventTime = preferences[Keys.defaultEventTime] ?: "12:00"
            )
        }

    suspend fun update(
        transform: (CalendarSettings) -> CalendarSettings
    ) {
        context.settingsDataStore.edit { preferences ->
            val current = CalendarSettings(
                theme = preferences[Keys.theme] ?: "SYSTEM",
                accentColor = preferences[Keys.accentColor]
                    ?: 0xFF6750A4.toInt(),
                transparency = preferences[Keys.transparency] ?: 1f,
                cardRadius = preferences[Keys.cardRadius] ?: 24,
                cardSize = preferences[Keys.cardSize] ?: "NORMAL",
                navigationStyle = preferences[Keys.navigationStyle] ?: "PILL",
                gridStyle = preferences[Keys.gridStyle] ?: "MODERN",
                density = preferences[Keys.density] ?: "NORMAL",
                animationStyle = preferences[Keys.animationStyle] ?: "SPRING",
                animationSpeed = preferences[Keys.animationSpeed] ?: 1f,
                fabSize = preferences[Keys.fabSize] ?: "NORMAL",
                timeFormat = preferences[Keys.timeFormat] ?: "24H",
                firstDayOfWeek = preferences[Keys.firstDayOfWeek] ?: "MONDAY",
                showWeekends = preferences[Keys.showWeekends] ?: true,
                language = preferences[Keys.language] ?: "SYSTEM",
                showEventDescriptions = preferences[Keys.showEventDescriptions] ?: true,
                showEventCategories = preferences[Keys.showEventCategories] ?: true,
                hidePastEvents = preferences[Keys.hidePastEvents] ?: false,
                defaultView = preferences[Keys.defaultView] ?: "MONTH",
                hapticFeedback = preferences[Keys.hapticFeedback] ?: true,
                confirmDelete = preferences[Keys.confirmDelete] ?: true,
                defaultCategory = preferences[Keys.defaultCategory] ?: "Личное",
                showEventTime = preferences[Keys.showEventTime] ?: true,
                showEventDate = preferences[Keys.showEventDate] ?: true,
                showCompletedTasks = preferences[Keys.showCompletedTasks] ?: true,
                sortEventsBy = preferences[Keys.sortEventsBy] ?: "TIME",
                defaultEventTime = preferences[Keys.defaultEventTime] ?: "12:00"
            )

            val updated = transform(current)

            preferences[Keys.theme] = updated.theme
            preferences[Keys.accentColor] = updated.accentColor
            preferences[Keys.transparency] =
                updated.transparency.coerceIn(0f, 1f)
            preferences[Keys.cardRadius] =
                updated.cardRadius.coerceIn(0, 40)
            preferences[Keys.cardSize] = updated.cardSize
            preferences[Keys.navigationStyle] = updated.navigationStyle
            preferences[Keys.gridStyle] = updated.gridStyle
            preferences[Keys.density] = updated.density
            preferences[Keys.animationStyle] = updated.animationStyle
            preferences[Keys.animationSpeed] =
                updated.animationSpeed.coerceIn(0.5f, 2f)
            preferences[Keys.fabSize] = updated.fabSize
            preferences[Keys.timeFormat] = updated.timeFormat
            preferences[Keys.firstDayOfWeek] = updated.firstDayOfWeek
            preferences[Keys.showWeekends] = updated.showWeekends
            preferences[Keys.language] = updated.language
            preferences[Keys.showEventDescriptions] = updated.showEventDescriptions
            preferences[Keys.showEventCategories] = updated.showEventCategories
            preferences[Keys.hidePastEvents] = updated.hidePastEvents
            preferences[Keys.defaultView] = updated.defaultView
            preferences[Keys.hapticFeedback] = updated.hapticFeedback
            preferences[Keys.confirmDelete] = updated.confirmDelete
            preferences[Keys.defaultCategory] = updated.defaultCategory
            preferences[Keys.showEventTime] = updated.showEventTime
            preferences[Keys.showEventDate] = updated.showEventDate
            preferences[Keys.showCompletedTasks] = updated.showCompletedTasks
            preferences[Keys.sortEventsBy] = updated.sortEventsBy
            preferences[Keys.defaultEventTime] = updated.defaultEventTime
        }
    }

    suspend fun reset() {
        context.settingsDataStore.edit { it.clear() }
    }
}
