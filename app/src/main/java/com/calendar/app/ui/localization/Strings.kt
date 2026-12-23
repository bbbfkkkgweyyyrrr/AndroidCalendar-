package com.calendar.app.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

data class AppStrings(
    val today: String,
    val tomorrow: String,
    val settings: String,
    val calendar: String,
    val events: String,
    val newEvent: String,
    val cancel: String,
    val save: String,
    val delete: String,
    val search: String
)

private val russian = AppStrings(
    "Сегодня",
    "Завтра",
    "Настройки",
    "Календарь",
    "События",
    "Новое событие",
    "Отмена",
    "Сохранить",
    "Удалить",
    "Поиск"
)

private val english = AppStrings(
    "Today",
    "Tomorrow",
    "Settings",
    "Calendar",
    "Events",
    "New event",
    "Cancel",
    "Save",
    "Delete",
    "Search"
)

private val spanish = AppStrings(
    "Hoy",
    "Mañana",
    "Ajustes",
    "Calendario",
    "Eventos",
    "Nuevo evento",
    "Cancelar",
    "Guardar",
    "Eliminar",
    "Buscar"
)

private val german = AppStrings(
    "Heute",
    "Morgen",
    "Einstellungen",
    "Kalender",
    "Termine",
    "Neuer Termin",
    "Abbrechen",
    "Speichern",
    "Löschen",
    "Suchen"
)

val LocalAppStrings = staticCompositionLocalOf {
    russian
}

@Composable
fun ProvideAppStrings(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val strings = when (language) {
        AppLanguage.RUSSIAN -> russian
        AppLanguage.ENGLISH -> english
        AppLanguage.SPANISH -> spanish
        AppLanguage.GERMAN -> german
        AppLanguage.SYSTEM -> when (
            Locale.getDefault().language
        ) {
            "en" -> english
            "es" -> spanish
            "de" -> german
            else -> russian
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        content = content
    )
}
