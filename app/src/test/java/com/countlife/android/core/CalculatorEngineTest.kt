package com.countlife.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorEngineTest {
    @Test fun evaluatesOperatorPrecedenceAndParentheses() {
        assertEquals(14.0, CalculatorEngine.evaluate("2 + 3 * 4"), 1e-9)
        assertEquals(20.0, CalculatorEngine.evaluate("(2 + 3) * 4"), 1e-9)
    }

    @Test fun evaluatesPowerAndUnaryMinus() {
        assertEquals(9.0, CalculatorEngine.evaluate("3^2"), 1e-9)
        assertEquals(-8.0, CalculatorEngine.evaluate("-2^3"), 1e-9)
    }

    @Test fun rejectsDivisionByZeroAndMalformedInput() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("4 / 0") }
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("2 +") }
    }

    @Test fun rootsAndPercentagesAreCorrect() {
        assertEquals(3.0, CalculatorEngine.squareRoot(9.0), 1e-9)
        assertEquals(-2.0, CalculatorEngine.cubeRoot(-8.0), 1e-9)
        assertEquals(-2.0, CalculatorEngine.nthRoot(-8.0, 3), 1e-9)
        assertEquals(25.0, CalculatorEngine.percentageOf(100.0, 25.0), 1e-9)
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.nthRoot(-16.0, 2) }
    }

    @Test fun fractionsNormalizeAndCalculateExactly() {
        val a = CalculatorEngine.Fraction.parse("2", "4")
        val b = CalculatorEngine.Fraction.parse("1", "4")
        assertEquals("1/2", a.toString())
        assertEquals("3/4", (a + b).toString())
        assertEquals("1/4", (a - b).toString())
        assertEquals("1/8", (a * b).toString())
        assertEquals("2", (a / b).toString())
    }
}
