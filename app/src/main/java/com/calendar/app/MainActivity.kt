package com.calendar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calendar.app.data.CalendarEvent
import com.calendar.app.data.CalendarSettings
import com.calendar.app.data.EventRepository
import com.calendar.app.data.SettingsRepository
import com.calendar.app.ui.localization.AppLanguage
import com.calendar.app.ui.localization.LocalAppStrings
import com.calendar.app.ui.localization.ProvideAppStrings
import com.calendar.app.ui.settings.SettingsScreen
import com.calendar.app.ui.theme.CalendarTheme
import com.calendar.app.ui.theme.CalendarThemeMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalendarApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settingsRepository = remember(context) { SettingsRepository(context) }
    val eventRepository = remember(context) { EventRepository(context) }
    val settings by settingsRepository.settings.collectAsState(
        initial = CalendarSettings()
    )
    val events by eventRepository.events.collectAsState()

    val themeMode = when (settings.theme) {
        "LIGHT" -> CalendarThemeMode.LIGHT
        "DARK" -> CalendarThemeMode.DARK
        "AMOLED" -> CalendarThemeMode.AMOLED
        "NOTHING" -> CalendarThemeMode.NOTHING
        else -> CalendarThemeMode.SYSTEM
    }

    CalendarTheme(
        mode = themeMode,
        seedColor = Color(settings.accentColor),
        useDynamicColor = settings.theme == "SYSTEM"
    ) {
        ProvideAppStrings(AppLanguage.fromName(settings.language)) {
            val strings = LocalAppStrings.current
            var showSettings by remember { mutableStateOf(false) }
            var showAddDialog by remember { mutableStateOf(false) }
            var title by remember { mutableStateOf("") }
            var time by remember { mutableStateOf("12:00") }
            var month by remember { mutableStateOf(YearMonth.now()) }
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }

            AnimatedContent(
                targetState = showSettings,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "main_screen_transition"
            ) { settingsVisible ->
                if (settingsVisible) {
                    SettingsScreen(
                        settings = settings,
                        repository = settingsRepository,
                        onBack = { showSettings = false }
                    )
                } else {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(
                                            strings.calendar,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Планируй своё время",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(onClick = {
                                        month = YearMonth.now()
                                        selectedDate = LocalDate.now()
                                    }) {
                                        Icon(Icons.Default.Today, strings.today)
                                    }
                                    IconButton(onClick = { showSettings = true }) {
                                        Icon(Icons.Default.Settings, strings.settings)
                                    }
                                }
                            )
                        },
                        floatingActionButton = {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    title = ""
                                    time = "12:00"
                                    showAddDialog = true
                                },
                                icon = { Icon(Icons.Default.Add, null) },
                                text = { Text(strings.newEvent) }
                            )
                        }
                    ) { padding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    month.month.getDisplayName(
                                        TextStyle.FULL_STANDALONE,
                                        AppLanguage.fromName(settings.language).toLocale()
                                    ).replaceFirstChar { it.uppercase() } + " ${month.year}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Row {
                                    IconButton(onClick = { month = month.minusMonths(1) }) {
                                        Icon(Icons.Default.ChevronLeft, "Предыдущий месяц")
                                    }
                                    IconButton(onClick = { month = month.plusMonths(1) }) {
                                        Icon(Icons.Default.ChevronRight, "Следующий месяц")
                                    }
                                }
                            }

                            MonthCalendar(
                                month = month,
                                selectedDate = selectedDate,
                                events = events,
                                firstDayOfWeek = settings.firstDayOfWeek,
                                showWeekends = settings.showWeekends,
                                locale = AppLanguage.fromName(settings.language).toLocale(),
                                onSelectDate = { selectedDate = it }
                            )

                            Spacer(Modifier.height(18.dp))
                            Text(
                                selectedDate.format(
                                    DateTimeFormatter.ofPattern(
                                        "d MMMM, EEEE",
                                        AppLanguage.fromName(settings.language).toLocale()
                                    )
                                ).replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(10.dp))

                            val dayEvents = events
                                .filter { it.date == selectedDate }
                                .sortedBy { it.time }

                            if (dayEvents.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            modifier = Modifier.size(42.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "На этот день событий нет",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 90.dp)
                                ) {
                                    items(dayEvents, key = { it.id }) { event ->
                                        EventCard(
                                            event = event,
                                            onDelete = { eventRepository.deleteEvent(event.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showAddDialog) {
                        AlertDialog(
                            onDismissRequest = { showAddDialog = false },
                            title = { Text(strings.newEvent) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = { Text("Название") },
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = time,
                                        onValueChange = { time = it },
                                        label = { Text("Время (ЧЧ:ММ)") },
                                        singleLine = true
                                    )
                                    Text(
                                        selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    enabled = title.isNotBlank(),
                                    onClick = {
                                        val validTime = Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$").matches(time)
                                        if (validTime) {
                                            eventRepository.addEvent(
                                                CalendarEvent(
                                                    id = (events.maxOfOrNull { it.id } ?: 0) + 1,
                                                    title = title.trim(),
                                                    date = selectedDate,
                                                    time = time
                                                )
                                            )
                                            showAddDialog = false
                                        }
                                    }
                                ) { Text(strings.save) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showAddDialog = false }) {
                                    Text(strings.cancel)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCalendar(
    month: YearMonth,
    selectedDate: LocalDate,
    events: List<CalendarEvent>,
    firstDayOfWeek: String,
    showWeekends: Boolean,
    locale: Locale,
    onSelectDate: (LocalDate) -> Unit
) {
    val start = when (firstDayOfWeek) {
        "SUNDAY" -> 7
        "SATURDAY" -> 6
        else -> 1
    }
    val labels = (0..6).map { offset ->
        val day = ((start - 1 + offset) % 7) + 1
        java.time.DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() }
    }
    val visibleIndexes = if (showWeekends) {
        (0..6).toList()
    } else {
        (0..6).filter { offset ->
            val dayOfWeek = ((start - 1 + offset) % 7) + 1
            dayOfWeek in 1..5
        }
    }
    val firstOffset = (month.atDay(1).dayOfWeek.value - start + 7) % 7
    val total = firstOffset + month.lengthOfMonth()
    val rowCount = (total + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth()) {
            visibleIndexes.forEach { index ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        labels[index],
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        repeat(rowCount) { row ->
            Row(Modifier.fillMaxWidth()) {
                visibleIndexes.forEach { column ->
                    val day = row * 7 + column - firstOffset + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .background(
                                when {
                                    day !in 1..month.lengthOfMonth() -> Color.Transparent
                                    month.atDay(day) == selectedDate -> MaterialTheme.colorScheme.primary
                                    month.atDay(day) == LocalDate.now() -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                CircleShape
                            )
                            .clickable(enabled = day in 1..month.lengthOfMonth()) {
                                onSelectDate(month.atDay(day))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (day in 1..month.lengthOfMonth()) {
                            val date = month.atDay(day)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$day",
                                    color = if (date == selectedDate) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal
                                )
                                if (events.any { it.date == date }) {
                                    Box(
                                        Modifier
                                            .padding(top = 2.dp)
                                            .size(4.dp)
                                            .background(
                                                if (date == selectedDate) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.tertiary,
                                                CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: CalendarEvent, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    event.time,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(event.title, style = MaterialTheme.typography.titleMedium)
                if (event.description.isNotBlank()) {
                    Text(
                        event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    event.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, "Удалить")
            }
        }
    }
}
