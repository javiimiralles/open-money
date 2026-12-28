package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.CategoryExpenseTotal
import com.javiimiralles.openmoney.data.model.MonthTypeCurrencyTotal
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TypeCurrencyTotal
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

enum class StatsPeriod(val label: String) {
    MONTH("Este mes"),
    THREE_MONTHS("3 meses"),
    SIX_MONTHS("6 meses"),
    YEAR("Este año"),
    CUSTOM("Rango"),
}

data class StatsPeriodRange(
    val fromDate: String,
    val toDate: String,
)

data class NetSummary(
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val investment: Double = 0.0,
)

data class MonthlyDatum(
    val month: String,
    val label: String,
    val income: Double,
    val expense: Double,
    val investment: Double,
)

data class CategorySegment(
    val categoryId: Long?,
    val name: String,
    val total: Double,
    val share: Double,
    val others: Boolean,
)

const val UNCATEGORIZED_LABEL = "Sin categoría"
const val OTHERS_LABEL = "Otros"
const val MAX_CATEGORY_SEGMENTS = 7

private val MONTH_LABELS_ES = listOf(
    "ene", "feb", "mar", "abr", "may", "jun",
    "jul", "ago", "sep", "oct", "nov", "dic",
)

fun getStatsPeriodRange(period: StatsPeriod, today: String): StatsPeriodRange {
    require(period != StatsPeriod.CUSTOM) { "Use resolveStatsRange for custom period." }
    val date = LocalDate.parse(today)
    if (period == StatsPeriod.YEAR) {
        return StatsPeriodRange(
            fromDate = "${date.year}-01-01",
            toDate = "${date.year}-12-31",
        )
    }
    val endMonth = YearMonth.of(date.year, date.month)
    val startMonth = when (period) {
        StatsPeriod.THREE_MONTHS -> endMonth.minusMonths(2)
        StatsPeriod.SIX_MONTHS -> endMonth.minusMonths(5)
        else -> endMonth
    }
    return StatsPeriodRange(
        fromDate = startMonth.atDay(1).toString(),
        toDate = endMonth.atEndOfMonth().toString(),
    )
}

fun resolveStatsRange(
    period: StatsPeriod,
    customRange: StatsPeriodRange,
    today: String,
): StatsPeriodRange {
    if (period != StatsPeriod.CUSTOM) {
        return getStatsPeriodRange(period, today)
    }
    return if (customRange.fromDate <= customRange.toDate) {
        customRange
    } else {
        StatsPeriodRange(fromDate = customRange.toDate, toDate = customRange.fromDate)
    }
}

fun getMonthKeys(
    fromDate: String,
    toDate: String,
    maxMonthKey: String? = null,
): List<String> {
    val start = YearMonth.parse(fromDate.substring(0, 7))
    val rangeEnd = toDate.substring(0, 7)
    val endKey = if (maxMonthKey != null && maxMonthKey < rangeEnd) maxMonthKey else rangeEnd
    val end = YearMonth.parse(endKey)
    val keys = mutableListOf<String>()
    var current = start
    while (!current.isAfter(end)) {
        keys.add(current.toString())
        current = current.plusMonths(1)
    }
    return keys
}

fun formatMonthLabelEs(monthKey: String): String {
    val month1 = monthKey.substring(5, 7).toIntOrNull() ?: return monthKey
    return MONTH_LABELS_ES.getOrElse(month1 - 1) { monthKey }
}

fun sumNetTotalsEur(
    rows: List<TypeCurrencyTotal>,
    rates: Map<String, Double>,
): NetSummary {
    var income = 0.0
    var expense = 0.0
    var investment = 0.0
    rows.forEach { row ->
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        when (row.type) {
            TransactionType.INCOME -> income += eur
            TransactionType.EXPENSE -> expense += eur
            TransactionType.INVESTMENT -> investment += eur
            TransactionType.TRANSFER -> Unit
        }
    }
    return NetSummary(income = income, expense = expense, investment = investment)
}

fun detectMissingRates(
    currencies: Iterable<String>,
    rates: Map<String, Double>,
): Boolean = currencies.any { currency -> currency != "EUR" && !rates.containsKey(currency) }

fun buildMonthlySeries(
    rows: List<MonthTypeCurrencyTotal>,
    rates: Map<String, Double>,
    monthKeys: List<String>,
): List<MonthlyDatum> {
    class Bucket(var income: Double = 0.0, var expense: Double = 0.0, var investment: Double = 0.0)
    val buckets = monthKeys.associateWith { Bucket() }
    rows.forEach { row ->
        val bucket = buckets[row.month] ?: return@forEach
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        when (row.type) {
            TransactionType.INCOME -> bucket.income += eur
            TransactionType.EXPENSE -> bucket.expense += eur
            TransactionType.INVESTMENT -> bucket.investment += eur
            TransactionType.TRANSFER -> Unit
        }
    }
    return monthKeys.map { month ->
        val bucket = buckets[month] ?: Bucket()
        MonthlyDatum(
            month = month,
            label = formatMonthLabelEs(month),
            income = bucket.income,
            expense = bucket.expense,
            investment = bucket.investment,
        )
    }
}

fun buildCategoryBreakdown(
    rows: List<CategoryExpenseTotal>,
    rates: Map<String, Double>,
    maxSegments: Int = MAX_CATEGORY_SEGMENTS,
): List<CategorySegment> {
    val byCategory = linkedMapOf<Long?, Pair<String, Double>>()
    rows.forEach { row ->
        val existing = byCategory[row.categoryId]
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        if (existing == null) {
            byCategory[row.categoryId] = (row.categoryName ?: UNCATEGORIZED_LABEL) to eur
        } else {
            byCategory[row.categoryId] = existing.first to (existing.second + eur)
        }
    }
    val sorted = byCategory.entries
        .map { (id, pair) -> Triple(id, pair.first, pair.second) }
        .filter { it.third > 0.0 }
        .sortedByDescending { it.third }
    val grandTotal = sorted.sumOf { it.third }
    if (grandTotal <= 0.0) return emptyList()

    val head = sorted.take(maxSegments).map { (id, name, total) ->
        CategorySegment(
            categoryId = id,
            name = name,
            total = total,
            share = total / grandTotal,
            others = false,
        )
    }
    val tail = sorted.drop(maxSegments)
    return if (tail.isEmpty()) {
        head
    } else {
        val othersTotal = tail.sumOf { it.third }
        head + CategorySegment(
            categoryId = null,
            name = OTHERS_LABEL,
            total = othersTotal,
            share = othersTotal / grandTotal,
            others = true,
        )
    }
}

private fun trimDecimal(value: Double): String {
    val rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP)
    val stripped = rounded.stripTrailingZeros()
    return if (stripped.scale() <= 0) {
        stripped.toBigInteger().toString()
    } else {
        rounded.toPlainString().replace('.', ',')
    }
}

fun formatCompactAmount(value: Double): String {
    val absValue = abs(value)
    return when {
        absValue >= 1_000_000.0 -> "${trimDecimal(value / 1_000_000.0)} M"
        absValue >= 1_000.0 -> "${trimDecimal(value / 1_000.0)} mil"
        else -> BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).toBigInteger().toString()
    }
}
