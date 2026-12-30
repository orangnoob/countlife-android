package com.countlife.android.core

object CalculatorEngine {
    fun evaluate(expression: String): Double {
        val parser = Parser(expression.replace("×", "*").replace("÷", "/"))
        val result = parser.expression()
        parser.spaces()
        require(parser.end()) { "Invalid expression" }
        require(result.isFinite()) { "Result is not finite" }
        return result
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
            var v = term()
            while (true) {
                spaces()
                v = when { take('+') -> v + term(); take('-') -> v - term(); else -> return v }
            }
        }
        private fun term(): Double {
            var v = power()
            while (true) {
                spaces()
                v = when {
                    take('*') -> v * power()
                    take('/') -> { val d = power(); require(d != 0.0) { "Cannot divide by zero" }; v / d }
                    else -> return v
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
            return when { take('+') -> unary(); take('-') -> -unary(); else -> primary() }
        }
        private fun primary(): Double {
            spaces()
            if (take('(')) {
                val v = expression()
                spaces()
                require(take(')')) { "Missing closing parenthesis" }
                return v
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
        private fun Double.pow(exponent: Double) = Math.pow(this, exponent)
    }
}
