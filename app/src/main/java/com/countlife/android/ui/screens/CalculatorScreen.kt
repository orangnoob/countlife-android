package com.countlife.android.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.countlife.android.core.CalculatorEngine

@Composable
fun CalculatorScreen() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    val keys = listOf("AC", "(", ")", "÷", "7", "8", "9", "×", "4", "5", "6", "−", "1", "2", "3", "+", "√", "0", ".", "^", "%", "⌫", "=")
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Calculator", style = MaterialTheme.typography.headlineMedium)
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
private fun format(value: Double): String =
    if (value.isFinite() && value == value.toLong().toDouble()) value.toLong().toString()
    else "%.8f".format(value).trimEnd('0').trimEnd('.')
