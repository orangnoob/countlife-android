package com.countlife.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DailyUtilitiesCalculatorTest {
    @Test fun estimatesFuelCost() {
        val result = DailyUtilitiesCalculator.fuel(150.0, 15.0, 10000.0)
        assertEquals(10.0, result.liters, 1e-9)
        assertEquals(100000.0, result.totalCost, 1e-9)
    }

    @Test fun estimatesElectricityCost() {
        val result = DailyUtilitiesCalculator.electricity(1000.0, 2.0, 30, 1500.0)
        assertEquals(60.0, result.energyKwh, 1e-9)
        assertEquals(90000.0, result.totalCost, 1e-9)
    }

    @Test fun rejectsInvalidUsage() {
        assertThrows(IllegalArgumentException::class.java) { DailyUtilitiesCalculator.fuel(10.0, 0.0, 1000.0) }
        assertThrows(IllegalArgumentException::class.java) { DailyUtilitiesCalculator.electricity(100.0, 25.0, 1, 1000.0) }
    }
}
