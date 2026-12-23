package com.calendar.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

object CalendarThemeMode {
    const val SYSTEM = "SYSTEM"
    const val LIGHT = "LIGHT"
    const val DARK = "DARK"
    const val AMOLED = "AMOLED"
    const val AUTO = "AUTO"
    const val DYNAMIC = "DYNAMIC"
}

@Composable
fun CalendarMaterialTheme(
    mode: String = CalendarThemeMode.SYSTEM,
    seedColor: Long = 0xFF6750A4,
    useDynamicColors: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val dark = when (mode) {
        CalendarThemeMode.LIGHT -> false
        CalendarThemeMode.DARK,
        CalendarThemeMode.AMOLED -> true
        CalendarThemeMode.AUTO -> {
            val hour = java.time.LocalTime.now().hour
            hour >= 19 || hour < 7
        }
        else -> systemDark
    }

    val seed = Color(seedColor)

    val colors = when {
        mode == CalendarThemeMode.AMOLED -> {
            ColorGenerator.generate(seed, true).copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainer = Color(0xFF101010),
                surfaceContainerLow = Color.Black,
                surfaceContainerHigh = Color(0xFF181818)
            )
        }

        useDynamicColors &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        else -> ColorGenerator.generate(seed, dark)
    }

    MaterialTheme(
        colorScheme = colors,
        typography = CalendarTypography,
        shapes = CalendarShapes,
        content = content
    )
}
