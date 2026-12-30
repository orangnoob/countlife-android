package com.countlife.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.countlife.android.core.UserPreferences

private fun accent(name: String): Color = when (name) {
    "green" -> Color(0xFF477B68)
    "purple" -> Color(0xFF75658F)
    "orange" -> Color(0xFF98704D)
    "red" -> Color(0xFF9B6262)
    else -> Color(0xFF547B91)
}

@Composable
fun CountLifeTheme(preferences: UserPreferences, content: @Composable () -> Unit) {
    val dark = when (preferences.theme) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val primary = accent(preferences.accentColor)
    val scheme = if (dark) {
        darkColorScheme(
            primary = primary.copy(red = (primary.red * 1.12f).coerceAtMost(1f), green = (primary.green * 1.12f).coerceAtMost(1f), blue = (primary.blue * 1.12f).coerceAtMost(1f)),
            onPrimary = Color(0xFF17242A),
            primaryContainer = Color(0xFF30444D),
            onPrimaryContainer = Color(0xFFDCE8EC),
            secondary = Color(0xFFB6C9C8),
            background = Color(0xFF151B1D),
            surface = Color(0xFF1D2527),
            surfaceVariant = Color(0xFF303A3D),
            onSurface = Color(0xFFE5EBEC),
            onSurfaceVariant = Color(0xFFB8C3C5)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE9ED),
            onPrimaryContainer = Color(0xFF233A44),
            secondary = Color(0xFF718C88),
            background = Color(0xFFF6F8F7),
            surface = Color(0xFFFFFEFC),
            surfaceVariant = Color(0xFFEAF0EF),
            onSurface = Color(0xFF202A2D),
            onSurfaceVariant = Color(0xFF657276),
            outline = Color(0xFFD5DEDC)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
