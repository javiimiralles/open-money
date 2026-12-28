package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.domain.RecurringMonthlySummary
import com.javiimiralles.openmoney.domain.computeRecurringMonthlySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RecurringUiState(
    val items: List<RecurringRuleWithDetails> = emptyList(),
    val monthlySummary: RecurringMonthlySummary = RecurringMonthlySummary(0.0, 0.0, 0.0, 0, false),
    val loading: Boolean = true,
)

class RecurringViewModel(
    private val recurringRulesRepository: RecurringRulesRepository,
    exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    val uiState: StateFlow<RecurringUiState> = combine(
        recurringRulesRepository.observeAll(),
        exchangeRatesRepository.observeLatestRatesToEur(),
    ) { items, rates ->
        RecurringUiState(
            items = items,
            monthlySummary = computeRecurringMonthlySummary(items, rates),
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecurringUiState(),
    )

    fun toggleActive(id: Long, currentlyActive: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                recurringRulesRepository.setActive(id, !currentlyActive)
            }
        }
    }

    companion object {
        fun factory(
            recurringRulesRepository: RecurringRulesRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RecurringViewModel(recurringRulesRepository, exchangeRatesRepository) as T
        }
    }
}
