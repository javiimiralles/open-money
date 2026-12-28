package com.javiimiralles.openmoney.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.toAccountListItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

const val DASHBOARD_RECENT_LIMIT = 15L

data class DashboardUiState(
    val accounts: List<AccountListItem> = emptyList(),
    val netWorthEur: Double = 0.0,
    val hasMissingRates: Boolean = false,
    val recentTransactions: List<TransactionWithDetails> = emptyList(),
    val balancesHidden: Boolean = false,
    val loading: Boolean = true,
)

class DashboardViewModel(
    accountsRepository: AccountsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
    transactionsRepository: TransactionsRepository,
) : ViewModel() {
    private val balancesHidden = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        accountsRepository.observeWithBalances(),
        exchangeRatesRepository.observeLatestRatesToEur(),
        transactionsRepository.observeRecent(DASHBOARD_RECENT_LIMIT),
        balancesHidden,
    ) { accounts, rates, recent, hidden ->
        val items = toAccountListItems(accounts, rates)
        DashboardUiState(
            accounts = items,
            netWorthEur = items.sumOf { it.eurEquivalent },
            hasMissingRates = items.any { it.rateMissing },
            recentTransactions = recent,
            balancesHidden = hidden,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    fun toggleBalancesHidden() {
        balancesHidden.value = !balancesHidden.value
    }

    companion object {
        fun factory(
            accountsRepository: AccountsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
            transactionsRepository: TransactionsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DashboardViewModel(accountsRepository, exchangeRatesRepository, transactionsRepository) as T
        }
    }
}
