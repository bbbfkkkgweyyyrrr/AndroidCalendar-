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
        else -> true
    }

    val colors = when (mode) {

        CalendarThemeMode.NOTHING -> darkColorScheme(
            primary = Color(0xFFF2F2F2),
            onPrimary = Color(0xFF111111),
            primaryContainer = Color(0xFF303030),
            onPrimaryContainer = Color.White,

            secondary = Color(0xFFBDBDBD),
            onSecondary = Color(0xFF111111),
            secondaryContainer = Color(0xFF292929),
            onSecondaryContainer = Color.White,

            tertiary = Color(0xFFE0E0E0),
            onTertiary = Color(0xFF111111),

            background = Color(0xFF080808),
            onBackground = Color(0xFFF5F5F5),

            surface = Color(0xFF111111),
            onSurface = Color(0xFFF5F5F5),

            surfaceVariant = Color(0xFF242424),
            onSurfaceVariant = Color(0xFFBDBDBD),

            outline = Color(0xFF555555),
            outlineVariant = Color(0xFF333333),

            error = Color(0xFFFF5A52),
            onError = Color.Black
        )

        CalendarThemeMode.AMOLED -> darkColorScheme(
            primary = seedColor,
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF252525),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFFBDBDBD),
            tertiary = Color(0xFF999999),
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
            surfaceVariant = Color(0xFF171717),
            onSurfaceVariant = Color.LightGray
        )

        CalendarThemeMode.SYSTEM -> {
            if (useDynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ) {
                if (dark) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            } else {
                if (dark) {
                    darkColorScheme(primary = seedColor)
                } else {
                    lightColorScheme(primary = seedColor)
                }
            }
        }

        CalendarThemeMode.DARK -> darkColorScheme(
            primary = seedColor,
            background = Color(0xFF121212),
            surface = Color(0xFF1C1B1F),
            surfaceVariant = Color(0xFF29282D)
        )

        CalendarThemeMode.LIGHT -> lightColorScheme(
            primary = seedColor,
            background = Color(0xFFFFFBFE),
            surface = Color.White,
            surfaceVariant = Color(0xFFF0EDF4)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
} 
