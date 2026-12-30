package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.countlife.android.core.DailyUtilitiesCalculator
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DailyUtilitiesScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Utilitas harian", style = MaterialTheme.typography.headlineMedium)
        Text("Hitung perkiraan biaya bahan bakar perjalanan dan listrik rumah tangga.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        FuelCostSection()
        HorizontalDivider()
        ElectricityCostSection()
    }
}

@Composable
private fun FuelCostSection() {
    var distance by remember { mutableStateOf("100") }
    var efficiency by remember { mutableStateOf("12") }
    var price by remember { mutableStateOf("10000") }
    val result = runCatching {
        DailyUtilitiesCalculator.fuel(distance.toDouble(), efficiency.toDouble(), price.toDouble())
    }.getOrNull()
    TrackCalculation("Fuel Cost", "$distance km, $efficiency km/L, Rp $price/L", result?.let { rupiah(it.totalCost) }.orEmpty())

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Kalkulator biaya bahan bakar", style = MaterialTheme.typography.titleLarge)
        DecimalInput(distance, { distance = it }, "Jarak perjalanan (km)")
        DecimalInput(efficiency, { efficiency = it }, "Efisiensi kendaraan (km/liter)")
        DecimalInput(price, { price = it }, "Harga bahan bakar per liter (Rp)")
        UtilityResult("Perkiraan bahan bakar yang dibutuhkan", result?.let { "${format(it.liters)} liter" } ?: "Masukan tidak valid")
        UtilityResult("Perkiraan biaya perjalanan", result?.let { rupiah(it.totalCost) } ?: "—")
        Text("Rumus: jarak ÷ efisiensi kendaraan × harga per liter.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ElectricityCostSection() {
    var power by remember { mutableStateOf("100") }
    var hours by remember { mutableStateOf("8") }
    var days by remember { mutableStateOf("30") }
    var tariff by remember { mutableStateOf("1444.70") }
    val result = runCatching {
        DailyUtilitiesCalculator.electricity(power.toDouble(), hours.toDouble(), days.toInt(), tariff.toDouble())
    }.getOrNull()
    TrackCalculation("Electricity Cost", "$power W × $hours h/day × $days days, Rp $tariff/kWh", result?.let { rupiah(it.totalCost) }.orEmpty())

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Kalkulator biaya listrik", style = MaterialTheme.typography.titleLarge)
        DecimalInput(power, { power = it }, "Daya perangkat (watt)")
        DecimalInput(hours, { hours = it }, "Lama penggunaan per hari (jam)")
        OutlinedTextField(
            value = days,
            onValueChange = { days = it.filter(Char::isDigit).take(3) },
            label = { Text("Jumlah hari") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        DecimalInput(tariff, { tariff = it }, "Tarif listrik (Rp/kWh)")
        UtilityResult("Perkiraan pemakaian energi", result?.let { "${format(it.energyKwh)} kWh" } ?: "Masukan tidak valid")
        UtilityResult("Perkiraan biaya listrik", result?.let { rupiah(it.totalCost) } ?: "—")
        Text("Rumus: (watt ÷ 1.000) × jam per hari × jumlah hari × tarif per kWh. Masukkan tarif Anda sendiri; pajak dan komponen tagihan lain dapat berbeda.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DecimalInput(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.matches(Regex("\\d*(\\.\\d*)?"))) onValueChange(input)
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun UtilityResult(title: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun format(value: Double): String =
    String.format(Locale.US, "%.2f", value)

private fun rupiah(value: Double): String =
    "Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
