package com.javiimiralles.openmoney.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.BudgetsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.CumulativePaceSummary
import com.javiimiralles.openmoney.domain.CurrencyAllocationItem
import com.javiimiralles.openmoney.domain.EnhancedCategorySegment
import com.javiimiralles.openmoney.domain.FixedVsVariableSummary
import com.javiimiralles.openmoney.domain.MerchantSpendItem
import com.javiimiralles.openmoney.domain.MonthlyDatum
import com.javiimiralles.openmoney.domain.MonthlyHeatmapData
import com.javiimiralles.openmoney.domain.MonthlySavingsRatePoint
import com.javiimiralles.openmoney.domain.NetSummary
import com.javiimiralles.openmoney.domain.NetWorthPoint
import com.javiimiralles.openmoney.domain.PeriodDelta
import com.javiimiralles.openmoney.domain.StatsKpis
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.domain.TicketBucket
import com.javiimiralles.openmoney.domain.WeekdaySpendDatum
import com.javiimiralles.openmoney.domain.buildCurrencyAllocation
import com.javiimiralles.openmoney.domain.buildCumulativeMonthlyPace
import com.javiimiralles.openmoney.domain.buildEnhancedCategoryBreakdown
import com.javiimiralles.openmoney.domain.buildMonthlyHeatmap
import com.javiimiralles.openmoney.domain.buildMonthlySavingsRateSeries
import com.javiimiralles.openmoney.domain.buildMonthlySeries
import com.javiimiralles.openmoney.domain.buildNetWorthHistory
import com.javiimiralles.openmoney.domain.buildTicketSizeDistribution
import com.javiimiralles.openmoney.domain.buildTopMerchants
import com.javiimiralles.openmoney.domain.buildWeekdaySpendDistribution
import com.javiimiralles.openmoney.domain.computeFixedVsVariable
import com.javiimiralles.openmoney.domain.computePeriodDelta
import com.javiimiralles.openmoney.domain.computeStatsKpis
import com.javiimiralles.openmoney.domain.convertToEur
import com.javiimiralles.openmoney.domain.detectMissingRates
import com.javiimiralles.openmoney.domain.formatMonthLabelEs
import com.javiimiralles.openmoney.domain.getMonthKeys
import com.javiimiralles.openmoney.domain.getPreviousPeriodRange
import com.javiimiralles.openmoney.domain.getStatsPeriodRange
import com.javiimiralles.openmoney.domain.resolveStatsRange
import com.javiimiralles.openmoney.domain.sumNetTotalsEur
import com.javiimiralles.openmoney.domain.toAccountListItems
import com.javiimiralles.openmoney.domain.todayIso
import com.javiimiralles.openmoney.ui.components.CategoryTrendPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

enum class StatsTab(val label: String) {
    SUMMARY("Resumen"),
    EVOLUTION("Evolución"),
    CATEGORIES("Categorías"),
    PATTERNS("Patrones"),
}

data class TopExpenseItem(
    val id: Long,
    val title: String,
    val subtitle: String,
    val amountEur: Double,
    val date: String,
    val icon: String?,
)

data class StatsUiState(
    val tab: StatsTab = StatsTab.SUMMARY,
    val period: StatsPeriod = StatsPeriod.MONTH,
    val selectedMonth: YearMonth = YearMonth.now(),
    val customRange: StatsPeriodRange = StatsPeriodRange(todayIso(), todayIso()),
    val activeRange: StatsPeriodRange = StatsPeriodRange(todayIso(), todayIso()),
    val categoryType: TransactionType = TransactionType.EXPENSE,
    val selectedCategoryIndex: Int? = null,
    val net: NetSummary = NetSummary(),
    val previousNet: NetSummary = NetSummary(),
    val netDelta: PeriodDelta = PeriodDelta(0.0, null),
    val incomeDelta: PeriodDelta = PeriodDelta(0.0, null),
    val expenseDelta: PeriodDelta = PeriodDelta(0.0, null),
    val investmentDelta: PeriodDelta = PeriodDelta(0.0, null),
    val kpis: StatsKpis = StatsKpis(null, null, 0.0, null, 0.0, 0, 0, 0),
    val fixedVsVariable: FixedVsVariableSummary = FixedVsVariableSummary(0.0, 0.0, 0.0, 0.0),
    val currencyAllocation: List<CurrencyAllocationItem> = emptyList(),
    val netWorthHistory: List<NetWorthPoint> = emptyList(),
    val monthlySeries: List<MonthlyDatum> = emptyList(),
    val cumulativePace: CumulativePaceSummary = CumulativePaceSummary(emptyList(), 0, 0.0, 0.0, 0.0),
    val savingsRateSeries: List<MonthlySavingsRatePoint> = emptyList(),
    val breakdown: List<EnhancedCategorySegment> = emptyList(),
    val selectedCategoryTrend: List<CategoryTrendPoint> = emptyList(),
    val weekdayDistribution: List<WeekdaySpendDatum> = emptyList(),
    val heatmap: MonthlyHeatmapData = MonthlyHeatmapData("", 0, emptyList(), 0.0),
    val topExpenses: List<TopExpenseItem> = emptyList(),
    val topMerchants: List<MerchantSpendItem> = emptyList(),
    val ticketBuckets: List<TicketBucket> = emptyList(),
    val hasMissingRates: Boolean = false,
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val transactionsRepository: TransactionsRepository,
    accountsRepository: AccountsRepository,
    budgetsRepository: BudgetsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    private val today = todayIso()
    private val defaultMonth = YearMonth.from(LocalDate.parse(today))
    private val defaultCustom = getStatsPeriodRange(StatsPeriod.MONTH, today)

    private val tab = MutableStateFlow(StatsTab.SUMMARY)
    private val period = MutableStateFlow(StatsPeriod.MONTH)
    private val selectedMonth = MutableStateFlow(defaultMonth)
    private val customRange = MutableStateFlow(defaultCustom)
    private val categoryType = MutableStateFlow(TransactionType.EXPENSE)
    private val selectedCategoryIndex = MutableStateFlow<Int?>(null)

    private val activeRangeFlow = combine(period, selectedMonth, customRange) { p, ym, custom ->
        val range = if (p == StatsPeriod.MONTH) {
            StatsPeriodRange(ym.atDay(1).toString(), ym.atEndOfMonth().toString())
        } else {
            resolveStatsRange(p, custom, today)
        }
        Triple(p, ym, range)
    }

    private val periodTotalsFlow = activeRangeFlow.flatMapLatest { (p, _, range) ->
        val prevRange = getPreviousPeriodRange(range, p)
        combine(
            transactionsRepository.observeTotalsByTypeAndCurrency(range.fromDate, range.toDate),
            transactionsRepository.observeTotalsByTypeAndCurrency(prevRange.fromDate, prevRange.toDate),
            transactionsRepository.observeExpenseBySourceAndCurrency(range.fromDate, range.toDate),
            transactionsRepository.observeDailyExpenseTotals(range.fromDate, range.toDate),
        ) { curTotals, prevTotals, sourceRows, dailyRows ->
            PeriodTotalsPack(curTotals, prevTotals, sourceRows, dailyRows)
        }
    }

    private val evolutionFlow = activeRangeFlow.flatMapLatest { (p, ym, range) ->
        val monthSeriesRange = if (p == StatsPeriod.MONTH) {
            val endYm = ym
            val startYm = endYm.minusMonths(5)
            StatsPeriodRange(startYm.atDay(1).toString(), endYm.atEndOfMonth().toString())
        } else {
            range
        }
        val targetYm = if (p == StatsPeriod.MONTH) ym else YearMonth.parse(range.toDate.substring(0, 7))
        val prevYm = targetYm.minusMonths(1)
        val flowStart = minOf(range.fromDate, monthSeriesRange.fromDate)

        combine(
            transactionsRepository.observeMonthlyTotalsByTypeAndCurrency(monthSeriesRange.fromDate, monthSeriesRange.toDate),
            transactionsRepository.observeDailyExpenseTotals(targetYm.atDay(1).toString(), targetYm.atEndOfMonth().toString()),
            transactionsRepository.observeDailyExpenseTotals(prevYm.atDay(1).toString(), prevYm.atEndOfMonth().toString()),
            transactionsRepository.observeFlowEntriesFromDate(flowStart),
        ) { monthlyRows, curMonthDaily, prevMonthDaily, flowEntries ->
            val keys = getMonthKeys(monthSeriesRange.fromDate, monthSeriesRange.toDate, today.substring(0, 7))
            EvolutionPack(monthlyRows, keys, curMonthDaily, prevMonthDaily, flowEntries, targetYm)
        }
    }

    private val categoryFlow = combine(activeRangeFlow, categoryType) { (p, _, range), catType ->
        Triple(p, range, catType)
    }.flatMapLatest { (p, range, catType) ->
        val prevRange = getPreviousPeriodRange(range, p)
        combine(
            transactionsRepository.observeTotalsByCategoryAndType(catType, range.fromDate, range.toDate),
            transactionsRepository.observeTotalsByCategoryAndType(catType, prevRange.fromDate, prevRange.toDate),
            budgetsRepository.observeAll(),
        ) { curRows, prevRows, budgets ->
            CategoryPack(curRows, prevRows, budgets.associate { it.categoryId to it.monthlyLimit }, catType)
        }
    }

    private val insightsFlow = activeRangeFlow.flatMapLatest { (_, _, range) ->
        transactionsRepository.observeExpenseInsightsInRange(range.fromDate, range.toDate)
    }

    private val assembledBaseFlow = combine(
        activeRangeFlow,
        exchangeRatesRepository.observeLatestRatesToEur(),
        accountsRepository.observeWithBalances(),
        periodTotalsFlow,
        evolutionFlow,
    ) { (p, ym, range), rates, accounts, totals, evo ->
        val accountItems = toAccountListItems(accounts, rates)
        val netWorthEur = accountItems.sumOf { it.eurEquivalent }
        val net = sumNetTotalsEur(totals.curTotals, rates)
        val prevNet = sumNetTotalsEur(totals.prevTotals, rates)
        val monthlySeries = buildMonthlySeries(evo.monthlyRows, rates, evo.monthKeys)
        val currencies = buildList {
            totals.curTotals.forEach { add(it.currency) }
            accountItems.forEach { add(it.currency) }
        }
        BaseAssembly(
            period = p,
            selectedMonth = ym,
            activeRange = range,
            rates = rates,
            net = net,
            prevNet = prevNet,
            kpis = computeStatsKpis(net, totals.dailyRows, range, p, today),
            fixedVsVariable = computeFixedVsVariable(totals.sourceRows, rates),
            currencyAllocation = buildCurrencyAllocation(accountItems),
            netWorthHistory = buildNetWorthHistory(netWorthEur, evo.flowEntries, rates, range, today),
            monthlySeries = monthlySeries,
            cumulativePace = buildCumulativeMonthlyPace(evo.curMonthDaily, evo.prevMonthDaily, rates, evo.targetYm, today),
            savingsRateSeries = buildMonthlySavingsRateSeries(monthlySeries),
            weekdayDistribution = buildWeekdaySpendDistribution(totals.dailyRows, rates, range, today),
            heatmap = buildMonthlyHeatmap(evo.targetYm, evo.curMonthDaily, rates),
            hasMissingRates = detectMissingRates(currencies, rates),
        )
    }

    private val breakdownFlow = combine(
        assembledBaseFlow,
        categoryFlow,
        insightsFlow,
    ) { base, catPack, insights ->
        val budgetMap = if (catPack.catType == TransactionType.EXPENSE) catPack.budgetsByCat else emptyMap()
        val breakdown = buildEnhancedCategoryBreakdown(catPack.curRows, catPack.prevRows, base.rates, budgetMap)
        val topExpenses = insights
            .map { row ->
                val eur = convertToEur(row.amount, row.currency, base.rates).amountEur
                row to eur
            }
            .sortedByDescending { it.second }
            .take(5)
            .map { (row, eur) ->
                TopExpenseItem(
                    id = row.id,
                    title = row.notes?.trim()?.takeIf { it.isNotEmpty() } ?: row.categoryName ?: "Sin categoría",
                    subtitle = "${row.categoryName ?: "Sin categoría"} · ${row.accountName}",
                    amountEur = eur,
                    date = row.date,
                    icon = row.categoryIcon,
                )
            }
        val topMerchants = buildTopMerchants(insights, base.rates, limit = 5)
        val ticketBuckets = buildTicketSizeDistribution(insights, base.rates)
        Triple(base, breakdown, Triple(topExpenses, topMerchants, ticketBuckets))
    }

    private val selectedTrendFlow = combine(
        breakdownFlow,
        selectedCategoryIndex,
        categoryType,
    ) { (base, breakdown, _), selIdx, catType ->
        val segment = selIdx?.let { breakdown.getOrNull(it) }
        if (segment == null || segment.others) {
            null
        } else {
            Triple(base.selectedMonth, base.rates, catType to segment.categoryId)
        }
    }.flatMapLatest { request ->
        if (request == null) {
            flowOf(emptyList())
        } else {
            val (anchorYm, rates, typeAndCat) = request
            val endYm = anchorYm
            val startYm = endYm.minusMonths(5)
            val keys = getMonthKeys(startYm.atDay(1).toString(), endYm.atEndOfMonth().toString(), today.substring(0, 7))
            transactionsRepository.observeMonthlyTotalsForCategory(
                type = typeAndCat.first,
                categoryId = typeAndCat.second,
                fromDate = startYm.atDay(1).toString(),
                toDate = endYm.atEndOfMonth().toString(),
            ).combine(flowOf(keys to rates)) { rows, (monthKeys, rateMap) ->
                val byMonth = mutableMapOf<String, Double>()
                rows.forEach { row ->
                    byMonth[row.month] = (byMonth[row.month] ?: 0.0) +
                        convertToEur(row.total, row.currency, rateMap).amountEur
                }
                monthKeys.map { m ->
                    CategoryTrendPoint(month = m, label = formatMonthLabelEs(m), totalEur = byMonth[m] ?: 0.0)
                }
            }
        }
    }

    val uiState: StateFlow<StatsUiState> = combine(
        tab,
        customRange,
        categoryType,
        selectedCategoryIndex,
        combine(breakdownFlow, selectedTrendFlow) { b, t -> b to t },
    ) { currentTab, custom, catType, selIdx, (pack, trend) ->
        val (base, breakdown, insightsPack) = pack
        val (topExpenses, topMerchants, ticketBuckets) = insightsPack
        val curNet = base.net.income - base.net.expense - base.net.investment
        val prevNet = base.prevNet.income - base.prevNet.expense - base.prevNet.investment

        StatsUiState(
            tab = currentTab,
            period = base.period,
            selectedMonth = base.selectedMonth,
            customRange = custom,
            activeRange = base.activeRange,
            categoryType = catType,
            selectedCategoryIndex = selIdx?.takeIf { it < breakdown.size },
            net = base.net,
            previousNet = base.prevNet,
            netDelta = computePeriodDelta(curNet, prevNet),
            incomeDelta = computePeriodDelta(base.net.income, base.prevNet.income),
            expenseDelta = computePeriodDelta(base.net.expense, base.prevNet.expense),
            investmentDelta = computePeriodDelta(base.net.investment, base.prevNet.investment),
            kpis = base.kpis,
            fixedVsVariable = base.fixedVsVariable,
            currencyAllocation = base.currencyAllocation,
            netWorthHistory = base.netWorthHistory,
            monthlySeries = base.monthlySeries,
            cumulativePace = base.cumulativePace,
            savingsRateSeries = base.savingsRateSeries,
            breakdown = breakdown,
            selectedCategoryTrend = trend,
            weekdayDistribution = base.weekdayDistribution,
            heatmap = base.heatmap,
            topExpenses = topExpenses,
            topMerchants = topMerchants,
            ticketBuckets = ticketBuckets,
            hasMissingRates = base.hasMissingRates,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(selectedMonth = defaultMonth, customRange = defaultCustom, activeRange = defaultCustom),
    )

    private data class PeriodTotalsPack(
        val curTotals: List<com.javiimiralles.openmoney.data.model.TypeCurrencyTotal>,
        val prevTotals: List<com.javiimiralles.openmoney.data.model.TypeCurrencyTotal>,
        val sourceRows: List<com.javiimiralles.openmoney.data.model.SourceCurrencyTotal>,
        val dailyRows: List<com.javiimiralles.openmoney.data.model.DailyExpenseTotal>,
    )

    private data class EvolutionPack(
        val monthlyRows: List<com.javiimiralles.openmoney.data.model.MonthTypeCurrencyTotal>,
        val monthKeys: List<String>,
        val curMonthDaily: List<com.javiimiralles.openmoney.data.model.DailyExpenseTotal>,
        val prevMonthDaily: List<com.javiimiralles.openmoney.data.model.DailyExpenseTotal>,
        val flowEntries: List<com.javiimiralles.openmoney.data.model.TransactionFlowEntry>,
        val targetYm: YearMonth,
    )

    private data class CategoryPack(
        val curRows: List<com.javiimiralles.openmoney.data.model.CategoryTypeTotal>,
        val prevRows: List<com.javiimiralles.openmoney.data.model.CategoryTypeTotal>,
        val budgetsByCat: Map<Long, Double>,
        val catType: TransactionType,
    )

    private data class BaseAssembly(
        val period: StatsPeriod,
        val selectedMonth: YearMonth,
        val activeRange: StatsPeriodRange,
        val rates: Map<String, Double>,
        val net: NetSummary,
        val prevNet: NetSummary,
        val kpis: StatsKpis,
        val fixedVsVariable: FixedVsVariableSummary,
        val currencyAllocation: List<CurrencyAllocationItem>,
        val netWorthHistory: List<NetWorthPoint>,
        val monthlySeries: List<MonthlyDatum>,
        val cumulativePace: CumulativePaceSummary,
        val savingsRateSeries: List<MonthlySavingsRatePoint>,
        val weekdayDistribution: List<WeekdaySpendDatum>,
        val heatmap: MonthlyHeatmapData,
        val hasMissingRates: Boolean,
    )

    fun setTab(next: StatsTab) {
        tab.value = next
    }

    fun setPeriod(next: StatsPeriod) {
        selectedCategoryIndex.value = null
        period.value = next
    }

    fun previousMonth() {
        selectedCategoryIndex.value = null
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedCategoryIndex.value = null
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun setCustomRange(range: StatsPeriodRange) {
        selectedCategoryIndex.value = null
        customRange.value = range
    }

    fun setCategoryType(type: TransactionType) {
        selectedCategoryIndex.value = null
        categoryType.value = type
    }

    fun setSelectedCategoryIndex(index: Int?) {
        selectedCategoryIndex.value = index
    }

    companion object {
        fun factory(
            transactionsRepository: TransactionsRepository,
            accountsRepository: AccountsRepository,
            budgetsRepository: BudgetsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = StatsViewModel(
                transactionsRepository,
                accountsRepository,
                budgetsRepository,
                exchangeRatesRepository,
            ) as T
        }
    }
}
