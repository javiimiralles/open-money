package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.CategoryTypeTotal
import com.javiimiralles.openmoney.data.model.DailyExpenseTotal
import com.javiimiralles.openmoney.data.model.ExpenseInsightRow
import com.javiimiralles.openmoney.data.model.SourceCurrencyTotal
import com.javiimiralles.openmoney.data.model.TransactionFlowEntry
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class StatsAnalyticsUtilsTest {
    @Test
    fun previousPeriodRanges_andDeltas() {
        assertEquals(
            StatsPeriodRange("2026-08-01", "2026-08-31"),
            getPreviousPeriodRange(StatsPeriodRange("2026-09-01", "2026-09-30"), StatsPeriod.MONTH),
        )
        assertEquals(
            StatsPeriodRange("2026-04-01", "2026-06-30"),
            getPreviousPeriodRange(StatsPeriodRange("2026-07-01", "2026-09-30"), StatsPeriod.THREE_MONTHS),
        )
        assertEquals(
            StatsPeriodRange("2025-01-01", "2025-12-31"),
            getPreviousPeriodRange(StatsPeriodRange("2026-01-01", "2026-12-31"), StatsPeriod.YEAR),
        )
        assertEquals(
            StatsPeriodRange("2026-09-01", "2026-09-10"),
            getPreviousPeriodRange(StatsPeriodRange("2026-09-11", "2026-09-20"), StatsPeriod.CUSTOM),
        )

        val d = computePeriodDelta(120.0, 100.0)
        assertEquals(20.0, d.deltaAmount, 1e-9)
        assertEquals(0.2, d.deltaRatio!!, 1e-9)
        assertNull(computePeriodDelta(50.0, 0.0).deltaRatio)
    }

    @Test
    fun computeStatsKpis_andFixedVsVariable() {
        val net = NetSummary(income = 2000.0, expense = 500.0, investment = 300.0)
        val daily = listOf(
            DailyExpenseTotal("2026-09-01", "EUR", 200.0, 2),
            DailyExpenseTotal("2026-09-05", "EUR", 300.0, 1),
        )
        val kpis = computeStatsKpis(
            net = net,
            dailyExpenses = daily,
            range = StatsPeriodRange("2026-09-01", "2026-09-30"),
            period = StatsPeriod.MONTH,
            todayIso = "2026-09-10",
        )
        assertEquals(0.75, kpis.savingsRate!!, 1e-9)
        assertEquals(0.6, kpis.liquidNetRate!!, 1e-9)
        assertEquals(50.0, kpis.dailyAverageExpense, 1e-9)
        assertEquals(1500.0, kpis.projectedMonthEndExpense!!, 1e-9)
        assertEquals(8, kpis.noSpendDays)
        assertEquals(10, kpis.elapsedDays)
        assertEquals(3, kpis.expenseCount)

        val fvv = computeFixedVsVariable(
            listOf(
                SourceCurrencyTotal(TransactionSource.RECURRING, "EUR", 800.0, 2),
                SourceCurrencyTotal(TransactionSource.MANUAL, "EUR", 200.0, 5),
            ),
            emptyMap(),
        )
        assertEquals(0.8, fvv.fixedShare, 1e-9)
        assertEquals(0.2, fvv.variableShare, 1e-9)
    }

    @Test
    fun netWorthHistory_andAccountSparkline_walkBackwardsAccurately() {
        val flows = listOf(
            TransactionFlowEntry(TransactionType.INCOME, "2026-09-08", 500.0, "EUR", 1L, null, null, null),
            TransactionFlowEntry(TransactionType.EXPENSE, "2026-09-09", 100.0, "EUR", 1L, null, null, null),
            TransactionFlowEntry(TransactionType.TRANSFER, "2026-09-10", 100.0, "USD", 2L, 1L, 95.0, "EUR"),
        )
        val rates = mapOf("USD" to 0.9)
        val history = buildNetWorthHistory(
            currentNetWorthEur = 1405.0,
            flowEntries = flows,
            rates = rates,
            range = StatsPeriodRange("2026-09-07", "2026-09-10"),
            todayIso = "2026-09-10",
        )
        assertEquals(4, history.size)
        assertEquals(1000.0, history[0].valueEur, 1e-9)
        assertEquals(1500.0, history[1].valueEur, 1e-9)
        assertEquals(1400.0, history[2].valueEur, 1e-9)
        assertEquals(1405.0, history[3].valueEur, 1e-9)

        val sparkline = buildAccountBalanceHistory(
            accountId = 1L,
            currentBalance = 1000.0,
            flowEntries = flows,
            fromDate = "2026-09-07",
            todayIso = "2026-09-10",
        )
        assertEquals(4, sparkline.size)
        assertEquals(505.0, sparkline[0].balance, 1e-9)
        assertEquals(1005.0, sparkline[1].balance, 1e-9)
        assertEquals(905.0, sparkline[2].balance, 1e-9)
        assertEquals(1000.0, sparkline[3].balance, 1e-9)
    }

    @Test
    fun cumulativePace_andMonthlySavingsRate() {
        val currentDaily = listOf(
            DailyExpenseTotal("2026-09-01", "EUR", 50.0, 1),
            DailyExpenseTotal("2026-09-03", "EUR", 25.0, 1),
        )
        val prevDaily = listOf(
            DailyExpenseTotal("2026-08-01", "EUR", 100.0, 1),
            DailyExpenseTotal("2026-08-05", "EUR", 40.0, 1),
        )
        val pace = buildCumulativeMonthlyPace(
            currentMonthDaily = currentDaily,
            previousMonthDaily = prevDaily,
            rates = emptyMap(),
            targetYearMonth = YearMonth.of(2026, 9),
            todayIso = "2026-09-03",
        )
        assertEquals(3, pace.currentDay)
        assertEquals(75.0, pace.currentTotalEur, 1e-9)
        assertEquals(100.0, pace.previousSameDayEur, 1e-9)
        assertEquals(-25.0, pace.deltaEur, 1e-9)
        assertNull(pace.points.first { it.day == 4 }.currentEur)

        val ratesSeries = buildMonthlySavingsRateSeries(
            listOf(
                MonthlyDatum("2026-08", "ago", 0.0, 200.0, 0.0),
                MonthlyDatum("2026-09", "sep", 1000.0, 750.0, 100.0),
            ),
        )
        assertNull(ratesSeries[0].rate)
        assertEquals(0.25, ratesSeries[1].rate!!, 1e-9)
    }

    @Test
    fun weekdayDistribution_andHeatmap_alignProperly() {
        val daily = listOf(
            DailyExpenseTotal("2026-09-01", "EUR", 10.0, 1), // Tuesday
            DailyExpenseTotal("2026-09-05", "EUR", 50.0, 2), // Saturday
            DailyExpenseTotal("2026-09-06", "EUR", 100.0, 3), // Sunday
            DailyExpenseTotal("2026-09-07", "EUR", 25.0, 1), // Monday
        )
        val weekday = buildWeekdaySpendDistribution(
            dailyExpenses = daily,
            rates = emptyMap(),
            range = StatsPeriodRange("2026-09-01", "2026-09-07"),
            todayIso = "2026-09-07",
        )
        assertEquals(7, weekday.size)
        assertEquals(100.0, weekday[6].totalEur, 1e-9)
        assertEquals(100.0 / 185.0, weekday[6].share, 1e-9)

        val heatmap = buildMonthlyHeatmap(YearMonth.of(2026, 9), daily, emptyMap())
        assertEquals(1, heatmap.leadingEmptySlots) // 2026-09-01 is Tuesday
        assertEquals(30, heatmap.cells.size)
        assertEquals(100.0, heatmap.maxDayEur, 1e-9)
        assertEquals(0, heatmap.cells[1].intensityLevel) // day 2
        assertEquals(4, heatmap.cells[5].intensityLevel) // day 6 = 100
    }

    @Test
    fun merchants_ticketBuckets_enhancedBreakdown_andCurrencyAllocation() {
        val insights = listOf(
            ExpenseInsightRow(1, "2026-09-01", 10.0, "EUR", 8, "Alimentación", "cart", "Main", "Mercadona"),
            ExpenseInsightRow(2, "2026-09-02", 40.0, "EUR", 8, "Alimentación", "cart", "Main", "mercadona"),
            ExpenseInsightRow(3, "2026-09-03", 100.0, "EUR", 18, "Restaurantes", null, "Main", "Sushi"),
            ExpenseInsightRow(4, "2026-09-04", 200.0, "EUR", 17, "Viajes", null, "Main", "Hotel"),
        )
        val merchants = buildTopMerchants(insights, emptyMap(), limit = 2)
        assertEquals(2, merchants.size)
        assertEquals("Hotel", merchants[0].label)
        assertEquals(200.0, merchants[0].totalEur, 1e-9)
        assertEquals("Sushi", merchants[1].label)

        val buckets = buildTicketSizeDistribution(insights, emptyMap())
        assertEquals(4, buckets.size)
        assertEquals(listOf(1, 1, 1, 1), buckets.map { it.count })

        val enhanced = buildEnhancedCategoryBreakdown(
            currentRows = listOf(CategoryTypeTotal(8, "Alimentación", "cart", "EUR", 150.0, 3)),
            previousRows = listOf(CategoryTypeTotal(8, "Alimentación", "cart", "EUR", 100.0, 2)),
            rates = emptyMap(),
            budgetsByCategoryId = mapOf(8L to 200.0),
        )
        assertEquals(1, enhanced.size)
        assertEquals(50.0, enhanced[0].averageTicketEur, 1e-9)
        assertEquals(0.5, enhanced[0].deltaRatio!!, 1e-9)
        assertNotNull(enhanced[0].budgetLimitEur)

        val allocation = buildCurrencyAllocation(
            listOf(
                AccountListItem(1, "EUR", null, "EUR", 0.0, null, true, "", "", 600.0, 600.0, false),
                AccountListItem(2, "USD", null, "USD", 0.0, null, false, "", "", 400.0, 400.0, false),
            ),
        )
        assertEquals(2, allocation.size)
        assertTrue(allocation[0].share > allocation[1].share)
    }
}
