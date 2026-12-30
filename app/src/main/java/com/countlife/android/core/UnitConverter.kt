package com.countlife.android.core

enum class UnitCategory(val title: String, val units: List<String>) {
    LENGTH("Length", listOf("mm", "cm", "m", "km", "inch", "feet")),
    WEIGHT("Weight", listOf("mg", "g", "kg", "ton", "lbs")),
    AREA("Area", listOf("m²", "km²", "hectare", "acre")),
    VOLUME("Volume", listOf("ml", "liter", "gallon (US)")),
    TEMPERATURE("Temperature", listOf("°C", "°F", "K")),
    SPEED("Speed", listOf("km/h", "mph", "m/s")),
    TIME("Time", listOf("second", "minute", "hour", "day")),
    DATA_STORAGE("Data Storage", listOf("B", "KB", "MB", "GB", "TB", "KiB", "MiB", "GiB", "TiB")),
    DATA_TRANSFER("Data Transfer", listOf("bps", "Kbps", "Mbps", "Gbps"))
}

object UnitConverter {
    fun convert(value: Double, category: UnitCategory, from: String, to: String): Double {
        require(value.isFinite()) { "Value must be finite" }
        require(from in category.units && to in category.units) { "Unsupported unit" }
        if (category == UnitCategory.TEMPERATURE) return convertTemperature(value, from, to)
        val factors = factors(category)
        return value * factors.getValue(from) / factors.getValue(to)
    }

    private fun convertTemperature(value: Double, from: String, to: String): Double {
        val kelvin = when (from) {
            "°C" -> value + 273.15
            "°F" -> (value - 32.0) * 5.0 / 9.0 + 273.15
            else -> value
        }
        require(kelvin >= 0.0) { "Temperature cannot be below absolute zero" }
        return when (to) {
            "°C" -> kelvin - 273.15
            "°F" -> (kelvin - 273.15) * 9.0 / 5.0 + 32.0
            else -> kelvin
        }
    }

    private fun factors(category: UnitCategory): Map<String, Double> = when (category) {
        UnitCategory.LENGTH -> mapOf("mm" to .001, "cm" to .01, "m" to 1.0, "km" to 1000.0, "inch" to .0254, "feet" to .3048)
        UnitCategory.WEIGHT -> mapOf("mg" to .001, "g" to 1.0, "kg" to 1000.0, "ton" to 1_000_000.0, "lbs" to 453.59237)
        UnitCategory.AREA -> mapOf("m²" to 1.0, "km²" to 1_000_000.0, "hectare" to 10_000.0, "acre" to 4046.8564224)
        UnitCategory.VOLUME -> mapOf("ml" to 1.0, "liter" to 1000.0, "gallon (US)" to 3785.411784)
        UnitCategory.SPEED -> mapOf("km/h" to (1.0 / 3.6), "mph" to 0.44704, "m/s" to 1.0)
        UnitCategory.TIME -> mapOf("second" to 1.0, "minute" to 60.0, "hour" to 3600.0, "day" to 86400.0)
        UnitCategory.DATA_STORAGE -> mapOf("B" to 1.0, "KB" to 1_000.0, "MB" to 1_000_000.0, "GB" to 1_000_000_000.0, "TB" to 1_000_000_000_000.0, "KiB" to 1024.0, "MiB" to 1_048_576.0, "GiB" to 1_073_741_824.0, "TiB" to 1_099_511_627_776.0)
        UnitCategory.DATA_TRANSFER -> mapOf("bps" to 1.0, "Kbps" to 1_000.0, "Mbps" to 1_000_000.0, "Gbps" to 1_000_000_000.0)
        UnitCategory.TEMPERATURE -> emptyMap()
    }
}
