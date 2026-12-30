package com.countlife.android.core

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class UserPreferences(
    val theme: String = "system",
    val dynamicColor: Boolean = false,
    val accentColor: String = "blue",
    val decimalPrecision: Int = 2,
    val numberFormat: String = "eu",
    val timeFormat: String = "24",
    val firstDayOfWeek: String = "monday",
    val language: String = "id"
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("countlife_settings", Context.MODE_PRIVATE)

    init {
        if (!prefs.getBoolean("soft_palette_migrated", false)) {
            prefs.edit()
                .putBoolean("dynamic_color", false)
                .putString("language", "id")
                .putBoolean("soft_palette_migrated", true)
                .apply()
        }
    }

    var value by mutableStateOf(load())
        private set

    private fun load() = UserPreferences(
        theme = prefs.getString("theme", "system") ?: "system",
        dynamicColor = prefs.getBoolean("dynamic_color", false),
        accentColor = prefs.getString("accent_color", "blue") ?: "blue",
        decimalPrecision = prefs.getInt("decimal_precision", 2).coerceIn(0, 12),
        numberFormat = prefs.getString("number_format", "eu") ?: "eu",
        timeFormat = prefs.getString("time_format", "24") ?: "24",
        firstDayOfWeek = prefs.getString("first_day", "monday") ?: "monday",
        language = prefs.getString("language", "id") ?: "id"
    )

    fun update(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(value)
        value = next
        prefs.edit()
            .putString("theme", next.theme)
            .putBoolean("dynamic_color", next.dynamicColor)
            .putString("accent_color", next.accentColor)
            .putInt("decimal_precision", next.decimalPrecision)
            .putString("number_format", next.numberFormat)
            .putString("time_format", next.timeFormat)
            .putString("first_day", next.firstDayOfWeek)
            .putString("language", next.language)
            .apply()
    }
}
