package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.countlife.android.core.SettingsRepository
import com.countlife.android.core.UnitCategory
import com.countlife.android.core.UnitConverter
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(settings: SettingsRepository) {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var from by remember { mutableStateOf(category.units.first()) }
    var to by remember { mutableStateOf(category.units[1]) }
    var input by remember { mutableStateOf("1") }
    var precision by remember { mutableIntStateOf(settings.value.decimalPrecision) }
    var showAll by remember { mutableStateOf(true) }
    var categoryExpanded by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val parsed = input.trim().replace(',', '.').toDoubleOrNull()
    val output = parsed?.let { runCatching { UnitConverter.convert(it, category, from, to) }.getOrNull() }
    val error = when {
        input.isBlank() -> "Enter a value"
        parsed == null -> "Invalid number"
        !parsed.isFinite() -> "Value must be finite"
        output == null -> "Invalid value for this unit"
        !output.isFinite() -> "Result is outside the supported range"
        else -> null
    }

    TrackCalculation("Unit Converter", "$input $from → $to", output?.let { formatValue(it, precision, settings.value.numberFormat) }.orEmpty(), error == null)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Unit Converter", style = MaterialTheme.typography.headlineMedium)
        Text("Convert between units instantly, including offline.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
            OutlinedTextField(
                value = category.title, onValueChange = {}, readOnly = true,
                label = { Text("Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                UnitCategory.entries.forEach { item ->
                    DropdownMenuItem(text = { Text(item.title) }, onClick = {
                        category = item
                        from = item.units.first()
                        to = item.units.getOrElse(1) { item.units.first() }
                        categoryExpanded = false
                    })
                }
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it.filter { c -> c.isDigit() || c == '.' || c == ',' || c == '-' } },
            label = { Text("Value") }, modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        UnitPicker("From", from, category.units) { from = it }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            OutlinedButton(onClick = { val old = from; from = to; to = old }) { Text("Swap units") }
        }
        UnitPicker("To", to, category.units) { to = it }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Result", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(output?.takeIf { error == null }?.let { formatValue(it, precision, settings.value.numberFormat) } ?: "—",
                    style = MaterialTheme.typography.displaySmall)
                Text(
                    if (error == null) "${formatValue(parsed!!, precision, settings.value.numberFormat)} $from = ${formatValue(output!!, precision, settings.value.numberFormat)} $to" else error,
                    color = if (error == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(enabled = error == null, onClick = {
                        clipboard.setText(AnnotatedString(formatValue(output!!, precision, settings.value.numberFormat)))
                    }) { Text("Copy result") }
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(if (showAll) "Hide comparison" else "Compare units")
                    }
                }
            }
        }

        Text("Decimal precision: $precision", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(2, 4, 6, 8, 12).forEachIndexed { index, value ->
                SegmentedButton(selected = precision == value, onClick = { precision = value },
                    shape = SegmentedButtonDefaults.itemShape(index, 5)) { Text(value.toString()) }
            }
        }

        if (showAll && parsed != null && parsed.isFinite() && error == null) {
            Text("Unit comparison", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    category.units.forEach { unit ->
                        val converted = runCatching { UnitConverter.convert(parsed, category, from, unit) }.getOrNull()
                        if (converted != null && converted.isFinite()) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(unit, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatValue(converted, precision, settings.value.numberFormat), style = MaterialTheme.typography.bodyLarge)
                            }
                            if (unit != category.units.last()) HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitPicker(label: String, selected: String, units: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(value = selected, onValueChange = {}, readOnly = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.forEach { unit ->
                DropdownMenuItem(text = { Text(unit) }, onClick = { onSelect(unit); expanded = false })
            }
        }
    }
}

private fun formatValue(value: Double, precision: Int, numberFormat: String = "us"): String {
    if (value == 0.0) return "0"
    val locale = if (numberFormat == "eu") Locale.GERMANY else Locale.US
    val formatter = DecimalFormat("#,##0.############", DecimalFormatSymbols.getInstance(locale))
    formatter.maximumFractionDigits = precision.coerceIn(0, 12)
    formatter.minimumFractionDigits = 0
    return formatter.format(value)
}
