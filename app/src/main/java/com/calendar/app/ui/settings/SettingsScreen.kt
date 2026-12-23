package com.calendar.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendar.app.data.CalendarSettings
import com.calendar.app.data.SettingsRepository
import kotlinx.coroutines.launch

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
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
                if (nothing) "SETTINGS" else "Настройки",
                fontSize = 25.sp,
                color = scheme.onBackground
            )
        }

        Spacer(Modifier.height(20.dp))

        SettingsHeader("ЯЗЫК")

        SettingsChoice(
            title = "Язык приложения",
            selected = settings.language,
            options = listOf(
                "SYSTEM" to "Системный",
                "RUSSIAN" to "Русский",
                "ENGLISH" to "English",
                "SPANISH" to "Español",
                "GERMAN" to "Deutsch"
            )
        ) {
            update { copy(language = it) }
        }

        SettingsHeader("ВНЕШНИЙ ВИД")

        SettingsChoice(
            title = "Тема приложения",
            selected = settings.theme,
            options = listOf(
                "SYSTEM" to "Системная",
                "LIGHT" to "Светлая",
                "DARK" to "Тёмная",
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
                        "Чёрный фон. Белая типографика. " +
                            "Сдержанные серые поверхности.",
                        color = Color.LightGray
                    )
                }
            }
        }

        SettingsHeader("ЦВЕТ АКЦЕНТА")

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

        SettingsHeader("КАРТОЧКИ")

        SettingsSlider(
            "Прозрачность",
            settings.transparency,
            0.3f..1f,
            "${(settings.transparency * 100).toInt()}%"
        ) {
            update { copy(transparency = it) }
        }

        SettingsSlider(
            "Скругление",
            settings.cardRadius.toFloat(),
            0f..40f,
            "${settings.cardRadius} dp"
        ) {
            update { copy(cardRadius = it.toInt()) }
        }

        SettingsChoice(
            "Размер карточек",
            settings.cardSize,
            listOf(
                "COMPACT" to "Компактный",
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            )
        ) {
            update { copy(cardSize = it) }
        }

        SettingsHeader("КАЛЕНДАРЬ")

        SettingsChoice(
            "Стиль сетки",
            settings.gridStyle,
            listOf(
                "MODERN" to "Современный",
                "MINIMAL" to "Минималистичный",
                "ROUNDED" to "Скруглённый"
            )
        ) {
            update { copy(gridStyle = it) }
        }

        SettingsChoice(
            "Первый день недели",
            settings.firstDayOfWeek,
            listOf(
                "MONDAY" to "Понедельник",
                "SUNDAY" to "Воскресенье",
                "SATURDAY" to "Суббота"
            )
        ) {
            update { copy(firstDayOfWeek = it) }
        }

        SettingsSwitch(
            "Показывать выходные",
            settings.showWeekends
        ) {
            update { copy(showWeekends = it) }
        }

        SettingsHeader("НАВИГАЦИЯ")

        SettingsChoice(
            "Стиль панели",
            settings.navigationStyle,
            listOf(
                "PILL" to "Пилюля",
                "BAR" to "Панель",
                "MINIMAL" to "Минимальная"
            )
        ) {
            update { copy(navigationStyle = it) }
        }

        SettingsChoice(
            "Плотность интерфейса",
            settings.density,
            listOf(
                "COMPACT" to "Компактная",
                "NORMAL" to "Обычная",
                "COMFORTABLE" to "Свободная"
            )
        ) {
            update { copy(density = it) }
        }

        SettingsHeader("КНОПКА ДОБАВЛЕНИЯ")

        SettingsChoice(
            "Размер FAB",
            settings.fabSize,
            listOf(
                "SMALL" to "Маленький",
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            )
        ) {
            update { copy(fabSize = it) }
        }

        SettingsHeader("АНИМАЦИИ")

        SettingsChoice(
            "Стиль анимации",
            settings.animationStyle,
            listOf(
                "SPRING" to "Пружина",
                "SMOOTH" to "Плавная",
                "NONE" to "Отключена"
            )
        ) {
            update { copy(animationStyle = it) }
        }

        SettingsSlider(
            "Скорость",
            settings.animationSpeed,
            0.5f..2f,
            "${settings.animationSpeed}x"
        ) {
            update { copy(animationSpeed = it) }
        }

        SettingsHeader("ОТОБРАЖЕНИЕ СОБЫТИЙ")

        SettingsSwitch("Показывать описания", settings.showEventDescriptions) {
            update { copy(showEventDescriptions = it) }
        }
        SettingsSwitch("Показывать категории", settings.showEventCategories) {
            update { copy(showEventCategories = it) }
        }
        SettingsSwitch("Скрывать прошедшие события", settings.hidePastEvents) {
            update { copy(hidePastEvents = it) }
        }
        SettingsChoice(
            "Экран при запуске",
            settings.defaultView,
            listOf(
                "MONTH" to "Месяц",
                "WEEK" to "Неделя",
                "DAY" to "День",
                "AGENDA" to "Список"
            )
        ) {
            update { copy(defaultView = it) }
        }

        SettingsHeader("ПОВЕДЕНИЕ")

        SettingsSwitch("Тактильный отклик", settings.hapticFeedback) {
            update { copy(hapticFeedback = it) }
        }
        SettingsSwitch("Подтверждать удаление", settings.confirmDelete) {
            update { copy(confirmDelete = it) }
        }
        OutlinedTextField(
            value = settings.defaultCategory,
            onValueChange = { value -> update { copy(defaultCategory = value) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Категория по умолчанию") }
        )

        SettingsHeader("ДЕТАЛИ СОБЫТИЙ")

        SettingsSwitch("Показывать время в карточках", settings.showEventTime) {
            update { copy(showEventTime = it) }
        }
        SettingsSwitch("Показывать дату в карточках", settings.showEventDate) {
            update { copy(showEventDate = it) }
        }
        SettingsSwitch("Показывать выполненные задачи", settings.showCompletedTasks) {
            update { copy(showCompletedTasks = it) }
        }
        SettingsChoice(
            "Сортировка событий",
            settings.sortEventsBy,
            listOf("TIME" to "По времени", "TITLE" to "По названию", "CATEGORY" to "По категории")
        ) {
            update { copy(sortEventsBy = it) }
        }
        OutlinedTextField(
            value = settings.defaultEventTime,
            onValueChange = { value -> update { copy(defaultEventTime = value) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Время нового события по умолчанию") },
            supportingText = { Text("Формат ЧЧ:ММ, например 09:30") }
        )

        SettingsHeader("ФОРМАТ ВРЕМЕНИ")

        SettingsChoice(
            "Отображение времени",
            settings.timeFormat,
            listOf(
                "24H" to "24 часа",
                "12H" to "12 часов"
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
            Text("Сбросить настройки")
        }

        Spacer(Modifier.height(30.dp))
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
