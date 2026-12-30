package com.countlife.android.core

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeCalculatorTest {
    @Test fun convertsAcrossTimeZones() {
        val local = LocalDateTime.of(2024, 1, 1, 12, 0)
        val converted = TimeCalculator.convert(local, "Asia/Jakarta", "Asia/Tokyo")
        assertEquals(14, converted.hour)
        assertEquals(1, converted.dayOfMonth)
    }

    @Test fun calculatesElapsedTimeAcrossZones() {
        val first = LocalDateTime.of(2024, 1, 1, 12, 0)
        val second = LocalDateTime.of(2024, 1, 1, 14, 0)
        assertEquals(1L, TimeCalculator.difference(first, "Asia/Jakarta", second, "Asia/Tokyo").toHours())
    }

    @Test fun formatsStopwatchDuration() {
        assertEquals("01:01:01.23", TimeCalculator.formatDuration(3_661_230L))
    }
}
