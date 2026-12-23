package com.calendar.app.ui.localization

import java.util.Locale

enum class AppLanguage(
    val title: String,
    val tag: String
) {
    SYSTEM("Системный", ""),
    RUSSIAN("Русский", "ru"),
    ENGLISH("English", "en"),
    SPANISH("Español", "es"),
    GERMAN("Deutsch", "de");

    fun toLocale(): Locale {
        return if (this == SYSTEM) {
            Locale.getDefault()
        } else {
            Locale.forLanguageTag(tag)
        }
    }

    companion object {
        fun fromName(value: String): AppLanguage {
            return entries.firstOrNull { it.name == value }
                ?: SYSTEM
        }
    }
}
