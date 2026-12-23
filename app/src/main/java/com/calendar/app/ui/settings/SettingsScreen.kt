package com.calendar.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendar.app.data.CalendarSettings
import com.calendar.app.data.SettingsRepository
import kotlinx.coroutines.launch

private fun settingText(value: String, language: String): String {
    val lang = when (language) {
        "SYSTEM" -> java.util.Locale.getDefault().language
        "ENGLISH" -> "en"
        "SPANISH" -> "es"
        "GERMAN" -> "de"
        else -> "ru"
    }
    val translations = when (lang) {
        "en" -> mapOf(
            "Настройки" to "Settings", "ЯЗЫК" to "LANGUAGE", "Язык приложения" to "App language",
            "Системный" to "System", "Русский" to "Russian", "ВНЕШНИЙ ВИД" to "APPEARANCE",
            "Тема приложения" to "App theme", "Светлая" to "Light", "Тёмная" to "Dark",
            "Системная" to "System", "ЦВЕТ АКЦЕНТА" to "ACCENT COLOR", "КАРТОЧКИ" to "CARDS",
            "Прозрачность" to "Transparency", "Скругление" to "Corner radius", "Размер карточек" to "Card size",
            "Компактный" to "Compact", "Обычный" to "Normal", "Большой" to "Large", "КАЛЕНДАРЬ" to "CALENDAR",
            "Стиль сетки" to "Grid style", "Современный" to "Modern", "Минималистичный" to "Minimal",
            "Скруглённый" to "Rounded", "Первый день недели" to "First day of week",
            "Понедельник" to "Monday", "Воскресенье" to "Sunday", "Суббота" to "Saturday",
            "Показывать выходные" to "Show weekends", "НАВИГАЦИЯ" to "NAVIGATION", "Стиль панели" to "Navigation style",
            "Пилюля" to "Pill", "Панель" to "Bar", "Минимальная" to "Minimal", "Плотность интерфейса" to "UI density",
            "Компактная" to "Compact", "Свободная" to "Comfortable", "КНОПКА ДОБАВЛЕНИЯ" to "ADD BUTTON",
            "Размер FAB" to "FAB size", "Маленький" to "Small", "АНИМАЦИИ" to "ANIMATIONS",
            "Стиль анимации" to "Animation style", "Пружина" to "Spring", "Плавная" to "Smooth",
            "Отключена" to "Off", "Скорость" to "Speed", "ОТОБРАЖЕНИЕ СОБЫТИЙ" to "EVENT DISPLAY",
            "Показывать описания" to "Show descriptions", "Показывать категории" to "Show categories",
            "Скрывать прошедшие события" to "Hide past events", "Экран при запуске" to "Startup screen",
            "Месяц" to "Month", "Неделя" to "Week", "День" to "Day", "Список" to "Agenda",
            "ПОВЕДЕНИЕ" to "BEHAVIOR", "Тактильный отклик" to "Haptic feedback",
            "Подтверждать удаление" to "Confirm deletion", "Категория по умолчанию" to "Default category",
            "ДЕТАЛИ СОБЫТИЙ" to "EVENT DETAILS", "Показывать время в карточках" to "Show time on cards",
            "Показывать дату в карточках" to "Show date on cards", "Показывать выполненные задачи" to "Show completed tasks",
            "Сортировка событий" to "Event sorting", "По времени" to "By time", "По названию" to "By title",
            "По категории" to "By category", "Время нового события по умолчанию" to "Default new event time",
            "Формат ЧЧ:ММ, например 09:30" to "24-hour format, e.g. 09:30", "ФОРМАТ ВРЕМЕНИ" to "TIME FORMAT",
            "Отображение времени" to "Time display", "24 часа" to "24-hour", "12 часов" to "12-hour",
            "Сбросить настройки" to "Reset settings", "Чёрный фон. Белая типографика. Сдержанные серые поверхности." to "Black background. White typography. Restrained grey surfaces."
        )
        "es" -> mapOf(
            "Настройки" to "Ajustes", "ЯЗЫК" to "IDIOMA", "Язык приложения" to "Idioma de la aplicación",
            "Системный" to "Sistema", "Русский" to "Ruso", "ВНЕШНИЙ ВИД" to "APARIENCIA",
            "Тема приложения" to "Tema de la aplicación", "Светлая" to "Claro", "Тёмная" to "Oscuro",
            "Системная" to "Sistema", "ЦВЕТ АКЦЕНТА" to "COLOR DE ACENTO", "КАРТОЧКИ" to "TARJETAS",
            "Прозрачность" to "Transparencia", "Скругление" to "Radio de esquina", "Размер карточек" to "Tamaño de tarjeta",
            "Компактный" to "Compacto", "Обычный" to "Normal", "Большой" to "Grande", "КАЛЕНДАРЬ" to "CALENDARIO",
            "Стиль сетки" to "Estilo de cuadrícula", "Современный" to "Moderno", "Минималистичный" to "Minimalista",
            "Скруглённый" to "Redondeado", "Первый день недели" to "Primer día de la semana",
            "Понедельник" to "Lunes", "Воскресенье" to "Domingo", "Суббота" to "Sábado",
            "Показывать выходные" to "Mostrar fines de semana", "НАВИГАЦИЯ" to "NAVEGACIÓN", "Стиль панели" to "Estilo de navegación",
            "Пилюля" to "Píldora", "Панель" to "Barra", "Минимальная" to "Mínima", "Плотность интерфейса" to "Densidad de interfaz",
            "Компактная" to "Compacta", "Свободная" to "Espaciosa", "КНОПКА ДОБАВЛЕНИЯ" to "BOTÓN AÑADIR",
            "Размер FAB" to "Tamaño FAB", "Маленький" to "Pequeño", "АНИМАЦИИ" to "ANIMACIONES",
            "Стиль анимации" to "Estilo de animación", "Пружина" to "Resorte", "Плавная" to "Suave",
            "Отключена" to "Desactivada", "Скорость" to "Velocidad", "ОТОБРАЖЕНИЕ СОБЫТИЙ" to "EVENTOS",
            "Показывать описания" to "Mostrar descripciones", "Показывать категории" to "Mostrar categorías",
            "Скрывать прошедшие события" to "Ocultar eventos pasados", "Экран при запуске" to "Pantalla inicial",
            "Месяц" to "Mes", "Неделя" to "Semana", "День" to "Día", "Список" to "Agenda",
            "ПОВЕДЕНИЕ" to "COMPORTAMIENTO", "Тактильный отклик" to "Respuesta háptica",
            "Подтверждать удаление" to "Confirmar eliminación", "Категория по умолчанию" to "Categoría predeterminada",
            "ДЕТАЛИ СОБЫТИЙ" to "DETALLES DE EVENTOS", "Показывать время в карточках" to "Mostrar hora en tarjetas",
            "Показывать дату в карточках" to "Mostrar fecha en tarjetas", "Показывать выполненные задачи" to "Mostrar tareas completadas",
            "Сортировка событий" to "Ordenar eventos", "По времени" to "Por hora", "По названию" to "Por título",
            "По категории" to "Por categoría", "Время нового события по умолчанию" to "Hora predeterminada del evento",
            "Формат ЧЧ:ММ, например 09:30" to "Formato 24 h, por ejemplo 09:30", "ФОРМАТ ВРЕМЕНИ" to "FORMATO DE HORA",
            "Отображение времени" to "Mostrar hora", "24 часа" to "24 horas", "12 часов" to "12 horas",
            "Сбросить настройки" to "Restablecer ajustes", "Чёрный фон. Белая типографика. Сдержанные серые поверхности." to "Fondo negro. Texto blanco. Superficies grises discretas."
        )
        "de" -> mapOf(
            "Настройки" to "Einstellungen", "ЯЗЫК" to "SPRACHE", "Язык приложения" to "App-Sprache",
            "Системный" to "System", "Русский" to "Russisch", "ВНЕШНИЙ ВИД" to "DESIGN",
            "Тема приложения" to "App-Design", "Светлая" to "Hell", "Тёмная" to "Dunkel",
            "Системная" to "System", "ЦВЕТ АКЦЕНТА" to "AKZENTFARBE", "КАРТОЧКИ" to "KARTEN",
            "Прозрачность" to "Transparenz", "Скругление" to "Eckenradius", "Размер карточек" to "Kartengröße",
            "Компактный" to "Kompakt", "Обычный" to "Normal", "Большой" to "Groß", "КАЛЕНДАРЬ" to "KALENDER",
            "Стиль сетки" to "Rasterstil", "Современный" to "Modern", "Минималистичный" to "Minimalistisch",
            "Скруглённый" to "Abgerundet", "Первый день недели" to "Erster Wochentag",
            "Понедельник" to "Montag", "Воскресенье" to "Sonntag", "Суббота" to "Samstag",
            "Показывать выходные" to "Wochenenden anzeigen", "НАВИГАЦИЯ" to "NAVIGATION", "Стиль панели" to "Navigationsstil",
            "Пилюля" to "Pille", "Панель" to "Leiste", "Минимальная" to "Minimal", "Плотность интерфейса" to "Oberflächendichte",
            "Компактная" to "Kompakt", "Свободная" to "Großzügig", "КНОПКА ДОБАВЛЕНИЯ" to "HINZUFÜGEN-BUTTON",
            "Размер FAB" to "FAB-Größe", "Маленький" to "Klein", "АНИМАЦИИ" to "ANIMATIONEN",
            "Стиль анимации" to "Animationsstil", "Пружина" to "Feder", "Плавная" to "Sanft",
            "Отключена" to "Aus", "Скорость" to "Geschwindigkeit", "ОТОБРАЖЕНИЕ СОБЫТИЙ" to "EREIGNISANZEIGE",
            "Показывать описания" to "Beschreibungen anzeigen", "Показывать категории" to "Kategorien anzeigen",
            "Скрывать прошедшие события" to "Vergangene Termine ausblenden", "Экран при запуске" to "Startbildschirm",
            "Месяц" to "Monat", "Неделя" to "Woche", "День" to "Tag", "Список" to "Agenda",
            "ПОВЕДЕНИЕ" to "VERHALTEN", "Тактильный отклик" to "Haptisches Feedback",
            "Подтверждать удаление" to "Löschen bestätigen", "Категория по умолчанию" to "Standardkategorie",
            "ДЕТАЛИ СОБЫТИЙ" to "EREIGNISDETAILS", "Показывать время в карточках" to "Uhrzeit auf Karten anzeigen",
            "Показывать дату в карточках" to "Datum auf Karten anzeigen", "Показывать выполненные задачи" to "Erledigte Aufgaben anzeigen",
            "Сортировка событий" to "Ereignisse sortieren", "По времени" to "Nach Zeit", "По названию" to "Nach Titel",
            "По категории" to "Nach Kategorie", "Время нового события по умолчанию" to "Standardzeit für neue Ereignisse",
            "Формат ЧЧ:ММ, например 09:30" to "24-Stunden-Format, z. B. 09:30", "ФОРМАТ ВРЕМЕНИ" to "ZEITFORMAT",
            "Отображение времени" to "Zeitanzeige", "24 часа" to "24 Stunden", "12 часов" to "12 Stunden",
            "Сбросить настройки" to "Einstellungen zurücksetzen", "Чёрный фон. Белая типографика. Сдержанные серые поверхности." to "Schwarzer Hintergrund. Weiße Schrift. Dezente graue Flächen."
        )
        else -> emptyMap()
    }
    return translations[value] ?: value
}

@Composable
fun SettingsScreen(
    settings: CalendarSettings,
    repository: SettingsRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme

    val nothing = settings.theme == "NOTHING"

    fun update(change: CalendarSettings.() -> CalendarSettings) {
        scope.launch {
            repository.update { current -> current.change() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 88.dp, bottom = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "‹",
                fontSize = 34.sp,
                color = scheme.onBackground,
                modifier = Modifier.clickable { onBack() }
            )
            Spacer(Modifier.width(14.dp))
            Text(
                if (nothing) "SETTINGS" else settingText("Настройки", settings.language),
                fontSize = 25.sp,
                color = scheme.onBackground
            )
        }

        Spacer(Modifier.height(20.dp))

        SettingsHeader(settingText("ЯЗЫК", settings.language))

        SettingsChoice(
            title = settingText("Язык приложения", settings.language),
            selected = settings.language,
            options = listOf(
                "SYSTEM" to settingText("Системный", settings.language),
                "RUSSIAN" to settingText("Русский", settings.language),
                "ENGLISH" to "English",
                "SPANISH" to "Español",
                "GERMAN" to "Deutsch"
            )
        ) {
            update { copy(language = it) }
        }

        SettingsHeader(settingText("ВНЕШНИЙ ВИД", settings.language))

        SettingsChoice(
            title = settingText("Тема приложения", settings.language),
            selected = settings.theme,
            options = listOf(
                "SYSTEM" to settingText("Системная", settings.language),
                "LIGHT" to settingText("Светлая", settings.language),
                "DARK" to settingText("Тёмная", settings.language),
                "AMOLED" to "AMOLED",
                "NOTHING" to "Nothing OS"
            )
        ) {
            update { copy(theme = it) }
        }

        if (nothing) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF171717)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        "NOTHING",
                        color = Color.White,
                        fontSize = 27.sp
                    )
                    Text(
                        "DOT MATRIX • MONOCHROME",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        settingText("Чёрный фон. Белая типографика. Сдержанные серые поверхности.", settings.language),
                        color = Color.LightGray
                    )
                }
            }
        }

        SettingsHeader(settingText("ЦВЕТ АКЦЕНТА", settings.language))

        val palette = listOf(
            0xFF6750A4.toInt(),
            0xFF2196F3.toInt(),
            0xFF4CAF50.toInt(),
            0xFFFF9800.toInt(),
            0xFFE91E63.toInt(),
            0xFF00BCD4.toInt(),
            0xFF9C27B0.toInt(),
            0xFF607D8B.toInt(),
            0xFFFF3B30.toInt(),
            0xFFFFFFFF.toInt()
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = scheme.surfaceVariant
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                palette.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .background(Color(color), CircleShape)
                            .clickable {
                                update { copy(accentColor = color) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (settings.accentColor == color) {
                            Text(
                                "✓",
                                color = if (color == -1) {
                                    Color.Black
                                } else {
                                    Color.White
                                }
                            )
                        }
                    }
                }
            }
        }

        SettingsHeader(settingText("КАРТОЧКИ", settings.language))

        SettingsSlider(
            settingText("Прозрачность", settings.language),
            settings.transparency,
            0.3f..1f,
            "${(settings.transparency * 100).toInt()}%"
        ) {
            update { copy(transparency = it) }
        }

        SettingsSlider(
            settingText("Скругление", settings.language),
            settings.cardRadius.toFloat(),
            0f..40f,
            "${settings.cardRadius} dp"
        ) {
            update { copy(cardRadius = it.toInt()) }
        }

        SettingsChoice(
            settingText("Размер карточек", settings.language),
            settings.cardSize,
            listOf(
                "COMPACT" to settingText("Компактный", settings.language),
                "NORMAL" to settingText("Обычный", settings.language),
                "LARGE" to settingText("Большой", settings.language)
            )
        ) {
            update { copy(cardSize = it) }
        }

        SettingsHeader(settingText("КАЛЕНДАРЬ", settings.language))

        SettingsChoice(
            settingText("Стиль сетки", settings.language),
            settings.gridStyle,
            listOf(
                "MODERN" to settingText("Современный", settings.language),
                "MINIMAL" to settingText("Минималистичный", settings.language),
                "ROUNDED" to settingText("Скруглённый", settings.language)
            )
        ) {
            update { copy(gridStyle = it) }
        }

        SettingsChoice(
            settingText("Первый день недели", settings.language),
            settings.firstDayOfWeek,
            listOf(
                "MONDAY" to settingText("Понедельник", settings.language),
                "SUNDAY" to settingText("Воскресенье", settings.language),
                "SATURDAY" to settingText("Суббота", settings.language)
            )
        ) {
            update { copy(firstDayOfWeek = it) }
        }

        SettingsSwitch(
            settingText("Показывать выходные", settings.language),
            settings.showWeekends
        ) {
            update { copy(showWeekends = it) }
        }

        SettingsHeader(settingText("НАВИГАЦИЯ", settings.language))

        SettingsChoice(
            settingText("Стиль панели", settings.language),
            settings.navigationStyle,
            listOf(
                "PILL" to settingText("Пилюля", settings.language),
                "BAR" to settingText("Панель", settings.language),
                "MINIMAL" to settingText("Минимальная", settings.language)
            )
        ) {
            update { copy(navigationStyle = it) }
        }

        SettingsChoice(
            settingText("Плотность интерфейса", settings.language),
            settings.density,
            listOf(
                "COMPACT" to settingText("Компактная", settings.language),
                "NORMAL" to "Обычная",
                "COMFORTABLE" to settingText("Свободная", settings.language)
            )
        ) {
            update { copy(density = it) }
        }

        SettingsHeader(settingText("КНОПКА ДОБАВЛЕНИЯ", settings.language))

        SettingsChoice(
            settingText("Размер FAB", settings.language),
            settings.fabSize,
            listOf(
                "SMALL" to settingText("Маленький", settings.language),
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            )
        ) {
            update { copy(fabSize = it) }
        }

        SettingsHeader(settingText("АНИМАЦИИ", settings.language))

        SettingsChoice(
            settingText("Стиль анимации", settings.language),
            settings.animationStyle,
            listOf(
                "SPRING" to settingText("Пружина", settings.language),
                "SMOOTH" to settingText("Плавная", settings.language),
                "NONE" to settingText("Отключена", settings.language)
            )
        ) {
            update { copy(animationStyle = it) }
        }

        SettingsSlider(
            settingText("Скорость", settings.language),
            settings.animationSpeed,
            0.5f..2f,
            "${settings.animationSpeed}x"
        ) {
            update { copy(animationSpeed = it) }
        }

        SettingsHeader(settingText("ОТОБРАЖЕНИЕ СОБЫТИЙ", settings.language))

        SettingsSwitch(settingText("Показывать описания", settings.language), settings.showEventDescriptions) {
            update { copy(showEventDescriptions = it) }
        }
        SettingsSwitch(settingText("Показывать категории", settings.language), settings.showEventCategories) {
            update { copy(showEventCategories = it) }
        }
        SettingsSwitch(settingText("Скрывать прошедшие события", settings.language), settings.hidePastEvents) {
            update { copy(hidePastEvents = it) }
        }
        SettingsChoice(
            settingText("Экран при запуске", settings.language),
            settings.defaultView,
            listOf(
                "MONTH" to settingText("Месяц", settings.language),
                "WEEK" to settingText("Неделя", settings.language),
                "DAY" to settingText("День", settings.language),
                "AGENDA" to settingText("Список", settings.language)
            )
        ) {
            update { copy(defaultView = it) }
        }

        SettingsHeader(settingText("ПОВЕДЕНИЕ", settings.language))

        SettingsSwitch(settingText("Тактильный отклик", settings.language), settings.hapticFeedback) {
            update { copy(hapticFeedback = it) }
        }
        SettingsSwitch(settingText("Подтверждать удаление", settings.language), settings.confirmDelete) {
            update { copy(confirmDelete = it) }
        }
        OutlinedTextField(
            value = settings.defaultCategory,
            onValueChange = { value -> update { copy(defaultCategory = value) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(settingText("Категория по умолчанию", settings.language)) }
        )

        SettingsHeader(settingText("ДЕТАЛИ СОБЫТИЙ", settings.language))

        SettingsSwitch(settingText("Показывать время в карточках", settings.language), settings.showEventTime) {
            update { copy(showEventTime = it) }
        }
        SettingsSwitch(settingText("Показывать дату в карточках", settings.language), settings.showEventDate) {
            update { copy(showEventDate = it) }
        }
        SettingsSwitch(settingText("Показывать выполненные задачи", settings.language), settings.showCompletedTasks) {
            update { copy(showCompletedTasks = it) }
        }
        SettingsChoice(
            settingText("Сортировка событий", settings.language),
            settings.sortEventsBy,
            listOf("TIME" to settingText("По времени", settings.language), "TITLE" to settingText("По названию", settings.language), "CATEGORY" to settingText("По категории", settings.language))
        ) {
            update { copy(sortEventsBy = it) }
        }
        OutlinedTextField(
            value = settings.defaultEventTime,
            onValueChange = { value -> update { copy(defaultEventTime = value) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(settingText("Время нового события по умолчанию", settings.language)) },
            supportingText = { Text(settingText("Формат ЧЧ:ММ, например 09:30", settings.language)) }
        )

        SettingsHeader(settingText("ФОРМАТ ВРЕМЕНИ", settings.language))

        SettingsChoice(
            settingText("Отображение времени", settings.language),
            settings.timeFormat,
            listOf(
                "24H" to settingText("24 часа", settings.language),
                "12H" to settingText("12 часов", settings.language)
            )
        ) {
            update { copy(timeFormat = it) }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                scope.launch { repository.reset() }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(settingText("Сбросить настройки", settings.language))
        }

        Spacer(Modifier.height(30.dp))
    }

    IconButton(
        onClick = onBack,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .statusBarsPadding()
            .padding(top = 20.dp, end = 18.dp)
            .size(48.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = settingText("Закрыть настройки", settings.language),
            tint = scheme.onBackground
        )
    }
    }
}

@Composable
private fun SettingsHeader(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(
            top = 24.dp,
            bottom = 10.dp
        )
    )
}

@Composable
private fun SettingsChoice(
    title: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(8.dp))

            options.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option.first) }
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected == option.first,
                        onClick = { onSelect(option.first) }
                    )

                    Text(
                        option.second,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    valueText,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Slider(
                value = value,
                onValueChange = onChange,
                valueRange = range
            )
        }
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = checked,
            onCheckedChange = onChange
        )
    }
}
