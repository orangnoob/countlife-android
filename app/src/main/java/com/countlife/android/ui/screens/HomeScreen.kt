package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onOpenLibrary: () -> Unit,
    onCalculator: () -> Unit,
    onConverter: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CountLife", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Everyday tools, organized in one place.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text("Quick access", style = MaterialTheme.typography.titleLarge)
        FeatureCard(
            title = "Calculator",
            description = "Standard, percentage and fraction calculations",
            onClick = onCalculator
        )
        FeatureCard(
            title = "Unit Converter",
            description = "Convert length, weight and temperature",
            onClick = onConverter
        )
        Spacer(Modifier.height(4.dp))
        Card(onClick = onOpenLibrary, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Explore Library", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Browse all tools and feature categories",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, description: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LibraryScreen(onCalculator: () -> Unit, onConverter: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Library", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Choose a tool. Each feature has its own dedicated screen.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        LibraryItem("Calculator", "Standard, percentage and fraction", "Available", onCalculator)
        LibraryItem("Unit Converter", "Length, weight and temperature", "Available", onConverter)
        LibraryItem("Date & Calendar", "Date calculations and calendar tools", "Coming soon")
        LibraryItem("Time", "World clock, timer and stopwatch", "Coming soon")
        LibraryItem("Finance", "Everyday financial calculations", "Coming soon")
        LibraryItem("Daily Utilities", "Useful everyday utilities", "Coming soon")
    }
}

@Composable
private fun LibraryItem(
    title: String,
    description: String,
    status: String,
    onClick: (() -> Unit)? = null
) {
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                status,
                style = MaterialTheme.typography.labelMedium,
                color = if (onClick != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsScreen() {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Text(
                    "The app currently follows your Android system theme.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("About CountLife", style = MaterialTheme.typography.titleMedium)
                Text("Version 0.1.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
