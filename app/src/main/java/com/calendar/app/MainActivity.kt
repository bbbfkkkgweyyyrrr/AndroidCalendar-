package com.calendar.app

import android.os.Bundle
import android.content.Intent
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.calendar.app.data.CalendarEvent
import com.calendar.app.data.CalendarSettings
import com.calendar.app.data.EventRepository
import com.calendar.app.data.SettingsRepository
import com.calendar.app.ui.localization.AppLanguage
import com.calendar.app.ui.localization.LocalAppStrings
import com.calendar.app.ui.localization.ProvideAppStrings
import com.calendar.app.ui.localization.translateUiText
import com.calendar.app.ui.settings.SettingsScreen
import com.calendar.app.ui.theme.CalendarTheme
import com.calendar.app.ui.theme.CalendarThemeMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Request high refresh rate when the device and system allow it.
        window.attributes = window.attributes.apply { preferredRefreshRate = 120f }
        setContent { CalendarApp() }
    }
}

private data class TodoItem(val id: Long, val title: String, val done: Boolean = false)

private enum class CalendarViewMode(val label: String) {
    MONTH("Месяц"), WEEK("Неделя"), DAY("День"), AGENDA("Список")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settingsRepository = remember(context) { SettingsRepository(context) }
    val eventRepository = remember(context) { EventRepository(context) }
    val settings by settingsRepository.settings.collectAsState(initial = CalendarSettings())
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
            val settingsScope = rememberCoroutineScope()
            val horizontalPadding = when (settings.density) {
                "COMPACT" -> 10.dp
                "COMFORTABLE" -> 22.dp
                else -> 16.dp
            }
            val itemSpacing = when (settings.density) {
                "COMPACT" -> 4.dp
                "COMFORTABLE" -> 12.dp
                else -> 8.dp
            }
            var showSettings by remember { mutableStateOf(false) }
            var selectedTab by remember { mutableIntStateOf(0) }
            val taskPreferences = remember(context) { context.getSharedPreferences("calendar_tasks", android.content.Context.MODE_PRIVATE) }
            val tasks = remember { mutableStateListOf<TodoItem>().apply {
                val storedTasks = taskPreferences.getString("items", "[]") ?: "[]"
                try {
                    val array = JSONArray(storedTasks)
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        add(TodoItem(item.optLong("id"), item.optString("title"), item.optBoolean("done")))
                    }
                } catch (_: Exception) {
                    // Preserve damaged data before a later save can replace it.
                    taskPreferences.edit().putString("items_corrupt_backup", storedTasks).apply()
                }
            } }
            fun saveTasks() { val array = JSONArray(); tasks.forEach { task -> array.put(JSONObject().put("id", task.id).put("title", task.title).put("done", task.done)) }; taskPreferences.edit().putString("items", array.toString()).apply() }
            var showAddDialog by remember { mutableStateOf(false) }
            var deleteCandidate by remember { mutableStateOf<CalendarEvent?>(null) }
            var deleteTaskCandidate by remember { mutableStateOf<TodoItem?>(null) }
            val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
            var editingEventId by remember { mutableStateOf<Int?>(null) }
            var showSearch by remember { mutableStateOf(false) }
            var showDatePicker by remember { mutableStateOf(false) }
            var searchQuery by remember { mutableStateOf("") }
            var title by remember { mutableStateOf("") }
            var time by remember { mutableStateOf(settings.defaultEventTime) }
            var description by remember { mutableStateOf("") }
            var category by remember { mutableStateOf(settings.defaultCategory) }
            var month by remember { mutableStateOf(YearMonth.now()) }
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            var viewMode by remember(settings.defaultView) { mutableStateOf(when (settings.defaultView) { "WEEK" -> CalendarViewMode.WEEK; "DAY" -> CalendarViewMode.DAY; "AGENDA" -> CalendarViewMode.AGENDA; else -> CalendarViewMode.MONTH }) }
             var quickFilter by remember { mutableStateOf("ALL") }

            val locale = AppLanguage.fromName(settings.language).toLocale()
            val duration = (300 / settings.animationSpeed).toInt().coerceIn(80, 900)
            val transition = when (settings.animationStyle) {
                "NONE" -> fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                "SPRING" -> (slideInHorizontally(initialOffsetX = { it / 10 }, animationSpec = spring(stiffness = (400f / settings.animationSpeed).coerceIn(100f, 900f))) + fadeIn(tween(duration / 2))) togetherWith
                    (slideOutHorizontally(targetOffsetX = { -it / 10 }, animationSpec = spring(stiffness = (400f / settings.animationSpeed).coerceIn(100f, 900f))) + fadeOut(tween(duration / 2)))
                else -> (slideInHorizontally(initialOffsetX = { it / 14 }, animationSpec = tween(duration)) + fadeIn(tween(duration))) togetherWith
                    (slideOutHorizontally(targetOffsetX = { -it / 14 }, animationSpec = tween(duration)) + fadeOut(tween(duration)))
            }

            AnimatedContent(
                targetState = showSettings,
                transitionSpec = { transition },
                label = "main_screen_transition"
            ) { settingsVisible ->
                if (settingsVisible) {
                    SettingsScreen(
                        settings = settings,
                        repository = settingsRepository,
                        onBack = { showSettings = false; selectedTab = 0 }
                    )
                } else {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(translateUiText(listOf("Календарь", "Задачи", "Статистика")[selectedTab.coerceIn(0, 2)], AppLanguage.fromName(settings.language)), fontWeight = FontWeight.Bold)
                                        Text(translateUiText("Планируй своё время", AppLanguage.fromName(settings.language)), style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                actions = {
                                    IconButton(onClick = { showSearch = !showSearch; searchQuery = "" }) {
                                        Icon(if (showSearch) Icons.Default.Close else Icons.Default.Search, translateUiText("Поиск", AppLanguage.fromName(settings.language)))
                                    }
                                    IconButton(onClick = {
                                        selectedDate = LocalDate.now()
                                        month = YearMonth.now()
                                        viewMode = CalendarViewMode.DAY
                                    }) { Icon(Icons.Default.Today, strings.today) }
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(Icons.Default.Event, translateUiText("Выбрать дату", AppLanguage.fromName(settings.language)))
                                    }
                                    IconButton(onClick = { showSettings = true }) {
                                        Icon(Icons.Default.Settings, strings.settings)
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            val navMinimal = settings.navigationStyle == "MINIMAL"
                            NavigationBar(
                                containerColor = if (settings.navigationStyle == "BAR") MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = if (settings.navigationStyle == "BAR") 3.dp else 0.dp
                            ) {
                                NavigationBarItem(selected = selectedTab == 0 && !showSettings, onClick = { showSettings = false; selectedTab = 0 }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = if (navMinimal) null else ({ Text(translateUiText("Календарь", AppLanguage.fromName(settings.language))) }), colors = NavigationBarItemDefaults.colors(indicatorColor = if (settings.navigationStyle == "PILL") MaterialTheme.colorScheme.secondaryContainer else Color.Transparent))
                                NavigationBarItem(selected = selectedTab == 1 && !showSettings, onClick = { showSettings = false; selectedTab = 1 }, icon = { Icon(Icons.Default.Event, null) }, label = if (navMinimal) null else ({ Text(translateUiText("Задачи", AppLanguage.fromName(settings.language))) }), colors = NavigationBarItemDefaults.colors(indicatorColor = if (settings.navigationStyle == "PILL") MaterialTheme.colorScheme.secondaryContainer else Color.Transparent))
                                NavigationBarItem(selected = selectedTab == 2 && !showSettings, onClick = { showSettings = false; selectedTab = 2 }, icon = { Icon(Icons.Default.Today, null) }, label = if (navMinimal) null else ({ Text(translateUiText("Статистика", AppLanguage.fromName(settings.language))) }), colors = NavigationBarItemDefaults.colors(indicatorColor = if (settings.navigationStyle == "PILL") MaterialTheme.colorScheme.secondaryContainer else Color.Transparent))
                                NavigationBarItem(selected = showSettings, onClick = { showSettings = true }, icon = { Icon(Icons.Default.Settings, null) }, label = if (navMinimal) null else ({ Text(strings.settings) }), colors = NavigationBarItemDefaults.colors(indicatorColor = if (settings.navigationStyle == "PILL") MaterialTheme.colorScheme.secondaryContainer else Color.Transparent))
                            }
                        },
                        floatingActionButton = {
                            if (selectedTab == 0 && !showSettings) {
                                val openEditor = {
                                    editingEventId = null
                                    title = ""
                                    time = settings.defaultEventTime.takeIf { Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$").matches(it) } ?: "09:00"
                                    description = ""
                                    category = settings.defaultCategory
                                    showAddDialog = true
                                }
                                when (settings.fabSize) {
                                    "SMALL" -> FloatingActionButton(onClick = openEditor) { Icon(Icons.Default.Add, strings.newEvent) }
                                    "LARGE" -> ExtendedFloatingActionButton(onClick = openEditor, icon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(28.dp)) }, text = { Text(strings.newEvent, style = MaterialTheme.typography.titleMedium) }, modifier = Modifier.height(64.dp))
                                    else -> ExtendedFloatingActionButton(onClick = openEditor, icon = { Icon(Icons.Default.Add, null) }, text = { Text(strings.newEvent) })
                                }
                            }
                        }
                    ) { padding ->
                        Column(
                            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = horizontalPadding)
                        ) {
                            if (selectedTab == 1) {
                                TasksTab(
                                    tasks = tasks,
                                    language = settings.language,
                                    showCompleted = settings.showCompletedTasks,
                                    cardRadius = settings.cardRadius,
                                    transparency = settings.transparency,
                                    cardSize = settings.cardSize,
                                    density = settings.density,
                                    onAdd = {
                                        tasks.add(TodoItem(System.currentTimeMillis(), it))
                                        saveTasks()
                                        if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                    },
                                    onToggle = { id ->
                                        val index = tasks.indexOfFirst { it.id == id }
                                        if (index >= 0) tasks[index] = tasks[index].copy(done = !tasks[index].done)
                                        saveTasks()
                                        if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                    },
                                    onDelete = { id ->
                                        val task = tasks.firstOrNull { it.id == id }
                                        if (settings.confirmDelete && task != null) deleteTaskCandidate = task
                                        else { tasks.removeAll { it.id == id }; saveTasks() }
                                        if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                    }
                                )
                            } else if (selectedTab == 2) {
                                StatisticsTab(events, tasks, settings)
                            } else {
                            if (showSearch) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    singleLine = true,
                                    label = { Text(strings.search) },
                                    trailingIcon = {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, "Очистить поиск")
                                        }
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    when (viewMode) {
                                        CalendarViewMode.DAY -> selectedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
                                        CalendarViewMode.WEEK -> translateUiText("Неделя", AppLanguage.fromName(settings.language)) + " · " + selectedDate.format(DateTimeFormatter.ofPattern("d MMM", locale))
                                        CalendarViewMode.AGENDA -> translateUiText("Все события", AppLanguage.fromName(settings.language))
                                        CalendarViewMode.MONTH -> month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                                            .replaceFirstChar { it.uppercase() } + " ${month.year}"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    when (viewMode) {
                                        CalendarViewMode.DAY -> selectedDate = selectedDate.minusDays(1)
                                        CalendarViewMode.WEEK -> selectedDate = selectedDate.minusWeeks(1)
                                        CalendarViewMode.MONTH -> {
                                            month = month.minusMonths(1)
                                            selectedDate = month.atDay(selectedDate.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
                                        }
                                        CalendarViewMode.AGENDA -> selectedDate = selectedDate.minusMonths(1)
                                    }
                                    month = YearMonth.from(selectedDate)
                                }) { Icon(Icons.Default.ChevronLeft, "Назад") }
                                IconButton(onClick = {
                                    when (viewMode) {
                                        CalendarViewMode.DAY -> selectedDate = selectedDate.plusDays(1)
                                        CalendarViewMode.WEEK -> selectedDate = selectedDate.plusWeeks(1)
                                        CalendarViewMode.MONTH -> {
                                            month = month.plusMonths(1)
                                            selectedDate = month.atDay(selectedDate.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
                                        }
                                        CalendarViewMode.AGENDA -> selectedDate = selectedDate.plusMonths(1)
                                    }
                                    month = YearMonth.from(selectedDate)
                                }) { Icon(Icons.Default.ChevronRight, "Вперёд") }
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(selected = quickFilter == "ALL", onClick = { quickFilter = "ALL" }, label = { Text(translateUiText("Все", AppLanguage.fromName(settings.language))) })
                FilterChip(selected = quickFilter == "TODAY", onClick = { quickFilter = "TODAY"; selectedDate = LocalDate.now(); viewMode = CalendarViewMode.DAY }, label = { Text(strings.today) })
                FilterChip(selected = quickFilter == "TOMORROW", onClick = { quickFilter = "TOMORROW"; selectedDate = LocalDate.now().plusDays(1); viewMode = CalendarViewMode.DAY }, label = { Text(strings.tomorrow) })
                FilterChip(selected = quickFilter == "WEEK", onClick = { quickFilter = "WEEK"; selectedDate = LocalDate.now(); viewMode = CalendarViewMode.WEEK }, label = { Text(translateUiText("7 дней", AppLanguage.fromName(settings.language))) })
            }
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                CalendarViewMode.entries.forEachIndexed { index, mode ->
                                    SegmentedButton(
                                        selected = viewMode == mode,
                                        onClick = { viewMode = mode },
                                        shape = SegmentedButtonDefaults.itemShape(index, CalendarViewMode.entries.size)
                                    ) { Text(mode.label) }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            if (viewMode == CalendarViewMode.MONTH) {
                                AnimatedContent(
                                    targetState = month,
                                    transitionSpec = {
                                        if (targetState > initialState) {
                                            slideInVertically { it / 3 } togetherWith slideOutVertically { -it / 3 }
                                        } else {
                                            slideInVertically { -it / 3 } togetherWith slideOutVertically { it / 3 }
                                        }
                                    },
                                    label = "vertical_month_transition"
                                ) { displayedMonth ->
                                    MonthCalendar(
                                        month = displayedMonth,
                                        selectedDate = selectedDate,
                                        events = events,
                                        firstDayOfWeek = settings.firstDayOfWeek,
                                        showWeekends = settings.showWeekends,
                                        gridStyle = settings.gridStyle,
                                        cardSize = settings.cardSize,
                                        cardRadius = settings.cardRadius,
                                        density = settings.density,
                                        locale = locale,
                                        onSelectDate = { selectedDate = it; viewMode = CalendarViewMode.DAY },
                                        onMonthSwipe = { direction ->
                                            val nextMonth = month.plusMonths(direction.toLong())
                                            month = nextMonth
                                            selectedDate = nextMonth.atDay(selectedDate.dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth()))
                                        }
                                    )
                                }
                            }

                            val rangeStart = when (viewMode) {
                                CalendarViewMode.DAY -> selectedDate
                                CalendarViewMode.WEEK -> {
                                    val first = when (settings.firstDayOfWeek) {
                                        "SUNDAY" -> java.time.DayOfWeek.SUNDAY
                                        "SATURDAY" -> java.time.DayOfWeek.SATURDAY
                                        else -> java.time.DayOfWeek.MONDAY
                                    }
                                    selectedDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(first))
                                }
                                CalendarViewMode.MONTH -> month.atDay(1)
                                CalendarViewMode.AGENDA -> LocalDate.MIN
                            }
                            val rangeEnd = when (viewMode) {
                                CalendarViewMode.DAY -> selectedDate
                                CalendarViewMode.WEEK -> rangeStart.plusDays(6)
                                CalendarViewMode.MONTH -> month.atEndOfMonth()
                                CalendarViewMode.AGENDA -> LocalDate.MAX
                            }
                            val filterStart = when (quickFilter) {
                "TODAY" -> LocalDate.now()
                "TOMORROW" -> LocalDate.now().plusDays(1)
                "WEEK" -> LocalDate.now()
                else -> rangeStart
            }
            val filterEnd = when (quickFilter) {
                "TODAY", "TOMORROW" -> filterStart
                "WEEK" -> filterStart.plusDays(6)
                else -> rangeEnd
            }
            val visibleEvents = remember(events, filterStart, filterEnd, settings.hidePastEvents, searchQuery, settings.sortEventsBy, locale) {
                events.filter { event ->
                    event.date >= filterStart && event.date <= filterEnd &&
                        (!settings.hidePastEvents || event.date >= LocalDate.now()) &&
                        (searchQuery.isBlank() || event.title.contains(searchQuery, true) ||
                            event.description.contains(searchQuery, true) || event.category.contains(searchQuery, true))
                }.let { list ->
                    when (settings.sortEventsBy) {
                        "TITLE" -> list.sortedBy { it.title.lowercase(locale) }
                        "CATEGORY" -> list.sortedWith(compareBy<CalendarEvent> { it.category.lowercase(locale) }.thenBy { it.date }.thenBy { it.time })
                        else -> list.sortedWith(compareBy<CalendarEvent> { it.date }.thenBy { it.time })
                    }
                }
            }

                            if (viewMode == CalendarViewMode.MONTH) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    selectedDate.format(DateTimeFormatter.ofPattern("d MMMM, EEEE", locale))
                                        .replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = {
                                    val next = when (settings.sortEventsBy) {
                                        "TIME" -> "TITLE"
                                        "TITLE" -> "CATEGORY"
                                        else -> "TIME"
                                    }
                                    settingsScope.launch { settingsRepository.update { current -> current.copy(sortEventsBy = next) } }
                                }) {
                                    Text(when (settings.sortEventsBy) { "TITLE" -> "По названию"; "CATEGORY" -> "По категории"; else -> "По времени" })
                                }
                                TextButton(onClick = {
                                    val shareText = visibleEvents.joinToString("\n") { "${it.date} ${it.time} — ${it.title}" }
                                    if (shareText.isBlank()) Toast.makeText(context, "Нет событий", Toast.LENGTH_SHORT).show()
                                    else {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Расписание")
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Поделиться расписанием"))
                                    }
                                }) { Text(translateUiText("Поделиться", AppLanguage.fromName(settings.language))) }
                                TextButton(onClick = { quickFilter = "ALL"; searchQuery = "" }) { Text(translateUiText("Сбросить фильтры", AppLanguage.fromName(settings.language))) }
                            }
                            if (visibleEvents.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(42.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            if (searchQuery.isNotBlank()) translateUiText("Ничего не найдено", AppLanguage.fromName(settings.language)) else translateUiText("Событий нет", AppLanguage.fromName(settings.language)),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        TextButton(onClick = {
                                            title = ""; time = settings.defaultEventTime.takeIf { Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$").matches(it) } ?: "09:00"; description = ""; category = settings.defaultCategory
                                            showAddDialog = true
                                        }) { Text(translateUiText("Добавить событие", AppLanguage.fromName(settings.language))) }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
                                ) {
                                    items(visibleEvents, key = { it.id }) { event ->
                                        EventCard(
                                            event = event,
                                            language = settings.language,
                                            locale = locale,
                                            timeFormat = settings.timeFormat,
                                            transparency = settings.transparency,
                                            cardRadius = settings.cardRadius,
                                            cardSize = settings.cardSize,
                                            density = settings.density,
                                            showDescription = settings.showEventDescriptions,
                                            showCategory = settings.showEventCategories,
                                            showTime = settings.showEventTime,
                                            showDate = settings.showEventDate,
                                            onDelete = {
                                                if (settings.confirmDelete) deleteCandidate = event
                                                else eventRepository.deleteEvent(event.id)
                                                if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                            },
                                            onEdit = {
                                                editingEventId = event.id
                                                title = event.title
                                                time = event.time
                                                description = event.description
                                                category = event.category
                                                selectedDate = event.date
                                                month = YearMonth.from(event.date)
                                                showAddDialog = true
                                            },
                                            onDuplicate = {
                                                eventRepository.addEvent(event.copy(id = (events.maxOfOrNull { it.id } ?: 0) + 1))
                                                Toast.makeText(context, "Событие скопировано", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }

            if (deleteTaskCandidate != null) {
                val candidateTask = deleteTaskCandidate!!
                AlertDialog(
                    onDismissRequest = { deleteTaskCandidate = null },
                    title = { Text("Удалить задачу?") },
                    text = { Text("Удалить «" + candidateTask.title + "»?") },
                    confirmButton = {
                        TextButton(onClick = {
                            tasks.removeAll { it.id == candidateTask.id }
                            saveTasks()
                            deleteTaskCandidate = null
                        }) { Text("Удалить") }
                    },
                    dismissButton = { TextButton(onClick = { deleteTaskCandidate = null }) { Text("Отмена") } }
                )
            }

            if (deleteCandidate != null) {
                val candidate = deleteCandidate!!
                AlertDialog(
                    onDismissRequest = { deleteCandidate = null },
                    title = { Text("Удалить событие?") },
                    text = { Text("Вы действительно хотите удалить выбранное событие?") },
                    confirmButton = {
                        TextButton(onClick = {
                            eventRepository.deleteEvent(candidate.id)
                            if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            deleteCandidate = null
                        }) { Text("Удалить") }
                    },
                    dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("Отмена") } }
                )
            }

            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text(if (editingEventId == null) strings.newEvent else "Редактировать событие") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(title, { title = it }, label = { Text("Название") }, singleLine = true)
                            OutlinedTextField(time, { time = it }, label = { Text("Время (ЧЧ:ММ)") }, singleLine = true)
                            OutlinedTextField(description, { description = it }, label = { Text("Описание") }, minLines = 2)
                            OutlinedTextField(category, { category = it }, label = { Text("Категория") }, singleLine = true)
                            Text(selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = title.isNotBlank() && Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$").matches(time),
                            onClick = {
                                val edited = CalendarEvent(
                                    id = editingEventId ?: ((events.maxOfOrNull { it.id } ?: 0) + 1),
                                    title = title.trim(),
                                    date = selectedDate,
                                    time = time,
                                    description = description.trim(),
                                    category = category.trim().ifBlank { settings.defaultCategory }
                                )
                                if (editingEventId == null) eventRepository.addEvent(edited)
                                else eventRepository.updateEvent(edited)
                                if (settings.hapticFeedback) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                editingEventId = null
                                showAddDialog = false
                                viewMode = CalendarViewMode.DAY
                            }
                        ) { Text(strings.save) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
                    }
                )
            }

            if (showDatePicker) {
                val pickerState = rememberDatePickerState(
                    initialSelectedDateMillis = selectedDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            pickerState.selectedDateMillis?.let {
                                selectedDate = java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneOffset.UTC).toLocalDate()
                                month = YearMonth.from(selectedDate)
                            }
                            showDatePicker = false
                        }) { Text("Выбрать") }
                    },
                    dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Отмена") } }
                ) { DatePicker(state = pickerState) }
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
    gridStyle: String,
    cardSize: String,
    cardRadius: Int,
    density: String,
    locale: Locale,
    onSelectDate: (LocalDate) -> Unit,
    onMonthSwipe: (Int) -> Unit
) {
    val verticalDrag = remember { floatArrayOf(0f) }
    val start = when (firstDayOfWeek) { "SUNDAY" -> 7; "SATURDAY" -> 6; else -> 1 }
    val labels = remember(firstDayOfWeek, locale) {
        (0..6).map { offset ->
            java.time.DayOfWeek.of(((start - 1 + offset) % 7) + 1)
                .getDisplayName(TextStyle.SHORT, locale).replaceFirstChar { it.uppercase() }
        }
    }
    val eventDates = remember(events) { events.asSequence().map { it.date }.toHashSet() }
    val visibleIndexes = if (showWeekends) (0..6).toList() else (0..6).filter { offset ->
        ((start - 1 + offset) % 7) + 1 in 1..5
    }
    val firstOffset = (month.atDay(1).dayOfWeek.value - start + 7) % 7
    val rowCount = (firstOffset + month.lengthOfMonth() + 6) / 7

    val cellShape = when (gridStyle) {
        "MINIMAL" -> RoundedCornerShape(4.dp)
        "ROUNDED" -> RoundedCornerShape(cardRadius.dp)
        else -> CircleShape
    }
    val cellRatio = when (cardSize) {
        "COMPACT" -> 1.18f
        "LARGE" -> 0.84f
        else -> 1f
    }
    val cellGap = when (density) { "COMPACT" -> 2.dp; "COMFORTABLE" -> 8.dp; else -> 5.dp }
    Column(
        modifier = Modifier.pointerInput(month) {
            detectVerticalDragGestures(
                onDragEnd = {
                    when {
                        verticalDrag[0] > 55f -> onMonthSwipe(-1)
                        verticalDrag[0] < -55f -> onMonthSwipe(1)
                    }
                    verticalDrag[0] = 0f
                },
                onDragCancel = { verticalDrag[0] = 0f },
                onVerticalDrag = { change, dragAmount ->
                    verticalDrag[0] += dragAmount
                    change.consume()
                }
            )
        },
        verticalArrangement = Arrangement.spacedBy(cellGap)
    ) {
        Row(Modifier.fillMaxWidth()) {
            visibleIndexes.forEach { index ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(labels[index], style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        repeat(rowCount) { row ->
            Row(Modifier.fillMaxWidth()) {
                visibleIndexes.forEach { column ->
                    val day = row * 7 + column - firstOffset + 1
                    Box(
                        Modifier.weight(1f).aspectRatio(cellRatio).padding(2.dp)
                            .background(
                                when {
                                    day !in 1..month.lengthOfMonth() -> Color.Transparent
                                    month.atDay(day) == selectedDate -> MaterialTheme.colorScheme.primary
                                    month.atDay(day) == LocalDate.now() -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                }, cellShape
                            )
                            .clickable(enabled = day in 1..month.lengthOfMonth()) { onSelectDate(month.atDay(day)) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (day in 1..month.lengthOfMonth()) {
                            val date = month.atDay(day)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$day", color = if (date == selectedDate) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal)
                                if (date in eventDates) {
                                    Box(Modifier.padding(top = 2.dp).size(4.dp).background(
                                        if (date == selectedDate) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.primary, CircleShape))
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
private fun EventCard(
    event: CalendarEvent,
    language: String,
    locale: Locale,
    timeFormat: String,
    transparency: Float,
    cardRadius: Int,
    cardSize: String,
    density: String,
    showDescription: Boolean,
    showCategory: Boolean,
    showTime: Boolean,
    showDate: Boolean,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit
) {
    val displayTime = remember(event.time, timeFormat) {
        try {
            val parsed = java.time.LocalTime.parse(event.time)
            parsed.format(DateTimeFormatter.ofPattern(if (timeFormat == "12H") "h:mm a" else "HH:mm", locale))
        } catch (_: Exception) { event.time }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cardRadius.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = transparency.coerceIn(0.3f, 1f)))
    ) {
        val horizontalCardPadding = when (density) { "COMPACT" -> 10.dp; "COMFORTABLE" -> 20.dp; else -> 16.dp }
        val verticalCardPadding = when (cardSize) { "COMPACT" -> 6.dp; "LARGE" -> 18.dp; else -> 12.dp }
        Row(Modifier.padding(horizontal = horizontalCardPadding, vertical = verticalCardPadding), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (showTime) Text(displayTime, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(event.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.clickable(onClick = onEdit))
                if (showDate) Text(event.date.format(DateTimeFormatter.ofPattern("d MMM", locale)),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showDescription && event.description.isNotBlank()) Text(event.description,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showCategory) Text(event.category, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
            TextButton(onClick = onEdit) { Text(translateUiText("Изменить", AppLanguage.fromName(language))) }
            TextButton(onClick = onDuplicate) { Text(translateUiText("Копия", AppLanguage.fromName(language))) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Удалить") }
        }
    }
}


@Composable
private fun TasksTab(
    tasks: List<TodoItem>,
    language: String,
    showCompleted: Boolean,
    cardRadius: Int,
    transparency: Float,
    cardSize: String,
    density: String,
    onAdd: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val visibleTasks = tasks.filter { showCompleted || !it.done }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(
            when (density) {
                "COMPACT" -> 4.dp
                "COMFORTABLE" -> 12.dp
                else -> 8.dp
            }
        ),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "tasks_header") {
            Column {
                Text(
                    translateUiText("Список дел", AppLanguage.fromName(language)),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${tasks.count { !it.done }} осталось · ${tasks.count { it.done }} выполнено",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Новая задача") }
                    )
                    Button(
                        enabled = draft.isNotBlank(),
                        onClick = {
                            onAdd(draft.trim())
                            draft = ""
                        }
                    ) {
                        Text("Добавить")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        if (visibleTasks.isEmpty()) {
            item(key = "tasks_empty") {
                Box(
                    Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (tasks.isEmpty()) "Задач пока нет" else "Нет активных задач",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(visibleTasks, key = { it.id }) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(cardRadius.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(
                            alpha = transparency.coerceIn(0.3f, 1f)
                        )
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(
                            horizontal = 12.dp,
                            vertical = when (cardSize) {
                                "COMPACT" -> 3.dp
                                "LARGE" -> 12.dp
                                else -> 6.dp
                            }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { onToggle(task.id) }
                        )
                        Text(
                            task.title,
                            modifier = Modifier.weight(1f),
                            color = if (task.done) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        IconButton(onClick = { onDelete(task.id) }) {
                            Icon(Icons.Default.DeleteOutline, "Удалить задачу")
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun StatisticsTab(events: List<CalendarEvent>, tasks: List<TodoItem>, settings: CalendarSettings) {
    val today = LocalDate.now()
    val todayCount = events.count { it.date == today }
    val upcoming = events.count { it.date >= today }
    val categories = events.groupingBy { it.category }.eachCount().toList().sortedByDescending { it.second }
    Column(Modifier.fillMaxSize().padding(top = 16.dp).verticalScroll(rememberScrollState())) {
        Text(translateUiText("Статистика", AppLanguage.fromName(settings.language)), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(translateUiText("Сводка по календарю", AppLanguage.fromName(settings.language)), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(translateUiText("Сегодня", AppLanguage.fromName(settings.language)), todayCount.toString(), Modifier.weight(1f), settings.cardRadius, settings.transparency)
            MetricCard(translateUiText("Предстоит", AppLanguage.fromName(settings.language)), upcoming.toString(), Modifier.weight(1f), settings.cardRadius, settings.transparency)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(translateUiText("Всего событий", AppLanguage.fromName(settings.language)), events.size.toString(), Modifier.weight(1f), settings.cardRadius, settings.transparency)
            MetricCard(translateUiText("Задачи", AppLanguage.fromName(settings.language)), "${tasks.count { it.done }}/${tasks.size}", Modifier.weight(1f), settings.cardRadius, settings.transparency)
        }
        Spacer(Modifier.height(20.dp))
        Text(translateUiText("Категории", AppLanguage.fromName(settings.language)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (categories.isEmpty()) Text("Добавь события, чтобы увидеть статистику.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else categories.forEach { (category, count) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(category, modifier = Modifier.weight(1f))
                Text(count.toString(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { count.toFloat() / events.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier, cardRadius: Int, transparency: Float) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cardRadius.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = transparency.coerceIn(0.3f, 1f)))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
