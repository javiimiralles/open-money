package com.javiimiralles.openmoney.ui.screens.transactions

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountWithBalance
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.TransactionDayGroup
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionSortOrder
import com.javiimiralles.openmoney.data.model.TransactionSummary
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.buildTransactionsCsv
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.groupByDay
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.platform.FileShareHelper
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.navigation.TransactionFilterPresetBus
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
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

const val TRANSACTIONS_PAGE_SIZE = 20L

data class TransactionFilterUiState(
    val type: TransactionType? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
    val minAmount: String = "",
    val maxAmount: String = "",
    val sortOrder: TransactionSortOrder = TransactionSortOrder.DATE_DESC,
    val search: String = "",
)

data class TransactionsUiState(
    val filters: TransactionFilterUiState = TransactionFilterUiState(),
    val activeCount: Int = 0,
    val activeLabels: List<String> = emptyList(),
    val accountOptions: List<SelectOption<Long>> = listOf(SelectOption("Todas las cuentas", 0L)),
    val categoryOptions: List<SelectOption<Long>> = listOf(SelectOption("Todas las categorías", 0L)),
    val groups: List<TransactionDayGroup> = emptyList(),
    val flatItems: List<TransactionWithDetails> = emptyList(),
    val summary: TransactionSummary = TransactionSummary(0, 0.0, null, false),
    val hasMore: Boolean = false,
    val exportingCsv: Boolean = false,
    val csvMessage: String? = null,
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
    private val presetBus: TransactionFilterPresetBus,
) : ViewModel() {
    private val filterState = MutableStateFlow(TransactionFilterUiState())
    private val loadedLimit = MutableStateFlow(TRANSACTIONS_PAGE_SIZE)
    private val exportingCsv = MutableStateFlow(false)
    private val csvMessage = MutableStateFlow<String?>(null)
    private val timestampFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

    init {
        viewModelScope.launch {
            presetBus.preset.collect { incoming ->
                if (incoming != null) {
                    presetBus.consume()
                    loadedLimit.value = TRANSACTIONS_PAGE_SIZE
                    filterState.value = TransactionFilterUiState(
                        type = incoming.type,
                        accountId = incoming.accountId,
                        categoryId = incoming.categoryId,
                        fromDate = incoming.fromDate,
                        toDate = incoming.toDate,
                        search = incoming.search.orEmpty(),
                    )
                }
            }
        }
    }

    private fun TransactionFilterUiState.toDomainFilters() = TransactionFilters(
        type = type,
        accountId = accountId,
        categoryId = categoryId,
        fromDate = fromDate,
        toDate = toDate,
        minAmount = minAmount.takeIf { it.isNotBlank() }?.let(::parseAmount),
        maxAmount = maxAmount.takeIf { it.isNotBlank() }?.let(::parseAmount),
        sortOrder = sortOrder,
        search = search.trim().ifEmpty { null },
    )

    private val queryFlow = filterState.combine(loadedLimit) { state, limit ->
        state.toDomainFilters() to limit
    }

    private val itemsAndSummaryFlow = queryFlow.flatMapLatest { (filters, limit) ->
        combine(
            transactionsRepository.observeFilteredPaged(filters, limit),
            transactionsRepository.observeSummaryFiltered(filters),
        ) { items, summary ->
            Triple(items, summary, items.size < summary.count)
        }
    }

    private val baseStateFlow = combine(
        filterState,
        accountsRepository.observeWithBalances(),
        categoriesRepository.observeAll(),
        itemsAndSummaryFlow,
    ) { state, accounts, categories, (items, summary, hasMore) ->
        val groups = if (state.sortOrder == TransactionSortOrder.DATE_DESC || state.sortOrder == TransactionSortOrder.DATE_ASC) {
            groupByDay(items)
        } else {
            emptyList()
        }
        buildUiState(state, accounts, categories, groups, items, summary, hasMore)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        baseStateFlow,
        exportingCsv,
        csvMessage,
    ) { base, busy, msg ->
        base.copy(exportingCsv = busy, csvMessage = msg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(),
    )

    fun setType(type: TransactionType?) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(type = type)
    }

    fun toggleType(type: TransactionType) {
        val current = filterState.value.type
        setType(if (current == type) null else type)
    }

    fun toggleMonthRange(yearMonth: YearMonth) {
        val from = yearMonth.atDay(1).toString()
        val to = yearMonth.atEndOfMonth().toString()
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        val current = filterState.value
        if (current.fromDate == from && current.toDate == to) {
            filterState.value = current.copy(fromDate = null, toDate = null)
        } else {
            filterState.value = current.copy(fromDate = from, toDate = to)
        }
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

    fun setMinAmount(value: String) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(minAmount = value)
    }

    fun setMaxAmount(value: String) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(maxAmount = value)
    }

    fun setSortOrder(order: TransactionSortOrder) {
        loadedLimit.value = TRANSACTIONS_PAGE_SIZE
        filterState.value = filterState.value.copy(sortOrder = order)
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

    fun dismissCsvMessage() {
        csvMessage.value = null
    }

    fun exportFilteredCsv(context: Context) {
        viewModelScope.launch {
            exportingCsv.value = true
            csvMessage.value = null
            try {
                val filters = filterState.value.toDomainFilters()
                val csv = withContext(Dispatchers.IO) {
                    buildTransactionsCsv(transactionsRepository.listFiltered(filters))
                }
                val filename = "open-money-filtered-${LocalDateTime.now().format(timestampFormatter)}.csv"
                FileShareHelper.shareTextFile(
                    context = context,
                    filename = filename,
                    contents = csv,
                    mimeType = "text/csv",
                    dialogTitle = "Exportar movimientos filtrados",
                )
                csvMessage.value = "CSV generado con ${uiState.value.summary.count} movimientos."
            } catch (_: Exception) {
                csvMessage.value = "No se pudo exportar el CSV."
            } finally {
                exportingCsv.value = false
            }
        }
    }

    private fun buildUiState(
        state: TransactionFilterUiState,
        accounts: List<AccountWithBalance>,
        categories: List<Category>,
        groups: List<TransactionDayGroup>,
        flatItems: List<TransactionWithDetails>,
        summary: TransactionSummary,
        hasMore: Boolean,
    ): TransactionsUiState {
        val trimmedSearch = state.search.trim()
        val hasMin = state.minAmount.isNotBlank() && parseAmount(state.minAmount) != null
        val hasMax = state.maxAmount.isNotBlank() && parseAmount(state.maxAmount) != null
        val hasCustomSort = state.sortOrder != TransactionSortOrder.DATE_DESC

        val activeCount =
            (if (state.type != null) 1 else 0) +
                (if (state.accountId != null) 1 else 0) +
                (if (state.categoryId != null) 1 else 0) +
                (if (state.fromDate != null) 1 else 0) +
                (if (state.toDate != null) 1 else 0) +
                (if (hasMin) 1 else 0) +
                (if (hasMax) 1 else 0) +
                (if (hasCustomSort) 1 else 0) +
                (if (trimmedSearch.isNotEmpty()) 1 else 0)

        val labels = buildList {
            state.type?.let { add(filterTypeLabel(it)) }
            state.accountId?.let { id -> accounts.find { it.id == id }?.let { add(it.name) } }
            state.categoryId?.let { id -> categories.find { it.id == id }?.let { add(it.name) } }
            state.fromDate?.let { add("Desde ${formatDateEs(it)}") }
            state.toDate?.let { add("Hasta ${formatDateEs(it)}") }
            if (hasMin) add("≥ ${state.minAmount}")
            if (hasMax) add("≤ ${state.maxAmount}")
            if (hasCustomSort) add(state.sortOrder.label)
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
            flatItems = flatItems,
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
            presetBus: TransactionFilterPresetBus,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = TransactionsViewModel(
                accountsRepository,
                categoriesRepository,
                transactionsRepository,
                presetBus,
            ) as T
        }
    }
}
