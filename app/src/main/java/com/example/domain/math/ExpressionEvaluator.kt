package com.example.domain.math

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed interface EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

class CalculatorException(message: String) : RuntimeException(message)

object ExpressionEvaluator {

    fun evaluate(
        rawExpression: String,
        isDegreeMode: Boolean = true,
        precision: Int = 6
    ): EvalResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return EvalResult.Error("Enter an expression")

        return try {
            val normalized = normalizeExpression(trimmed)
            val parser = Parser(normalized, isDegreeMode)
            val value = parser.parse()
            if (value.isNaN()) {
                EvalResult.Error("Invalid math operation")
            } else if (value.isInfinite()) {
                EvalResult.Error("Result out of range")
            } else {
                EvalResult.Success(
                    value = value,
                    formatted = NumberFormatter.formatDecimal(value, precision = precision)
                )
            }
        } catch (e: CalculatorException) {
            EvalResult.Error(e.message ?: "Invalid expression")
        } catch (_: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    private fun normalizeExpression(input: String): String {
        var s = input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .replace(",", "")
            .replace(" ", "")

        // Auto-close unbalanced open parentheses for live preview convenience
        val openCount = s.count { it == '(' }
        val closeCount = s.count { it == ')' }
        if (openCount > closeCount) {
            s += ")".repeat(openCount - closeCount)
        }
        return s
    }

    private class Parser(
        private val input: String,
        private val isDegreeMode: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            val result = parseExpression()
            if (pos < input.length) {
                throw CalculatorException("Unexpected character '${input[pos]}'")
            }
            return result
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        x += parseTerm()
                    }
                    '-' -> {
                        pos++
                        x -= parseTerm()
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (pos < input.length) {
                when {
                    input[pos] == '*' -> {
                        pos++
                        x *= parsePower()
                    }
                    input[pos] == '/' -> {
                        pos++
                        val divisor = parsePower()
                        if (abs(divisor) < 1e-15) {
                            throw CalculatorException("Cannot divide by zero")
                        }
                        x /= divisor
                    }
                    canStartImplicitMultiply() -> {
                        x *= parsePower()
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun canStartImplicitMultiply(): Boolean {
            if (pos >= input.length) return false
            val ch = input[pos]
            return ch == '(' || ch.isLetter()
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (pos < input.length && input[pos] == '^') {
                pos++
                val exponent = parsePower() // right-associative
                if (base < 0 && exponent % 1.0 != 0.0) {
                    throw CalculatorException("Invalid fractional power")
                }
                val result = base.pow(exponent)
                if (result.isNaN() || result.isInfinite()) {
                    throw CalculatorException("Result out of range")
                }
                return result
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        return parseUnary()
                    }
                    '-' -> {
                        pos++
                        return -parseUnary()
                    }
                }
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var x = parsePrimary()
            while (pos < input.length) {
                when (input[pos]) {
                    '%' -> {
                        pos++
                        x /= 100.0
                    }
                    '!' -> {
                        pos++
                        x = factorial(x)
                    }
                    else -> break
                }
            }
            return x
        }

        private fun parsePrimary(): Double {
            if (pos >= input.length) throw CalculatorException("Incomplete expression")

            val ch = input[pos]
            if (ch == '(') {
                pos++
                if (pos < input.length && input[pos] == ')') {
                    throw CalculatorException("Empty brackets")
                }
                val x = parseExpression()
                if (pos >= input.length || input[pos] != ')') {
                    throw CalculatorException("Missing closing bracket")
                }
                pos++
                return x
            }

            if (ch.isDigit() || ch == '.') {
                return parseNumber()
            }

            if (ch.isLetter()) {
                return parseIdentifier()
            }

            throw CalculatorException("Invalid expression")
        }

        private fun parseNumber(): Double {
            val start = pos
            var dotCount = 0
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
                if (input[pos] == '.') dotCount++
                if (dotCount > 1) throw CalculatorException("Invalid decimal number")
                pos++
            }
            // Handle scientific notation like 1.5E-3
            if (pos < input.length && (input[pos] == 'E' || input[pos] == 'e')) {
                val next = input.getOrNull(pos + 1)
                val afterNext = input.getOrNull(pos + 2)
                if (next != null && (next.isDigit() || ((next == '+' || next == '-') && afterNext?.isDigit() == true))) {
                    pos++
                    if (input[pos] == '+' || input[pos] == '-') pos++
                    while (pos < input.length && input[pos].isDigit()) pos++
                }
            }
            val token = input.substring(start, pos)
            return token.toDoubleOrNull() ?: throw CalculatorException("Invalid number")
        }

        private fun parseIdentifier(): Double {
            val start = pos
            while (pos < input.length && input[pos].isLetter()) {
                pos++
            }
            val name = input.substring(start, pos).lowercase()

            return when (name) {
                "pi" -> PI
                "e" -> E
                else -> {
                    val arg = if (pos < input.length && input[pos] == '(') {
                        parsePrimary()
                    } else {
                        parseUnary()
                    }
                    applyFunction(name, arg)
                }
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    val res = sin(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "cos" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    val res = cos(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "tan" -> {
                    val rad = if (isDegreeMode) Math.toRadians(arg) else arg
                    val cosVal = cos(rad)
                    if (abs(cosVal) < 1e-14) throw CalculatorException("Undefined (tan 90°)")
                    val res = tan(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalculatorException("Domain error: [-1, 1]")
                    val res = asin(arg)
                    if (isDegreeMode) Math.toDegrees(res) else res
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalculatorException("Domain error: [-1, 1]")
                    val res = acos(arg)
                    if (isDegreeMode) Math.toDegrees(res) else res
                }
                "atan" -> {
                    val res = atan(arg)
                    if (isDegreeMode) Math.toDegrees(res) else res
                }
                "sqrt" -> {
                    if (arg < 0.0) throw CalculatorException("Cannot take √ of negative")
                    sqrt(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw CalculatorException("log requires positive input")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw CalculatorException("ln requires positive input")
                    ln(arg)
                }
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw CalculatorException("Unknown function '$name'")
            }
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || x % 1.0 != 0.0) {
                throw CalculatorException("Factorial needs non-negative integer")
            }
            if (x > 170) throw CalculatorException("Factorial overflow")
            val n = x.toInt()
            var acc = 1.0
            for (i in 2..n) acc *= i
            return acc
        }
    }
}
