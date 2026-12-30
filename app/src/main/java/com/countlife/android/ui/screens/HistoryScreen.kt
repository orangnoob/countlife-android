package com.countlife.android.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.countlife.android.core.CalculationEntry
import com.countlife.android.core.CalculationStore
import java.text.DateFormat
import java.util.Date

private val countLifeTools = listOf(
    "Calculator", "Unit Converter", "Date & Calendar", "Time & Clock",
    "Financial", "Daily Utilities"
)

@Composable
fun HistoryScreen(onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var tab by remember { mutableIntStateOf(0) }
    var revision by remember { mutableIntStateOf(0) }
    val entries = remember(revision) { CalculationStore.history(context) }
    val favorites = remember(revision) { CalculationStore.favorites(context) }
    val visibleEntries = when (tab) {
        0 -> entries
        else -> entries.filter { it.saved }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("History & Favorites", style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("History", "Saved Results", "Favorites").forEachIndexed { index, label ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
            }
        }

        when (tab) {
            0, 1 -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${visibleEntries.size} items", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (tab == 0) TextButton(onClick = {
                        CalculationStore.clearHistory(context)
                        revision++
                    }, enabled = entries.isNotEmpty()) { Text("Clear history") }
                }
                if (visibleEntries.isEmpty()) {
                    Text(if (tab == 0) "No calculations yet. Results will appear here when you use tools." else "No saved results yet. Save a result from History.")
                } else visibleEntries.forEach { entry ->
                    HistoryEntryCard(
                        entry = entry,
                        onSave = {
                            CalculationStore.setSaved(context, entry.id, !entry.saved)
                            revision++
                        },
                        onDelete = {
                            CalculationStore.delete(context, entry.id)
                            revision++
                        },
                        onCopy = { clipboard.setText(AnnotatedString(entry.result)) },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${entry.tool}\n${entry.expression}\n= ${entry.result}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share result"))
                        }
                    )
                }
            }
            else -> {
                Text("Favorite tools", color = MaterialTheme.colorScheme.onSurfaceVariant)
                countLifeTools.forEach { tool ->
                    val selected = tool in favorites
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(tool, style = MaterialTheme.typography.titleMedium)
                                Text(if (selected) "Added to favorites" else "Not in favorites",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = {
                                CalculationStore.setFavorite(context, tool, !selected)
                                revision++
                            }) { Text(if (selected) "Remove" else "Add") }
                            if (selected) TextButton(onClick = { onOpenTool(tool) }) { Text("Open") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: CalculationEntry,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(entry.tool, style = MaterialTheme.typography.titleMedium)
                Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.timestamp)),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(entry.expression, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(entry.result, style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onSave) { Text(if (entry.saved) "Unsave" else "Save") }
                TextButton(onClick = onCopy) { Text("Copy") }
                TextButton(onClick = onShare) { Text("Share") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
