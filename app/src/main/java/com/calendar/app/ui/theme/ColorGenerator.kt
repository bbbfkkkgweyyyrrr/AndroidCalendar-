package com.calendar.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

object ColorGenerator {

    fun generate(seed: Color, dark: Boolean): ColorScheme {
        val primary = tone(seed, if (dark) 80f else 40f)
        val secondary = tone(seed, if (dark) 75f else 50f, 0.55f)
        val tertiary = tone(seed, if (dark) 75f else 40f, 0.75f)

        val background = if (dark) {
            Color(0xFF141218)
        } else {
            Color(0xFFF8F7FC)
        }

        val surface = if (dark) {
            Color(0xFF1C1B20)
        } else {
            Color(0xFFFFFBFF)
        }

        val container = if (dark) {
            tone(seed, 25f, 0.25f)
        } else {
            tone(seed, 92f, 0.25f)
        }

        return if (dark) {
            darkColorScheme(
                primary = primary,
                onPrimary = Color(0xFF202027),
                primaryContainer = container,
                onPrimaryContainer = Color.White,
                secondary = secondary,
                tertiary = tertiary,
                background = background,
                onBackground = Color(0xFFE6E1E9),
                surface = surface,
                onSurface = Color(0xFFE6E1E9),
                surfaceVariant = container,
                onSurfaceVariant = Color(0xFFCAC4D0),
                surfaceContainer = container,
                surfaceContainerLow = background,
                surfaceContainerHigh = container,
                outline = tone(seed, 60f, 0.25f)
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = Color.White,
                primaryContainer = container,
                onPrimaryContainer = Color(0xFF211A2B),
                secondary = secondary,
                tertiary = tertiary,
                background = background,
                onBackground = Color(0xFF1C1B20),
                surface = surface,
                onSurface = Color(0xFF1C1B20),
                surfaceVariant = container,
                onSurfaceVariant = Color(0xFF49454F),
                surfaceContainer = container,
                surfaceContainerLow = background,
                surfaceContainerHigh = container,
                outline = tone(seed, 45f, 0.25f)
            )
        }
    }

    private fun tone(
        color: Color,
        value: Float,
        saturationMultiplier: Float = 1f
    ): Color {
        val hsv = FloatArray(3)

        AndroidColor.colorToHSV(color.toArgb(), hsv)

        hsv[1] = (hsv[1] * saturationMultiplier).coerceIn(0f, 1f)
        hsv[2] = (value / 100f).coerceIn(0f, 1f)

        return Color(AndroidColor.HSVToColor(hsv))
    }
}
