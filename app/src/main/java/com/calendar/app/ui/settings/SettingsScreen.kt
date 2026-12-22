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
    repository: SettingsRepository,
    onBack: () -> Unit = {}
) {
    val settings by repository.settings.collectAsState(
        initial = CalendarSettings()
    )
    val scope = rememberCoroutineScope()

    fun update(change: (CalendarSettings) -> CalendarSettings) {
        scope.launch { repository.update(change) }
    }

    val accentColors = listOf(
        0xFF6750A4.toInt(),
        0xFF006C4C.toInt(),
        0xFF0061A4.toInt(),
        0xFFBA1A1A.toInt(),
        0xFF984061.toInt(),
        0xFF795548.toInt(),
        0xFF526000.toInt(),
        0xFF00838F.toInt(),
        0xFF424242.toInt(),
        0xFF7B4DFF.toInt()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "‹",
                fontSize = 34.sp,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(end = 16.dp)
            )
            Column {
                Text(
                    "Настройки оформления",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "Настрой календарь под себя",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        SettingsSection("Внешний вид")

        OptionGroup(
            title = "Тема приложения",
            selected = settings.theme,
            options = listOf(
                "SYSTEM" to "Системная",
                "LIGHT" to "Светлая",
                "DARK" to "Тёмная",
                "AMOLED" to "AMOLED"
                "NOTHING" to "Nothing OS" 
            ),
            onSelect = { value ->
                update { it.copy(theme = value) }
            }
        )

        Text("Акцентный цвет", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            accentColors.forEach { colorValue ->
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(colorValue), CircleShape)
                        .clickable {
                            update { it.copy(accentColor = colorValue) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (settings.accentColor == colorValue) {
                        Text("✓", color = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Прозрачность элементов: ${(settings.transparency * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = settings.transparency,
            onValueChange = { value ->
                update { it.copy(transparency = value) }
            },
            valueRange = 0.3f..1f
        )

        Text(
            "Скругление карточек: ${settings.cardRadius} dp",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = settings.cardRadius.toFloat(),
            onValueChange = { value ->
                update { it.copy(cardRadius = value.toInt()) }
            },
            valueRange = 0f..40f
        )

        OptionGroup(
            title = "Размер карточек",
            selected = settings.cardSize,
            options = listOf(
                "COMPACT" to "Компактный",
                "NORMAL" to "Обычный",
                "LARGE" to "Большой"
            ),
            onSelect = { value ->
                update { it.copy(cardSize = value) }
            }
        )

        SettingsSection("Календарь")

        OptionGroup(
            title = "Стиль сетки",
            selected = settings.gridStyle,
            options = listOf(
                "MODERN" to "Современный",
                "CLASSIC" to "Классический",
                "MINIMAL" to "Минималистичный"
            ),
            onSelect = { value ->
                update { it.copy(gridStyle = value) }
            }
        )

        OptionGroup(
            title = "Первый день недели",
            selected = settings.firstDayOfWeek,
            options = listOf(
                "MONDAY" to "Понедельник",
                "SUNDAY" to "Воскресенье",
                "SATURDAY" to "Суббота"
            ),
            onSelect = { value ->
                update { it.copy(firstDayOfWeek = value) }
            }
        )

        SettingsSwitch(
            title = "Показывать выходные",
            checked = settings.showWeekends,
            onCheckedChange = { value ->
                update { it.copy(showWeekends = value) }
            }
        )

        SettingsSection("Интерфейс")

        OptionGroup(
            title = "Нижняя навигация",
            selected = settings.navigationStyle,
            options = listOf(
                "PILL" to "Плавающая",
                "CLASSIC" to "Классическая",
                "MINIMAL" to "Минималистичная"
            ),
            onSelect = { value ->
                update { it.copy(navigationStyle = value) }
            }
        )

        OptionGroup(
            title = "Плотность интерфейса",
            selected = settings.density,
            options = listOf(
                "COMPACT" to "Компактная",
                "NORMAL" to "Обычная",
                "COMFORTABLE" to "Свободная"
            ),
            onSelect = { value ->
                update { it.copy(density = value) }
            }
        )

        OptionGroup(
            title = "Размер кнопки FAB",
            selected = settings.fabSize,
            options = listOf(
                "SMALL" to "Маленькая",
                "NORMAL" to "Обычная",
                "LARGE" to "Большая"
            ),
            onSelect = { value ->
                update { it.copy(fabSize = value) }
            }
        )

        SettingsSection("Анимации")

        OptionGroup(
            title = "Стиль анимаций",
            selected = settings.animationStyle,
            options = listOf(
                "SPRING" to "Пружинная",
                "SMOOTH" to "Плавная",
                "NONE" to "Без анимаций"
            ),
            onSelect = { value ->
                update { it.copy(animationStyle = value) }
            }
        )

        Text(
            "Скорость анимаций: ${"%.1f".format(settings.animationSpeed)}x",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = settings.animationSpeed,
            onValueChange = { value ->
                update { it.copy(animationSpeed = value) }
            },
            valueRange = 0.5f..2f
        )

        SettingsSection("Дата и время")

        OptionGroup(
            title = "Формат времени",
            selected = settings.timeFormat,
            options = listOf(
                "24H" to "24 часа",
                "12H" to "12 часов"
            ),
            onSelect = { value ->
                update { it.copy(timeFormat = value) }
            }
        )

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = {
                scope.launch { repository.reset() }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сбросить все настройки")
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SettingsSection(title: String) {
    Spacer(Modifier.height(24.dp))
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary
    )
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp)
    )
}

@Composable
private fun OptionGroup(
    title: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium
        )

        options.forEach { (value, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(value) }
                    .padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == value,
                    onClick = { onSelect(value) }
                )
                Text(label)
            }
        }
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
} 
