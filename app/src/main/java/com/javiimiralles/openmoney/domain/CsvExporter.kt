package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails

private const val CSV_HEADER = "date,type,amount,currency,account,category,notes"
private val NEEDS_QUOTING = Regex("[\",\\r\\n]")

private fun escapeCell(value: String): String =
    if (NEEDS_QUOTING.containsMatchIn(value)) {
        "\"${value.replace("\"", "\"\"")}\""
    } else {
        value
    }

private fun accountCell(transaction: TransactionWithDetails): String =
    if (transaction.type == TransactionType.TRANSFER && transaction.destinationAccountName != null) {
        "${transaction.accountName} → ${transaction.destinationAccountName}"
    } else {
        transaction.accountName
    }

fun buildTransactionsCsv(rows: List<TransactionWithDetails>): String {
    val lines = rows.map { tx ->
        listOf(
            tx.date,
            tx.type.dbValue,
            formatNumberForField(tx.amount),
            tx.currency,
            accountCell(tx),
            tx.categoryName.orEmpty(),
            tx.notes.orEmpty(),
        ).joinToString(",") { escapeCell(it) }
    }
    return (listOf(CSV_HEADER) + lines).joinToString("\r\n") + "\r\n"
}
