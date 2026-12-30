package com.countlife.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.countlife.android.core.DateCalculator
import com.countlife.android.core.DateUnit
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateDisplay = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalendarScreen(firstDaySunday: Boolean = false) {
    var tab by remember { mutableIntStateOf(0) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var startText by remember { mutableStateOf(LocalDate.now().toString()) }
    var endText by remember { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var choosingStart by remember { mutableStateOf(true) }
    var weekdaysOnly by remember { mutableStateOf(false) }
    val start = runCatching { LocalDate.parse(startText) }.getOrNull()
    val end = runCatching { LocalDate.parse(endText) }.getOrNull()
    val dateDifference = if (start != null && end != null) kotlin.math.abs(if (weekdaysOnly) DateCalculator.workingDays(start, end) else DateCalculator.difference(start, end)).toString() + if (weekdaysOnly) " hari kerja" else " hari" else ""
    TrackCalculation("Selisih tanggal", "$startText → $endText", dateDifference, (tab == 0 || tab == 1) && dateDifference.isNotBlank())
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tanggal & kalender", style = MaterialTheme.typography.headlineMedium)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
            listOf("Kalender", "Selisih", "Kalkulator tanggal", "Usia", "Hitung mundur", "Pencari hari").forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        when (tab) {
            0, 1 -> {
                Text(if (tab == 0) "Kalender bulanan" else "Selisih tanggal", style = MaterialTheme.typography.titleLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { choosingStart = true }, modifier = Modifier.weight(1f)) { Text("Mulai: " + (start?.format(dateDisplay) ?: "Tidak valid")) }
                    OutlinedButton(onClick = { choosingStart = false }, modifier = Modifier.weight(1f)) { Text("Selesai: " + (end?.format(dateDisplay) ?: "Tidak valid")) }
                }
                CalendarMonth(month, { month = month.minusMonths(1) }, { month = month.plusMonths(1) }, start, end, firstDaySunday) { date ->
                    if (choosingStart) {
                        startText = date.toString()
                        if (end != null && date.isAfter(end)) endText = date.toString()
                        choosingStart = false
                    } else {
                        endText = date.toString()
                        if (start != null && date.isBefore(start)) startText = date.toString()
                        choosingStart = true
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(weekdaysOnly, { weekdaysOnly = it })
                    Text("Hitung hari kerja saja (Senin–Jumat)")
                }
                if (start != null && end != null) {
                    val days = if (weekdaysOnly) DateCalculator.workingDays(start, end) else DateCalculator.difference(start, end)
                    ResultCard("Rentang tanggal", kotlin.math.abs(days).toString() + if (weekdaysOnly) " hari kerja" else " hari",
                        "Selisih bertanda: " + DateCalculator.difference(start, end) + " hari")
                    Text("Jumlah hari kalender (inklusif): " + (kotlin.math.abs(DateCalculator.difference(start, end)) + 1))
                } else Text("Gunakan format tanggal YYYY-MM-DD.", color = MaterialTheme.colorScheme.error)
            }
            2 -> DateAddTool()
            3 -> AgeTool()
            4 -> CountdownTool()
            5 -> DayFinderTool()
        }
    }
}

@Composable
private fun CalendarMonth(month: YearMonth, previous: () -> Unit, next: () -> Unit, start: LocalDate?, end: LocalDate?, firstDaySunday: Boolean, onDate: (LocalDate) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = previous) { Text("‹") }
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = next) { Text("›") }
            }
            Row(Modifier.fillMaxWidth()) {
                (if (firstDaySunday) listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab") else listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")).forEach {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(it, style = MaterialTheme.typography.labelSmall) }
                }
            }
            val offset = if (firstDaySunday) month.atDay(1).dayOfWeek.value % 7 else month.atDay(1).dayOfWeek.value - 1
            val cells: List<LocalDate?> = List(offset) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    (week + List(7 - week.size) { null }).forEach { date ->
                        val chosen = date != null && (date == start || date == end)
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                            .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
                            .clickable(enabled = date != null) { date?.let(onDate) }, contentAlignment = Alignment.Center) {
                            if (date != null) Text(date.dayOfMonth.toString(),
                                color = if (chosen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateAddTool() {
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var amount by remember { mutableStateOf("30") }
    var unit by remember { mutableStateOf(DateUnit.DAYS) }
    var subtract by remember { mutableStateOf(false) }
    val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
    val count = amount.toLongOrNull()
    val result = if (date != null && count != null) runCatching { DateCalculator.add(date, if (subtract) -count else count, unit) }.getOrNull() else null
    TrackCalculation("Kalkulator tanggal", "$dateText ${if (subtract) "−" else "+"} $amount ${unit.name}", result?.toString().orEmpty())
    Text("Tambah atau kurangi tanggal", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(dateText, { dateText = it }, label = { Text("Tanggal awal (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("Jumlah") }, modifier = Modifier.fillMaxWidth())
    DateUnitDropdown(unit) { unit = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !subtract, onClick = { subtract = false }, label = { Text("Tambah") })
        FilterChip(selected = subtract, onClick = { subtract = true }, label = { Text("Kurangi") })
    }
    ResultCard("Hasil", result?.format(dateDisplay) ?: "Masukan tidak valid", "Menggunakan perhitungan kalender untuk bulan dan tahun.")
}

@Composable
private fun DateUnitDropdown(unit: DateUnit, onChange: (DateUnit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text(when (unit.name) { "YEARS" -> "Tahun"; "MONTHS" -> "Bulan"; "WEEKS" -> "Minggu"; else -> "Hari" }) }
        DropdownMenu(expanded, { expanded = false }) {
            DateUnit.entries.forEach { item -> DropdownMenuItem(text = { Text(when (item.name) { "YEARS" -> "Tahun"; "MONTHS" -> "Bulan"; "WEEKS" -> "Minggu"; else -> "Hari" }) }, onClick = { onChange(item); expanded = false }) }
        }
    }
}

@Composable
private fun AgeTool() {
    var birth by remember { mutableStateOf("2000-01-01") }
    var asOf by remember { mutableStateOf(LocalDate.now().toString()) }
    val age = runCatching { DateCalculator.age(LocalDate.parse(birth), LocalDate.parse(asOf)) }.getOrNull()
    TrackCalculation("Kalkulator usia", "$birth → $asOf", age?.let { "${it.years} tahun, ${it.months} bulan, ${it.days} hari" }.orEmpty())
    Text("Kalkulator usia", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(birth, { birth = it }, label = { Text("Tanggal lahir (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(asOf, { asOf = it }, label = { Text("Hitung usia pada tanggal (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Usia", age?.let { it.years.toString() + " tahun, " + it.months + " bulan, " + it.days + " hari" } ?: "Tanggal tidak valid atau tanggal lahir berada di masa depan",
        "Dihitung berdasarkan tahun dan bulan kalender.")
}

@Composable
private fun CountdownTool() {
    var target by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }
    val days = runCatching { DateCalculator.countdown(LocalDate.parse(target)) }.getOrNull()
    TrackCalculation("Hitung mundur tanggal", target, days?.let { "$it hari" }.orEmpty())
    Text("Hitung mundur menuju tanggal", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(target, { target = it }, label = { Text("Tanggal tujuan (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    val label = days?.let { if (it > 0) "$it hari lagi" else if (it < 0) (0 - it).toString() + " hari lalu" else "Hari ini" } ?: "Tanggal tidak valid"
    ResultCard("Sisa waktu", label, "Berdasarkan tanggal lokal perangkat saat ini.")
}

@Composable
private fun DayFinderTool() {
    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
    TrackCalculation("Pencari hari", dateText, date?.let { dayNameId(it) }.orEmpty())
    Text("Pencari hari", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(dateText, { dateText = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    ResultCard("Hari dalam minggu", date?.let { dayNameId(it) } ?: "Tanggal tidak valid",
        date?.let { "Hari " + it.dayOfYear + " dari " + it.year } ?: "Masukkan tanggal yang valid.")
}

@Composable
private fun ResultCard(title: String, value: String, detail: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun dayNameId(date: LocalDate): String = when (date.dayOfWeek) {
    java.time.DayOfWeek.MONDAY -> "Senin"
    java.time.DayOfWeek.TUESDAY -> "Selasa"
    java.time.DayOfWeek.WEDNESDAY -> "Rabu"
    java.time.DayOfWeek.THURSDAY -> "Kamis"
    java.time.DayOfWeek.FRIDAY -> "Jumat"
    java.time.DayOfWeek.SATURDAY -> "Sabtu"
    java.time.DayOfWeek.SUNDAY -> "Minggu"
}
