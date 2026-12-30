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
        Text("Financial Calculator", style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("Currency", "Discount", "Salary", "Split Bill").forEachIndexed { i, label ->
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
    var updated by remember { mutableStateOf(prefs.getString("updated", null) ?: "No saved rate") }
    var status by remember { mutableStateOf("Loading saved exchange rates…") }
    var loading by remember { mutableStateOf(false) }
    var refreshRequest by remember { mutableIntStateOf(0) }

    fun readCache(): JSONObject? = runCatching {
        prefs.getString("rates", null)?.let { JSONObject(it) }
    }.getOrNull()

    suspend fun refresh() {
        loading = true
        status = "Updating rates…"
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
                val stamp = fetched.optString("time_last_update_utc", "Unknown update time")
                updated = stamp
                prefs.edit().putString("rates", data.toString()).putString("updated", stamp).apply()
                status = "Rates updated from open.er-api.com"
            } else status = "Invalid rate response"
        } else {
            rates = readCache()
            status = if (rates != null) "Offline mode: using saved rates" else "Could not load rates. Check your connection."
        }
        loading = false
    }

    LaunchedEffect(refreshRequest) {
        if (refreshRequest == 0) {
            rates = readCache()
            if (rates != null) status = "Using saved rates"
        }
        refresh()
    }

    Text("Currency converter", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
    CurrencySelector("From", from) { from = it }
    CurrencySelector("To", to) { to = it }
    val converted = runCatching {
        val value = amount.toDouble()
        val data = rates ?: error("Rates unavailable")
        FinancialCalculator.convertCurrency(value, data.getDouble(from), data.getDouble(to))
    }.getOrNull()
    TrackCalculation("Currency Converter", "$amount $from → $to", converted?.let { "%,.2f %s".format(Locale.US, it, to) }.orEmpty())
    ResultCard("Converted amount", converted?.let { "%,.2f %s".format(Locale.US, it, to) } ?: "Rate unavailable")
    Text(status, style = MaterialTheme.typography.bodySmall)
    Text("Last update: $updated", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { refreshRequest++ }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Updating…" else "Refresh exchange rates") }
    Text("Source: open.er-api.com. Cached rates are used offline; exchange rates are indicative and may not match bank or payment-provider rates.",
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
    TrackCalculation("Discount", "$price × $quantity, $discount% off", result?.let { money(it.second) }.orEmpty())
    Text("Discount calculator", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(price, { price = it }, label = { Text("Original price per item") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(discount, { discount = it }, label = { Text("Discount (%)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(5) }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Final price", result?.let { money(it.second) } ?: "Invalid input")
    ResultCard("Total savings", result?.let { money(it.third) } ?: "—")
    Text("Formula: final price = original price × (1 − discount / 100).", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun SalaryTool() {
    var amount by remember { mutableStateOf("5000000") }
    var period by remember { mutableStateOf("Monthly") }
    var deductions by remember { mutableStateOf("0") }
    val result = runCatching { FinancialCalculator.salary(amount.toDouble(), period, deductions.toDouble()) }.getOrNull()
    TrackCalculation("Salary", "$amount $period, deductions $deductions%", result?.let { money(it.second) }.orEmpty())
    Text("Salary calculator", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(amount, { amount = it }, label = { Text("Salary amount") }, modifier = Modifier.fillMaxWidth())
    Text("Pay period", style = MaterialTheme.typography.labelLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Daily", "Weekly", "Monthly", "Yearly").forEach { item ->
            FilterChip(selected = period == item, onClick = { period = item }, label = { Text(item) })
        }
    }
    OutlinedTextField(deductions, { deductions = it }, label = { Text("Estimated deductions (%)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Estimated gross monthly", result?.let { money(it.first) } ?: "Invalid input")
    ResultCard("Estimated net monthly", result?.let { money(it.second) } ?: "—")
    Text("Daily salary assumes 26 paid workdays per month; weekly salary uses 52 weeks per year. This is an estimate, not an Indonesian payroll/tax calculation.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SplitBillTool() {
    var total by remember { mutableStateOf("250000") }
    var people by remember { mutableStateOf("3") }
    var tip by remember { mutableStateOf("0") }
    val result = runCatching { FinancialCalculator.splitBill(total.toDouble(), people.toInt(), tip.toDouble()) }.getOrNull()
    TrackCalculation("Split Bill", "$total split $people people, tip $tip%", result?.let { money(it.second) + " per person" }.orEmpty())
    Text("Split bill", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(total, { total = it }, label = { Text("Bill total") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(people, { people = it.filter(Char::isDigit).take(4) }, label = { Text("Number of people") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(tip, { tip = it }, label = { Text("Additional tip (%)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Total including tip", result?.let { money(it.first) } ?: "Invalid input")
    ResultCard("Per person", result?.let { money(it.second) } ?: "—")
    Text("Formula: (bill total × (1 + tip / 100)) ÷ number of people.", style = MaterialTheme.typography.bodySmall)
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
