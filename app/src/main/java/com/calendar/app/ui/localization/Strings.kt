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


fun translateUiText(text: String, language: AppLanguage): String {
    val lang = when (language) {
        AppLanguage.SYSTEM -> Locale.getDefault().language
        AppLanguage.RUSSIAN -> "ru"
        AppLanguage.ENGLISH -> "en"
        AppLanguage.SPANISH -> "es"
        AppLanguage.GERMAN -> "de"
    }
    val en = mapOf(
        "Календарь" to "Calendar", "Задачи" to "Tasks", "Статистика" to "Statistics",
        "Планируй своё время" to "Plan your time", "Поиск" to "Search", "Выбрать дату" to "Choose date",
        "Месяц" to "Month", "Неделя" to "Week", "День" to "Day", "Список" to "Agenda",
        "Все события" to "All events", "Все" to "All", "Сегодня" to "Today", "Завтра" to "Tomorrow",
        "7 дней" to "7 days", "По названию" to "By title", "По категории" to "By category", "По времени" to "By time",
        "Нет событий" to "No events", "Расписание" to "Schedule", "Поделиться расписанием" to "Share schedule",
        "Поделиться" to "Share", "Сбросить фильтры" to "Clear filters", "Ничего не найдено" to "Nothing found",
        "Событий нет" to "No events", "Добавить событие" to "Add event", "Событие скопировано" to "Event copied",
        "Удалить задачу?" to "Delete task?", "Удалить событие?" to "Delete event?",
        "Вы действительно хотите удалить выбранное событие?" to "Are you sure you want to delete this event?",
        "Удалить" to "Delete", "Отмена" to "Cancel", "Редактировать событие" to "Edit event",
        "Название" to "Title", "Время (ЧЧ:ММ)" to "Time (HH:MM)", "Описание" to "Description",
        "Категория" to "Category", "Выбрать" to "Select", "Изменить" to "Edit", "Копия" to "Duplicate",
        "Список дел" to "To-do list", "Новая задача" to "New task", "Добавить" to "Add",
        "Задач пока нет" to "No tasks yet", "Удалить задачу" to "Delete task", "Сводка по календарю" to "Calendar overview",
        "Предстоит" to "Upcoming", "Всего событий" to "Total events", "Категории" to "Categories",
        "Добавь события, чтобы увидеть статистику." to "Add events to see statistics."
    )
    val es = mapOf(
        "Календарь" to "Calendario", "Задачи" to "Tareas", "Статистика" to "Estadísticas",
        "Планируй своё время" to "Organiza tu tiempo", "Поиск" to "Buscar", "Выбрать дату" to "Elegir fecha",
        "Месяц" to "Mes", "Неделя" to "Semana", "День" to "Día", "Список" to "Agenda",
        "Все события" to "Todos los eventos", "Все" to "Todos", "Сегодня" to "Hoy", "Завтра" to "Mañana",
        "7 дней" to "7 días", "По названию" to "Por título", "По категории" to "Por categoría", "По времени" to "Por hora",
        "Нет событий" to "No hay eventos", "Расписание" to "Horario", "Поделиться расписанием" to "Compartir horario",
        "Поделиться" to "Compartir", "Сбросить фильтры" to "Borrar filtros", "Ничего не найдено" to "No se encontró nada",
        "Событий нет" to "No hay eventos", "Добавить событие" to "Añadir evento", "Событие скопировано" to "Evento copiado",
        "Удалить задачу?" to "¿Eliminar tarea?", "Удалить событие?" to "¿Eliminar evento?",
        "Вы действительно хотите удалить выбранное событие?" to "¿Seguro que quieres eliminar este evento?",
        "Удалить" to "Eliminar", "Отмена" to "Cancelar", "Редактировать событие" to "Editar evento",
        "Название" to "Título", "Время (ЧЧ:ММ)" to "Hora (HH:MM)", "Описание" to "Descripción",
        "Категория" to "Categoría", "Выбрать" to "Elegir", "Изменить" to "Editar", "Копия" to "Duplicar",
        "Список дел" to "Lista de tareas", "Новая задача" to "Nueva tarea", "Добавить" to "Añadir",
        "Задач пока нет" to "Aún no hay tareas", "Удалить задачу" to "Eliminar tarea", "Сводка по календарю" to "Resumen del calendario",
        "Предстоит" to "Próximos", "Всего событий" to "Total de eventos", "Категории" to "Categorías",
        "Добавь события, чтобы увидеть статистику." to "Añade eventos para ver las estadísticas."
    )
    val de = mapOf(
        "Календарь" to "Kalender", "Задачи" to "Aufgaben", "Статистика" to "Statistik",
        "Планируй своё время" to "Plane deine Zeit", "Поиск" to "Suche", "Выбрать дату" to "Datum wählen",
        "Месяц" to "Monat", "Неделя" to "Woche", "День" to "Tag", "Список" to "Agenda",
        "Все события" to "Alle Termine", "Все" to "Alle", "Сегодня" to "Heute", "Завтра" to "Morgen",
        "7 дней" to "7 Tage", "По названию" to "Nach Titel", "По категории" to "Nach Kategorie", "По времени" to "Nach Zeit",
        "Нет событий" to "Keine Termine", "Расписание" to "Zeitplan", "Поделиться расписанием" to "Zeitplan teilen",
        "Поделиться" to "Teilen", "Сбросить фильтры" to "Filter zurücksetzen", "Ничего не найдено" to "Nichts gefunden",
        "Событий нет" to "Keine Termine", "Добавить событие" to "Termin hinzufügen", "Событие скопировано" to "Termin kopiert",
        "Удалить задачу?" to "Aufgabe löschen?", "Удалить событие?" to "Termin löschen?",
        "Вы действительно хотите удалить выбранное событие?" to "Möchtest du diesen Termin wirklich löschen?",
        "Удалить" to "Löschen", "Отмена" to "Abbrechen", "Редактировать событие" to "Termin bearbeiten",
        "Название" to "Titel", "Время (ЧЧ:ММ)" to "Zeit (HH:MM)", "Описание" to "Beschreibung",
        "Категория" to "Kategorie", "Выбрать" to "Auswählen", "Изменить" to "Bearbeiten", "Копия" to "Kopie",
        "Список дел" to "Aufgabenliste", "Новая задача" to "Neue Aufgabe", "Добавить" to "Hinzufügen",
        "Задач пока нет" to "Noch keine Aufgaben", "Удалить задачу" to "Aufgabe löschen", "Сводка по календарю" to "Kalenderübersicht",
        "Предстоит" to "Bevorstehend", "Всего событий" to "Termine insgesamt", "Категории" to "Kategorien",
        "Добавь события, чтобы увидеть статистику." to "Füge Termine hinzu, um Statistiken zu sehen."
    )
    return when (lang) {
        "en" -> en[text] ?: text
        "es" -> es[text] ?: text
        "de" -> de[text] ?: text
        else -> text
    }
}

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
