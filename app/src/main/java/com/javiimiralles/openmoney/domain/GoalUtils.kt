package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.SavingsGoalWithAccount
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.max

private const val AVG_DAYS_PER_MONTH = 30.4375

data class GoalProgressItem(
    val goal: SavingsGoalWithAccount,
    val currentEur: Double,
    val targetEur: Double,
    val remainingEur: Double,
    val progress: Double,
    val isCompleted: Boolean,
    val monthsRemaining: Int?,
    val requiredMonthlyEur: Double?,
    val isLinkedAccount: Boolean,
)

data class GoalsSummary(
    val activeCount: Int,
    val completedCount: Int,
    val totalSavedEur: Double,
    val totalTargetEur: Double,
    val overallProgress: Double,
)

fun computeGoalProgress(
    goals: List<SavingsGoalWithAccount>,
    accountsById: Map<Long, AccountListItem>,
    todayIso: String,
): List<GoalProgressItem> {
    val today = LocalDate.parse(todayIso)
    return goals.map { goal ->
        val linkedAccount = goal.linkedAccountId?.let { accountsById[it] }
        val isLinked = linkedAccount != null
        val currentEur = if (linkedAccount != null) {
            max(0.0, linkedAccount.eurEquivalent)
        } else {
            max(0.0, goal.currentAmount)
        }
        val targetEur = max(0.0, goal.targetAmount)
        val remainingEur = max(0.0, targetEur - currentEur)
        val progress = if (targetEur > 0.0) (currentEur / targetEur).coerceAtLeast(0.0) else 0.0
        val isCompleted = targetEur > 0.0 && currentEur >= targetEur - 1e-9

        var monthsRemaining: Int? = null
        var requiredMonthlyEur: Double? = null
        val rawTargetDate = goal.targetDate
        if (!isCompleted && !rawTargetDate.isNullOrBlank()) {
            val targetDate = runCatching { LocalDate.parse(rawTargetDate) }.getOrNull()
            if (targetDate != null && targetDate.isAfter(today)) {
                val days = ChronoUnit.DAYS.between(today, targetDate).coerceAtLeast(1L)
                val months = ceil(days / AVG_DAYS_PER_MONTH).toInt().coerceAtLeast(1)
                monthsRemaining = months
                requiredMonthlyEur = remainingEur / months
            }
        }

        GoalProgressItem(
            goal = goal,
            currentEur = currentEur,
            targetEur = targetEur,
            remainingEur = remainingEur,
            progress = progress,
            isCompleted = isCompleted,
            monthsRemaining = monthsRemaining,
            requiredMonthlyEur = requiredMonthlyEur,
            isLinkedAccount = isLinked,
        )
    }
}

fun computeGoalsSummary(items: List<GoalProgressItem>): GoalsSummary {
    val nonArchived = items.filter { !it.goal.archived }
    val activeCount = nonArchived.count { !it.isCompleted }
    val completedCount = items.count { it.isCompleted || it.goal.archived }
    val totalSaved = nonArchived.sumOf { it.currentEur }
    val totalTarget = nonArchived.sumOf { it.targetEur }
    val overallProgress = if (totalTarget > 0.0) (totalSaved / totalTarget).coerceAtLeast(0.0) else 0.0

    return GoalsSummary(
        activeCount = activeCount,
        completedCount = completedCount,
        totalSavedEur = totalSaved,
        totalTargetEur = totalTarget,
        overallProgress = overallProgress,
    )
}
