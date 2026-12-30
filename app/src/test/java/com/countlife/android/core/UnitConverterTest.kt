package com.countlife.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UnitConverterTest {
    @Test fun convertsLengthAndBinaryStorage() {
        assertEquals(1000.0, UnitConverter.convert(1.0, UnitCategory.LENGTH, "km", "m"), 1e-9)
        assertEquals(1024.0, UnitConverter.convert(1.0, UnitCategory.DATA_STORAGE, "KiB", "B"), 1e-9)
        assertEquals(1000.0, UnitConverter.convert(1.0, UnitCategory.DATA_STORAGE, "KB", "B"), 1e-9)
    }

    @Test fun convertsTemperatureAndRejectsAbsoluteZeroViolation() {
        assertEquals(32.0, UnitConverter.convert(0.0, UnitCategory.TEMPERATURE, "°C", "°F"), 1e-9)
        assertEquals(273.15, UnitConverter.convert(32.0, UnitCategory.TEMPERATURE, "°F", "K"), 1e-9)
        assertThrows(IllegalArgumentException::class.java) {
            UnitConverter.convert(-274.0, UnitCategory.TEMPERATURE, "°C", "K")
        }
    }

    @Test fun rejectsUnsupportedUnitsAndNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) {
            UnitConverter.convert(Double.NaN, UnitCategory.LENGTH, "m", "km")
        }
        assertThrows(IllegalArgumentException::class.java) {
            UnitConverter.convert(1.0, UnitCategory.LENGTH, "m", "liter")
        }
    }
}
