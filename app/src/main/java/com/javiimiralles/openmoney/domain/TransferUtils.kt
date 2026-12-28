package com.javiimiralles.openmoney.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class TransferFormState(
    val amount: String,
    val accountId: Long?,
    val destinationAccountId: Long?,
    val destinationAmount: String,
    val fxRate: String,
)

data class CurrencyAccountRef(
    val id: Long,
    val currency: String,
)

data class TransferDefaultsResult(
    val destinationAmount: String,
    val fxRate: String,
)

fun roundToCents(value: Double): Double =
    BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()

fun crossRate(
    fromCurrency: String,
    toCurrency: String,
    rates: Map<String, Double>,
): Double? {
    if (fromCurrency == toCurrency) return 1.0
    val fromRate = if (fromCurrency == "EUR") 1.0 else rates[fromCurrency]
    val toRate = if (toCurrency == "EUR") 1.0 else rates[toCurrency]
    if (fromRate == null || toRate == null) return null
    return toRate / fromRate
}

fun destinationAmountFromRate(amount: Double, rate: Double): Double =
    roundToCents(amount * rate)

fun rateFromAmounts(amount: Double, destinationAmount: Double): Double =
    destinationAmount / amount

fun formatRate(rate: Double): String {
    if (!rate.isFinite()) return rate.toString()
    val bd = BigDecimal(rate).round(MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
}

fun formatNumberForField(value: Double): String {
    if (!value.isFinite()) return value.toString()
    val bd = BigDecimal.valueOf(value).stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
}

private fun findPair(
    state: TransferFormState,
    accounts: List<CurrencyAccountRef>,
): Pair<CurrencyAccountRef?, CurrencyAccountRef?> =
    accounts.find { it.id == state.accountId } to accounts.find { it.id == state.destinationAccountId }

fun transferDefaults(
    state: TransferFormState,
    accounts: List<CurrencyAccountRef>,
    rates: Map<String, Double>,
): TransferDefaultsResult {
    val (origin, destination) = findPair(state, accounts)
    if (origin == null || destination == null) {
        return TransferDefaultsResult(destinationAmount = "", fxRate = "")
    }
    val amount = parseAmount(state.amount)
    if (origin.currency == destination.currency) {
        return TransferDefaultsResult(
            destinationAmount = amount?.let(::formatNumberForField) ?: "",
            fxRate = "",
        )
    }
    val rate = crossRate(origin.currency, destination.currency, rates)
    if (rate == null || amount == null) {
        return TransferDefaultsResult(destinationAmount = "", fxRate = "")
    }
    return TransferDefaultsResult(
        destinationAmount = formatNumberForField(destinationAmountFromRate(amount, rate)),
        fxRate = formatRate(rate),
    )
}

fun applyTransferAmount(
    state: TransferFormState,
    amount: String,
    accounts: List<CurrencyAccountRef>,
    rates: Map<String, Double>,
): TransferFormState {
    val next = state.copy(amount = amount)
    val (origin, destination) = findPair(next, accounts)
    if (origin == null || destination == null) return next

    val parsed = parseAmount(amount)
    if (origin.currency == destination.currency) {
        return next.copy(
            destinationAmount = parsed?.let(::formatNumberForField) ?: "",
            fxRate = "",
        )
    }
    val rate = parseAmount(next.fxRate)
    return when {
        parsed != null && rate != null && rate > 0.0 -> {
            next.copy(destinationAmount = formatNumberForField(destinationAmountFromRate(parsed, rate)))
        }
        parsed != null -> {
            val prefilled = crossRate(origin.currency, destination.currency, rates)
            if (prefilled != null) {
                next.copy(
                    fxRate = formatRate(prefilled),
                    destinationAmount = formatNumberForField(destinationAmountFromRate(parsed, prefilled)),
                )
            } else {
                next
            }
        }
        else -> next
    }
}

fun applyTransferFxRate(state: TransferFormState, fxRate: String): TransferFormState {
    val next = state.copy(fxRate = fxRate)
    val amount = parseAmount(next.amount)
    val rate = parseAmount(fxRate)
    return if (amount != null && amount > 0.0 && rate != null && rate > 0.0) {
        next.copy(destinationAmount = formatNumberForField(destinationAmountFromRate(amount, rate)))
    } else {
        next
    }
}

fun applyTransferDestinationAmount(state: TransferFormState, destinationAmount: String): TransferFormState {
    val next = state.copy(destinationAmount = destinationAmount)
    val amount = parseAmount(next.amount)
    val destination = parseAmount(destinationAmount)
    return if (amount != null && amount > 0.0 && destination != null && destination > 0.0) {
        next.copy(fxRate = formatRate(rateFromAmounts(amount, destination)))
    } else {
        next
    }
}
