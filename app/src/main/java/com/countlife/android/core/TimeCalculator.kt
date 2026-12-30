package com.countlife.android.core

import java.time.*
import java.time.temporal.ChronoUnit

object TimeCalculator {
    fun convert(local: LocalDateTime, fromZone: String, toZone: String): ZonedDateTime {
        return local.atZone(ZoneId.of(fromZone)).withZoneSameInstant(ZoneId.of(toZone))
    }
    fun difference(first: LocalDateTime, firstZone: String, second: LocalDateTime, secondZone: String): Duration {
        return Duration.between(first.atZone(ZoneId.of(firstZone)).toInstant(), second.atZone(ZoneId.of(secondZone)).toInstant())
    }
    fun worldTime(zone: String, instant: Instant = Instant.now()): ZonedDateTime =
        instant.atZone(ZoneId.of(zone))
    fun formatDuration(millis: Long): String {
        val total = kotlin.math.abs(millis) / 1000
        val hours = total / 3600
        val minutes = (total % 3600) / 60
        val seconds = total % 60
        val ms = (kotlin.math.abs(millis) % 1000) / 10
        return "%02d:%02d:%02d.%02d".format(hours, minutes, seconds, ms)
    }
}
