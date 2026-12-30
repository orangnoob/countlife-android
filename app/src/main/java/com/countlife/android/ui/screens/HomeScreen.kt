package com.countlife.android.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(onCalculator: () -> Unit, onConverter: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("CountLife", style = MaterialTheme.typography.headlineMedium)
        Text("Everyday calculations, in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Text("Quick access", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Card(onClick = onCalculator, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Standard Calculator", style = MaterialTheme.typography.titleMedium)
                Text("Arithmetic, percentage, roots and powers", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(onClick = onConverter, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Unit Converter", style = MaterialTheme.typography.titleMedium)
                Text("Length, weight and temperature", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Coming next", style = MaterialTheme.typography.titleLarge)
        Text("Calendar • Time • Finance • Daily utilities", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ToolsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Tools", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Date, time, financial and daily utility tools are planned for upcoming milestones.")
    }
}
