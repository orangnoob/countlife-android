package com.countlife.android.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.countlife.android.core.CalculatorEngine
import java.util.Locale

@Composable
fun CalculatorScreen() {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Text("Kalkulator", Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp), style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
            listOf("Standar", "Persentase", "Pecahan").forEachIndexed { index, label ->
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
private fun ResultActions(result: String) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { clipboard.setText(AnnotatedString(result)) }, enabled = result.isNotBlank()) {
            Text("Salin hasil")
        }
        TextButton(onClick = {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "CountLife result: $result")
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan hasil"))
        }, enabled = result.isNotBlank()) {
            Text("Bagikan")
        }
    }
}

@Composable
private fun StandardCalculator() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    var rootDegree by remember { mutableStateOf("3") }
    TrackCalculation("Kalkulator", expression, result, expression.isNotBlank() && expression == result && result != "0")
    val keys = listOf("AC", "(", ")", "÷", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "0", ".", "^", "%", "⌫", "=")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.End) {
                Text(expression.ifBlank { "0" }, style = MaterialTheme.typography.titleLarge, maxLines = 2)
                Text(result, style = MaterialTheme.typography.displaySmall, maxLines = 1)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                ResultActions(result)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("√", "∛", "x²", "x³").forEach { action ->
                FilledTonalButton(
                    onClick = {
                        applyUnaryAction(action, expression, { result = it; expression = it }, { error = it })
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                ) { Text(action) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rootDegree,
                onValueChange = { rootDegree = it.filter(Char::isDigit).take(3) },
                label = { Text("Derajat akar n") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedButton(onClick = {
                runCatching {
                    val degree = rootDegree.toInt()
                    val value = CalculatorEngine.evaluate(expression)
                    CalculatorEngine.nthRoot(value, degree)
                }.onSuccess { value -> result = format(value); expression = result; error = null }
                    .onFailure { error = it.message ?: "Akar tidak valid" }
            }, modifier = Modifier.weight(1f)) { Text("Hitung ⁿ√x") }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(keys) { key ->
                FilledTonalButton(
                    onClick = {
                        error = null
                        when (key) {
                            "AC" -> { expression = ""; result = "0" }
                            "⌫" -> expression = expression.dropLast(1)
                            "=" -> runCatching { CalculatorEngine.evaluate(expression) }
                                .onSuccess { result = format(it); expression = result }
                                .onFailure { error = it.message ?: "Ekspresi tidak valid" }
                            "%" -> runCatching { CalculatorEngine.evaluate(expression) / 100.0 }
                                .onSuccess { result = format(it); expression = result }
                                .onFailure { error = it.message ?: "Masukkan angka terlebih dahulu" }
                            else -> expression += when (key) { "×" -> "*"; "÷" -> "/"; "−" -> "-"; else -> key }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    contentPadding = PaddingValues(4.dp)
                ) { Text(key, style = MaterialTheme.typography.titleLarge) }
            }
        }
    }
}

private fun applyUnaryAction(
    action: String,
    expression: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    runCatching {
        val value = CalculatorEngine.evaluate(expression)
        when (action) {
            "√" -> CalculatorEngine.squareRoot(value)
            "∛" -> CalculatorEngine.cubeRoot(value)
            "x²" -> CalculatorEngine.power(value, 2.0)
            else -> CalculatorEngine.power(value, 3.0)
        }
    }.onSuccess { onSuccess(format(it)) }
        .onFailure { onError(it.message ?: "Perhitungan tidak valid") }
}

@Composable
private fun PercentageCalculator() {
    var amount by remember { mutableStateOf("100") }
    var percent by remember { mutableStateOf("10") }
    var mode by remember { mutableIntStateOf(0) }
    val result = runCatching {
        val value = amount.toDouble()
        val rate = percent.toDouble()
        require(value.isFinite() && rate.isFinite() && rate >= 0.0) { "Masukkan angka valid yang tidak negatif" }
        when (mode) {
            0 -> CalculatorEngine.percentageOf(value, rate)
            1 -> CalculatorEngine.increaseByPercentage(value, rate)
            else -> CalculatorEngine.decreaseByPercentage(value, rate)
        }
    }.getOrNull()
    val explanation = when (mode) {
        0 -> "$percent% of $amount"
        1 -> "$amount increased by $percent%"
        else -> "$amount decreased by $percent%"
    }
    TrackCalculation("Persentase", explanation, result?.let(::format).orEmpty())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Kalkulator persentase", style = MaterialTheme.typography.titleLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("Persentase dari", "Kenaikan", "Penurunan").forEachIndexed { index, label ->
                SegmentedButton(mode == index, { mode = index }, SegmentedButtonDefaults.itemShape(index, 3)) { Text(label) }
            }
        }
        OutlinedTextField(amount, { amount = it }, label = { Text("Jumlah") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(percent, { percent = it }, label = { Text("Persentase (%)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Hasil", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(result?.let { format(it) } ?: "—", style = MaterialTheme.typography.displaySmall)
                Text(explanation, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ResultActions(result?.let(::format).orEmpty())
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
    val calculation = runCatching {
        val first = CalculatorEngine.Fraction.parse(n1, d1)
        val second = CalculatorEngine.Fraction.parse(n2, d2)
        when (operation) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            else -> first / second
        }
    }
    val fraction = calculation.getOrNull()
    val decimal = fraction?.decimal()?.let(::format)
    TrackCalculation("Pecahan", "$n1/$d1 $operation $n2/$d2", fraction?.toString().orEmpty())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Kalkulator pecahan", style = MaterialTheme.typography.titleLarge)
        Text("Pecahan pertama", style = MaterialTheme.typography.labelLarge)
        FractionInputRow(n1, { n1 = it }, d1, { d1 = it })
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("+", "−", "×", "÷").forEachIndexed { index, op ->
                SegmentedButton(operation == op, { operation = op }, SegmentedButtonDefaults.itemShape(index, 4)) { Text(op) }
            }
        }
        Text("Pecahan kedua", style = MaterialTheme.typography.labelLarge)
        FractionInputRow(n2, { n2 = it }, d2, { d2 = it })
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Hasil sederhana", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(fraction?.toString() ?: "—", style = MaterialTheme.typography.displaySmall)
                Text("Desimal: ${decimal ?: "—"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                calculation.exceptionOrNull()?.let {
                    Text(it.message ?: "Pecahan tidak valid", color = MaterialTheme.colorScheme.error)
                }
                ResultActions(fraction?.toString().orEmpty())
            }
        }
    }
}

@Composable
private fun FractionInputRow(
    numerator: String,
    onNumeratorChange: (String) -> Unit,
    denominator: String,
    onDenominatorChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(numerator, onNumeratorChange, label = { Text("Pembilang") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(denominator, onDenominatorChange, label = { Text("Penyebut") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
    }
}

private fun format(value: Double): String {
    if (!value.isFinite()) return "Kesalahan"
    if (value == value.toLong().toDouble()) return value.toLong().toString()
    return String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
}
