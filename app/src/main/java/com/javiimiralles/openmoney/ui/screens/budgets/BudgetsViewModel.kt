package com.javiimiralles.openmoney.ui.screens.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.BudgetInput
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.BudgetsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.BudgetMonthSummary
import com.javiimiralles.openmoney.domain.BudgetProgressItem
import com.javiimiralles.openmoney.domain.computeBudgetMonthSummary
import com.javiimiralles.openmoney.domain.computeBudgetProgress
import com.javiimiralles.openmoney.domain.convertToEur
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.domain.todayIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

data class BudgetsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val items: List<BudgetProgressItem> = emptyList(),
    val summary: BudgetMonthSummary = BudgetMonthSummary(0.0, 0.0, 0.0, 0.0, 0, 0, 0, null),
    val availableCategories: List<Category> = emptyList(),
    val avg3MonthsByCategory: Map<Long, Double> = emptyMap(),
    val formError: String? = null,
    val saving: Boolean = false,
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModel(
    private val budgetsRepository: BudgetsRepository,
    categoriesRepository: CategoriesRepository,
    transactionsRepository: TransactionsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    private val today = todayIso()
    private val selectedMonth = MutableStateFlow(YearMonth.from(LocalDate.parse(today)))
    private val formError = MutableStateFlow<String?>(null)
    private val saving = MutableStateFlow(false)

    private val currentMonthExpenses = selectedMonth.flatMapLatest { ym ->
        transactionsRepository.observeTotalsByCategoryAndType(
            type = TransactionType.EXPENSE,
            fromDate = ym.atDay(1).toString(),
            toDate = ym.atEndOfMonth().toString(),
        )
    }

    private val avgWindowEnd = YearMonth.from(LocalDate.parse(today)).minusMonths(1)
    private val avgWindowStart = avgWindowEnd.minusMonths(2)
    private val trailingExpensesFlow = transactionsRepository.observeTotalsByCategoryAndType(
        type = TransactionType.EXPENSE,
        fromDate = avgWindowStart.atDay(1).toString(),
        toDate = avgWindowEnd.atEndOfMonth().toString(),
    )

    private val dataFlow = combine(
        selectedMonth,
        budgetsRepository.observeAll(),
        categoriesRepository.observeAll(),
        exchangeRatesRepository.observeLatestRatesToEur(),
        currentMonthExpenses,
    ) { ym, budgets, categories, rates, monthExpenses ->
        val items = computeBudgetProgress(budgets, monthExpenses, rates)
        val summary = computeBudgetMonthSummary(items, ym, today)
        val budgetedIds = budgets.map { it.categoryId }.toSet()
        val available = categories.filter { it.kind == CategoryKind.EXPENSE && it.id !in budgetedIds }
        BudgetCore(ym, items, summary, available, rates)
    }

    val uiState: StateFlow<BudgetsUiState> = combine(
        dataFlow,
        trailingExpensesFlow,
        formError,
        saving,
    ) { core, trailingRows, error, busy ->
        val avgMap = mutableMapOf<Long, Double>()
        trailingRows.forEach { row ->
            val catId = row.categoryId ?: return@forEach
            val eur = convertToEur(row.total, row.currency, core.rates).amountEur
            avgMap[catId] = (avgMap[catId] ?: 0.0) + eur / 3.0
        }
        BudgetsUiState(
            selectedMonth = core.month,
            items = core.items,
            summary = core.summary,
            availableCategories = core.available,
            avg3MonthsByCategory = avgMap,
            formError = error,
            saving = busy,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetsUiState(selectedMonth = selectedMonth.value),
    )

    private data class BudgetCore(
        val month: YearMonth,
        val items: List<BudgetProgressItem>,
        val summary: BudgetMonthSummary,
        val available: List<Category>,
        val rates: Map<String, Double>,
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun clearError() {
        formError.value = null
    }

    fun addBudget(categoryId: Long?, rawLimit: String, threshold: Double, onDone: () -> Unit) {
        if (categoryId == null || categoryId <= 0L) {
            formError.value = "Selecciona una categoría."
            return
        }
        val limit = parseAmount(rawLimit)
        if (rawLimit.isBlank() || limit == null || limit <= 0.0) {
            formError.value = "Introduce un límite mensual mayor que 0."
            return
        }
        formError.value = null
        viewModelScope.launch {
            saving.value = true
            try {
                withContext(Dispatchers.IO) {
                    budgetsRepository.insert(BudgetInput(categoryId, limit, threshold))
                }
                onDone()
            } finally {
                saving.value = false
            }
        }
    }

    fun updateBudget(budgetId: Long, rawLimit: String, threshold: Double, onDone: () -> Unit) {
        val limit = parseAmount(rawLimit)
        if (rawLimit.isBlank() || limit == null || limit <= 0.0) {
            formError.value = "Introduce un límite mensual mayor que 0."
            return
        }
        formError.value = null
        viewModelScope.launch {
            saving.value = true
            try {
                withContext(Dispatchers.IO) {
                    budgetsRepository.update(budgetId, limit, threshold)
                }
                onDone()
            } finally {
                saving.value = false
            }
        }
    }

    fun deleteBudget(budgetId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            saving.value = true
            try {
                withContext(Dispatchers.IO) { budgetsRepository.delete(budgetId) }
                onDone()
            } finally {
                saving.value = false
            }
        }
    }

    companion object {
        fun factory(
            budgetsRepository: BudgetsRepository,
            categoriesRepository: CategoriesRepository,
            transactionsRepository: TransactionsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = BudgetsViewModel(
                budgetsRepository,
                categoriesRepository,
                transactionsRepository,
                exchangeRatesRepository,
            ) as T
        }
    }
}
