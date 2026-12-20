package com.alamsajid.calcunix.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode { DEG, RAD }

class CalculatorException(message: String) : Exception(message)

/**
 * Pure Kotlin expression evaluator for Calcunix.
 * Supports: + - * / ^, parentheses, postfix ! % ², constants π and e,
 * functions sin, cos, tan, asin, acos, atan, ln, log, sqrt, inv, abs.
 * Implicit multiplication (2π, 3(4+5), 2sin(30)) is supported.
 */
object CalculatorEngine {

    fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): Double {
        val sanitized = balance(expression.trim().replace(",", ""))
        if (sanitized.isEmpty()) throw CalculatorException("Empty expression")
        val tokens = Tokenizer(sanitized).tokenize()
        if (tokens.isEmpty()) throw CalculatorException("Empty expression")
        val parser = Parser(tokens, angleMode)
        val value = parser.parse()
        if (value.isNaN() || value.isInfinite()) throw CalculatorException("Result is undefined")
        return value
    }

    /** Returns grouped, formatted result for live preview, or null if incomplete. */
    fun preview(expression: String, angleMode: AngleMode = AngleMode.DEG): String? {
        val trimmed = expression.trim().trimEnd(',', ' ')
        if (trimmed.isEmpty()) return null
        return try {
            formatGrouped(evaluate(trimmed, angleMode))
        } catch (e: CalculatorException) {
            null
        }
    }

    /** Plain unambiguous string suitable for reuse inside an expression. */
    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) throw CalculatorException("Result is undefined")
        if (value == 0.0) return "0"
        val absValue = abs(value)
        if (absValue >= 1e12 || absValue < 1e-9) return formatScientific(value)
        val rounded = BigDecimal.valueOf(value)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        return rounded.toPlainString()
    }

    /** Formatted for the main display with thousands separators. */
    fun formatGrouped(value: Double): String = groupDigits(format(value))

    fun groupDigits(plain: String): String {
        val negative = plain.startsWith("-")
        val body = if (negative) plain.substring(1) else plain
        if (body.contains('E')) return plain
        val dot = body.indexOf('.')
        val intPart = if (dot >= 0) body.substring(0, dot) else body
        val fracPart = if (dot >= 0) body.substring(dot) else ""
        val grouped = intPart.reversed().chunked(3).joinToString(",").reversed()
        return (if (negative) "-" else "") + grouped + fracPart
    }

    private fun formatScientific(value: Double): String {
        val rounded = BigDecimal.valueOf(value)
            .round(MathContext(10, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val sign = if (rounded.signum() < 0) "-" else ""
        val absBd = rounded.abs()
        val digits = absBd.unscaledValue().toString()
        val exponent = digits.length - 1 - absBd.scale()
        val trimmed = digits.trimEnd('0').ifEmpty { "0" }
        val mantissa = if (trimmed.length <= 1) trimmed else trimmed.substring(0, 1) + "." + trimmed.substring(1)
        return "$sign$mantissa" + "E$exponent"
    }

    private fun balance(expression: String): String {
        var depth = 0
        for (ch in expression) {
            if (ch == '(') depth++ else if (ch == ')') depth--
        }
        return if (depth > 0) expression + ")".repeat(depth) else expression
    }

    private enum class TokType {
        NUMBER, PLUS, MINUS, TIMES, DIVIDE, POWER, LPAREN, RPAREN,
        FACTORIAL, PERCENT, SQUARE, CONST_PI, CONST_E, FUNC
    }

    private data class Token(
        val type: TokType,
        val number: Double = 0.0,
        val name: String = "",
    )

    private class Tokenizer(private val src: String) {
        private var pos = 0

        fun tokenize(): List<Token> {
            val tokens = mutableListOf<Token>()
            while (pos < src.length) {
                val c = src[pos]
                when {
                    c.isWhitespace() -> pos++
                    c.isDigit() || c == '.' -> {
                        val start = pos
                        var dotSeen = false
                        while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) {
                            if (src[pos] == '.') {
                                if (dotSeen) throw CalculatorException("Invalid number")
                                dotSeen = true
                            }
                            pos++
                        }
                        val text = src.substring(start, pos)
                        val num = text.toDoubleOrNull() ?: throw CalculatorException("Invalid number")
                        tokens.add(Token(TokType.NUMBER, number = num))
                    }
                    c == '+' -> { tokens.add(Token(TokType.PLUS)); pos++ }
                    c == '-' || c == '\u2212' -> { tokens.add(Token(TokType.MINUS)); pos++ }
                    c == '*' || c == '\u00D7' || c == '\u00B7' -> { tokens.add(Token(TokType.TIMES)); pos++ }
                    c == '/' || c == '\u00F7' -> { tokens.add(Token(TokType.DIVIDE)); pos++ }
                    c == '^' -> { tokens.add(Token(TokType.POWER)); pos++ }
                    c == '(' -> { tokens.add(Token(TokType.LPAREN)); pos++ }
                    c == ')' -> { tokens.add(Token(TokType.RPAREN)); pos++ }
                    c == '!' -> { tokens.add(Token(TokType.FACTORIAL)); pos++ }
                    c == '%' -> { tokens.add(Token(TokType.PERCENT)); pos++ }
                    c == '\u00B2' -> { tokens.add(Token(TokType.SQUARE)); pos++ }
                    c == '\u221A' -> { tokens.add(Token(TokType.FUNC, name = "sqrt")); pos++ }
                    c == '\u03C0' -> { tokens.add(Token(TokType.CONST_PI)); pos++ }
                    c.isLetter() -> {
                        val start = pos
                        while (pos < src.length && src[pos].isLetter()) pos++
                        val word = src.substring(start, pos).lowercase()
                        when (word) {
                            "sin", "cos", "tan", "asin", "acos", "atan",
                            "ln", "log", "sqrt", "inv", "abs" ->
                                tokens.add(Token(TokType.FUNC, name = word))
                            "pi" -> tokens.add(Token(TokType.CONST_PI))
                            "e" -> tokens.add(Token(TokType.CONST_E))
                            else -> throw CalculatorException("Unknown symbol")
                        }
                    }
                    else -> throw CalculatorException("Invalid character")
                }
            }
            return tokens
        }
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
    ) {
        private var index = 0

        fun parse(): Double {
            val value = parseExpression()
            if (peek() != null) throw CalculatorException("Invalid expression")
            return value
        }

        private fun peek(): Token? = tokens.getOrNull(index)

        private fun advance(): Token = tokens[index++]

        private fun expect(type: TokType) {
            val t = peek()
            if (t == null || t.type != type) throw CalculatorException("Invalid expression")
            advance()
        }

        private fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                when (peek()?.type) {
                    TokType.PLUS -> { advance(); left += parseTerm() }
                    TokType.MINUS -> { advance(); left -= parseTerm() }
                    else -> break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                when (peek()?.type) {
                    TokType.TIMES -> { advance(); left *= parseUnary() }
                    TokType.DIVIDE -> {
                        advance()
                        val right = parseUnary()
                        if (right == 0.0) throw CalculatorException("Cannot divide by zero")
                        left /= right
                    }
                    TokType.NUMBER, TokType.LPAREN, TokType.CONST_PI, TokType.CONST_E, TokType.FUNC -> {
                        left *= parseUnary()
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            return when (peek()?.type) {
                TokType.PLUS -> { advance(); parseUnary() }
                TokType.MINUS -> { advance(); -parseUnary() }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            if (peek()?.type == TokType.POWER) {
                advance()
                val exponent = parseUnary()
                return base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()?.type) {
                    TokType.FACTORIAL -> { advance(); value = factorial(value) }
                    TokType.PERCENT -> { advance(); value /= 100.0 }
                    TokType.SQUARE -> { advance(); value *= value }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw CalculatorException("Invalid expression")
            return when (token.type) {
                TokType.NUMBER -> { advance(); token.number }
                TokType.CONST_PI -> { advance(); PI }
                TokType.CONST_E -> { advance(); E }
                TokType.LPAREN -> {
                    advance()
                    val value = parseExpression()
                    expect(TokType.RPAREN)
                    value
                }
                TokType.FUNC -> {
                    advance()
                    val arg = if (peek()?.type == TokType.LPAREN) {
                        advance()
                        val v = parseExpression()
                        expect(TokType.RPAREN)
                        v
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw CalculatorException("Invalid expression")
            }
        }

        private fun factorial(value: Double): Double {
            if (value < 0.0 || value != kotlin.math.floor(value) || value > 170.0) {
                throw CalculatorException("Invalid input")
            }
            var result = 1.0
            var i = 2
            while (i <= value.toInt()) {
                result *= i
                i++
            }
            return result
        }

        private fun applyFunction(name: String, x: Double): Double {
            return when (name) {
                "sin" -> cleanTrig(sin(toRadians(x)))
                "cos" -> cleanTrig(cos(toRadians(x)))
                "tan" -> {
                    val rad = toRadians(x)
                    if (abs(cos(rad)) < 1e-12) throw CalculatorException("Undefined result")
                    cleanTrig(tan(rad))
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw CalculatorException("Invalid input")
                    fromRadians(asin(x))
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw CalculatorException("Invalid input")
                    fromRadians(acos(x))
                }
                "atan" -> fromRadians(atan(x))
                "ln" -> {
                    if (x <= 0.0) throw CalculatorException("Invalid input")
                    ln(x)
                }
                "log" -> {
                    if (x <= 0.0) throw CalculatorException("Invalid input")
                    log10(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw CalculatorException("Invalid input")
                    sqrt(x)
                }
                "inv" -> {
                    if (x == 0.0) throw CalculatorException("Cannot divide by zero")
                    1.0 / x
                }
                "abs" -> abs(x)
                else -> throw CalculatorException("Unknown function")
            }
        }

        private fun toRadians(v: Double): Double =
            if (angleMode == AngleMode.DEG) Math.toRadians(v) else v

        private fun fromRadians(v: Double): Double =
            if (angleMode == AngleMode.DEG) Math.toDegrees(v) else v

        private fun cleanTrig(v: Double): Double = if (abs(v) < 1e-12) 0.0 else v
    }
}
