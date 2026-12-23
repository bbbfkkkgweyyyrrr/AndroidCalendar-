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
    val generated = ColorGenerator.generate(seedColor, mode != CalendarThemeMode.LIGHT && (mode != CalendarThemeMode.SYSTEM || systemDark))

    val colors = when (mode) {
        CalendarThemeMode.NOTHING -> darkColorScheme(
            primary = generated.primary,
            onPrimary = if (generated.primary luminanceForText()) Color.Black else Color.White,
            primaryContainer = Color(0xFF292929),
            onPrimaryContainer = Color.White,
            secondary = generated.secondary,
            onSecondary = Color.Black,
            secondaryContainer = Color(0xFF242424),
            onSecondaryContainer = Color.White,
            tertiary = generated.tertiary,
            onTertiary = Color.Black,
            background = Color(0xFF080808),
            onBackground = Color.White,
            surface = Color(0xFF101010),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF202020),
            onSurfaceVariant = Color(0xFFCCCCCC),
            outline = Color(0xFF666666),
            surfaceContainer = Color(0xFF151515),
            surfaceContainerLow = Color(0xFF0D0D0D),
            surfaceContainerHigh = Color(0xFF202020)
        )
        CalendarThemeMode.AMOLED -> darkColorScheme(
            primary = generated.primary,
            onPrimary = Color.Black,
            primaryContainer = generated.primaryContainer,
            onPrimaryContainer = Color.White,
            secondary = generated.secondary,
            tertiary = generated.tertiary,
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
        CalendarThemeMode.SYSTEM -> if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else generated
        CalendarThemeMode.DARK -> generated
        CalendarThemeMode.LIGHT -> generated
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

private fun Color.luminanceForText(): Boolean {
    val r = red * 0.299f
    val g = green * 0.587f
    val b = blue * 0.114f
    return r + g + b > 0.58f
}
