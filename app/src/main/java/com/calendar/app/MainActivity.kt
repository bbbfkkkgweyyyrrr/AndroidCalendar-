package com.calendar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.platform.LocalContext
import com.calendar.app.data.CalendarSettings
import com.calendar.app.data.SettingsRepository
import com.calendar.app.ui.calendar.EventEditorScreen
import com.calendar.app.ui.settings.SettingsScreen
import com.calendar.app.ui.theme.CalendarTheme
import com.calendar.app.ui.theme.CalendarThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalendarApp()
        }
    }
}

data class CalendarEvent(
    val id: Int,
    val title: String,
    val date: LocalDate,
    val time: String
)

@Composable
fun CalendarApp() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }

    val settings by repository.settings.collectAsState(
        initial = CalendarSettings()
    )

    var showSettings by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editorDate by remember { mutableStateOf(LocalDate.now()) }

    var events by remember {
        mutableStateOf(listOf<CalendarEvent>())
    }

    val themeMode = when (settings.theme) {
        "LIGHT" -> CalendarThemeMode.LIGHT
        "DARK" -> CalendarThemeMode.DARK
        "AMOLED" -> CalendarThemeMode.AMOLED
        "NOTHING" -> CalendarThemeMode.NOTHING
        else -> CalendarThemeMode.SYSTEM
    }

    CalendarTheme(
        mode = themeMode,
        seedColor = if (settings.theme == "NOTHING") {
            Color.White
        } else {
            Color(settings.accentColor)
        },
        useDynamicColor = settings.theme == "SYSTEM"
    ) {
        when {
            showSettings -> {
                SettingsScreen(
                    settings = settings,
                    repository = repository,
                    onBack = { showSettings = false }
                )
            }

            showEditor -> {
                EventEditorScreen(
                    initialDate = editorDate,
                    onBack = { showEditor = false },
                    onSave = { title, date ->
                        events = events + CalendarEvent(
                            id = (events.maxOfOrNull { it.id } ?: 0) + 1,
                            title = title,
                            date = date,
                            time = "12:00"
                        )
                        showEditor = false
                    }
                )
            }

            else -> {
                CalendarMainScreen(
                    settings = settings,
                    events = events,
                    onDeleteEvent = { id ->
                        events = events.filterNot { it.id == id }
                    },
                    onOpenSettings = { showSettings = true },
                    onAddEvent = { date ->
                        editorDate = date
                        showEditor = true
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarMainScreen(
    settings: CalendarSettings,
    events: List<CalendarEvent>,
    onDeleteEvent: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onAddEvent: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val scheme = MaterialTheme.colorScheme

    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(today) }

    val radius = settings.cardRadius.coerceIn(0, 40).dp
    val alpha = settings.transparency.coerceIn(0.3f, 1f)

    val cardShape = RoundedCornerShape(radius)

    val firstDay = when (settings.firstDayOfWeek) {
        "SUNDAY" -> DayOfWeek.SUNDAY
        "SATURDAY" -> DayOfWeek.SATURDAY
        else -> DayOfWeek.MONDAY
    }

    val allDays = (0..6).map {
        firstDay.plus(it.toLong())
    }

    val visibleDays = if (settings.showWeekends) {
        allDays
    } else {
        allDays.filter {
            it != DayOfWeek.SATURDAY &&
                it != DayOfWeek.SUNDAY
        }
    }

    val weekdayNames = visibleDays.map {
        it.getDisplayName(
            TextStyle.SHORT,
            Locale("ru")
        ).replaceFirstChar { char ->
            char.uppercase()
        }
    }

    val firstDate = month.atDay(1)

    val offset = visibleDays.indexOf(firstDate.dayOfWeek)
        .let { if (it >= 0) it else 0 }

    val visibleDates = (1..month.lengthOfMonth())
        .map { month.atDay(it) }
        .filter {
            settings.showWeekends ||
                (it.dayOfWeek != DayOfWeek.SATURDAY &&
                    it.dayOfWeek != DayOfWeek.SUNDAY)
        }

    val cells = List(offset) { null } + visibleDates

    val cellAspect = when (settings.cardSize) {
        "COMPACT" -> 1.25f
        "LARGE" -> 0.78f
        else -> 1f
    }

    val eventPadding = when (settings.cardSize) {
        "COMPACT" -> 10.dp
        "LARGE" -> 22.dp
        else -> 16.dp
    }

    val fabSize = when (settings.fabSize) {
        "SMALL" -> 48.dp
        "LARGE" -> 68.dp
        else -> 56.dp
    }

    val displayedEvents = events.filter {
        it.date == selectedDate
    }

    Scaffold(
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.background
                ),
                title = {
                    Column {
                        Text(
                            if (settings.theme == "NOTHING") {
                                "CALENDAR"
                            } else {
                                "Мой календарь"
                            },
                            fontWeight = FontWeight.Bold,
                            color = scheme.onBackground
                        )

                        Text(
                            if (settings.theme == "NOTHING") {
                                "ORGANIZE YOUR TIME"
                            } else {
                                "Планируй своё время"
                            },
                            fontSize = 12.sp,
                            color = scheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        month = YearMonth.now()
                        selectedDate = today
                    }) {
                        Icon(
                            Icons.Default.Today,
                            "Сегодня",
                            tint = scheme.onSurface
                        )
                    }

                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Default.Settings,
                            "Настройки",
                            tint = scheme.onSurface
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddEvent(selectedDate) },
                modifier = Modifier.size(fabSize),
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
                shape = if (settings.theme == "NOTHING") {
                    RoundedCornerShape(18.dp)
                } else {
                    CircleShape
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    "Добавить событие",
                    modifier = Modifier.size(
                        if (settings.fabSize == "LARGE") 30.dp else 24.dp
                    )
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    month.month.getDisplayName(
                        TextStyle.FULL_STANDALONE,
                        Locale("ru")
                    ).replaceFirstChar { it.uppercase() } +
                        " ${month.year}",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground
                )

                Row {
                    IconButton(onClick = {
                        month = month.minusMonths(1)
                    }) {
                        Icon(Icons.Default.ArrowBack, "Предыдущий месяц")
                    }

                    IconButton(onClick = {
                        month = month.plusMonths(1)
                    }) {
                        Icon(Icons.Default.ArrowForward, "Следующий месяц")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {
                weekdayNames.forEach { day ->
                    Box(
                        Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            day,
                            color = scheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            val gridColumns = visibleDays.size

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    if (settings.density == "COMPACT") 3.dp
                    else if (settings.density == "COMFORTABLE") 11.dp
                    else 6.dp
                )
            ) {
                cells.chunked(gridColumns).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        (week + List(gridColumns - week.size) { null })
                            .forEach { date ->

                                val isSelected = date == selectedDate
                                val isToday = date == today
                                val hasEvents = date != null &&
                                    events.any { it.date == date }

                                val shape = when (settings.gridStyle) {
                                    "MINIMAL" -> CircleShape
                                    "ROUNDED" -> RoundedCornerShape(12.dp)
                                    else -> CircleShape
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(cellAspect)
                                        .padding(2.dp)
                                        .background(
                                            color = when {
                                                date == null -> Color.Transparent
                                                isSelected -> scheme.primary
                                                isToday -> scheme.primaryContainer
                                                    .copy(alpha = alpha)
                                                else -> Color.Transparent
                                            },
                                            shape = shape
                                        )
                                        .clickable(enabled = date != null) {
                                            selectedDate = date!!
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (date != null) {
                                        Column(
                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                "${date.dayOfMonth}",
                                                color = when {
                                                    isSelected ->
                                                        scheme.onPrimary
                                                    isToday ->
                                                        scheme.onPrimaryContainer
                                                    else ->
                                                        scheme.onSurface
                                                },
                                                fontWeight = if (
                                                    isToday || isSelected
                                                ) FontWeight.Bold
                                                else FontWeight.Normal
                                            )

                                            if (hasEvents) {
                                                Spacer(
                                                    Modifier.height(3.dp)
                                                )

                                                Box(
                                                    Modifier
                                                        .size(4.dp)
                                                        .background(
                                                            scheme.tertiary,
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

            Spacer(Modifier.height(20.dp))

            Text(
                selectedDate.format(
                    DateTimeFormatter.ofPattern(
                        "d MMMM, EEEE",
                        Locale("ru")
                    )
                ).replaceFirstChar { it.uppercase() },
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onBackground
            )

            Spacer(Modifier.height(12.dp))

            if (displayedEvents.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            null,
                            modifier = Modifier.size(48.dp),
                            tint = scheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "На этот день событий нет",
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(displayedEvents, key = { it.id }) { event ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = cardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = scheme.surfaceVariant
                                    .copy(alpha = alpha)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(eventPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    val formattedTime = runCatching {
                                        val time = LocalTime.parse(event.time)

                                        if (settings.timeFormat == "12H") {
                                            time.format(
                                                DateTimeFormatter.ofPattern(
                                                    "h:mm a",
                                                    Locale("en")
                                                )
                                            )
                                        } else {
                                            time.format(
                                                DateTimeFormatter.ofPattern(
                                                    "HH:mm"
                                                )
                                            )
                                        }
                                    }.getOrDefault(event.time)

                                    Text(
                                        formattedTime,
                                        color = scheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        event.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = scheme.onSurface
                                    )
                                }

                                IconButton(onClick = {
                                    onDeleteEvent(event.id)
                                }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        "Удалить",
                                        tint = scheme.onSurface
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
