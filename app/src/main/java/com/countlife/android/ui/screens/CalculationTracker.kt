package com.countlife.android.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.countlife.android.core.CalculationStore
import kotlinx.coroutines.delay

@Composable
internal fun TrackCalculation(tool: String, expression: String, result: String, enabled: Boolean = true) {
    val context = LocalContext.current
    LaunchedEffect(tool, expression, result, enabled) {
        if (enabled && expression.isNotBlank() && result.isNotBlank()) {
            delay(900)
            CalculationStore.record(context, tool, expression, result)
        }
    }
}
