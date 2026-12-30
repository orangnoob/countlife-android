package com.countlife.android.core

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DateCalculatorTest {
    @Test fun handlesLeapYearsAndMonthBoundaries() {
        assertEquals(LocalDate.of(2025, 2, 28), DateCalculator.add(LocalDate.of(2024, 2, 29), 1, DateUnit.YEARS))
        assertEquals(LocalDate.of(2024, 2, 29), DateCalculator.add(LocalDate.of(2024, 1, 31), 1, DateUnit.MONTHS))
    }

    @Test fun countsDateDifferencesAndInclusiveWorkingDays() {
        assertEquals(2L, DateCalculator.difference(LocalDate.of(2024, 2, 28), LocalDate.of(2024, 3, 1)))
        assertEquals(3L, DateCalculator.workingDays(LocalDate.of(2024, 2, 29), LocalDate.of(2024, 3, 4)))
    }

    @Test fun calculatesAgeAndRejectsFutureBirthDate() {
        val age = DateCalculator.age(LocalDate.of(2000, 1, 1), LocalDate.of(2024, 3, 2))
        assertEquals(24, age.years)
        assertEquals(2, age.months)
        assertEquals(1, age.days)
        assertThrows(IllegalArgumentException::class.java) {
            DateCalculator.age(LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1))
        }
    }
}
