package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.BudgetWithCategory
import com.javiimiralles.openmoney.data.model.CategoryTypeTotal
import com.javiimiralles.openmoney.data.model.SavingsGoalWithAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class BudgetAndGoalUtilsTest {
    @Test
    fun computeBudgetProgress_classifiesStatusesAndSortsBySeverity() {
        val budgets = listOf(
            BudgetWithCategory(1, 8, 200.0, 0.8, "", "", "Alimentación", "cart"),
            BudgetWithCategory(2, 18, 100.0, 0.8, "", "", "Restaurantes", "silverware-fork-knife"),
            BudgetWithCategory(3, 11, 100.0, 0.8, "", "", "Ocio", "gamepad-variant"),
        )
        val totals = listOf(
            CategoryTypeTotal(8, "Alimentación", "cart", "EUR", 90.0, 3),
            CategoryTypeTotal(18, "Restaurantes", "silverware-fork-knife", "EUR", 85.0, 2),
            CategoryTypeTotal(11, "Ocio", "gamepad-variant", "USD", 150.0, 4),
        )
        val items = computeBudgetProgress(budgets, totals, mapOf("USD" to 0.9))

        assertEquals(3, items.size)
        assertEquals("Ocio", items[0].budget.categoryName)
        assertEquals(BudgetStatus.EXCEEDED, items[0].status)
        assertEquals(135.0, items[0].spentEur, 1e-9)

        assertEquals("Restaurantes", items[1].budget.categoryName)
        assertEquals(BudgetStatus.WARNING, items[1].status)

        assertEquals("Alimentación", items[2].budget.categoryName)
        assertEquals(BudgetStatus.OK, items[2].status)

        val summary = computeBudgetMonthSummary(items, YearMonth.of(2026, 9), "2026-09-21")
        assertEquals(400.0, summary.totalLimitEur, 1e-9)
        assertEquals(310.0, summary.totalSpentEur, 1e-9)
        assertEquals(90.0, summary.remainingEur, 1e-9)
        assertEquals(1, summary.exceededCount)
        assertEquals(1, summary.warningCount)
        assertEquals(10, summary.daysRemainingInMonth)
        assertEquals(9.0, summary.safeDailySpendEur!!, 1e-9)

        val otherMonth = computeBudgetMonthSummary(items, YearMonth.of(2026, 8), "2026-09-21")
        assertEquals(0, otherMonth.daysRemainingInMonth)
        assertNull(otherMonth.safeDailySpendEur)
    }

    @Test
    fun computeGoalProgress_handlesLinkedManualAndCompletedGoals() {
        val savingsAccount = AccountListItem(
            id = 2L, name = "Ahorro", identifier = null, currency = "EUR",
            initialBalance = 0.0, color = null, isPrimary = false,
            createdAt = "", updatedAt = "", balance = 2500.0,
            eurEquivalent = 2500.0, rateMissing = false,
        )
        val goals = listOf(
            SavingsGoalWithAccount(
                1L, "Emergencia", 5000.0, 0.0, 2L, "2027-02-01",
                "piggy-bank", "#16a34a", null, false, "", "", "Ahorro", "EUR",
            ),
            SavingsGoalWithAccount(
                2L, "Viaje", 1000.0, 1000.0, null, null,
                "airplane", "#2563eb", null, false, "", "", null, null,
            ),
            SavingsGoalWithAccount(
                3L, "Archivada", 500.0, 100.0, null, null,
                "star", null, null, true, "", "", null, null,
            ),
        )
        val items = computeGoalProgress(goals, mapOf(2L to savingsAccount), "2026-09-01")
        assertTrue(items[0].isLinkedAccount)
        assertEquals(2500.0, items[0].currentEur, 1e-9)
        assertEquals(0.5, items[0].progress, 1e-9)
        assertFalse(items[0].isCompleted)
        assertTrue((items[0].monthsRemaining ?: 0) > 0)
        assertTrue((items[0].requiredMonthlyEur ?: 0.0) > 0.0)

        assertFalse(items[1].isLinkedAccount)
        assertTrue(items[1].isCompleted)
        assertNull(items[1].requiredMonthlyEur)

        val summary = computeGoalsSummary(items)
        assertEquals(1, summary.activeCount)
        assertEquals(2, summary.completedCount)
        assertEquals(3500.0, summary.totalSavedEur, 1e-9)
        assertEquals(6000.0, summary.totalTargetEur, 1e-9)
    }
}
