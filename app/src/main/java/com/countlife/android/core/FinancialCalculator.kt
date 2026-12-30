package com.countlife.android.core

import kotlin.math.round

object FinancialCalculator {
    fun discount(original: Double, percent: Double): Double {
        require(original >= 0 && percent in 0.0..100.0)
        return original * (1.0 - percent / 100.0)
    }
    fun salary(amount: Double, period: String, deductions: Double): Pair<Double, Double> {
        require(amount >= 0 && deductions >= 0 && deductions <= 100)
        val monthly = when (period) {
            "Daily" -> amount * 26.0
            "Weekly" -> amount * 52.0 / 12.0
            "Monthly" -> amount
            "Yearly" -> amount / 12.0
            else -> error("Unsupported salary period")
        }
        return monthly to monthly * (1.0 - deductions / 100.0)
    }
    fun splitBill(total: Double, people: Int, tipPercent: Double): Pair<Double, Double> {
        require(total >= 0 && people > 0 && tipPercent >= 0)
        val grand = total * (1 + tipPercent / 100)
        return grand to grand / people
    }
    fun convertCurrency(amount: Double, fromRate: Double, toRate: Double): Double {
        require(amount >= 0 && fromRate > 0 && toRate > 0)
        return amount / fromRate * toRate
    }
}
