package com.countlife.android.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.countlife.android.core.UserPreferences

private fun accent(name: String): Color = when (name) {
    "green" -> Color(0xFF287A52)
    "purple" -> Color(0xFF6750A4)
    "orange" -> Color(0xFF9A5700)
    "red" -> Color(0xFFB3261E)
    else -> Color(0xFF315DA8)
}

@Composable
fun CountLifeTheme(
    preferences: UserPreferences,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (preferences.theme) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }
    val context = LocalContext.current
    val color = accent(preferences.accentColor)
    val scheme = if (preferences.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) {
        darkColorScheme(primary = color, secondary = color.copy(alpha = 0.85f), tertiary = color)
    } else {
        lightColorScheme(primary = color, secondary = color.copy(alpha = 0.85f), tertiary = color)
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
