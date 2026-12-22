package com.calendar.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class SeasonStyle(
    val title: String,
    val icon: String,
    val colors: List<Color>
)

private fun getSeason(date: LocalDate): SeasonStyle {
    return when (date.monthValue) {
        12, 1, 2 -> SeasonStyle(
            "Зима",
            "❄",
            listOf(Color(0xFF101A3C), Color(0xFF426A9D), Color(0xFF17294F))
        )
        3, 4, 5 -> SeasonStyle(
            "Весна",
            "🌸",
            listOf(Color(0xFF315D65), Color(0xFF70A99A), Color(0xFF263F59))
        )
        6, 7, 8 -> SeasonStyle(
            "Лето",
            "☀",
            listOf(Color(0xFF174B79), Color(0xFF4A91B5), Color(0xFF243E72))
        )
        else -> SeasonStyle(
            "Осень",
            "🍂",
            listOf(Color(0xFF542E35), Color(0xFFAB6948), Color(0xFF392B43))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    initialDate: LocalDate = LocalDate.now(),
    onSave: (String, LocalDate) -> Unit,
    onBack: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(initialDate) }
    var title by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val season = getSeason(selectedDate)
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(season.colors))
    ) {
        // Moon / seasonal decoration
        Box(
            modifier = Modifier
                .padding(top = 42.dp, end = 28.dp)
                .size(150.dp)
                .align(Alignment.TopEnd)
                .background(
                    Color(0xFFE7E9FF).copy(alpha = 0.85f),
                    CircleShape
                )
        )

        Text(
            text = season.icon,
            fontSize = 25.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 30.dp, top = 230.dp)
        )

        Text(
            text = "✦       ·       ✧",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 24.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 230.dp, end = 25.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "‹",
                color = Color.White,
                fontSize = 38.sp,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "Выберите дату",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Оформление подстроится под время года",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 16.sp
            )

            Spacer(Modifier.height(38.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = Color.White.copy(alpha = 0.19f),
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.20f)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                selectedDate.format(formatter),
                                color = Color.White,
                                fontSize = 19.sp
                            )
                            Text("▣", color = Color.White, fontSize = 22.sp)
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.20f)
                    ) {
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 18.sp
                            ),
                            modifier = Modifier.padding(20.dp),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (title.isEmpty()) {
                                        Text(
                                            "Название события",
                                            color = Color.White.copy(alpha = 0.75f),
                                            fontSize = 18.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }

                    Text(
                        "${season.icon} ${season.title} · ${selectedDate.year}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 17.sp
                    )

                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title.trim(), selectedDate)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF17213C)
                        )
                    ) {
                        Text(
                            "Сохранить",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDatePicker = false
                }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
} 
