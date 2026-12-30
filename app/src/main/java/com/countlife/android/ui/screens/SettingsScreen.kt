package com.countlife.android.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.countlife.android.core.SettingsRepository

@Composable
fun SettingsScreen(settings: SettingsRepository) {
    val p = settings.value
    var customPrecision by remember { mutableStateOf(p.decimalPrecision.toString()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        PreferenceCard("Appearance") {
            ChoiceRow("Theme", listOf("System" to "system", "Light" to "light", "Dark" to "dark"), p.theme) { selected ->
                settings.update { it.copy(theme = selected) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Dynamic Color (overrides accent color)")
                    Text("Use Android wallpaper colors on Android 12+", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = p.dynamicColor, onCheckedChange = { enabled -> settings.update { it.copy(dynamicColor = enabled) } })
            }
            ChoiceRow("Accent Color", listOf("Blue" to "blue", "Green" to "green", "Purple" to "purple", "Orange" to "orange", "Red" to "red"), p.accentColor) { selected ->
                settings.update { it.copy(accentColor = selected, dynamicColor = false) }
            }
        }
        PreferenceCard("Number Format") {
            ChoiceRow("Decimal Precision", listOf("2" to "2", "4" to "4", "6" to "6", "8" to "8", "12" to "12"), p.decimalPrecision.toString()) { selected ->
                customPrecision = selected\n                settings.update { it.copy(decimalPrecision = selected.toInt()) }
            }
            OutlinedTextField(\n                value = customPrecision,\n                onValueChange = { input ->\n                    if (input.length <= 2 && input.all(Char::isDigit)) {\n                        customPrecision = input\n                        input.toIntOrNull()?.takeIf { it in 0..12 }?.let { value ->\n                            settings.update { it.copy(decimalPrecision = value) }\n                        }\n                    }\n                },\n                modifier = Modifier.fillMaxWidth(),\n                label = { Text("Custom precision (0–12)") },\n                supportingText = { Text("Enter any decimal precision from 0 to 12.") },\n                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),\n                singleLine = true\n            )\n            ChoiceRow("Number Style", listOf("1,000.00" to "us", "1.000,00" to "eu"), p.numberFormat) { selected ->
                settings.update { it.copy(numberFormat = selected) }
            }
        }
        PreferenceCard("Date & Time") {
            ChoiceRow("Time Format", listOf("12-hour" to "12", "24-hour" to "24"), p.timeFormat) { selected ->
                settings.update { it.copy(timeFormat = selected) }
            }
            ChoiceRow("First Day of Week", listOf("Sunday" to "sunday", "Monday" to "monday"), p.firstDayOfWeek) { selected ->
                settings.update { it.copy(firstDayOfWeek = selected) }
            }
        }
        PreferenceCard("Language") {
            ChoiceRow("App Language", listOf("English" to "en", "Bahasa Indonesia" to "id"), p.language) { selected ->
                settings.update { it.copy(language = selected) }
            }
            Text("Language preference is saved. Full translation of all tool screens is scheduled for a later update.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PreferenceCard("About") {
            Text("CountLife Android")
            Text("Version 1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PreferenceCard(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (label, value) ->
                FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
            }
        }
    }
}
