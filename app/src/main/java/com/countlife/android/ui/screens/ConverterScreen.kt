package com.countlife.android.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.countlife.android.core.*

@Composable
fun ConverterScreen() {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var from by remember { mutableStateOf(category.units.first()) }
    var to by remember { mutableStateOf(category.units[1]) }
    var input by remember { mutableStateOf("1") }
    val output = input.toDoubleOrNull()?.let { runCatching { UnitConverter.convert(it, category, from, to) }.getOrNull() }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Unit Converter", style = MaterialTheme.typography.headlineMedium)
        Text("Category", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            UnitCategory.entries.forEachIndexed { index, item ->
                SegmentedButton(category == item, onClick = {
                    category = item
                    from = item.units.first()
                    to = item.units.getOrElse(1) { item.units.first() }
                }, shape = SegmentedButtonDefaults.itemShape(index, UnitCategory.entries.size)) { Text(item.title) }
            }
        }
        OutlinedTextField(input, { input = it }, label = { Text("Value") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        UnitPicker("From", from, category.units) { from = it }
        UnitPicker("To", to, category.units) { to = it }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Result", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(output?.let { fmt(it) } ?: "—", style = MaterialTheme.typography.displaySmall)
                Text(input + " " + from + " = " + (output?.let { fmt(it) } ?: "—") + " " + to)
            }
        }
    }
}

@Composable
private fun UnitPicker(label: String, selected: String, units: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(selected) }
            DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                units.forEach { unit -> DropdownMenuItem(text = { Text(unit) }, onClick = { onSelect(unit); expanded = false }) }
            }
        }
    }
}
private fun fmt(value: Double) = if (value == value.toLong().toDouble()) value.toLong().toString() else "%.6f".format(value).trimEnd('0').trimEnd('.')
