package com.countlife.android.core

enum class UnitCategory(val title: String, val units: List<String>) {
    LENGTH("Length", listOf("mm", "cm", "m", "km", "inch", "feet")),
    WEIGHT("Weight", listOf("mg", "g", "kg", "ton", "lbs")),
    TEMPERATURE("Temperature", listOf("°C", "°F", "K"))
}

object UnitConverter {
    fun convert(value: Double, category: UnitCategory, from: String, to: String): Double {
        require(from in category.units && to in category.units)
        if (from == to) return value
        return when (category) {
            UnitCategory.LENGTH -> {
                val factors = mapOf("mm" to .001, "cm" to .01, "m" to 1.0, "km" to 1000.0, "inch" to .0254, "feet" to .3048)
                value * factors.getValue(from) / factors.getValue(to)
            }
            UnitCategory.WEIGHT -> {
                val factors = mapOf("mg" to .001, "g" to 1.0, "kg" to 1000.0, "ton" to 1_000_000.0, "lbs" to 453.59237)
                value * factors.getValue(from) / factors.getValue(to)
            }
            UnitCategory.TEMPERATURE -> {
                val c = when (from) { "°C" -> value; "°F" -> (value - 32) * 5 / 9; else -> value - 273.15 }
                when (to) { "°C" -> c; "°F" -> c * 9 / 5 + 32; else -> c + 273.15 }
            }
        }
    }
}
