package com.countlife.android.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.countlife.android.core.SettingsRepository

@Composable
fun SettingsScreen(settings: SettingsRepository) {
    val p = settings.value
    var customPrecision by remember { mutableStateOf(p.decimalPrecision.toString()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineMedium)
        Text("Atur tampilan dan preferensi aplikasi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        PreferenceCard("Tampilan") {
            ChoiceRow("Tema", listOf("Sistem" to "system", "Terang" to "light", "Gelap" to "dark"), p.theme) {
                settings.update { it.copy(theme = it.let { _ -> it.theme }.let { _ -> p.theme }) }
                settings.update { it.copy(theme = it.theme) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Warna dinamis")
                    Text("Gunakan warna wallpaper Android (Android 12+).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = p.dynamicColor, onCheckedChange = { enabled -> settings.update { it.copy(dynamicColor = enabled) } })
            }
            ChoiceRow("Warna aksen", listOf("Biru" to "blue", "Hijau" to "green", "Ungu" to "purple", "Oranye" to "orange", "Merah" to "red"), p.accentColor) { selected ->
                settings.update { it.copy(accentColor = selected, dynamicColor = false) }
            }
        }
        PreferenceCard("Format angka") {
            ChoiceRow("Presisi desimal", listOf("2" to "2", "4" to "4", "6" to "6", "8" to "8", "12" to "12"), p.decimalPrecision.toString()) { selected ->
                customPrecision = selected
                settings.update { it.copy(decimalPrecision = selected.toInt()) }
            }
            OutlinedTextField(
                value = customPrecision,
                onValueChange = { input ->
                    if (input.length <= 2 && input.all(Char::isDigit)) {
                        customPrecision = input
                        input.toIntOrNull()?.takeIf { it in 0..12 }?.let { value ->
                            settings.update { it.copy(decimalPrecision = value) }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Presisi khusus (0–12)") },
                supportingText = { Text("Masukkan jumlah angka desimal dari 0 sampai 12.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            ChoiceRow("Format angka", listOf("1.000,00" to "eu", "1,000.00" to "us"), p.numberFormat) { selected ->
                settings.update { it.copy(numberFormat = selected) }
            }
        }
        PreferenceCard("Tanggal & waktu") {
            ChoiceRow("Format waktu", listOf("12 jam" to "12", "24 jam" to "24"), p.timeFormat) { selected ->
                settings.update { it.copy(timeFormat = selected) }
            }
            ChoiceRow("Hari pertama dalam minggu", listOf("Minggu" to "sunday", "Senin" to "monday"), p.firstDayOfWeek) { selected ->
                settings.update { it.copy(firstDayOfWeek = selected) }
            }
        }
        PreferenceCard("Bahasa") {
            Text("Bahasa Indonesia", style = MaterialTheme.typography.titleMedium)
            Text("Bahasa Indonesia digunakan sebagai bahasa utama aplikasi.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PreferenceCard("Tentang") {
            Text("CountLife Android")
            Text("Versi 1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun ChoiceRow(title: String, options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (label, value) ->
                FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(label) })
            }
        }
    }
}
