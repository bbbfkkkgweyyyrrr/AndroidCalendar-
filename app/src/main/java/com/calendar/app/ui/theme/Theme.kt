package com.calendar.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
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
        else -> true
    }

    val colors = when (mode) {
        CalendarThemeMode.NOTHING -> darkColorScheme(
            primary = Color.White,
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF303030),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFFBDBDBD),
            onSecondary = Color.Black,
            tertiary = Color(0xFFE0E0E0),
            background = Color(0xFF080808),
            onBackground = Color.White,
            surface = Color(0xFF111111),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF242424),
            onSurfaceVariant = Color(0xFFBDBDBD),
            outline = Color(0xFF555555)
        )

        CalendarThemeMode.AMOLED -> darkColorScheme(
            primary = ColorGenerator.generate(seedColor, true).primary,
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF252525),
            onPrimaryContainer = Color.White,
            secondary = ColorGenerator.generate(seedColor, true).secondary,
            tertiary = ColorGenerator.generate(seedColor, true).tertiary,
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
            surfaceVariant = Color(0xFF171717),
            onSurfaceVariant = Color.LightGray,
            surfaceContainer = Color(0xFF101010),
            surfaceContainerLow = Color.Black,
            surfaceContainerHigh = Color(0xFF171717)
        )

        CalendarThemeMode.SYSTEM -> {
            if (
                useDynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ) {
                if (dark) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
            } else {
                ColorGenerator.generate(seedColor, dark)
            }
        }

        CalendarThemeMode.DARK -> {
            ColorGenerator.generate(seedColor, true)
        }

        CalendarThemeMode.LIGHT -> {
            ColorGenerator.generate(seedColor, false)
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
