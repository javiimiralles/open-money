package com.javiimiralles.openmoney.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.CategorySegment
import com.javiimiralles.openmoney.domain.MonthlyDatum
import com.javiimiralles.openmoney.domain.NetSummary
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.domain.buildCategoryBreakdown
import com.javiimiralles.openmoney.domain.buildMonthlySeries
import com.javiimiralles.openmoney.domain.detectMissingRates
import com.javiimiralles.openmoney.domain.getMonthKeys
import com.javiimiralles.openmoney.domain.getStatsPeriodRange
import com.javiimiralles.openmoney.domain.resolveStatsRange
import com.javiimiralles.openmoney.domain.sumNetTotalsEur
import com.javiimiralles.openmoney.domain.todayIso
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class PeriodSelection(
    val period: StatsPeriod,
    val customRange: StatsPeriodRange,
)

data class StatsUiState(
    val netSelection: PeriodSelection,
    val monthlySelection: PeriodSelection,
    val categorySelection: PeriodSelection,
    val net: NetSummary = NetSummary(),
    val monthlySeries: List<MonthlyDatum> = emptyList(),
    val breakdown: List<CategorySegment> = emptyList(),
    val hasMissingRates: Boolean = false,
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    transactionsRepository: TransactionsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    private val defaultCustom = getStatsPeriodRange(StatsPeriod.MONTH, todayIso())
    private val netSelection = MutableStateFlow(PeriodSelection(StatsPeriod.MONTH, defaultCustom))
    private val monthlySelection = MutableStateFlow(PeriodSelection(StatsPeriod.SIX_MONTHS, defaultCustom))
    private val categorySelection = MutableStateFlow(PeriodSelection(StatsPeriod.MONTH, defaultCustom))

    private val netRowsFlow = netSelection.flatMapLatest { selection ->
        val range = resolveStatsRange(selection.period, selection.customRange, todayIso())
        transactionsRepository.observeTotalsByTypeAndCurrency(range.fromDate, range.toDate)
    }

    private val monthlyRowsFlow = monthlySelection.flatMapLatest { selection ->
        val today = todayIso()
        val range = resolveStatsRange(selection.period, selection.customRange, today)
        combine(
            transactionsRepository.observeMonthlyTotalsByTypeAndCurrency(range.fromDate, range.toDate),
        ) { (rows) ->
            rows to getMonthKeys(range.fromDate, range.toDate, today.substring(0, 7))
        }
    }

    private val categoryRowsFlow = categorySelection.flatMapLatest { selection ->
        val range = resolveStatsRange(selection.period, selection.customRange, todayIso())
        transactionsRepository.observeExpenseTotalsByCategory(range.fromDate, range.toDate)
    }

    private val dataFlow = combine(
        exchangeRatesRepository.observeLatestRatesToEur(),
        netRowsFlow,
        monthlyRowsFlow,
        categoryRowsFlow,
    ) { rates, netRows, (monthlyRows, monthKeys), categoryRows ->
        val allCurrencies = buildList {
            netRows.forEach { add(it.currency) }
            monthlyRows.forEach { add(it.currency) }
            categoryRows.forEach { add(it.currency) }
        }
        StatsData(
            net = sumNetTotalsEur(netRows, rates),
            monthlySeries = buildMonthlySeries(monthlyRows, rates, monthKeys),
            breakdown = buildCategoryBreakdown(categoryRows, rates),
            hasMissingRates = detectMissingRates(allCurrencies, rates),
        )
    }

    val uiState: StateFlow<StatsUiState> = combine(
        netSelection,
        monthlySelection,
        categorySelection,
        dataFlow,
    ) { netSel, monthlySel, categorySel, data ->
        StatsUiState(
            netSelection = netSel,
            monthlySelection = monthlySel,
            categorySelection = categorySel,
            net = data.net,
            monthlySeries = data.monthlySeries,
            breakdown = data.breakdown,
            hasMissingRates = data.hasMissingRates,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(
            netSelection = netSelection.value,
            monthlySelection = monthlySelection.value,
            categorySelection = categorySelection.value,
        ),
    )

    private data class StatsData(
        val net: NetSummary,
        val monthlySeries: List<MonthlyDatum>,
        val breakdown: List<CategorySegment>,
        val hasMissingRates: Boolean,
    )

    fun setNetPeriod(period: StatsPeriod) {
        netSelection.value = netSelection.value.copy(period = period)
    }

    fun setNetCustomRange(range: StatsPeriodRange) {
        netSelection.value = netSelection.value.copy(customRange = range)
    }

    fun setMonthlyPeriod(period: StatsPeriod) {
        monthlySelection.value = monthlySelection.value.copy(period = period)
    }

    fun setMonthlyCustomRange(range: StatsPeriodRange) {
        monthlySelection.value = monthlySelection.value.copy(customRange = range)
    }

    fun setCategoryPeriod(period: StatsPeriod) {
        categorySelection.value = categorySelection.value.copy(period = period)
    }

    fun setCategoryCustomRange(range: StatsPeriodRange) {
        categorySelection.value = categorySelection.value.copy(customRange = range)
    }

    companion object {
        fun factory(
            transactionsRepository: TransactionsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                StatsViewModel(transactionsRepository, exchangeRatesRepository) as T
        }
    }
}
