package com.countlife.android.core

import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.pow

object CalculatorEngine {
    fun evaluate(expression: String): Double {
        require(expression.isNotBlank()) { "Enter an expression" }
        val parser = Parser(expression.replace("×", "*").replace("÷", "/").replace("−", "-"))
        val result = parser.expression()
        parser.spaces()
        require(parser.end()) { "Invalid expression" }
        require(result.isFinite()) { "Result is not finite" }
        return result
    }

    fun squareRoot(value: Double): Double {
        require(value >= 0.0) { "Square root requires a non-negative number" }
        return checked(kotlin.math.sqrt(value))
    }

    fun cubeRoot(value: Double): Double = checked(Math.cbrt(value))

    fun power(base: Double, exponent: Double): Double = checked(base.pow(exponent))

    fun nthRoot(value: Double, degree: Int): Double {
        require(degree > 0) { "Root degree must be greater than zero" }
        require(!(value < 0.0 && degree % 2 == 0)) { "Even root requires a non-negative number" }
        val result = if (value < 0.0) -abs(value).pow(1.0 / degree) else value.pow(1.0 / degree)
        return checked(result)
    }

    fun percentageOf(amount: Double, percent: Double): Double =
        checked(amount * percent / 100.0)

    fun increaseByPercentage(amount: Double, percent: Double): Double =
        checked(amount + percentageOf(amount, percent))

    fun decreaseByPercentage(amount: Double, percent: Double): Double =
        checked(amount - percentageOf(amount, percent))

    private fun checked(value: Double): Double {
        require(value.isFinite()) { "Result is not finite" }
        return value
    }

    data class Fraction private constructor(val numerator: BigInteger, val denominator: BigInteger) {
        operator fun plus(other: Fraction) = create(
            numerator * other.denominator + other.numerator * denominator,
            denominator * other.denominator
        )
        operator fun minus(other: Fraction) = create(
            numerator * other.denominator - other.numerator * denominator,
            denominator * other.denominator
        )
        operator fun times(other: Fraction) = create(
            numerator * other.numerator,
            denominator * other.denominator
        )
        operator fun div(other: Fraction): Fraction {
            require(other.numerator != BigInteger.ZERO) { "Cannot divide by zero" }
            return create(numerator * other.denominator, denominator * other.numerator)
        }
        fun decimal(): Double = numerator.toDouble() / denominator.toDouble()
        override fun toString(): String = if (denominator == BigInteger.ONE) numerator.toString()
            else "$numerator/$denominator"

        companion object {
            fun parse(numerator: String, denominator: String): Fraction {
                val n = numerator.toBigIntegerOrNull() ?: throw IllegalArgumentException("Invalid numerator")
                val d = denominator.toBigIntegerOrNull() ?: throw IllegalArgumentException("Invalid denominator")
                require(d != BigInteger.ZERO) { "Denominator cannot be zero" }
                return create(n, d)
            }
            private fun create(n: BigInteger, d: BigInteger): Fraction {
                require(d != BigInteger.ZERO) { "Denominator cannot be zero" }
                val sign = if (d.signum() < 0) BigInteger.valueOf(-1) else BigInteger.ONE
                val nn = n * sign
                val dd = d.abs()
                val gcd = nn.abs().gcd(dd)
                return Fraction(nn / gcd, dd / gcd)
            }
        }
    }

    private class Parser(private val s: String) {
        private var i = 0
        fun end() = i >= s.length
        fun spaces() { while (!end() && s[i].isWhitespace()) i++ }
        private fun take(c: Char): Boolean {
            if (!end() && s[i] == c) { i++; return true }
            return false
        }
        fun expression(): Double {
            var value = term()
            while (true) {
                spaces()
                value = when {
                    take('+') -> value + term()
                    take('-') -> value - term()
                    else -> return value
                }
            }
        }
        private fun term(): Double {
            var value = power()
            while (true) {
                spaces()
                value = when {
                    take('*') -> value * power()
                    take('/') -> {
                        val divisor = power()
                        require(divisor != 0.0) { "Cannot divide by zero" }
                        value / divisor
                    }
                    else -> return value
                }
            }
        }
        private fun power(): Double {
            val base = unary()
            spaces()
            return if (take('^')) base.pow(power()) else base
        }
        private fun unary(): Double {
            spaces()
            return when {
                take('+') -> unary()
                take('-') -> -unary()
                else -> primary()
            }
        }
        private fun primary(): Double {
            spaces()
            if (take('(')) {
                val value = expression()
                spaces()
                require(take(')')) { "Missing closing parenthesis" }
                return value
            }
            val start = i
            var dot = false
            while (!end()) {
                val c = s[i]
                if (c.isDigit()) i++
                else if (c == '.' && !dot) { dot = true; i++ }
                else break
            }
            require(i > start) { "Number expected" }
            return s.substring(start, i).toDouble()
        }
    }
}
