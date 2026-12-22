package com.calendar.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class CalendarThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED,
    NOTHING
}

@Composable
fun CalendarTheme(
    mode: CalendarThemeMode = CalendarThemeMode.SYSTEM,
    seedColor: Color = Color(0xFF6750A4),
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val dark = when (mode) {
        CalendarThemeMode.SYSTEM -> systemDark
        CalendarThemeMode.LIGHT -> false
        CalendarThemeMode.DARK,
        CalendarThemeMode.AMOLED,
        CalendarThemeMode.NOTHING -> true
    }

    val nothingColors = darkColorScheme(
        primary = Color(0xFFFF3B30),
        onPrimary = Color.White,
        secondary = Color(0xFFBDBDBD),
        onSecondary = Color.Black,
        tertiary = Color(0xFFFF6258),
        background = Color(0xFF080808),
        onBackground = Color.White,
        surface = Color(0xFF111111),
        onSurface = Color.White,
        surfaceVariant = Color(0xFF242424),
        onSurfaceVariant = Color(0xFFE0E0E0),
        outline = Color(0xFF555555)
    )

    val colors = when {
        mode == CalendarThemeMode.NOTHING -> nothingColors

        useDynamicColor &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            mode == CalendarThemeMode.SYSTEM -> {
            if (dark) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }

        mode == CalendarThemeMode.AMOLED -> darkColorScheme(
            primary = seedColor,
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF202020)
        )

        dark -> {
            val p = generateCalendarPalette(seedColor, true)
            darkColorScheme(
                primary = p.primary,
                secondary = p.secondary,
                tertiary = p.tertiary,
                background = p.background,
                surface = p.surface,
                surfaceVariant = p.surfaceVariant,
                onBackground = p.onBackground,
                onSurface = p.onSurface
            )
        }

        else -> {
            val p = generateCalendarPalette(seedColor, false)
            lightColorScheme(
                primary = p.primary,
                secondary = p.secondary,
                tertiary = p.tertiary,
                background = p.background,
                surface = p.surface,
                surfaceVariant = p.surfaceVariant,
                onBackground = p.onBackground,
                onSurface = p.onSurface
            )
        }
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
} 
