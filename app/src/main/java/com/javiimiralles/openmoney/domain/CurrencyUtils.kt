package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.AccountWithBalance

data class EurConversion(
    val amountEur: Double,
    val rate: Double,
    val rateMissing: Boolean,
)

fun convertToEur(
    amount: Double,
    currency: String,
    rates: Map<String, Double>,
): EurConversion {
    if (currency == "EUR") {
        return EurConversion(amountEur = amount, rate = 1.0, rateMissing = false)
    }
    val rate = rates[currency]
        ?: return EurConversion(amountEur = amount, rate = 1.0, rateMissing = true)
    return EurConversion(amountEur = amount * rate, rate = rate, rateMissing = false)
}

fun toAccountListItems(
    accounts: List<AccountWithBalance>,
    rates: Map<String, Double>,
): List<AccountListItem> = accounts.map { account ->
    val conversion = convertToEur(account.balance, account.currency, rates)
    AccountListItem(
        id = account.id,
        name = account.name,
        identifier = account.identifier,
        currency = account.currency,
        initialBalance = account.initialBalance,
        color = account.color,
        isPrimary = account.isPrimary,
        createdAt = account.createdAt,
        updatedAt = account.updatedAt,
        balance = account.balance,
        eurEquivalent = conversion.amountEur,
        rateMissing = conversion.rateMissing,
    )
}
