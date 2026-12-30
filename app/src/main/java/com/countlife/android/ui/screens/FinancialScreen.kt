package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.countlife.android.core.FinancialCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialScreen() {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Kalkulator keuangan", style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("Mata uang", "Diskon", "Gaji", "Bagi tagihan").forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        when (tab) {
            0 -> CurrencyTool()
            1 -> DiscountTool()
            2 -> SalaryTool()
            3 -> SplitBillTool()
        }
    }
}

private val currencies = listOf("USD", "IDR", "EUR", "GBP", "JPY", "SGD", "MYR", "AUD", "CAD", "CNY", "KRW", "SAR")

@Composable
private fun CurrencyTool() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("currency_rates", 0) }
    var amount by remember { mutableStateOf("1") }
    var from by remember { mutableStateOf("USD") }
    var to by remember { mutableStateOf("IDR") }
    var rates by remember { mutableStateOf<JSONObject?>(null) }
    var updated by remember { mutableStateOf(prefs.getString("updated", null) ?: "Belum ada kurs tersimpan") }
    var status by remember { mutableStateOf("Memuat kurs tersimpan…") }
    var loading by remember { mutableStateOf(false) }
    var refreshRequest by remember { mutableIntStateOf(0) }

    fun readCache(): JSONObject? = runCatching {
        prefs.getString("rates", null)?.let { JSONObject(it) }
    }.getOrNull()

    suspend fun refresh() {
        loading = true
        status = "Memperbarui kurs…"
        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL("https://open.er-api.com/v6/latest/USD").openConnection()
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.getInputStream().bufferedReader().use { JSONObject(it.readText()) }
            }.getOrNull()
        }
        if (fetched != null && fetched.optString("result") == "success") {
            val data = fetched.optJSONObject("rates")
            if (data != null) {
                rates = data
                val stamp = fetched.optString("time_last_update_utc", "Waktu pembaruan tidak diketahui")
                updated = stamp
                prefs.edit().putString("rates", data.toString()).putString("updated", stamp).apply()
                status = "Kurs diperbarui dari open.er-api.com"
            } else status = "Respons kurs tidak valid"
        } else {
            rates = readCache()
            status = if (rates != null) "Mode offline: menggunakan kurs tersimpan" else "Kurs gagal dimuat. Periksa koneksi internet."
        }
        loading = false
    }

    LaunchedEffect(refreshRequest) {
        if (refreshRequest == 0) {
            rates = readCache()
            if (rates != null) status = "Menggunakan kurs tersimpan"
        }
        refresh()
    }

    Text("Konverter mata uang", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(amount, { amount = it }, label = { Text("Jumlah") }, modifier = Modifier.fillMaxWidth())
    CurrencySelector("Dari", from) { from = it }
    CurrencySelector("Ke", to) { to = it }
    val converted = runCatching {
        val value = amount.toDouble()
        val data = rates ?: error("Kurs tidak tersedia")
        FinancialCalculator.convertCurrency(value, data.getDouble(from), data.getDouble(to))
    }.getOrNull()
    TrackCalculation("Currency Converter", "$amount $from → $to", converted?.let { "%,.2f %s".format(Locale.US, it, to) }.orEmpty())
    ResultCard("Jumlah hasil konversi", converted?.let { "%,.2f %s".format(Locale.US, it, to) } ?: "Kurs tidak tersedia")
    Text(status, style = MaterialTheme.typography.bodySmall)
    Text("Pembaruan terakhir: $updated", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { refreshRequest++ }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Memperbarui…" else "Perbarui kurs") }
    Text("Sumber: open.er-api.com. Kurs tersimpan digunakan saat offline; kurs hanya perkiraan dan dapat berbeda dari kurs bank atau penyedia pembayaran.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun CurrencySelector(label: String, value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(value) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                currencies.forEach { code -> DropdownMenuItem(text = { Text(code) }, onClick = { onChange(code); expanded = false }) }
            }
        }
    }
}

@Composable
private fun DiscountTool() {
    var price by remember { mutableStateOf("100000") }
    var discount by remember { mutableStateOf("10") }
    var quantity by remember { mutableStateOf("1") }
    val result = runCatching {
        val original = price.toDouble()
        val percent = discount.toDouble()
        val qty = quantity.toInt()
        require(qty > 0)
        val finalPrice = FinancialCalculator.discount(original, percent)
        Triple(original * qty, finalPrice * qty, (original - finalPrice) * qty)
    }.getOrNull()
    TrackCalculation("Diskon", "$price × $quantity, $discount% off", result?.let { money(it.second) }.orEmpty())
    Text("Kalkulator diskon", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(price, { price = it }, label = { Text("Harga awal per barang") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(discount, { discount = it }, label = { Text("Diskon (%)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(5) }, label = { Text("Jumlah barang") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Harga akhir", result?.let { money(it.second) } ?: "Masukan tidak valid")
    ResultCard("Total penghematan", result?.let { money(it.third) } ?: "—")
    Text("Rumus: harga akhir = harga awal × (1 − diskon / 100).", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun SalaryTool() {
    var amount by remember { mutableStateOf("5000000") }
    var period by remember { mutableStateOf("Bulanan") }
    var deductions by remember { mutableStateOf("0") }
    val result = runCatching { FinancialCalculator.salary(amount.toDouble(), period, deductions.toDouble()) }.getOrNull()
    TrackCalculation("Gaji", "$amount $period, deductions $deductions%", result?.let { money(it.second) }.orEmpty())
    Text("Kalkulator gaji", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(amount, { amount = it }, label = { Text("Jumlah gaji") }, modifier = Modifier.fillMaxWidth())
    Text("Periode pembayaran", style = MaterialTheme.typography.labelLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Harian", "Mingguan", "Bulanan", "Tahunan").forEach { item ->
            FilterChip(selected = period == item, onClick = { period = item }, label = { Text(item) })
        }
    }
    OutlinedTextField(deductions, { deductions = it }, label = { Text("Potongan perkiraan (%)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Perkiraan gaji kotor per bulan", result?.let { money(it.first) } ?: "Masukan tidak valid")
    ResultCard("Perkiraan gaji bersih per bulan", result?.let { money(it.second) } ?: "—")
    Text("Gaji harian diasumsikan 26 hari kerja berbayar per bulan; gaji mingguan menggunakan 52 minggu per tahun. Ini hanya perkiraan, bukan perhitungan pajak atau penggajian resmi Indonesia.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SplitBillTool() {
    var total by remember { mutableStateOf("250000") }
    var people by remember { mutableStateOf("3") }
    var tip by remember { mutableStateOf("0") }
    val result = runCatching { FinancialCalculator.splitBill(total.toDouble(), people.toInt(), tip.toDouble()) }.getOrNull()
    TrackCalculation("Bagi tagihan", "$total split $people people, tip $tip%", result?.let { money(it.second) + " per orang" }.orEmpty())
    Text("Bagi tagihan", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(total, { total = it }, label = { Text("Total tagihan") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(people, { people = it.filter(Char::isDigit).take(4) }, label = { Text("Jumlah orang") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(tip, { tip = it }, label = { Text("Tip tambahan (%)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Total termasuk tip", result?.let { money(it.first) } ?: "Masukan tidak valid")
    ResultCard("Per orang", result?.let { money(it.second) } ?: "—")
    Text("Rumus: (total tagihan × (1 + tip / 100)) ÷ jumlah orang.", style = MaterialTheme.typography.bodySmall)
}

private fun money(value: Double): String = NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)

@Composable
private fun ResultCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
