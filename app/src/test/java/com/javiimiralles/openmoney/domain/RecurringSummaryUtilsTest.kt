package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurringSummaryUtilsTest {
    private fun rule(
        id: Long,
        type: RecurringRuleType,
        amount: Double,
        currency: String,
        freq: RecurrenceFrequency,
        intervalDays: Long? = null,
        nextExecution: String = "2026-09-10",
        active: Boolean = true,
    ) = RecurringRuleWithDetails(
        id = id, type = type, amount = amount, currency = currency,
        accountId = 1L, destinationAccountId = if (type == RecurringRuleType.TRANSFER) 2L else null,
        categoryId = null, notes = "Rule $id", frequency = freq,
        intervalDays = intervalDays, nextExecution = nextExecution, active = active,
        lastRunDate = null, fxRate = null, anchorDay = 10, createdAt = "",
        accountName = "Main", destinationAccountName = if (type == RecurringRuleType.TRANSFER) "Savings" else null,
        categoryName = null,
    )

    @Test
    fun normalizeToMonthlyAmount_handlesAllFrequencies() {
        assertEquals(100.0, normalizeToMonthlyAmount(100.0, RecurrenceFrequency.MONTHLY, null), 1e-9)
        assertEquals(100.0 * 52.0 / 12.0, normalizeToMonthlyAmount(100.0, RecurrenceFrequency.WEEKLY, null), 1e-9)
        assertEquals(100.0, normalizeToMonthlyAmount(1200.0, RecurrenceFrequency.YEARLY, null), 1e-9)
        assertEquals(30.4375, normalizeToMonthlyAmount(10.0, RecurrenceFrequency.EVERY_N_DAYS, 10L), 1e-9)
    }

    @Test
    fun computeRecurringMonthlySummary_excludesTransfersAndPausedRules() {
        val rules = listOf(
            rule(1, RecurringRuleType.INCOME, 2000.0, "EUR", RecurrenceFrequency.MONTHLY),
            rule(2, RecurringRuleType.EXPENSE, 1200.0, "EUR", RecurrenceFrequency.YEARLY),
            rule(3, RecurringRuleType.EXPENSE, 100.0, "USD", RecurrenceFrequency.MONTHLY),
            rule(4, RecurringRuleType.TRANSFER, 500.0, "EUR", RecurrenceFrequency.MONTHLY),
            rule(5, RecurringRuleType.EXPENSE, 300.0, "EUR", RecurrenceFrequency.MONTHLY, active = false),
        )
        val summary = computeRecurringMonthlySummary(rules, mapOf("USD" to 0.9))
        assertEquals(2000.0, summary.monthlyIncomeEur, 1e-9)
        assertEquals(190.0, summary.monthlyExpenseEur, 1e-9)
        assertEquals(1810.0, summary.monthlyNetEur, 1e-9)
        assertEquals(4, summary.activeCount)

        val missingRateSummary = computeRecurringMonthlySummary(rules, emptyMap())
        assertTrue(missingRateSummary.hasMissingRates)
    }

    @Test
    fun computeUpcomingRecurring_andRelativeLabels() {
        val rules = listOf(
            rule(1, RecurringRuleType.EXPENSE, 20.0, "EUR", RecurrenceFrequency.MONTHLY, nextExecution = "2026-09-05"),
            rule(2, RecurringRuleType.EXPENSE, 50.0, "EUR", RecurrenceFrequency.MONTHLY, nextExecution = "2026-09-04"),
            rule(3, RecurringRuleType.EXPENSE, 80.0, "EUR", RecurrenceFrequency.MONTHLY, nextExecution = "2026-10-10"),
            rule(4, RecurringRuleType.EXPENSE, 10.0, "EUR", RecurrenceFrequency.MONTHLY, nextExecution = "2026-09-02"),
            rule(5, RecurringRuleType.EXPENSE, 15.0, "EUR", RecurrenceFrequency.MONTHLY, nextExecution = "2026-09-06", active = false),
        )
        val upcoming = computeUpcomingRecurring(rules, emptyMap(), "2026-09-04", horizonDays = 30)
        assertEquals(listOf(2L, 1L), upcoming.map { it.rule.id })
        assertEquals(0, upcoming[0].daysUntil)
        assertEquals(1, upcoming[1].daysUntil)

        assertEquals("Vencido", formatRelativeDaysEs(-2))
        assertEquals("Hoy", formatRelativeDaysEs(0))
        assertEquals("Mañana", formatRelativeDaysEs(1))
        assertEquals("En 5 días", formatRelativeDaysEs(5))
    }
}
