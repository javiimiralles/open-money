package com.javiimiralles.openmoney.domain

import java.math.BigDecimal
import java.math.RoundingMode

const val MONEY_MASK = "••••••"

fun parseAmount(input: String): Double? {
    val trimmed = input.trim().replace(Regex("\\s"), "")
    if (trimmed.isEmpty()) return null

    val hasDot = trimmed.contains('.')
    val hasComma = trimmed.contains(',')

    val normalized = when {
        hasDot && hasComma -> {
            val lastDot = trimmed.lastIndexOf('.')
            val lastComma = trimmed.lastIndexOf(',')
            if (lastDot > lastComma) {
                trimmed.replace(",", "").replace(Regex("\\.(?=.*\\.)"), "")
            } else {
                trimmed.replace(".", "").replace(',', '.')
            }
        }
        hasComma -> trimmed.replace(',', '.')
        else -> trimmed
    }

    val value = normalized.toDoubleOrNull() ?: return null
    return if (value.isFinite()) value else null
}

fun formatMoney(amount: Double, currency: String): String {
    val rounded = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP)
    val negative = rounded < BigDecimal.ZERO
    val absStr = rounded.abs().toPlainString()
    val parts = absStr.split('.')
    val intPart = parts[0]
    val decPart = parts.getOrElse(1) { "00" }.padEnd(2, '0')
    val grouped = buildString {
        intPart.forEachIndexed { index, ch ->
            if (index > 0 && (intPart.length - index) % 3 == 0) {
                append('.')
            }
            append(ch)
        }
    }
    val sign = if (negative) "-" else ""
    return "$sign$grouped,$decPart $currency"
}

fun formatPercent(ratio: Double): String {
    val sign = if (ratio >= 0) "+" else "-"
    val abs = BigDecimal.valueOf(kotlin.math.abs(ratio * 100.0))
        .setScale(2, RoundingMode.HALF_UP)
        .toPlainString()
        .replace('.', ',')
    return "$sign$abs %"
}
