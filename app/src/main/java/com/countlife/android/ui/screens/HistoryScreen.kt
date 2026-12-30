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

private val countLifeTools = listOf("Calculator", "Unit Converter", "Date & Calendar", "Time & Clock", "Financial", "Daily Utilities")

@Composable
fun HistoryScreen(onOpenTool: (String) -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var tab by remember { mutableIntStateOf(0) }
    var revision by remember { mutableIntStateOf(0) }
    val entries = remember(revision) { CalculationStore.history(context) }
    val favorites = remember(revision) { CalculationStore.favorites(context) }
    val visibleEntries = if (tab == 0) entries else entries.filter { it.saved }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Riwayat & favorit", style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("Riwayat", "Hasil tersimpan", "Favorit").forEachIndexed { index, label ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
            }
        }
        when (tab) {
            0, 1 -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${visibleEntries.size} item", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (tab == 0) TextButton(onClick = { CalculationStore.clearHistory(context); revision++ }, enabled = entries.isNotEmpty()) { Text("Hapus riwayat") }
                }
                if (visibleEntries.isEmpty()) {
                    Text(if (tab == 0) "Belum ada perhitungan. Hasil akan muncul di sini setelah Anda menggunakan alat." else "Belum ada hasil tersimpan. Simpan hasil dari tab Riwayat.")
                } else visibleEntries.forEach { entry ->
                    HistoryEntryCard(
                        entry = entry,
                        onSave = { CalculationStore.setSaved(context, entry.id, !entry.saved); revision++ },
                        onDelete = { CalculationStore.delete(context, entry.id); revision++ },
                        onCopy = { clipboard.setText(AnnotatedString(entry.result)) },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${entry.tool}\n${entry.expression}\n= ${entry.result}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Bagikan hasil"))
                        }
                    )
                }
            }
            else -> {
                Text("Alat favorit", color = MaterialTheme.colorScheme.onSurfaceVariant)
                countLifeTools.forEach { tool ->
                    val selected = tool in favorites
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(when (tool) { "Calculator" -> "Kalkulator"; "Unit Converter" -> "Konverter satuan"; "Date & Calendar" -> "Tanggal & kalender"; "Time & Clock" -> "Waktu & jam"; "Financial" -> "Keuangan"; else -> "Utilitas harian" }, style = MaterialTheme.typography.titleMedium)
                                Text(if (selected) "Ditambahkan ke favorit" else "Belum menjadi favorit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { CalculationStore.setFavorite(context, tool, !selected); revision++ }) { Text(if (selected) "Hapus" else "Tambah") }
                            if (selected) TextButton(onClick = { onOpenTool(tool) }) { Text("Buka") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(entry: CalculationEntry, onSave: () -> Unit, onDelete: () -> Unit, onCopy: () -> Unit, onShare: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(when(entry.tool) {
                    "Calculator" -> "Kalkulator"
                    "Unit Converter" -> "Konverter satuan"
                    "Date & Calendar" -> "Tanggal & kalender"
                    "Time & Clock" -> "Waktu & jam"
                    "Financial" -> "Keuangan"
                    "Daily Utilities" -> "Utilitas harian"
                    else -> entry.tool
                }, style = MaterialTheme.typography.titleMedium)
                Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(entry.expression, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(entry.result, style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onSave) { Text(if (entry.saved) "Batal simpan" else "Simpan") }
                TextButton(onClick = onCopy) { Text("Salin") }
                TextButton(onClick = onShare) { Text("Bagikan") }
                TextButton(onClick = onDelete) { Text("Hapus") }
            }
        }
    }
}
