package com.countlife.android.core

object DailyUtilitiesCalculator {
    fun fuel(distanceKm: Double, consumptionKmPerLiter: Double, pricePerLiter: Double): FuelResult {
        require(distanceKm >= 0 && consumptionKmPerLiter > 0 && pricePerLiter >= 0)
        val liters = distanceKm / consumptionKmPerLiter
        return FuelResult(liters, liters * pricePerLiter)
    }

    fun electricity(powerWatts: Double, hoursPerDay: Double, days: Int, tariffPerKwh: Double): ElectricityResult {
        require(powerWatts >= 0 && hoursPerDay in 0.0..24.0 && days > 0 && tariffPerKwh >= 0)
        val kwh = powerWatts / 1000.0 * hoursPerDay * days
        return ElectricityResult(kwh, kwh * tariffPerKwh)
    }
}

data class FuelResult(val liters: Double, val totalCost: Double)
data class ElectricityResult(val energyKwh: Double, val totalCost: Double)
