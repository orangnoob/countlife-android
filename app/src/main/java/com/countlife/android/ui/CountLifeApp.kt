package com.countlife.android.ui
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.countlife.android.ui.screens.*

private enum class Destination(val label: String) { Home("Home"), Calculator("Calculator"), Converter("Convert"), Tools("Tools") }

@Composable
fun CountLifeApp() {
    var selected by remember { mutableStateOf(Destination.Home) }
    Scaffold(bottomBar = {
        NavigationBar {
            Destination.entries.forEach { item ->
                NavigationBarItem(
                    selected = selected == item,
                    onClick = { selected = item },
                    icon = { Icon(when (item) {
                        Destination.Home -> Icons.Default.Home
                        Destination.Calculator -> Icons.Default.Calculate
                        Destination.Converter -> Icons.Default.SwapHoriz
                        Destination.Tools -> Icons.Default.Build
                    }, contentDescription = item.label) },
                    label = { Text(item.label) }
                )
            }
        }
    }) { padding ->
        Box(Modifier.padding(padding)) {
            when (selected) {
                Destination.Home -> HomeScreen({ selected = Destination.Calculator }, { selected = Destination.Converter })
                Destination.Calculator -> CalculatorScreen()
                Destination.Converter -> ConverterScreen()
                Destination.Tools -> ToolsScreen()
            }
        }
    }
}
