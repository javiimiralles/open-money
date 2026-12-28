package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CsvAndGroupsTest {
    private fun tx(
        id: Long,
        type: TransactionType,
        date: String,
        amount: Double,
        currency: String = "EUR",
        accountName: String = "Banco",
        destName: String? = null,
        categoryName: String? = "Comida",
        notes: String? = null,
    ) = TransactionWithDetails(
        id = id,
        type = type,
        date = date,
        amount = amount,
        currency = currency,
        accountId = 1,
        categoryId = if (categoryName != null) 1 else null,
        notes = notes,
        destinationAccountId = if (destName != null) 2 else null,
        destinationAmount = null,
        fxRate = null,
        source = TransactionSource.MANUAL,
        recurringRuleId = null,
        recurringBatchId = null,
        createdAt = "",
        updatedAt = "",
        accountName = accountName,
        categoryName = categoryName,
        destinationAccountName = destName,
        destinationCurrency = null,
    )

    @Test
    fun csvExporter_quotesAndFormatsTransfers() {
        val rows = listOf(
            tx(1, TransactionType.EXPENSE, "2026-09-01", 12.5, notes = "Pan, \"aceite\""),
            tx(2, TransactionType.TRANSFER, "2026-09-02", 100.0, accountName = "Banco", destName = "Ahorro", categoryName = null),
        )
        val csv = buildTransactionsCsv(rows)
        val expected = "date,type,amount,currency,account,category,notes\r\n" +
            "2026-09-01,expense,12.5,EUR,Banco,Comida,\"Pan, \"\"aceite\"\"\"\r\n" +
            "2026-09-02,transfer,100,EUR,Banco → Ahorro,,\r\n"
        assertEquals(expected, csv)
    }

    @Test
    fun groupByDay_andSummarize() {
        val rows = listOf(
            tx(1, TransactionType.INCOME, "2026-09-01", 100.0),
            tx(2, TransactionType.EXPENSE, "2026-09-01", 40.0),
            tx(3, TransactionType.TRANSFER, "2026-09-02", 50.0, destName = "Ahorro"),
            tx(4, TransactionType.INVESTMENT, "2026-09-02", 20.0),
        )
        val groups = groupByDay(rows)
        assertEquals(listOf("2026-09-02", "2026-09-01"), groups.map { it.date })
        assertEquals(-20.0, groups[0].signedTotal, 1e-9)
        assertEquals(60.0, groups[1].signedTotal, 1e-9)
        assertEquals("EUR", groups[0].currency)

        val summary = summarizeTransactions(rows)
        assertEquals(4, summary.count)
        assertEquals(40.0, summary.net, 1e-9)
        assertEquals("EUR", summary.currency)

        val mixed = groupByDay(listOf(tx(1, TransactionType.EXPENSE, "2026-09-01", 10.0, "EUR"), tx(2, TransactionType.EXPENSE, "2026-09-01", 5.0, "USD")))
        assertNull(mixed[0].currency)
    }
}
