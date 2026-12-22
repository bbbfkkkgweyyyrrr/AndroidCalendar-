package com.calendar.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
    val nothingRed = Color(0xFFFF3B30)

    val nothingMode = settings.theme == "NOTHING"
    val pageBackground = if (nothingMode) Color(0xFF080808) else Color.White
    val textColor = if (nothingMode) Color.White else Color(0xFF171717)
    val cardColor = if (nothingMode) Color(0xFF171717) else Color(0xFFF3F3F3)
    val accent = if (nothingMode) nothingRed else Color(0xFF6750A4)

    fun update(change: CalendarSettings.() -> CalendarSettings) {
        scope.launch {
            repository.update { current -> current.change() }
        }
    }

    @Composable
    fun SectionTitle(text: String) {
        Text(
            text = text,
            color = textColor,
            fontSize = 17.sp,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
        )
    }

    @Composable
    fun ChoiceRow(
        title: String,
        options: List<Pair<String, String>>,
        selected: String,
        onSelect: (String) -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text(title, color = textColor)
            Spacer(Modifier.height(10.dp))
            options.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option.first) }
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected == option.first,
                        onClick = { onSelect(option.first) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = accent
                        )
                    )
                    Text(
                        option.second,
                        color = textColor,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }

    @Composable
    fun SliderSetting(
        title: String,
        value: Float,
        range: ClosedFloatingPointRange<Float>,
        valueText: String,
        onChange: (Float) -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, color = textColor)
                Text(valueText, color = accent)
            }
            Slider(
                value = value,
                onValueChange = onChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                color = textColor,
                fontSize = 32.sp,
                modifier = Modifier.clickable { onBack() }
            )
            Text(
                "Настройки",
                color = textColor,
                fontSize = 25.sp,
                modifier = Modifier.padding(start = 14.dp)
            )
        }

        SectionTitle("Внешний вид")

        ChoiceRow(
            "Тема приложения",
            listOf(
                "SYSTEM" to "Системная",
                "LIGHT" to "Светлая",
                "DARK" to "Тёмная",
                "AMOLED" to "AMOLED",
                "NOTHING" to "Nothing OS"
            ),
            settings.theme
        ) {
            update { copy(theme = it) }
        }

        if (nothingMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .background(Color(0xFF171717), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text("NOTHING", color = Color.White, fontSize = 23.sp)
                Text(
                    "MONOCHROME • RED ACCENT",
                    color = nothingRed,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Чёрный фон, белая типографика и красные акценты.",
                    color = Color.LightGray
                )
            }
        }

        SectionTitle("Цвет акцента")

        val accentColors = listOf(
            0xFF6750A4.toInt(),
            0xFFFF3B30.toInt(),
            0xFF2196F3.toInt(),
            0xFF4CAF50.toInt(),
            0xFFFF9800.toInt(),
            0xFFE91E63.toInt(),
            0xFF00BCD4.toInt(),
            0xFF795548.toInt(),
            0xFF607D8B.toInt(),
            0xFF9C27B0.toInt()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor, RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            accentColors.forEach { color ->
                val selected = settings.accentColor == color
                Box(
                    modifier = Modifier
                        .size(27.dp)
                        .background(Color(color), RoundedCornerShape(50))
                        .clickable {
                            update { copy(accentColor = color) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Text("✓", color = Color.White)
                    }
                }
            }
        }

        SectionTitle("Карточки")

        SliderSetting(
            "Прозрачность",
            settings.transparency,
            0.3f..1f,
            "${(settings.transparency * 100).toInt()}%"
        ) {
            update { copy(transparency = it) }
        }

        SliderSetting(
            "Скругление карточек",
            settings.cardRadius.toFloat(),
            0f..40f,
            "${settings.cardRadius} dp"
        ) {
            update { copy(cardRadius = it.toInt()) }
        }

        ChoiceRow(
            "Размер карточек",
            listOf(
                "COMPACT" to "Компактный",
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            ),
            settings.cardSize
        ) {
            update { copy(cardSize = it) }
        }

        SectionTitle("Календарная сетка")

        ChoiceRow(
            "Стиль сетки",
            listOf(
                "MODERN" to "Современный",
                "MINIMAL" to "Минималистичный",
                "ROUNDED" to "Скруглённый"
            ),
            settings.gridStyle
        ) {
            update { copy(gridStyle = it) }
        }

        ChoiceRow(
            "Первый день недели",
            listOf(
                "MONDAY" to "Понедельник",
                "SUNDAY" to "Воскресенье",
                "SATURDAY" to "Суббота"
            ),
            settings.firstDayOfWeek
        ) {
            update { copy(firstDayOfWeek = it) }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Показывать выходные",
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = settings.showWeekends,
                onCheckedChange = {
                    update { copy(showWeekends = it) }
                }
            )
        }

        SectionTitle("Навигация")

        ChoiceRow(
            "Стиль нижней панели",
            listOf(
                "PILL" to "Пилюля",
                "BAR" to "Панель",
                "MINIMAL" to "Минимальная"
            ),
            settings.navigationStyle
        ) {
            update { copy(navigationStyle = it) }
        }

        ChoiceRow(
            "Плотность интерфейса",
            listOf(
                "COMPACT" to "Компактная",
                "NORMAL" to "Обычная",
                "COMFORTABLE" to "Свободная"
            ),
            settings.density
        ) {
            update { copy(density = it) }
        }

        SectionTitle("Кнопка добавления")

        ChoiceRow(
            "Размер FAB",
            listOf(
                "SMALL" to "Маленький",
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            ),
            settings.fabSize
        ) {
            update { copy(fabSize = it) }
        }

        SectionTitle("Анимации")

        ChoiceRow(
            "Стиль анимации",
            listOf(
                "SPRING" to "Пружина",
                "SMOOTH" to "Плавная",
                "NONE" to "Без анимации"
            ),
            settings.animationStyle
        ) {
            update { copy(animationStyle = it) }
        }

        SliderSetting(
            "Скорость анимации",
            settings.animationSpeed,
            0.5f..2f,
            "${settings.animationSpeed}x"
        ) {
            update { copy(animationSpeed = it) }
        }

        SectionTitle("Время")

        ChoiceRow(
            "Формат времени",
            listOf(
                "24H" to "24 часа",
                "12H" to "12 часов"
            ),
            settings.timeFormat
        ) {
            update { copy(timeFormat = it) }
        }

        Spacer(Modifier.height(20.dp))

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
