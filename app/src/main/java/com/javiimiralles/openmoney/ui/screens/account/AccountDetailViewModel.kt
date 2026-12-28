package com.javiimiralles.openmoney.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.AccountBalancePoint
import com.javiimiralles.openmoney.domain.buildAccountBalanceHistory
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.domain.toAccountListItems
import com.javiimiralles.openmoney.domain.todayIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

private const val ACCOUNT_RECENT_LIMIT = 15L
private const val ADJUSTMENT_NOTE = "Ajuste de saldo"

data class AccountMonthFlow(
    val inflows: Double = 0.0,
    val outflows: Double = 0.0,
) {
    val net: Double get() = inflows - outflows
}

data class AccountDetailUiState(
    val account: AccountListItem? = null,
    val monthFlow: AccountMonthFlow = AccountMonthFlow(),
    val balanceHistory: List<AccountBalancePoint> = emptyList(),
    val recentTransactions: List<TransactionWithDetails> = emptyList(),
    val balancesHidden: Boolean = false,
    val reconcileError: String? = null,
    val reconciling: Boolean = false,
    val accountMissing: Boolean = false,
    val loading: Boolean = true,
)

class AccountDetailViewModel(
    private val accountId: Long,
    private val accountsRepository: AccountsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
    private val transactionsRepository: TransactionsRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val today = todayIso()
    private val thirtyDaysAgo = LocalDate.parse(today).minusDays(29).toString()
    private val monthStart = YearMonth.from(LocalDate.parse(today)).atDay(1).toString()
    private val flowStart = minOf(thirtyDaysAgo, monthStart)

    private val reconcileError = MutableStateFlow<String?>(null)
    private val reconciling = MutableStateFlow(false)

    private val coreFlow = combine(
        accountsRepository.observeWithBalances(),
        exchangeRatesRepository.observeLatestRatesToEur(),
        transactionsRepository.observeFilteredPaged(
            TransactionFilters(accountId = accountId),
            limit = ACCOUNT_RECENT_LIMIT,
        ),
        transactionsRepository.observeFlowEntriesFromDate(flowStart),
        settingsRepository.observeBalancesHidden(),
    ) { accounts, rates, recent, flows, hidden ->
        val item = toAccountListItems(accounts, rates).firstOrNull { it.id == accountId }
        if (item == null) {
            CoreData(null, AccountMonthFlow(), emptyList(), recent, hidden, missing = true)
        } else {
            var inflows = 0.0
            var outflows = 0.0
            flows.forEach { entry ->
                if (entry.date < monthStart || entry.date > today) return@forEach
                when (entry.type) {
                    TransactionType.INCOME -> if (entry.accountId == accountId) inflows += entry.amount
                    TransactionType.EXPENSE, TransactionType.INVESTMENT -> if (entry.accountId == accountId) outflows += entry.amount
                    TransactionType.TRANSFER -> {
                        if (entry.accountId == accountId) outflows += entry.amount
                        if (entry.destinationAccountId == accountId) inflows += (entry.destinationAmount ?: entry.amount)
                    }
                }
            }
            val history = buildAccountBalanceHistory(
                accountId = accountId,
                currentBalance = item.balance,
                flowEntries = flows,
                fromDate = thirtyDaysAgo,
                todayIso = today,
            )
            CoreData(item, AccountMonthFlow(inflows, outflows), history, recent, hidden, missing = false)
        }
    }

    val uiState: StateFlow<AccountDetailUiState> = combine(
        coreFlow,
        reconcileError,
        reconciling,
    ) { core, error, busy ->
        AccountDetailUiState(
            account = core.account,
            monthFlow = core.monthFlow,
            balanceHistory = core.history,
            recentTransactions = core.recent,
            balancesHidden = core.hidden,
            reconcileError = error,
            reconciling = busy,
            accountMissing = core.missing,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountDetailUiState(),
    )

    private data class CoreData(
        val account: AccountListItem?,
        val monthFlow: AccountMonthFlow,
        val history: List<AccountBalancePoint>,
        val recent: List<TransactionWithDetails>,
        val hidden: Boolean,
        val missing: Boolean,
    )

    fun clearReconcileError() {
        reconcileError.value = null
    }

    fun reconcileBalance(rawRealBalance: String, onDone: () -> Unit) {
        val account = uiState.value.account ?: return
        val realBalance = parseAmount(rawRealBalance)
        if (rawRealBalance.isBlank() || realBalance == null) {
            reconcileError.value = "Introduce un saldo real válido."
            return
        }
        val delta = realBalance - account.balance
        if (abs(delta) < 0.005) {
            reconcileError.value = "El saldo real coincide con el saldo actual."
            return
        }
        reconcileError.value = null
        viewModelScope.launch {
            reconciling.value = true
            try {
                withContext(Dispatchers.IO) {
                    transactionsRepository.insert(
                        TransactionInput.Standard(
                            type = if (delta > 0.0) TransactionType.INCOME else TransactionType.EXPENSE,
                            date = todayIso(),
                            amount = abs(delta),
                            currency = account.currency,
                            accountId = account.id,
                            categoryId = null,
                            notes = ADJUSTMENT_NOTE,
                        ),
                    )
                }
                onDone()
            } finally {
                reconciling.value = false
            }
        }
    }

    companion object {
        fun factory(
            accountId: Long,
            accountsRepository: AccountsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
            transactionsRepository: TransactionsRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AccountDetailViewModel(
                accountId,
                accountsRepository,
                exchangeRatesRepository,
                transactionsRepository,
                settingsRepository,
            ) as T
        }
    }
}
