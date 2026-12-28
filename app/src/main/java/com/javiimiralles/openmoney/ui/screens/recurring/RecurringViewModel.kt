package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RecurringUiState(
    val items: List<RecurringRuleWithDetails> = emptyList(),
    val loading: Boolean = true,
)

class RecurringViewModel(
    private val recurringRulesRepository: RecurringRulesRepository,
) : ViewModel() {
    val uiState: StateFlow<RecurringUiState> = recurringRulesRepository.observeAll()
        .map { items -> RecurringUiState(items = items, loading = false) }
        .stateIn(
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
        fun factory(recurringRulesRepository: RecurringRulesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    RecurringViewModel(recurringRulesRepository) as T
            }
    }
}
