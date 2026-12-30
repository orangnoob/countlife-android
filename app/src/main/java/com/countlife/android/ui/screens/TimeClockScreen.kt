package com.countlife.android.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.countlife.android.core.TimeCalculator
import kotlinx.coroutines.delay
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localPattern = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeClockScreen(default24Hour: Boolean = true) {
    var tab by remember { mutableIntStateOf(0) }
    var use24 by remember { mutableStateOf(default24Hour) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Waktu & jam", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Format 24 jam", Modifier.weight(1f))
            Switch(use24, { use24 = it })
        }
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("Jam", "Jam dunia", "Zona waktu", "Selisih", "Stopwatch", "Pengatur waktu").forEachIndexed { i, name ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(name) })
            }
        }
        when (tab) {
            0 -> AnalogClock(use24)
            1 -> WorldClock(use24)
            2 -> ZoneConverter(use24)
            3 -> TimeDifference()
            4 -> Stopwatch()
            5 -> CountdownTimer()
        }
    }
}

@Composable
private fun AnalogClock(use24: Boolean) {
    var instant by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) { while (true) { instant = Instant.now(); delay(250) } }
    val z = instant.atZone(ZoneId.systemDefault())
    val pattern = if (use24) "HH:mm:ss" else "hh:mm:ss a"
    val clockSurfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val clockOutline = MaterialTheme.colorScheme.outline
    val clockOnSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val clockOnSurface = MaterialTheme.colorScheme.onSurface
    val clockPrimary = MaterialTheme.colorScheme.primary
    val clockCenterColor = MaterialTheme.colorScheme.primary
    val clockError = MaterialTheme.colorScheme.error
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(ZoneId.systemDefault().id, style = MaterialTheme.typography.labelLarge)
            Canvas(Modifier.size(250.dp)) {
                val c = Offset(size.width / 2, size.height / 2)
                val r = size.minDimension * .44f
                drawCircle(clockSurfaceVariant, r, c)
                drawCircle(clockOutline, r, c, style = Stroke(3.dp.toPx()))
                for (i in 0 until 60) {
                    val a = Math.toRadians(i * 6.0 - 90)
                    val inner = r * if (i % 5 == 0) .81f else .90f
                    drawLine(clockOnSurfaceVariant,
                        Offset(c.x + kotlin.math.cos(a).toFloat() * inner, c.y + kotlin.math.sin(a).toFloat() * inner),
                        Offset(c.x + kotlin.math.cos(a).toFloat() * r * .94f, c.y + kotlin.math.sin(a).toFloat() * r * .94f),
                        if (i % 5 == 0) 3.dp.toPx() else 1.dp.toPx())
                }
                val sec = z.second + z.nano / 1e9
                val min = z.minute + sec / 60
                val hr = z.hour % 12 + min / 60
                fun hand(v: Double, max: Double, len: Float, width: Float, color: androidx.compose.ui.graphics.Color) {
                    val a = Math.toRadians(v / max * 360 - 90)
                    drawLine(color, c, Offset(c.x + kotlin.math.cos(a).toFloat() * r * len, c.y + kotlin.math.sin(a).toFloat() * r * len), width, cap = StrokeCap.Round)
                }
                hand(hr, 12.0, .52f, 6.dp.toPx(), clockOnSurface)
                hand(min, 60.0, .72f, 4.dp.toPx(), clockPrimary)
                hand(sec, 60.0, .82f, 2.dp.toPx(), clockError)
                drawCircle(clockCenterColor, 5.dp.toPx(), c)
            }
            Text(DateTimeFormatter.ofPattern(pattern, Locale("id", "ID")).format(z), style = MaterialTheme.typography.headlineLarge)
            Text(z.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))))
        }
    }
}

@Composable
private fun WorldClock(use24: Boolean) {
    var query by remember { mutableStateOf("") }
    var instant by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) { while (true) { instant = Instant.now(); delay(1000) } }
    val zones = listOf("Asia/Jakarta", "Asia/Makassar", "Asia/Jayapura", "Asia/Singapore", "Asia/Tokyo",
        "Asia/Seoul", "Asia/Dubai", "Europe/London", "Europe/Paris", "America/New_York",
        "America/Los_Angeles", "Australia/Sydney").filter { it.contains(query, true) }
    Text("Jam dunia", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(query, { query = it }, label = { Text("Cari zona waktu") }, modifier = Modifier.fillMaxWidth())
    zones.forEach { id ->
        val time = instant.atZone(ZoneId.of(id))
        val p = if (use24) "HH:mm:ss" else "hh:mm:ss a"
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(id.substringAfter('/').replace('_', ' '), style = MaterialTheme.typography.titleMedium)
                    Text(id, style = MaterialTheme.typography.bodySmall)
                }
                Text(time.format(DateTimeFormatter.ofPattern(p, Locale("id", "ID"))), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZonePicker(label: String, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val zones = listOf("Asia/Jakarta", "Asia/Makassar", "Asia/Jayapura", "Asia/Singapore", "Asia/Tokyo",
        "Europe/London", "Europe/Paris", "America/New_York", "America/Los_Angeles", "Australia/Sydney")
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
            OutlinedTextField(selected, {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
            ExposedDropdownMenu(expanded, { expanded = false }) {
                zones.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { onSelect(item); expanded = false }) }
            }
        }
    }
}

@Composable
private fun ZoneConverter(use24: Boolean) {
    var input by remember { mutableStateOf(LocalDateTime.now().withSecond(0).withNano(0).format(localPattern)) }
    var from by remember { mutableStateOf("Asia/Jakarta") }
    var to by remember { mutableStateOf("Europe/London") }
    var output by remember { mutableStateOf<ZonedDateTime?>(null) }
    TrackCalculation("Konverter zona waktu", "$input $from → $to", output?.toString().orEmpty())
    Text("Konverter zona waktu", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(input, { input = it }, label = { Text("Tanggal/waktu (YYYY-MM-DDTHH:mm)") }, modifier = Modifier.fillMaxWidth())
    ZonePicker("Dari", from) { from = it }
    ZonePicker("Ke", to) { to = it }
    Button(onClick = { output = runCatching { TimeCalculator.convert(LocalDateTime.parse(input), from, to) }.getOrNull() }, modifier = Modifier.fillMaxWidth()) { Text("Konversi") }
    val pattern = if (use24) "yyyy-MM-dd HH:mm z" else "yyyy-MM-dd hh:mm a z"
    ResultCard("Waktu hasil konversi", output?.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault())) ?: "Masukan tidak valid")
    Text("Menggunakan aturan zona waktu IANA, termasuk perubahan waktu musiman.", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun TimeDifference() {
    var a by remember { mutableStateOf(LocalDateTime.now().withSecond(0).withNano(0).format(localPattern)) }
    var b by remember { mutableStateOf(LocalDateTime.now().plusHours(3).withSecond(0).withNano(0).format(localPattern)) }
    var za by remember { mutableStateOf("Asia/Jakarta") }
    var zb by remember { mutableStateOf("Europe/London") }
    var result by remember { mutableStateOf<Duration?>(null) }
    Text("Selisih waktu", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(a, { a = it }, label = { Text("Tanggal/waktu pertama") }, modifier = Modifier.fillMaxWidth())
    ZonePicker("Zona waktu pertama", za) { za = it }
    OutlinedTextField(b, { b = it }, label = { Text("Tanggal/waktu kedua") }, modifier = Modifier.fillMaxWidth())
    ZonePicker("Zona waktu kedua", zb) { zb = it }
    Button(onClick = { result = runCatching { TimeCalculator.difference(LocalDateTime.parse(a), za, LocalDateTime.parse(b), zb) }.getOrNull() }, modifier = Modifier.fillMaxWidth()) { Text("Hitung") }
    val d = result
    val value = d?.let {
        val s = kotlin.math.abs(it.seconds)
        (if (it.isNegative) "−" else "") + "%d days, %02d:%02d:%02d".format(s / 86400, s % 86400 / 3600, s % 3600 / 60, s % 60)
    } ?: "Masukan tidak valid"
    TrackCalculation("Selisih waktu", "$a ($za) ↔ $b ($zb)", value, d != null)
    ResultCard("Selisih waktu", value)
}

@Composable
private fun Stopwatch() {
    var running by remember { mutableStateOf(false) }
    var accumulated by remember { mutableLongStateOf(0L) }
    var started by remember { mutableLongStateOf(0L) }
    var tick by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var laps by remember { mutableStateOf(listOf<Long>()) }
    LaunchedEffect(running) { while (running) { tick = SystemClock.elapsedRealtime(); delay(30) } }
    val elapsed = accumulated + if (running) tick - started else 0L
    Text("Stopwatch", style = MaterialTheme.typography.titleLarge)
    ResultCard("Waktu berlalu", TimeCalculator.formatDuration(elapsed))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            if (running) { accumulated += SystemClock.elapsedRealtime() - started; running = false }
            else { started = SystemClock.elapsedRealtime(); running = true }
        }, modifier = Modifier.weight(1f)) { Text(if (running) "Jeda" else "Mulai") }
        OutlinedButton(onClick = { if (running) laps = laps + elapsed }, enabled = running, modifier = Modifier.weight(1f)) { Text("Putaran") }
        OutlinedButton(onClick = { running = false; accumulated = 0; laps = emptyList(); tick = SystemClock.elapsedRealtime() },
            enabled = !running, modifier = Modifier.weight(1f)) { Text("Atur ulang") }
    }
    laps.forEachIndexed { i, lap -> Text("Putaran " + (i + 1) + ": " + TimeCalculator.formatDuration(lap)) }
}

@Composable
private fun CountdownTimer() {
    var minutes by remember { mutableStateOf("1") }
    var seconds by remember { mutableStateOf("0") }
    var running by remember { mutableStateOf(false) }
    var endAt by remember { mutableLongStateOf(0L) }
    var remaining by remember { mutableLongStateOf(0L) }
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            remaining = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            if (remaining == 0L) { running = false; finished = true }
            delay(100)
        }
    }
    Text("Hitung mundur", style = MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(5) }, label = { Text("Menit") }, modifier = Modifier.weight(1f))
        OutlinedTextField(seconds, { seconds = it.filter(Char::isDigit).take(2) }, label = { Text("Detik") }, modifier = Modifier.weight(1f))
    }
    ResultCard("Tersisa", TimeCalculator.formatDuration(remaining).substringBeforeLast('.'))
    if (finished) Text("Waktu habis", color = MaterialTheme.colorScheme.primary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            val duration = ((minutes.toLongOrNull() ?: 0) * 60 + (seconds.toLongOrNull() ?: 0)).coerceAtLeast(0)
            if (duration > 0) { remaining = duration * 1000; endAt = SystemClock.elapsedRealtime() + remaining; running = true; finished = false }
        }, enabled = !running && ((minutes.toLongOrNull() ?: 0) * 60 + (seconds.toLongOrNull() ?: 0) > 0), modifier = Modifier.weight(1f)) { Text("Mulai") }
        OutlinedButton(onClick = { remaining = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0); running = false },
            enabled = running, modifier = Modifier.weight(1f)) { Text("Jeda") }
        OutlinedButton(onClick = { running = false; remaining = 0; finished = false },
            modifier = Modifier.weight(1f)) { Text("Atur ulang") }
    }
    Text("Timer menggunakan jam monotonik Android saat layar ini aktif. Alarm/notifikasi saat aplikasi berjalan di latar belakang belum didukung.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ResultCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
