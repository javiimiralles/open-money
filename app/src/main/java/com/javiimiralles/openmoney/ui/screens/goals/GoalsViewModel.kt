package com.javiimiralles.openmoney.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.SavingsGoalsRepository
import com.javiimiralles.openmoney.domain.GoalProgressItem
import com.javiimiralles.openmoney.domain.GoalsSummary
import com.javiimiralles.openmoney.domain.computeGoalProgress
import com.javiimiralles.openmoney.domain.computeGoalsSummary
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
import kotlin.math.max

enum class GoalsFilterTab(val label: String) {
    ACTIVE("Activas"),
    COMPLETED("Completadas"),
}

data class GoalsUiState(
    val tab: GoalsFilterTab = GoalsFilterTab.ACTIVE,
    val activeItems: List<GoalProgressItem> = emptyList(),
    val completedItems: List<GoalProgressItem> = emptyList(),
    val summary: GoalsSummary = GoalsSummary(0, 0, 0.0, 0.0, 0.0),
    val contributionError: String? = null,
    val updating: Boolean = false,
    val loading: Boolean = true,
)

class GoalsViewModel(
    private val savingsGoalsRepository: SavingsGoalsRepository,
    accountsRepository: AccountsRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    private val tab = MutableStateFlow(GoalsFilterTab.ACTIVE)
    private val contributionError = MutableStateFlow<String?>(null)
    private val updating = MutableStateFlow(false)

    private val coreFlow = combine(
        savingsGoalsRepository.observeAll(),
        accountsRepository.observeWithBalances(),
        exchangeRatesRepository.observeLatestRatesToEur(),
    ) { goals, accounts, rates ->
        val accountsById = toAccountListItems(accounts, rates).associateBy { it.id }
        val all = computeGoalProgress(goals, accountsById, todayIso())
        val active = all.filter { !it.goal.archived && !it.isCompleted }
        val completed = all.filter { it.isCompleted || it.goal.archived }
        Triple(active, completed, computeGoalsSummary(all))
    }

    val uiState: StateFlow<GoalsUiState> = combine(
        tab,
        coreFlow,
        contributionError,
        updating,
    ) { currentTab, (active, completed, summary), error, busy ->
        GoalsUiState(
            tab = currentTab,
            activeItems = active,
            completedItems = completed,
            summary = summary,
            contributionError = error,
            updating = busy,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalsUiState(),
    )

    fun setTab(next: GoalsFilterTab) {
        tab.value = next
    }

    fun clearError() {
        contributionError.value = null
    }

    fun adjustGoalAmount(item: GoalProgressItem, rawAmount: String, isDeposit: Boolean, onDone: () -> Unit) {
        val delta = parseAmount(rawAmount)
        if (rawAmount.isBlank() || delta == null || delta <= 0.0) {
            contributionError.value = "Introduce un importe mayor que 0."
            return
        }
        contributionError.value = null
        val nextAmount = if (isDeposit) {
            item.goal.currentAmount + delta
        } else {
            max(0.0, item.goal.currentAmount - delta)
        }
        viewModelScope.launch {
            updating.value = true
            try {
                withContext(Dispatchers.IO) {
                    savingsGoalsRepository.updateCurrentAmount(item.goal.id, nextAmount)
                }
                onDone()
            } finally {
                updating.value = false
            }
        }
    }

    companion object {
        fun factory(
            savingsGoalsRepository: SavingsGoalsRepository,
            accountsRepository: AccountsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GoalsViewModel(savingsGoalsRepository, accountsRepository, exchangeRatesRepository) as T
        }
    }
}
