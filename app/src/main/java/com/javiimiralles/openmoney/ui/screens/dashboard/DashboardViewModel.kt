package com.javiimiralles.openmoney.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.BudgetsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.data.repository.SavingsGoalsRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.BudgetMonthSummary
import com.javiimiralles.openmoney.domain.BudgetProgressItem
import com.javiimiralles.openmoney.domain.GoalProgressItem
import com.javiimiralles.openmoney.domain.NetSummary
import com.javiimiralles.openmoney.domain.UpcomingRecurringItem
import com.javiimiralles.openmoney.domain.computeBudgetMonthSummary
import com.javiimiralles.openmoney.domain.computeBudgetProgress
import com.javiimiralles.openmoney.domain.computeGoalProgress
import com.javiimiralles.openmoney.domain.computeUpcomingRecurring
import com.javiimiralles.openmoney.domain.sumNetTotalsEur
import com.javiimiralles.openmoney.domain.toAccountListItems
import com.javiimiralles.openmoney.domain.todayIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

const val DASHBOARD_RECENT_LIMIT = 15L

data class DashboardUiState(
    val accounts: List<AccountListItem> = emptyList(),
    val netWorthEur: Double = 0.0,
    val hasMissingRates: Boolean = false,
    val currentMonthNet: NetSummary = NetSummary(),
    val budgetSummary: BudgetMonthSummary? = null,
    val topBudgets: List<BudgetProgressItem> = emptyList(),
    val activeGoals: List<GoalProgressItem> = emptyList(),
    val upcomingRecurring: List<UpcomingRecurringItem> = emptyList(),
    val recentTransactions: List<TransactionWithDetails> = emptyList(),
    val balancesHidden: Boolean = false,
    val loading: Boolean = true,
)

class DashboardViewModel(
    accountsRepository: AccountsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
    transactionsRepository: TransactionsRepository,
    budgetsRepository: BudgetsRepository,
    savingsGoalsRepository: SavingsGoalsRepository,
    recurringRulesRepository: RecurringRulesRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val today = todayIso()
    private val currentYm = YearMonth.from(LocalDate.parse(today))
    private val monthStart = currentYm.atDay(1).toString()
    private val monthEnd = currentYm.atEndOfMonth().toString()

    private val coreFlow = combine(
        accountsRepository.observeWithBalances(),
        exchangeRatesRepository.observeLatestRatesToEur(),
        transactionsRepository.observeRecent(DASHBOARD_RECENT_LIMIT),
        transactionsRepository.observeTotalsByTypeAndCurrency(monthStart, monthEnd),
        settingsRepository.observeBalancesHidden(),
    ) { accounts, rates, recent, monthTotals, hidden ->
        val items = toAccountListItems(accounts, rates)
        CoreSnapshot(
            accounts = items,
            rates = rates,
            recent = recent,
            monthNet = sumNetTotalsEur(monthTotals, rates),
            hidden = hidden,
        )
    }

    private val planningFlow = combine(
        budgetsRepository.observeAll(),
        transactionsRepository.observeTotalsByCategoryAndType(TransactionType.EXPENSE, monthStart, monthEnd),
        savingsGoalsRepository.observeAll(),
        recurringRulesRepository.observeAll(),
    ) { budgets, monthExpenses, goals, rules ->
        PlanningSnapshot(budgets, monthExpenses, goals, rules)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        coreFlow,
        planningFlow,
    ) { core, planning ->
        val budgetItems = computeBudgetProgress(planning.budgets, planning.monthExpenses, core.rates)
        val budgetSummary = if (budgetItems.isNotEmpty()) {
            computeBudgetMonthSummary(budgetItems, currentYm, today)
        } else {
            null
        }
        val accountsById = core.accounts.associateBy { it.id }
        val activeGoals = computeGoalProgress(planning.goals, accountsById, today)
            .filter { !it.goal.archived && !it.isCompleted }
        val upcoming = computeUpcomingRecurring(planning.rules, core.rates, today, horizonDays = 30)

        DashboardUiState(
            accounts = core.accounts,
            netWorthEur = core.accounts.sumOf { it.eurEquivalent },
            hasMissingRates = core.accounts.any { it.rateMissing },
            currentMonthNet = core.monthNet,
            budgetSummary = budgetSummary,
            topBudgets = budgetItems.take(3),
            activeGoals = activeGoals.take(2),
            upcomingRecurring = upcoming,
            recentTransactions = core.recent,
            balancesHidden = core.hidden,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    private data class CoreSnapshot(
        val accounts: List<AccountListItem>,
        val rates: Map<String, Double>,
        val recent: List<TransactionWithDetails>,
        val monthNet: NetSummary,
        val hidden: Boolean,
    )

    private data class PlanningSnapshot(
        val budgets: List<com.javiimiralles.openmoney.data.model.BudgetWithCategory>,
        val monthExpenses: List<com.javiimiralles.openmoney.data.model.CategoryTypeTotal>,
        val goals: List<com.javiimiralles.openmoney.data.model.SavingsGoalWithAccount>,
        val rules: List<com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails>,
    )

    fun toggleBalancesHidden() {
        val next = !uiState.value.balancesHidden
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                settingsRepository.setBalancesHidden(next)
            }
        }
    }

    companion object {
        fun factory(
            accountsRepository: AccountsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
            transactionsRepository: TransactionsRepository,
            budgetsRepository: BudgetsRepository,
            savingsGoalsRepository: SavingsGoalsRepository,
            recurringRulesRepository: RecurringRulesRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(
                accountsRepository,
                exchangeRatesRepository,
                transactionsRepository,
                budgetsRepository,
                savingsGoalsRepository,
                recurringRulesRepository,
                settingsRepository,
            ) as T
        }
    }
}
