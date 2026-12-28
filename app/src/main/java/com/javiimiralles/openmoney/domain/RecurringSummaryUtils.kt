package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val AVG_DAYS_PER_MONTH = 30.4375

data class RecurringMonthlySummary(
    val monthlyIncomeEur: Double,
    val monthlyExpenseEur: Double,
    val monthlyNetEur: Double,
    val activeCount: Int,
    val hasMissingRates: Boolean,
)

data class UpcomingRecurringItem(
    val rule: RecurringRuleWithDetails,
    val dueDate: String,
    val daysUntil: Int,
    val amountEur: Double,
)

fun normalizeToMonthlyAmount(
    amount: Double,
    frequency: RecurrenceFrequency,
    intervalDays: Long?,
): Double = when (frequency) {
    RecurrenceFrequency.MONTHLY -> amount
    RecurrenceFrequency.WEEKLY -> amount * 52.0 / 12.0
    RecurrenceFrequency.YEARLY -> amount / 12.0
    RecurrenceFrequency.EVERY_N_DAYS -> {
        val days = (intervalDays ?: 1L).coerceAtLeast(1L).toDouble()
        amount * (AVG_DAYS_PER_MONTH / days)
    }
}

fun computeRecurringMonthlySummary(
    rules: List<RecurringRuleWithDetails>,
    rates: Map<String, Double>,
): RecurringMonthlySummary {
    val activeRules = rules.filter { it.active }
    var monthlyIncome = 0.0
    var monthlyExpense = 0.0
    var missingRates = false

    activeRules.forEach { rule ->
        if (rule.type == RecurringRuleType.TRANSFER) return@forEach
        val conversion = convertToEur(rule.amount, rule.currency, rates)
        if (conversion.rateMissing) missingRates = true
        val monthly = normalizeToMonthlyAmount(conversion.amountEur, rule.frequency, rule.intervalDays)
        when (rule.type) {
            RecurringRuleType.INCOME -> monthlyIncome += monthly
            RecurringRuleType.EXPENSE -> monthlyExpense += monthly
            RecurringRuleType.TRANSFER -> Unit
        }
    }

    return RecurringMonthlySummary(
        monthlyIncomeEur = monthlyIncome,
        monthlyExpenseEur = monthlyExpense,
        monthlyNetEur = monthlyIncome - monthlyExpense,
        activeCount = activeRules.size,
        hasMissingRates = missingRates,
    )
}

fun computeUpcomingRecurring(
    rules: List<RecurringRuleWithDetails>,
    rates: Map<String, Double>,
    todayIso: String,
    horizonDays: Int = 30,
): List<UpcomingRecurringItem> {
    val today = LocalDate.parse(todayIso)
    val horizonEnd = today.plusDays(horizonDays.toLong()).toString()
    return rules
        .filter { it.active && it.nextExecution >= todayIso && it.nextExecution <= horizonEnd }
        .sortedWith(compareBy<RecurringRuleWithDetails> { it.nextExecution }.thenBy { it.id })
        .map { rule ->
            val due = LocalDate.parse(rule.nextExecution)
            val daysUntil = ChronoUnit.DAYS.between(today, due).toInt()
            val amountEur = convertToEur(rule.amount, rule.currency, rates).amountEur
            UpcomingRecurringItem(
                rule = rule,
                dueDate = rule.nextExecution,
                daysUntil = daysUntil,
                amountEur = amountEur,
            )
        }
}

fun formatRelativeDaysEs(daysUntil: Int): String = when {
    daysUntil < 0 -> "Vencido"
    daysUntil == 0 -> "Hoy"
    daysUntil == 1 -> "Mañana"
    else -> "En $daysUntil días"
}
