package com.countlife.android.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.countlife.android.core.CalculatorEngine
import kotlin.math.abs

@Composable
fun CalculatorScreen() {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Text("Calculator", Modifier.padding(start = 20.dp, top = 18.dp), style = MaterialTheme.typography.headlineMedium)
        TabRow(selectedTabIndex = tab) {
            listOf("Standard", "Percentage", "Fraction").forEachIndexed { index, label ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
            }
        }
        when (tab) {
            0 -> StandardCalculator()
            1 -> PercentageCalculator()
            else -> FractionCalculator()
        }
    }
}

@Composable
private fun StandardCalculator() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    val keys = listOf("AC", "(", ")", "÷", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "√", "0", ".", "^", "%", "⌫", "=")
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.End) {
                Text(expression.ifBlank { "0" }, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
                Text(result, style = MaterialTheme.typography.displaySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(keys) { key ->
                FilledTonalButton(onClick = {
                    error = null
                    when (key) {
                        "AC" -> { expression = ""; result = "0" }
                        "⌫" -> expression = expression.dropLast(1)
                        "=" -> try { result = format(CalculatorEngine.evaluate(expression)); expression = result } catch (e: Exception) { error = e.message ?: "Invalid expression" }
                        "√" -> try { result = format(kotlin.math.sqrt(expression.toDouble())); expression = result } catch (_: Exception) { error = "Enter a non-negative number" }
                        "%" -> try { result = format(expression.toDouble() / 100.0); expression = result } catch (_: Exception) { error = "Enter a number first" }
                        else -> expression += when (key) { "×" -> "*"; "÷" -> "/"; "−" -> "-"; else -> key }
                    }
                }, modifier = Modifier.fillMaxWidth().height(58.dp)) { Text(key, style = MaterialTheme.typography.titleLarge) }
            }
        }
    }
}

@Composable
private fun PercentageCalculator() {
    var amount by remember { mutableStateOf("100") }
    var percent by remember { mutableStateOf("10") }
    val value = amount.toDoubleOrNull()
    val rate = percent.toDoubleOrNull()
    val result = if (value != null && rate != null) value * rate / 100.0 else null
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Percentage Calculator", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(percent, { percent = it }, label = { Text("Percentage (%)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Result", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(result?.let { format(it) } ?: "—", style = MaterialTheme.typography.displaySmall)
                Text(if (result != null) "$percent% of $amount" else "Enter valid numbers")
            }
        }
    }
}

@Composable
private fun FractionCalculator() {
    var n1 by remember { mutableStateOf("1") }
    var d1 by remember { mutableStateOf("2") }
    var n2 by remember { mutableStateOf("1") }
    var d2 by remember { mutableStateOf("3") }
    var operation by remember { mutableStateOf("+") }
    val a = n1.toLongOrNull()
    val b = d1.toLongOrNull()
    val c = n2.toLongOrNull()
    val d = d2.toLongOrNull()
    val fraction = if (a != null && b != null && c != null && d != null && b != 0L && d != 0L) {
        val numerator = when (operation) {
            "+" -> a * d + c * b
            "−" -> a * d - c * b
            "×" -> a * c
            else -> a * d
        }
        val denominator = if (operation == "×") b * d else if (operation == "÷") b * c else b * d
        if (denominator == 0L) null else simplify(numerator, denominator)
    } else null

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Fraction Calculator", style = MaterialTheme.typography.titleLarge)
        Text("First fraction", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(n1, { n1 = it }, label = { Text("Numerator") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(d1, { d1 = it }, label = { Text("Denominator") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("+", "−", "×", "÷").forEachIndexed { index, op ->
                SegmentedButton(operation == op, { operation = op }, SegmentedButtonDefaults.itemShape(index, 4)) { Text(op) }
            }
        }
        Text("Second fraction", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(n2, { n2 = it }, label = { Text("Numerator") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(d2, { d2 = it }, label = { Text("Denominator") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Simplified result", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(fraction?.let { "${it.first}/${it.second}" } ?: "—", style = MaterialTheme.typography.displaySmall)
                if (b == 0L || d == 0L) Text("Denominator cannot be zero", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun simplify(n: Long, d: Long): Pair<Long, Long> {
    fun gcd(x: Long, y: Long): Long = if (y == 0L) abs(x) else gcd(y, x % y)
    val divisor = gcd(n, d).coerceAtLeast(1L)
    val sign = if (d < 0) -1 else 1
    return (n / divisor * sign) to (abs(d) / divisor)
}

private fun format(value: Double): String =
    if (value.isFinite() && value == value.toLong().toDouble()) value.toLong().toString()
    else "%.8f".format(value).trimEnd('0').trimEnd('.')
