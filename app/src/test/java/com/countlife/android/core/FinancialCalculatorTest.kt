package com.countlife.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FinancialCalculatorTest {
    @Test fun calculatesDiscountAndSalaryPeriods() {
        assertEquals(75.0, FinancialCalculator.discount(100.0, 25.0), 1e-9)
        val salary = FinancialCalculator.salary(100.0, "Daily", 10.0)
        assertEquals(2600.0, salary.first, 1e-9)
        assertEquals(2340.0, salary.second, 1e-9)
    }

    @Test fun splitsBillWithTip() {
        val split = FinancialCalculator.splitBill(100.0, 4, 10.0)
        assertEquals(110.0, split.first, 1e-9)
        assertEquals(27.5, split.second, 1e-9)
    }

    @Test fun rejectsInvalidFinancialInputs() {
        assertThrows(IllegalArgumentException::class.java) { FinancialCalculator.discount(100.0, 101.0) }
        assertThrows(IllegalArgumentException::class.java) { FinancialCalculator.splitBill(100.0, 0, 0.0) }
    }
}
