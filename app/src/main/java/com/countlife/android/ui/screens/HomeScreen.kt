package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(onOpenLibrary: () -> Unit, onCalculator: () -> Unit, onConverter: () -> Unit, onDate: () -> Unit, onTime: () -> Unit, onFinance: () -> Unit, onDaily: () -> Unit, onHistory: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CountLife", style = MaterialTheme.typography.headlineMedium)
        Text("Everyday tools, organized in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text("Quick access", style = MaterialTheme.typography.titleLarge)
        FeatureCard("Calculator", "Standard, percentage and fraction calculations", onCalculator)
        FeatureCard("Unit Converter", "Convert 9 categories with instant comparison", onConverter)
        FeatureCard("Date & Calendar", "Calendar, date difference, age and countdown", onDate)
        FeatureCard("Time & Clock", "World clock, time zones, stopwatch and timer", onTime)
        FeatureCard("Financial", "Currency, discount, salary and bill splitting", onFinance)
        FeatureCard("Daily Utilities", "Fuel cost and electricity usage estimates", onDaily)
        FeatureCard("History & Favorites", "View recent calculations, saved results and favorite tools", onHistory)
        Spacer(Modifier.height(4.dp))
        Card(onClick = onOpenLibrary, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Explore Library", style = MaterialTheme.typography.titleMedium)
                Text("Browse all tools and feature categories", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
fun LibraryScreen(onCalculator: () -> Unit, onConverter: () -> Unit, onDate: () -> Unit, onTime: () -> Unit, onFinance: () -> Unit, onDaily: () -> Unit, onHistory: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Library", style = MaterialTheme.typography.headlineMedium)
        Text("Choose a tool. Each feature has its own dedicated screen.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        LibraryItem("Calculator", "Standard, percentage and fraction", "Available", onCalculator)
        LibraryItem("Unit Converter", "9 categories, precision control and comparison", "Available", onConverter)
        LibraryItem("Date & Calendar", "Calendar, date difference, date calculator, age and countdown", "Available", onDate)
        LibraryItem("Time & Clock", "Analog clock, world clock, time zones, stopwatch and timer", "Available", onTime)
        LibraryItem("Financial", "Currency converter, discount, salary and split bill", "Available", onFinance)
        LibraryItem("Daily Utilities", "Fuel cost and electricity cost estimates", "Available", onDaily)
        LibraryItem("History & Favorites", "Calculation history, saved results and favorite tools", "Available", onHistory)
    }
}

@Composable
private fun LibraryItem(title: String, description: String, status: String, onClick: (() -> Unit)? = null) {
    Card(onClick = { onClick?.invoke() }, enabled = onClick != null, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(status, style = MaterialTheme.typography.labelMedium,
                color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Text("The app currently follows your Android system theme.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("About CountLife", style = MaterialTheme.typography.titleMedium)
                Text("Version 0.8.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
