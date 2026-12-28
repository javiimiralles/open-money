package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.CategoryExpenseTotal
import com.javiimiralles.openmoney.data.model.MonthTypeCurrencyTotal
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TypeCurrencyTotal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsUtilsTest {
    @Test
    fun periodRanges_matchCalendarRules() {
        assertEquals(StatsPeriodRange("2026-09-01", "2026-09-30"), getStatsPeriodRange(StatsPeriod.MONTH, "2026-09-04"))
        assertEquals(StatsPeriodRange("2026-02-01", "2026-02-28"), getStatsPeriodRange(StatsPeriod.MONTH, "2026-02-10"))
        assertEquals(StatsPeriodRange("2024-02-01", "2024-02-29"), getStatsPeriodRange(StatsPeriod.MONTH, "2024-02-10"))
        assertEquals(StatsPeriodRange("2026-04-01", "2026-09-30"), getStatsPeriodRange(StatsPeriod.SIX_MONTHS, "2026-09-04"))
        assertEquals(StatsPeriodRange("2025-09-01", "2026-02-28"), getStatsPeriodRange(StatsPeriod.SIX_MONTHS, "2026-02-15"))
        assertEquals(StatsPeriodRange("2026-01-01", "2026-12-31"), getStatsPeriodRange(StatsPeriod.YEAR, "2026-09-04"))
    }

    @Test
    fun resolveStatsRange_swapsInvertedCustomDates() {
        val ordered = StatsPeriodRange("2025-03-10", "2025-05-20")
        assertEquals(ordered, resolveStatsRange(StatsPeriod.CUSTOM, ordered, "2026-09-04"))
        assertEquals(ordered, resolveStatsRange(StatsPeriod.CUSTOM, StatsPeriodRange("2025-05-20", "2025-03-10"), "2026-09-04"))
    }

    @Test
    fun getMonthKeys_andLabels() {
        assertEquals(
            listOf("2025-11", "2025-12", "2026-01", "2026-02"),
            getMonthKeys("2025-11-01", "2026-02-28"),
        )
        assertEquals(
            listOf("2026-01", "2026-02", "2026-03"),
            getMonthKeys("2026-01-01", "2026-12-31", "2026-03"),
        )
        assertEquals("ene", formatMonthLabelEs("2026-01"))
        assertEquals("sep", formatMonthLabelEs("2026-09"))
        assertEquals("dic", formatMonthLabelEs("2026-12"))
    }

    @Test
    fun sumNetTotalsAndMissingRates() {
        val rows = listOf(
            TypeCurrencyTotal(TransactionType.INCOME, "EUR", 1000.0),
            TypeCurrencyTotal(TransactionType.INCOME, "USD", 200.0),
            TypeCurrencyTotal(TransactionType.EXPENSE, "EUR", 55.0),
            TypeCurrencyTotal(TransactionType.EXPENSE, "USD", 100.0),
            TypeCurrencyTotal(TransactionType.INVESTMENT, "EUR", 200.0),
            TypeCurrencyTotal(TransactionType.INVESTMENT, "USD", 50.0),
        )
        assertEquals(NetSummary(1180.0, 145.0, 245.0), sumNetTotalsEur(rows, mapOf("USD" to 0.9)))
        assertEquals(NetSummary(1200.0, 155.0, 250.0), sumNetTotalsEur(rows, emptyMap()))
        assertFalse(detectMissingRates(listOf("EUR"), emptyMap()))
        assertFalse(detectMissingRates(listOf("USD"), mapOf("USD" to 0.9)))
        assertTrue(detectMissingRates(listOf("EUR", "USD"), emptyMap()))
    }

    @Test
    fun buildMonthlySeries_fillsGaps() {
        val rows = listOf(
            MonthTypeCurrencyTotal("2026-08", TransactionType.EXPENSE, "EUR", 30.0),
            MonthTypeCurrencyTotal("2026-09", TransactionType.INCOME, "EUR", 1000.0),
            MonthTypeCurrencyTotal("2026-09", TransactionType.INCOME, "USD", 200.0),
            MonthTypeCurrencyTotal("2026-09", TransactionType.EXPENSE, "EUR", 55.0),
            MonthTypeCurrencyTotal("2026-09", TransactionType.INVESTMENT, "EUR", 200.0),
        )
        val series = buildMonthlySeries(rows, mapOf("USD" to 0.9), listOf("2026-07", "2026-08", "2026-09"))
        assertEquals(
            listOf(
                MonthlyDatum("2026-07", "jul", 0.0, 0.0, 0.0),
                MonthlyDatum("2026-08", "ago", 0.0, 30.0, 0.0),
                MonthlyDatum("2026-09", "sep", 1180.0, 55.0, 200.0),
            ),
            series,
        )
    }

    @Test
    fun buildCategoryBreakdown_sortsAndFoldsOthers() {
        val rows = (0 until 9).map { index ->
            CategoryExpenseTotal(index + 1L, "Categoría ${index + 1}", "EUR", (90 - index * 10).toDouble())
        }
        val segments = buildCategoryBreakdown(rows, emptyMap(), maxSegments = 7)
        assertEquals(8, segments.size)
        assertEquals(OTHERS_LABEL, segments[7].name)
        assertTrue(segments[7].others)
        assertEquals(30.0, segments[7].total, 1e-9)
        assertEquals(1.0, segments.sumOf { it.share }, 1e-9)

        val uncat = buildCategoryBreakdown(listOf(CategoryExpenseTotal(null, null, "USD", 100.0)), mapOf("USD" to 0.9))
        assertEquals(listOf(CategorySegment(null, UNCATEGORIZED_LABEL, 90.0, 1.0, false)), uncat)
    }

    @Test
    fun formatCompactAmount_matchesSpanishLabels() {
        assertEquals("0", formatCompactAmount(0.0))
        assertEquals("950", formatCompactAmount(950.0))
        assertEquals("1000", formatCompactAmount(999.6))
        assertEquals("1 mil", formatCompactAmount(1000.0))
        assertEquals("1,5 mil", formatCompactAmount(1500.0))
        assertEquals("2 mil", formatCompactAmount(2000.0))
        assertEquals("1,3 M", formatCompactAmount(1_250_000.0))
        assertEquals("2 M", formatCompactAmount(2_000_000.0))
        assertEquals("-1,5 mil", formatCompactAmount(-1500.0))
    }
}
