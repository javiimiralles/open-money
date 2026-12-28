package com.javiimiralles.openmoney.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.SavingsGoalInput
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.SavingsGoalsRepository
import com.javiimiralles.openmoney.domain.formatNumberForField
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.ACCOUNT_COLORS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GoalFormValues(
    val name: String = "",
    val targetAmount: String = "",
    val currentAmount: String = "",
    val linkedAccountId: Long = 0L,
    val targetDate: String? = null,
    val icon: String = "piggy-bank",
    val color: String? = ACCOUNT_COLORS.first(),
    val notes: String = "",
    val archived: Boolean = false,
)

data class GoalFormErrors(
    val name: String? = null,
    val targetAmount: String? = null,
    val currentAmount: String? = null,
)

data class GoalFormUiState(
    val values: GoalFormValues = GoalFormValues(),
    val errors: GoalFormErrors = GoalFormErrors(),
    val accountOptions: List<SelectOption<Long>> = listOf(SelectOption("Sin vincular (manual)", 0L)),
    val isEditing: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
)

class GoalFormViewModel(
    private val goalId: Long?,
    private val savingsGoalsRepository: SavingsGoalsRepository,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        GoalFormUiState(isEditing = goalId != null, loading = true),
    )
    val uiState: StateFlow<GoalFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (accounts, existing) = withContext(Dispatchers.IO) {
                accountsRepository.listWithBalances() to goalId?.let { savingsGoalsRepository.getById(it) }
            }
            val options = listOf(SelectOption("Sin vincular (manual)", 0L)) +
                accounts.map { SelectOption("${it.name} · ${it.currency}", it.id) }
            val values = if (existing != null) {
                GoalFormValues(
                    name = existing.name,
                    targetAmount = formatNumberForField(existing.targetAmount),
                    currentAmount = formatNumberForField(existing.currentAmount),
                    linkedAccountId = existing.linkedAccountId ?: 0L,
                    targetDate = existing.targetDate,
                    icon = existing.icon ?: "piggy-bank",
                    color = existing.color,
                    notes = existing.notes.orEmpty(),
                    archived = existing.archived,
                )
            } else {
                GoalFormValues()
            }
            _uiState.update { it.copy(values = values, accountOptions = options, loading = false) }
        }
    }

    fun setName(value: String) = _uiState.update { it.copy(values = it.values.copy(name = value)) }
    fun setTargetAmount(value: String) = _uiState.update { it.copy(values = it.values.copy(targetAmount = value)) }
    fun setCurrentAmount(value: String) = _uiState.update { it.copy(values = it.values.copy(currentAmount = value)) }
    fun setLinkedAccountId(id: Long) = _uiState.update { it.copy(values = it.values.copy(linkedAccountId = id)) }
    fun setTargetDate(iso: String?) = _uiState.update { it.copy(values = it.values.copy(targetDate = iso)) }
    fun setIcon(icon: String) = _uiState.update { it.copy(values = it.values.copy(icon = icon)) }
    fun setColor(color: String?) = _uiState.update { it.copy(values = it.values.copy(color = color)) }
    fun setNotes(value: String) = _uiState.update { it.copy(values = it.values.copy(notes = value)) }

    fun save(onSaved: () -> Unit) {
        val values = _uiState.value.values
        val target = parseAmount(values.targetAmount)
        val current = if (values.linkedAccountId == 0L) parseAmount(values.currentAmount) ?: 0.0 else 0.0
        val errors = GoalFormErrors(
            name = if (values.name.isBlank()) "El nombre es obligatorio." else null,
            targetAmount = when {
                values.targetAmount.isBlank() || target == null || target <= 0.0 ->
                    "Introduce un objetivo mayor que 0."
                else -> null
            },
            currentAmount = if (values.linkedAccountId == 0L && values.currentAmount.isNotBlank() &&
                (parseAmount(values.currentAmount) == null || current < 0.0)
            ) {
                "Introduce un importe válido."
            } else {
                null
            },
        )
        _uiState.update { it.copy(errors = errors) }
        if (errors.name != null || errors.targetAmount != null || errors.currentAmount != null) return

        val input = SavingsGoalInput(
            name = values.name.trim(),
            targetAmount = target ?: return,
            currentAmount = current,
            linkedAccountId = if (values.linkedAccountId == 0L) null else values.linkedAccountId,
            targetDate = values.targetDate,
            icon = values.icon,
            color = values.color,
            notes = values.notes.trim().ifEmpty { null },
            archived = values.archived,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            try {
                withContext(Dispatchers.IO) {
                    if (goalId == null) {
                        savingsGoalsRepository.insert(input)
                    } else {
                        savingsGoalsRepository.update(goalId, input)
                    }
                }
                onSaved()
            } finally {
                _uiState.update { it.copy(saving = false) }
            }
        }
    }

    fun toggleArchived(onDone: () -> Unit) {
        if (goalId == null) return
        val next = !_uiState.value.values.archived
        viewModelScope.launch {
            withContext(Dispatchers.IO) { savingsGoalsRepository.setArchived(goalId, next) }
            _uiState.update { it.copy(values = it.values.copy(archived = next)) }
            onDone()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        if (goalId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true) }
            try {
                withContext(Dispatchers.IO) { savingsGoalsRepository.delete(goalId) }
                onDeleted()
            } finally {
                _uiState.update { it.copy(deleting = false) }
            }
        }
    }

    companion object {
        fun factory(
            goalId: Long?,
            savingsGoalsRepository: SavingsGoalsRepository,
            accountsRepository: AccountsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GoalFormViewModel(goalId, savingsGoalsRepository, accountsRepository) as T
        }
    }
}
