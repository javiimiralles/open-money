package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.BudgetWithCategory
import com.javiimiralles.openmoney.data.model.CategoryTypeTotal
import java.time.LocalDate
import java.time.YearMonth

enum class BudgetStatus {
    OK,
    WARNING,
    EXCEEDED,
}

data class BudgetProgressItem(
    val budget: BudgetWithCategory,
    val spentEur: Double,
    val remainingEur: Double,
    val progress: Double,
    val status: BudgetStatus,
)

data class BudgetMonthSummary(
    val totalLimitEur: Double,
    val totalSpentEur: Double,
    val remainingEur: Double,
    val overallProgress: Double,
    val exceededCount: Int,
    val warningCount: Int,
    val daysRemainingInMonth: Int,
    val safeDailySpendEur: Double?,
)

fun computeBudgetProgress(
    budgets: List<BudgetWithCategory>,
    expenseTotals: List<CategoryTypeTotal>,
    rates: Map<String, Double>,
): List<BudgetProgressItem> {
    val spentByCategory = mutableMapOf<Long, Double>()
    expenseTotals.forEach { row ->
        val categoryId = row.categoryId ?: return@forEach
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        spentByCategory[categoryId] = (spentByCategory[categoryId] ?: 0.0) + eur
    }

    return budgets.map { budget ->
        val spent = spentByCategory[budget.categoryId] ?: 0.0
        val remaining = budget.monthlyLimit - spent
        val progress = if (budget.monthlyLimit > 0.0) spent / budget.monthlyLimit else 0.0
        val status = when {
            budget.monthlyLimit > 0.0 && spent > budget.monthlyLimit + 1e-9 -> BudgetStatus.EXCEEDED
            progress >= budget.alertThreshold - 1e-9 -> BudgetStatus.WARNING
            else -> BudgetStatus.OK
        }
        BudgetProgressItem(
            budget = budget,
            spentEur = spent,
            remainingEur = remaining,
            progress = progress.coerceAtLeast(0.0),
            status = status,
        )
    }.sortedWith(
        compareBy<BudgetProgressItem> {
            when (it.status) {
                BudgetStatus.EXCEEDED -> 0
                BudgetStatus.WARNING -> 1
                BudgetStatus.OK -> 2
            }
        }.thenByDescending { it.progress }
            .thenBy { it.budget.categoryName.lowercase() },
    )
}

fun computeBudgetMonthSummary(
    items: List<BudgetProgressItem>,
    yearMonth: YearMonth,
    todayIso: String,
): BudgetMonthSummary {
    val totalLimit = items.sumOf { it.budget.monthlyLimit }
    val totalSpent = items.sumOf { it.spentEur }
    val remaining = totalLimit - totalSpent
    val overallProgress = if (totalLimit > 0.0) (totalSpent / totalLimit).coerceAtLeast(0.0) else 0.0
    val exceededCount = items.count { it.status == BudgetStatus.EXCEEDED }
    val warningCount = items.count { it.status == BudgetStatus.WARNING }

    val today = LocalDate.parse(todayIso)
    val currentYm = YearMonth.from(today)
    val daysRemaining = if (yearMonth == currentYm) {
        (yearMonth.lengthOfMonth() - today.dayOfMonth + 1).coerceAtLeast(0)
    } else {
        0
    }
    val safeDaily = if (daysRemaining > 0 && remaining > 0.0) {
        remaining / daysRemaining
    } else {
        null
    }

    return BudgetMonthSummary(
        totalLimitEur = totalLimit,
        totalSpentEur = totalSpent,
        remainingEur = remaining,
        overallProgress = overallProgress,
        exceededCount = exceededCount,
        warningCount = warningCount,
        daysRemainingInMonth = daysRemaining,
        safeDailySpendEur = safeDaily,
    )
}
