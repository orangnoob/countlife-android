package com.countlife.android.core

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

object DateCalculator {
    fun difference(start: LocalDate, end: LocalDate): Long = ChronoUnit.DAYS.between(start, end)
    fun workingDays(start: LocalDate, end: LocalDate): Long {
        val first = minOf(start, end); val last = maxOf(start, end)
        var count = 0L; var date = first
        while (!date.isAfter(last)) {
            if (date.dayOfWeek.value <= 5) count++
            date = date.plusDays(1)
        }
        return if (start <= end) count else -count
    }
    fun add(date: LocalDate, amount: Long, unit: DateUnit): LocalDate = when (unit) {
        DateUnit.DAYS -> date.plusDays(amount)
        DateUnit.WEEKS -> date.plusWeeks(amount)
        DateUnit.MONTHS -> date.plusMonths(amount)
        DateUnit.YEARS -> date.plusYears(amount)
    }
    fun age(birthDate: LocalDate, onDate: LocalDate = LocalDate.now()): Period {
        require(!birthDate.isAfter(onDate)) { "Birth date cannot be in the future" }
        return Period.between(birthDate, onDate)
    }
    fun countdown(target: LocalDate, from: LocalDate = LocalDate.now()): Long = ChronoUnit.DAYS.between(from, target)
    fun dayName(date: LocalDate): String = date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
}
enum class DateUnit { DAYS, WEEKS, MONTHS, YEARS }
