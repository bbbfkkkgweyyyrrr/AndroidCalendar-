package com.calendar.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import android.graphics.Color as AndroidColor

data class CalendarPalette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurface: Color
)

fun generateCalendarPalette(
    seed: Color,
    dark: Boolean
): CalendarPalette {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(seed.toArgb(), hsv)

    val hue = hsv[0]
    val saturation = hsv[1].coerceIn(0.35f, 0.85f)

    fun color(
        h: Float,
        s: Float,
        v: Float
    ) = Color.hsv(h, s, v)

    return if (dark) {
        CalendarPalette(
            primary = color(hue, saturation, 0.85f),
            secondary = color((hue + 35f) % 360f, 0.35f, 0.8f),
            tertiary = color((hue + 145f) % 360f, 0.4f, 0.82f),
            background = Color(0xFF121212),
            surface = Color(0xFF1C1B1F),
            surfaceVariant = Color(0xFF29282D),
            onBackground = Color(0xFFE6E1E5),
            onSurface = Color(0xFFE6E1E5)
        )
    } else {
        CalendarPalette(
            primary = color(hue, saturation, 0.55f),
            secondary = color((hue + 35f) % 360f, 0.3f, 0.55f),
            tertiary = color((hue + 145f) % 360f, 0.35f, 0.5f),
            background = Color(0xFFFFFBFE),
            surface = Color(0xFFFFFBFE),
            surfaceVariant = Color(0xFFF0EDF4),
            onBackground = Color(0xFF1C1B1F),
            onSurface = Color(0xFF1C1B1F)
        )
    }
} 
