package com.calendar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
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
import com.calendar.app.data.EventRepository
import java.time.LocalDate
import java.time.YearMonth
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarApp() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val eventRepository = remember(context) {
        EventRepository(context)
    }

    val events by eventRepository.events.collectAsState()

    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(today) }
    var showDialog by remember { mutableStateOf(false) }
    var eventTitle by remember { mutableStateOf("") }
    var eventTime by remember { mutableStateOf("12:00") }

    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) {
            darkColorScheme()
        } else {
            lightColorScheme()
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Мой календарь",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Планируй своё время",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                month = YearMonth.now()
                                selectedDate = today
                            }
                        ) {
                            Icon(Icons.Default.Today, "Сегодня")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        eventTitle = ""
                        eventTime = "12:00"
                        showDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, "Добавить событие")
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 18.dp)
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
                        ).replaceFirstChar { it.uppercase() } + " ${month.year}",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row {
                        IconButton(
                            onClick = {
                                month = month.minusMonths(1)
                            }
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                "Предыдущий месяц"
                            )
                        }

                        IconButton(
                            onClick = {
                                month = month.plusMonths(1)
                            }
                        ) {
                            Icon(
                                Icons.Default.ArrowForward,
                                "Следующий месяц"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                val weekdays = listOf(
                    "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"
                )

                Row(Modifier.fillMaxWidth()) {
                    weekdays.forEach { day ->
                        Box(
                            Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                val firstDay = month.atDay(1)
                val offset = firstDay.dayOfWeek.value - 1
                val days = (1..month.lengthOfMonth()).toList()

                val cells = List(offset) { 0 } + days
                val rows = cells.chunked(7)

                Column(
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    rows.forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            (week + List(7 - week.size) { 0 }).forEach { day ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .background(
                                            when {
                                                day == 0 -> Color.Transparent

                                                selectedDate == month.atDay(day) ->
                                                    MaterialTheme.colorScheme.primary

                                                today == month.atDay(day) ->
                                                    MaterialTheme.colorScheme.primaryContainer

                                                else -> Color.Transparent
                                            },
                                            CircleShape
                                        )
                                        .clickable(enabled = day != 0) {
                                            selectedDate = month.atDay(day)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day != 0) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                "$day",
                                                color = when {
                                                    selectedDate == month.atDay(day) ->
                                                        MaterialTheme.colorScheme.onPrimary

                                                    else ->
                                                        MaterialTheme.colorScheme.onSurface
                                                },
                                                fontWeight = if (
                                                    today == month.atDay(day)
                                                ) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                            )

                                            if (events.any {
                                                    it.date == month.atDay(day)
                                                }
                                            ) {
                                                Box(
                                                    Modifier
                                                        .size(4.dp)
                                                        .background(
                                                            MaterialTheme.colorScheme.tertiary,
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

                Spacer(Modifier.height(22.dp))

                Text(
                    selectedDate.format(
                        java.time.format.DateTimeFormatter.ofPattern(
                            "d MMMM, EEEE",
                            Locale("ru")
                        )
                    ).replaceFirstChar { it.uppercase() },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                val selectedEvents = events.filter {
                    it.date == selectedDate
                }

                if (selectedEvents.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            selectedEvents,
                            key = { it.id }
                        ) { event ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            event.time,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            event.title,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            eventRepository.deleteEvent(event.id)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            "Удалить"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                },
                title = {
                    Text("Новое событие")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = eventTitle,
                            onValueChange = {
                                eventTitle = it
                            },
                            label = {
                                Text("Название")
                            },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = eventTime,
                            onValueChange = {
                                eventTime = it
                            },
                            label = {
                                Text("Время")
                            },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (eventTitle.isNotBlank()) {
                                eventRepository.addEvent(
                                    CalendarEvent(
                                        id = (events.maxOfOrNull { it.id } ?: 0) + 1,
                                        title = eventTitle,
                                        date = selectedDate,
                                        time = eventTime
                                    )
                                )

                                showDialog = false
                            }
                        }
                    ) {
                        Text("Сохранить")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                        }
                    ) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}
