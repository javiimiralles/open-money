package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.TransactionDayGroup
import com.javiimiralles.openmoney.data.model.TransactionSummary
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails

fun signedAmount(transaction: TransactionWithDetails): Double = when (transaction.type) {
    TransactionType.INCOME -> transaction.amount
    TransactionType.EXPENSE, TransactionType.INVESTMENT -> -transaction.amount
    TransactionType.TRANSFER -> 0.0
}

fun groupByDay(items: List<TransactionWithDetails>): List<TransactionDayGroup> {
    val grouped = linkedMapOf<String, MutableList<TransactionWithDetails>>()
    items.forEach { item ->
        grouped.getOrPut(item.date) { mutableListOf() }.add(item)
    }
    return grouped.entries
        .sortedByDescending { it.key }
        .map { (date, dayItems) ->
            val currencies = dayItems.mapTo(mutableSetOf()) { it.currency }
            TransactionDayGroup(
                date = date,
                signedTotal = dayItems.sumOf(::signedAmount),
                currency = currencies.singleOrNull(),
                items = dayItems,
            )
        }
}

fun summarizeTransactions(items: List<TransactionWithDetails>): TransactionSummary {
    val currencies = items.mapTo(mutableSetOf()) { it.currency }
    val mixed = currencies.size > 1
    return TransactionSummary(
        count = items.size,
        net = items.sumOf(::signedAmount),
        currency = if (mixed || currencies.isEmpty()) null else currencies.single(),
        mixedCurrencies = mixed,
    )
}
