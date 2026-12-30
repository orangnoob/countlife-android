package com.countlife.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onOpenLibrary: () -> Unit, onCalculator: () -> Unit, onConverter: () -> Unit,
    onDate: () -> Unit, onTime: () -> Unit, onFinance: () -> Unit,
    onDaily: () -> Unit, onHistory: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("CountLife", style = MaterialTheme.typography.headlineMedium)
            Text("Semua alat harian dalam satu tempat.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ruang kerja harian", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("7 kategori alat untuk membantu perhitungan, konversi, waktu, dan kebutuhan sehari-hari.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                FilledTonalButton(onClick = onOpenLibrary) { Text("Jelajahi semua alat") }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryTile("7", "Kategori alat", Modifier.weight(1f))
            SummaryTile("Offline", "Sebagian besar fitur", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Akses cepat", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onOpenLibrary) { Text("Lihat semua") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardTile("Kalkulator", "Hitung cepat", Icons.Outlined.Calculate, Modifier.weight(1f), onCalculator)
            DashboardTile("Konverter", "Ubah satuan", Icons.Outlined.SwapHoriz, Modifier.weight(1f), onConverter)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardTile("Tanggal", "Kalender & usia", Icons.Outlined.CalendarMonth, Modifier.weight(1f), onDate)
            DashboardTile("Waktu", "Zona waktu & timer", Icons.Outlined.Schedule, Modifier.weight(1f), onTime)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardTile("Keuangan", "Diskon & mata uang", Icons.Outlined.CurrencyExchange, Modifier.weight(1f), onFinance)
            DashboardTile("Riwayat", "Hasil tersimpan", Icons.Outlined.History, Modifier.weight(1f), onHistory)
        }
        OutlinedCard(onClick = onDaily, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("Utilitas harian", style = MaterialTheme.typography.titleMedium)
                    Text("Hitung biaya bahan bakar dan listrik", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SummaryTile(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DashboardTile(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LibraryScreen(
    onCalculator: () -> Unit, onConverter: () -> Unit, onDate: () -> Unit,
    onTime: () -> Unit, onFinance: () -> Unit, onDaily: () -> Unit, onHistory: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pustaka alat", style = MaterialTheme.typography.headlineMedium)
        Text("Pilih alat berdasarkan kebutuhan Anda.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        LibraryItem("Kalkulator", "Operasi dasar, persentase, dan pecahan", onCalculator)
        LibraryItem("Konverter satuan", "Panjang, berat, suhu, data, kecepatan, dan lainnya", onConverter)
        LibraryItem("Tanggal & kalender", "Kalender, selisih tanggal, usia, dan hitung tanggal", onDate)
        LibraryItem("Waktu & jam", "Jam dunia, zona waktu, stopwatch, dan timer", onTime)
        LibraryItem("Keuangan", "Konversi mata uang, diskon, gaji, dan pembagian tagihan", onFinance)
        LibraryItem("Utilitas harian", "Estimasi biaya bahan bakar dan listrik", onDaily)
        LibraryItem("Riwayat & favorit", "Riwayat perhitungan, hasil tersimpan, dan alat favorit", onHistory)
    }
}

@Composable
private fun LibraryItem(title: String, description: String, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Text("Buka", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}
