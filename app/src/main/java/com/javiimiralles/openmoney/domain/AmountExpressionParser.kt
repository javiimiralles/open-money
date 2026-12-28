package com.javiimiralles.openmoney.domain

import kotlin.math.abs

private const val ZERO_EPSILON = 1e-12

fun hasExpressionOperator(input: String): Boolean {
    val sanitized = sanitizeExpression(input)
    if (sanitized.isEmpty()) return false
    val body = if (sanitized[0] == '+' || sanitized[0] == '-') sanitized.substring(1) else sanitized
    return body.any { it == '+' || it == '-' || it == '*' || it == '/' }
}

fun evaluateAmountExpression(input: String): Double? {
    val sanitized = sanitizeExpression(input)
    if (sanitized.isEmpty()) return null
    val parser = ExpressionParser(sanitized)
    val result = parser.parseExpression() ?: return null
    if (!parser.isAtEnd() || !result.isFinite()) return null
    return result
}

fun resolveAmountInput(input: String): Double? =
    if (hasExpressionOperator(input)) {
        evaluateAmountExpression(input)
    } else {
        parseAmount(input)
    }

private fun sanitizeExpression(input: String): String =
    input.trim()
        .replace(Regex("\\s"), "")
        .replace('×', '*')
        .replace('÷', '/')
        .replace('−', '-')

private class ExpressionParser(private val source: String) {
    private var index = 0

    fun isAtEnd(): Boolean = index >= source.length

    fun parseExpression(): Double? {
        var left = parseTerm() ?: return null
        while (!isAtEnd()) {
            val op = source[index]
            if (op != '+' && op != '-') break
            index += 1
            val right = parseTerm() ?: return null
            left = if (op == '+') left + right else left - right
            if (!left.isFinite()) return null
        }
        return left
    }

    private fun parseTerm(): Double? {
        var left = parseFactor() ?: return null
        while (!isAtEnd()) {
            val op = source[index]
            if (op != '*' && op != '/') break
            index += 1
            val right = parseFactor() ?: return null
            if (op == '/') {
                if (abs(right) < ZERO_EPSILON) return null
                left /= right
            } else {
                left *= right
            }
            if (!left.isFinite()) return null
        }
        return left
    }

    private fun parseFactor(): Double? {
        if (isAtEnd()) return null
        val sign = when (source[index]) {
            '+' -> {
                index += 1
                1.0
            }
            '-' -> {
                index += 1
                -1.0
            }
            else -> 1.0
        }
        val start = index
        while (!isAtEnd() && (source[index].isDigit() || source[index] == '.' || source[index] == ',')) {
            index += 1
        }
        if (index == start) return null
        val token = source.substring(start, index)
        val value = parseAmount(token) ?: return null
        return sign * value
    }
}
