package com.javiimiralles.openmoney.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountWithBalance
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.TransactionDayGroup
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionSummary
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.groupByDay
import com.javiimiralles.openmoney.ui.components.SelectOption
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

const val TRANSACTIONS_PAGE_SIZE = 20L

data class TransactionFilterUiState(
    val type: TransactionType? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
    val search: String = "",
)

data class TransactionsUiState(
    val filters: TransactionFilterUiState = TransactionFilterUiState(),
    val activeCount: Int = 0,
    val activeLabels: List<String> = emptyList(),
    val accountOptions: List<SelectOption<Long>> = listOf(SelectOption("Todas las cuentas", 0L)),
    val categoryOptions: List<SelectOption<Long>> = listOf(SelectOption("Todas las categorías", 0L)),
    val groups: List<TransactionDayGroup> = emptyList(),
    val summary: TransactionSummary = TransactionSummary(0, 0.0, null, false),
    val hasMore: Boolean = false,
    val loading: Boolean = true,
)

private fun filterTypeLabel(type: TransactionType): String = when (type) {
    TransactionType.EXPENSE -> "Gasto"
    TransactionType.INCOME -> "Ingreso"
    TransactionType.INVESTMENT -> "Inversión"
    TransactionType.TRANSFER -> "Transferencia"
}

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(
    accountsRepository: AccountsRepository,
    categoriesRepository: CategoriesRepository,
    private val transactionsRepository: TransactionsRepository,
) : ViewModel() {
    private val filterState = MutableStateFlow(TransactionFilterUiState())
    private val loadedLimit = MutableStateFlow(TRANSACTIONS_PAGE_SIZE)

    private val queryFlow = filterState.combine(loadedLimit) { state, limit ->
        TransactionFilters(
            type = state.type,
            accountId = state.accountId,
            categoryId = state.categoryId,
            fromDate = state.fromDate,
            toDate = state.toDate,
            search = state.search.trim().ifEmpty { null },
        ) to limit
    }

    private val itemsAndSummaryFlow = queryFlow.flatMapLatest { (filters, limit) ->
        combine(
            transactionsRepository.observeFilteredPaged(filters, limit),
            transactionsRepository.observeSummaryFiltered(filters),
        ) { items, summary ->
            Triple(items, summary, items.size < summary.count)
        }
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        filterState,
        accountsRepository.observeWithBalances(),
        categoriesRepository.observeAll(),
        itemsAndSummaryFlow,
    ) { state, accounts, categories, (items, summary, hasMore) ->
        buildUiState(state, accounts, categories, groupByDay(items), summary, hasMore)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(),
    )

    fun setType(type: TransactionType?) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(type = type)
    }

    fun setAccountId(id: Long) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(accountId = if (id == 0L) null else id)
    }

    fun setCategoryId(id: Long) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(categoryId = if (id == 0L) null else id)
    }

    fun setFromDate(iso: String?) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(fromDate = iso)
    }

    fun setToDate(iso: String?) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(toDate = iso)
    }

    fun setSearch(search: String) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(search = search)
    }

    fun resetFilters() {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = TransactionFilterUiState()
    }

    fun loadMore() {
        val current = uiState.value
        if (current.loading || !current.hasMore) return
        loadedLimit.value += TRANSACTIONS_PAGE_SIZE
    }

    private fun buildUiState(
        state: TransactionFilterUiState,
        accounts: List<AccountWithBalance>,
        categories: List<Category>,
        groups: List<TransactionDayGroup>,
        summary: TransactionSummary,
        hasMore: Boolean,
    ): TransactionsUiState {
        val trimmedSearch = state.search.trim()
        val activeCount =
            (if (state.type != null) 1 else 0) +
                (if (state.accountId != null) 1 else 0) +
                (if (state.categoryId != null) 1 else 0) +
                (if (state.fromDate != null) 1 else 0) +
                (if (state.toDate != null) 1 else 0) +
                (if (trimmedSearch.isNotEmpty()) 1 else 0)

        val labels = buildList {
            state.type?.let { add(filterTypeLabel(it)) }
            state.accountId?.let { id -> accounts.find { it.id == id }?.let { add(it.name) } }
            state.categoryId?.let { id -> categories.find { it.id == id }?.let { add(it.name) } }
            state.fromDate?.let { add("Desde ${formatDateEs(it)}") }
            state.toDate?.let { add("Hasta ${formatDateEs(it)}") }
            if (trimmedSearch.isNotEmpty()) add("«$trimmedSearch»")
        }

        val accountOptions = listOf(SelectOption("Todas las cuentas", 0L)) +
            accounts.map { SelectOption("${it.name} · ${formatMoney(it.balance, it.currency)}", it.id) }
        val categoryOptions = listOf(SelectOption("Todas las categorías", 0L)) +
            categories.map { SelectOption(it.name, it.id, it.icon) }

        return TransactionsUiState(
            filters = state,
            activeCount = activeCount,
            activeLabels = labels,
            accountOptions = accountOptions,
            categoryOptions = categoryOptions,
            groups = groups,
            summary = summary,
            hasMore = hasMore,
            loading = false,
        )
    }

    companion object {
        fun factory(
            accountsRepository: AccountsRepository,
            categoriesRepository: CategoriesRepository,
            transactionsRepository: TransactionsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TransactionsViewModel(accountsRepository, categoriesRepository, transactionsRepository) as T
        }
    }
}
