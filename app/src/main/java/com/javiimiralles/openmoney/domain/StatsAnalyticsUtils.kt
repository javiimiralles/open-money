package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.CategoryTypeTotal
import com.javiimiralles.openmoney.data.model.DailyExpenseTotal
import com.javiimiralles.openmoney.data.model.ExpenseInsightRow
import com.javiimiralles.openmoney.data.model.SourceCurrencyTotal
import com.javiimiralles.openmoney.data.model.TransactionFlowEntry
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs

data class PeriodDelta(
    val deltaAmount: Double,
    val deltaRatio: Double?,
)

data class StatsKpis(
    val savingsRate: Double?,
    val liquidNetRate: Double?,
    val dailyAverageExpense: Double,
    val projectedMonthEndExpense: Double?,
    val monthlyAverageExpense: Double,
    val noSpendDays: Int,
    val elapsedDays: Int,
    val expenseCount: Int,
)

data class FixedVsVariableSummary(
    val fixedEur: Double,
    val variableEur: Double,
    val fixedShare: Double,
    val variableShare: Double,
)

data class NetWorthPoint(
    val dateKey: String,
    val label: String,
    val valueEur: Double,
)

data class AccountBalancePoint(
    val date: String,
    val label: String,
    val balance: Double,
)

data class CumulativePacePoint(
    val day: Int,
    val currentEur: Double?,
    val previousEur: Double,
)

data class CumulativePaceSummary(
    val points: List<CumulativePacePoint>,
    val currentDay: Int,
    val currentTotalEur: Double,
    val previousSameDayEur: Double,
    val deltaEur: Double,
)

data class MonthlySavingsRatePoint(
    val month: String,
    val label: String,
    val rate: Double?,
    val incomeEur: Double,
    val expenseEur: Double,
)

data class WeekdaySpendDatum(
    val dayOfWeek: Int,
    val shortLabel: String,
    val fullLabel: String,
    val totalEur: Double,
    val averageEur: Double,
    val activeDays: Int,
    val share: Double,
)

data class HeatmapDayCell(
    val date: String,
    val dayOfMonth: Int,
    val totalEur: Double,
    val txCount: Int,
    val intensityLevel: Int,
)

data class MonthlyHeatmapData(
    val yearMonth: String,
    val leadingEmptySlots: Int,
    val cells: List<HeatmapDayCell>,
    val maxDayEur: Double,
)

data class MerchantSpendItem(
    val label: String,
    val totalEur: Double,
    val count: Int,
    val averageEur: Double,
)

data class TicketBucket(
    val label: String,
    val count: Int,
    val totalEur: Double,
    val countShare: Double,
    val amountShare: Double,
)

data class EnhancedCategorySegment(
    val categoryId: Long?,
    val name: String,
    val icon: String?,
    val totalEur: Double,
    val share: Double,
    val txCount: Int,
    val averageTicketEur: Double,
    val previousTotalEur: Double,
    val deltaRatio: Double?,
    val budgetLimitEur: Double?,
    val others: Boolean,
)

data class CurrencyAllocationItem(
    val currency: String,
    val nativeTotal: Double,
    val eurTotal: Double,
    val share: Double,
)

private val WEEKDAY_SHORT_ES = listOf("L", "M", "X", "J", "V", "S", "D")
private val WEEKDAY_FULL_ES = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo",
)

fun getPreviousPeriodRange(range: StatsPeriodRange, period: StatsPeriod): StatsPeriodRange {
    val start = LocalDate.parse(range.fromDate)
    val end = LocalDate.parse(range.toDate)
    return when (period) {
        StatsPeriod.MONTH -> {
            val prev = YearMonth.from(start).minusMonths(1)
            StatsPeriodRange(prev.atDay(1).toString(), prev.atEndOfMonth().toString())
        }
        StatsPeriod.THREE_MONTHS -> {
            val endPrev = YearMonth.from(start).minusMonths(1)
            val startPrev = endPrev.minusMonths(2)
            StatsPeriodRange(startPrev.atDay(1).toString(), endPrev.atEndOfMonth().toString())
        }
        StatsPeriod.SIX_MONTHS -> {
            val endPrev = YearMonth.from(start).minusMonths(1)
            val startPrev = endPrev.minusMonths(5)
            StatsPeriodRange(startPrev.atDay(1).toString(), endPrev.atEndOfMonth().toString())
        }
        StatsPeriod.YEAR -> {
            val prevYear = start.year - 1
            StatsPeriodRange("$prevYear-01-01", "$prevYear-12-31")
        }
        StatsPeriod.CUSTOM -> {
            val spanDays = ChronoUnit.DAYS.between(start, end) + 1
            val prevEnd = start.minusDays(1)
            val prevStart = prevEnd.minusDays((spanDays - 1).coerceAtLeast(0))
            StatsPeriodRange(prevStart.toString(), prevEnd.toString())
        }
    }
}

fun computePeriodDelta(current: Double, previous: Double): PeriodDelta {
    val deltaAmount = current - previous
    val deltaRatio = if (abs(previous) > 1e-9) deltaAmount / abs(previous) else null
    return PeriodDelta(deltaAmount = deltaAmount, deltaRatio = deltaRatio)
}

fun computeStatsKpis(
    net: NetSummary,
    dailyExpenses: List<DailyExpenseTotal>,
    range: StatsPeriodRange,
    period: StatsPeriod,
    todayIso: String,
): StatsKpis {
    val savingsRate = if (net.income > 0.0) (net.income - net.expense) / net.income else null
    val liquidNetRate = if (net.income > 0.0) (net.income - net.expense - net.investment) / net.income else null

    val start = LocalDate.parse(range.fromDate)
    val end = LocalDate.parse(range.toDate)
    val today = LocalDate.parse(todayIso)
    val effectiveEnd = if (end.isAfter(today)) today else end
    val elapsedDays = if (start.isAfter(effectiveEnd)) {
        0
    } else {
        (ChronoUnit.DAYS.between(start, effectiveEnd) + 1).toInt()
    }

    val dailyAverage = if (elapsedDays > 0) net.expense / elapsedDays else 0.0
    val spendDays = dailyExpenses
        .filter { it.total > 0.0 && it.date >= range.fromDate && it.date <= effectiveEnd.toString() }
        .map { it.date }
        .toSet()
    val noSpendDays = (elapsedDays - spendDays.size).coerceAtLeast(0)
    val expenseCount = dailyExpenses
        .filter { it.date >= range.fromDate && it.date <= range.toDate }
        .sumOf { it.txCount }

    val rangeMonths = getMonthKeys(range.fromDate, range.toDate, todayIso.substring(0, 7)).size.coerceAtLeast(1)
    val monthlyAverage = if (elapsedDays > 0) net.expense / rangeMonths else 0.0

    val projectedMonthEnd = if (
        period == StatsPeriod.MONTH &&
        elapsedDays > 0 &&
        !today.isBefore(start) &&
        !today.isAfter(end)
    ) {
        val totalDaysInMonth = YearMonth.from(start).lengthOfMonth()
        dailyAverage * totalDaysInMonth
    } else {
        null
    }

    return StatsKpis(
        savingsRate = savingsRate,
        liquidNetRate = liquidNetRate,
        dailyAverageExpense = dailyAverage,
        projectedMonthEndExpense = projectedMonthEnd,
        monthlyAverageExpense = monthlyAverage,
        noSpendDays = noSpendDays,
        elapsedDays = elapsedDays,
        expenseCount = expenseCount,
    )
}

fun computeFixedVsVariable(
    rows: List<SourceCurrencyTotal>,
    rates: Map<String, Double>,
): FixedVsVariableSummary {
    var fixed = 0.0
    var variable = 0.0
    rows.forEach { row ->
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        when (row.source) {
            TransactionSource.RECURRING -> fixed += eur
            TransactionSource.MANUAL -> variable += eur
        }
    }
    val total = fixed + variable
    return FixedVsVariableSummary(
        fixedEur = fixed,
        variableEur = variable,
        fixedShare = if (total > 0.0) fixed / total else 0.0,
        variableShare = if (total > 0.0) variable / total else 0.0,
    )
}

fun buildNetWorthHistory(
    currentNetWorthEur: Double,
    flowEntries: List<TransactionFlowEntry>,
    rates: Map<String, Double>,
    range: StatsPeriodRange,
    todayIso: String,
): List<NetWorthPoint> {
    val start = LocalDate.parse(range.fromDate)
    val rangeEnd = LocalDate.parse(range.toDate)
    val today = LocalDate.parse(todayIso)
    val effectiveEnd = if (rangeEnd.isAfter(today)) today else rangeEnd
    if (start.isAfter(effectiveEnd)) return emptyList()

    val dailyDelta = mutableMapOf<LocalDate, Double>()
    flowEntries.forEach { entry ->
        val entryDate = LocalDate.parse(entry.date)
        if (entryDate.isAfter(today)) return@forEach
        val delta = flowEntryNetEurDelta(entry, rates)
        dailyDelta[entryDate] = (dailyDelta[entryDate] ?: 0.0) + delta
    }

    val endOfDayBalances = linkedMapOf<LocalDate, Double>()
    var running = currentNetWorthEur
    var cursor = today
    while (!cursor.isBefore(start)) {
        endOfDayBalances[cursor] = running
        running -= (dailyDelta[cursor] ?: 0.0)
        cursor = cursor.minusDays(1)
    }

    val spanDays = ChronoUnit.DAYS.between(start, effectiveEnd) + 1
    if (spanDays <= 45) {
        val points = mutableListOf<NetWorthPoint>()
        var day = start
        while (!day.isAfter(effectiveEnd)) {
            val value = endOfDayBalances[day] ?: running
            points.add(
                NetWorthPoint(
                    dateKey = day.toString(),
                    label = "${day.dayOfMonth}/${day.monthValue}",
                    valueEur = value,
                ),
            )
            day = day.plusDays(1)
        }
        return points
    }

    val monthKeys = getMonthKeys(range.fromDate, effectiveEnd.toString(), todayIso.substring(0, 7))
    return monthKeys.map { monthKey ->
        val ym = YearMonth.parse(monthKey)
        val rawMonthEnd = ym.atEndOfMonth()
        val pointDate = if (rawMonthEnd.isAfter(effectiveEnd)) effectiveEnd else rawMonthEnd
        val value = endOfDayBalances[pointDate] ?: running
        NetWorthPoint(
            dateKey = monthKey,
            label = formatMonthLabelEs(monthKey),
            valueEur = value,
        )
    }
}

private fun flowEntryNetEurDelta(entry: TransactionFlowEntry, rates: Map<String, Double>): Double {
    val originEur = convertToEur(entry.amount, entry.currency, rates).amountEur
    return when (entry.type) {
        TransactionType.INCOME -> originEur
        TransactionType.EXPENSE, TransactionType.INVESTMENT -> -originEur
        TransactionType.TRANSFER -> {
            val destAmt = entry.destinationAmount ?: entry.amount
            val destCur = entry.destinationCurrency ?: entry.currency
            val destEur = convertToEur(destAmt, destCur, rates).amountEur
            destEur - originEur
        }
    }
}

fun buildAccountBalanceHistory(
    accountId: Long,
    currentBalance: Double,
    flowEntries: List<TransactionFlowEntry>,
    fromDate: String,
    todayIso: String,
): List<AccountBalancePoint> {
    val start = LocalDate.parse(fromDate)
    val today = LocalDate.parse(todayIso)
    if (start.isAfter(today)) return emptyList()

    val dailyDelta = mutableMapOf<LocalDate, Double>()
    flowEntries.forEach { entry ->
        val entryDate = LocalDate.parse(entry.date)
        if (entryDate.isAfter(today)) return@forEach
        var delta = 0.0
        when (entry.type) {
            TransactionType.INCOME -> if (entry.accountId == accountId) delta += entry.amount
            TransactionType.EXPENSE, TransactionType.INVESTMENT -> if (entry.accountId == accountId) delta -= entry.amount
            TransactionType.TRANSFER -> {
                if (entry.accountId == accountId) delta -= entry.amount
                if (entry.destinationAccountId == accountId) delta += (entry.destinationAmount ?: entry.amount)
            }
        }
        if (delta != 0.0) {
            dailyDelta[entryDate] = (dailyDelta[entryDate] ?: 0.0) + delta
        }
    }

    val endOfDay = mutableMapOf<LocalDate, Double>()
    var running = currentBalance
    var cursor = today
    while (!cursor.isBefore(start)) {
        endOfDay[cursor] = running
        running -= (dailyDelta[cursor] ?: 0.0)
        cursor = cursor.minusDays(1)
    }

    val points = mutableListOf<AccountBalancePoint>()
    var day = start
    while (!day.isAfter(today)) {
        points.add(
            AccountBalancePoint(
                date = day.toString(),
                label = "${day.dayOfMonth}/${day.monthValue}",
                balance = endOfDay[day] ?: running,
            ),
        )
        day = day.plusDays(1)
    }
    return points
}

fun buildCumulativeMonthlyPace(
    currentMonthDaily: List<DailyExpenseTotal>,
    previousMonthDaily: List<DailyExpenseTotal>,
    rates: Map<String, Double>,
    targetYearMonth: YearMonth,
    todayIso: String,
): CumulativePaceSummary {
    val today = LocalDate.parse(todayIso)
    val currentYm = YearMonth.from(today)
    val prevYm = targetYearMonth.minusMonths(1)
    val daysInTarget = targetYearMonth.lengthOfMonth()
    val daysInPrev = prevYm.lengthOfMonth()
    val cutoffDay = when {
        targetYearMonth == currentYm -> today.dayOfMonth
        targetYearMonth.isBefore(currentYm) -> daysInTarget
        else -> 0
    }

    val currentByDay = sumDailyMapByDayOfMonth(currentMonthDaily, targetYearMonth, rates)
    val prevByDay = sumDailyMapByDayOfMonth(previousMonthDaily, prevYm, rates)

    val points = mutableListOf<CumulativePacePoint>()
    var currentCumulative = 0.0
    var previousCumulative = 0.0
    var previousSameDay = 0.0
    var currentTotal = 0.0

    val maxDays = maxOf(daysInTarget, daysInPrev)
    for (day in 1..maxDays) {
        if (day <= daysInPrev) {
            previousCumulative += (prevByDay[day] ?: 0.0)
        }
        val curValue = if (day <= cutoffDay) {
            currentCumulative += (currentByDay[day] ?: 0.0)
            currentTotal = currentCumulative
            currentCumulative
        } else {
            null
        }
        if (day == cutoffDay) {
            previousSameDay = previousCumulative
        }
        points.add(
            CumulativePacePoint(
                day = day,
                currentEur = curValue,
                previousEur = previousCumulative,
            ),
        )
    }
    if (cutoffDay == 0) {
        previousSameDay = 0.0
    }

    return CumulativePaceSummary(
        points = points,
        currentDay = cutoffDay,
        currentTotalEur = currentTotal,
        previousSameDayEur = previousSameDay,
        deltaEur = currentTotal - previousSameDay,
    )
}

private fun sumDailyMapByDayOfMonth(
    rows: List<DailyExpenseTotal>,
    yearMonth: YearMonth,
    rates: Map<String, Double>,
): Map<Int, Double> {
    val prefix = yearMonth.toString()
    val map = mutableMapOf<Int, Double>()
    rows.forEach { row ->
        if (!row.date.startsWith(prefix)) return@forEach
        val day = dayOfIso(row.date)
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        map[day] = (map[day] ?: 0.0) + eur
    }
    return map
}

fun buildMonthlySavingsRateSeries(monthlySeries: List<MonthlyDatum>): List<MonthlySavingsRatePoint> =
    monthlySeries.map { datum ->
        val rate = if (datum.income > 0.0) (datum.income - datum.expense) / datum.income else null
        MonthlySavingsRatePoint(
            month = datum.month,
            label = datum.label,
            rate = rate,
            incomeEur = datum.income,
            expenseEur = datum.expense,
        )
    }

fun buildWeekdaySpendDistribution(
    dailyExpenses: List<DailyExpenseTotal>,
    rates: Map<String, Double>,
    range: StatsPeriodRange,
    todayIso: String,
): List<WeekdaySpendDatum> {
    val totals = DoubleArray(7)
    val start = LocalDate.parse(range.fromDate)
    val rangeEnd = LocalDate.parse(range.toDate)
    val today = LocalDate.parse(todayIso)
    val effectiveEnd = if (rangeEnd.isAfter(today)) today else rangeEnd

    dailyExpenses.forEach { row ->
        if (row.date < range.fromDate || row.date > effectiveEnd.toString()) return@forEach
        val dayIndex = LocalDate.parse(row.date).dayOfWeek.value - 1
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        totals[dayIndex] += eur
    }

    val weekdayOccurrences = IntArray(7)
    if (!start.isAfter(effectiveEnd)) {
        var cursor = start
        while (!cursor.isAfter(effectiveEnd)) {
            weekdayOccurrences[cursor.dayOfWeek.value - 1] += 1
            cursor = cursor.plusDays(1)
        }
    }

    val grandTotal = totals.sum()
    return (0..6).map { index ->
        val occurrences = weekdayOccurrences[index]
        val total = totals[index]
        WeekdaySpendDatum(
            dayOfWeek = index + 1,
            shortLabel = WEEKDAY_SHORT_ES[index],
            fullLabel = WEEKDAY_FULL_ES[index],
            totalEur = total,
            averageEur = if (occurrences > 0) total / occurrences else 0.0,
            activeDays = occurrences,
            share = if (grandTotal > 0.0) total / grandTotal else 0.0,
        )
    }
}

fun buildMonthlyHeatmap(
    yearMonth: YearMonth,
    dailyExpenses: List<DailyExpenseTotal>,
    rates: Map<String, Double>,
): MonthlyHeatmapData {
    val prefix = yearMonth.toString()
    val totals = mutableMapOf<Int, Double>()
    val counts = mutableMapOf<Int, Int>()
    dailyExpenses.forEach { row ->
        if (!row.date.startsWith(prefix)) return@forEach
        val day = dayOfIso(row.date)
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        totals[day] = (totals[day] ?: 0.0) + eur
        counts[day] = (counts[day] ?: 0) + row.txCount
    }

    val positiveValues = totals.values.filter { it > 0.0 }.sorted()
    val maxDay = positiveValues.maxOrNull() ?: 0.0

    fun levelFor(value: Double): Int {
        if (value <= 0.0 || positiveValues.isEmpty()) return 0
        if (positiveValues.size == 1) return 4
        val q1 = positiveValues[((positiveValues.size - 1) * 0.25).toInt()]
        val q2 = positiveValues[((positiveValues.size - 1) * 0.50).toInt()]
        val q3 = positiveValues[((positiveValues.size - 1) * 0.75).toInt()]
        return when {
            value <= q1 -> 1
            value <= q2 -> 2
            value <= q3 -> 3
            else -> 4
        }
    }

    val leadingSlots = yearMonth.atDay(1).dayOfWeek.value - 1
    val cells = (1..yearMonth.lengthOfMonth()).map { day ->
        val date = yearMonth.atDay(day).toString()
        val total = totals[day] ?: 0.0
        HeatmapDayCell(
            date = date,
            dayOfMonth = day,
            totalEur = total,
            txCount = counts[day] ?: 0,
            intensityLevel = levelFor(total),
        )
    }

    return MonthlyHeatmapData(
        yearMonth = prefix,
        leadingEmptySlots = leadingSlots,
        cells = cells,
        maxDayEur = maxDay,
    )
}

fun buildTopMerchants(
    insights: List<ExpenseInsightRow>,
    rates: Map<String, Double>,
    limit: Int = 5,
): List<MerchantSpendItem> {
    class Bucket(
        val casingCounts: MutableMap<String, Int> = mutableMapOf(),
        var totalEur: Double = 0.0,
        var count: Int = 0,
    )

    val buckets = mutableMapOf<String, Bucket>()
    insights.forEach { row ->
        val raw = row.notes?.trim().orEmpty()
        if (raw.isEmpty()) return@forEach
        val key = raw.lowercase()
        val bucket = buckets.getOrPut(key) { Bucket() }
        bucket.casingCounts[raw] = (bucket.casingCounts[raw] ?: 0) + 1
        bucket.totalEur += convertToEur(row.amount, row.currency, rates).amountEur
        bucket.count += 1
    }

    return buckets.values
        .map { bucket ->
            val label = bucket.casingCounts.maxByOrNull { it.value }?.key.orEmpty()
            MerchantSpendItem(
                label = label,
                totalEur = bucket.totalEur,
                count = bucket.count,
                averageEur = if (bucket.count > 0) bucket.totalEur / bucket.count else 0.0,
            )
        }
        .sortedByDescending { it.totalEur }
        .take(limit)
}

fun buildTicketSizeDistribution(
    insights: List<ExpenseInsightRow>,
    rates: Map<String, Double>,
): List<TicketBucket> {
    val labels = listOf("< 15 €", "15 – 50 €", "50 – 150 €", "> 150 €")
    val counts = IntArray(4)
    val totals = DoubleArray(4)

    insights.forEach { row ->
        val eur = convertToEur(row.amount, row.currency, rates).amountEur
        val index = when {
            eur < 15.0 -> 0
            eur < 50.0 -> 1
            eur < 150.0 -> 2
            else -> 3
        }
        counts[index] += 1
        totals[index] += eur
    }

    val totalCount = counts.sum()
    val totalAmount = totals.sum()
    return labels.indices.map { index ->
        TicketBucket(
            label = labels[index],
            count = counts[index],
            totalEur = totals[index],
            countShare = if (totalCount > 0) counts[index].toDouble() / totalCount else 0.0,
            amountShare = if (totalAmount > 0.0) totals[index] / totalAmount else 0.0,
        )
    }
}

fun buildEnhancedCategoryBreakdown(
    currentRows: List<CategoryTypeTotal>,
    previousRows: List<CategoryTypeTotal>,
    rates: Map<String, Double>,
    budgetsByCategoryId: Map<Long, Double> = emptyMap(),
    maxSegments: Int = MAX_CATEGORY_SEGMENTS,
): List<EnhancedCategorySegment> {
    data class Accumulator(
        val categoryId: Long?,
        val name: String,
        val icon: String?,
        var totalEur: Double = 0.0,
        var txCount: Int = 0,
    )

    val currentMap = linkedMapOf<Long?, Accumulator>()
    currentRows.forEach { row ->
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        val acc = currentMap.getOrPut(row.categoryId) {
            Accumulator(
                categoryId = row.categoryId,
                name = row.categoryName ?: UNCATEGORIZED_LABEL,
                icon = row.categoryIcon,
            )
        }
        acc.totalEur += eur
        acc.txCount += row.txCount
    }

    val previousMap = mutableMapOf<Long?, Double>()
    previousRows.forEach { row ->
        val eur = convertToEur(row.total, row.currency, rates).amountEur
        previousMap[row.categoryId] = (previousMap[row.categoryId] ?: 0.0) + eur
    }

    val sorted = currentMap.values
        .filter { it.totalEur > 0.0 }
        .sortedByDescending { it.totalEur }
    val grandTotal = sorted.sumOf { it.totalEur }
    if (grandTotal <= 0.0) return emptyList()

    val head = sorted.take(maxSegments).map { acc ->
        val prev = previousMap[acc.categoryId] ?: 0.0
        EnhancedCategorySegment(
            categoryId = acc.categoryId,
            name = acc.name,
            icon = acc.icon,
            totalEur = acc.totalEur,
            share = acc.totalEur / grandTotal,
            txCount = acc.txCount,
            averageTicketEur = if (acc.txCount > 0) acc.totalEur / acc.txCount else 0.0,
            previousTotalEur = prev,
            deltaRatio = computePeriodDelta(acc.totalEur, prev).deltaRatio,
            budgetLimitEur = acc.categoryId?.let { budgetsByCategoryId[it] },
            others = false,
        )
    }

    val tail = sorted.drop(maxSegments)
    if (tail.isEmpty()) return head

    val othersTotal = tail.sumOf { it.totalEur }
    val othersCount = tail.sumOf { it.txCount }
    val othersPrev = tail.sumOf { previousMap[it.categoryId] ?: 0.0 }
    return head + EnhancedCategorySegment(
        categoryId = null,
        name = OTHERS_LABEL,
        icon = null,
        totalEur = othersTotal,
        share = othersTotal / grandTotal,
        txCount = othersCount,
        averageTicketEur = if (othersCount > 0) othersTotal / othersCount else 0.0,
        previousTotalEur = othersPrev,
        deltaRatio = computePeriodDelta(othersTotal, othersPrev).deltaRatio,
        budgetLimitEur = null,
        others = true,
    )
}

fun buildCurrencyAllocation(accounts: List<AccountListItem>): List<CurrencyAllocationItem> {
    val grouped = linkedMapOf<String, Pair<Double, Double>>()
    accounts.forEach { account ->
        val current = grouped[account.currency] ?: (0.0 to 0.0)
        grouped[account.currency] = (current.first + account.balance) to (current.second + account.eurEquivalent)
    }
    val positiveTotal = grouped.values.filter { it.second > 0.0 }.sumOf { it.second }
    return grouped.entries
        .map { (currency, totals) ->
            CurrencyAllocationItem(
                currency = currency,
                nativeTotal = totals.first,
                eurTotal = totals.second,
                share = if (positiveTotal > 0.0 && totals.second > 0.0) totals.second / positiveTotal else 0.0,
            )
        }
        .sortedByDescending { it.eurTotal }
}
