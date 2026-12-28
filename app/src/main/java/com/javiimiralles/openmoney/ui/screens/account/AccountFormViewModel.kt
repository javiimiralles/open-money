package com.javiimiralles.openmoney.ui.screens.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.domain.formatNumberForField
import com.javiimiralles.openmoney.domain.parseAmount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AccountFormValues(
    val name: String = "",
    val identifier: String = "",
    val currency: String = "EUR",
    val initialBalance: String = "",
    val color: String? = null,
    val isPrimary: Boolean = false,
)

data class AccountFormErrors(
    val name: String? = null,
    val initialBalance: String? = null,
)

sealed interface DeleteCheckResult {
    data class Blocked(val recurringRules: Long) : DeleteCheckResult
    data class Confirm(val transactions: Long) : DeleteCheckResult
}

data class AccountFormUiState(
    val values: AccountFormValues = AccountFormValues(),
    val errors: AccountFormErrors = AccountFormErrors(),
    val isEditing: Boolean = false,
    val currencyLocked: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
)

class AccountFormViewModel(
    private val accountId: Long?,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AccountFormUiState(isEditing = accountId != null, loading = accountId != null),
    )
    val uiState: StateFlow<AccountFormUiState> = _uiState.asStateFlow()

    init {
        if (accountId != null) {
            viewModelScope.launch {
                val (account, locked) = withContext(Dispatchers.IO) {
                    val acc = accountsRepository.getById(accountId)
                    val txCount = accountsRepository.countTransactions(accountId)
                    val ruleCount = accountsRepository.countActiveRecurringRules(accountId)
                    acc to (txCount + ruleCount > 0L)
                }
                if (account != null) {
                    _uiState.update {
                        it.copy(
                            values = AccountFormValues(
                                name = account.name,
                                identifier = account.identifier.orEmpty(),
                                currency = account.currency,
                                initialBalance = formatNumberForField(account.initialBalance),
                                color = account.color,
                                isPrimary = account.isPrimary,
                            ),
                            currencyLocked = locked,
                            loading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(loading = false) }
                }
            }
        }
    }

    fun setName(name: String) = _uiState.update { it.copy(values = it.values.copy(name = name)) }
    fun setIdentifier(value: String) = _uiState.update { it.copy(values = it.values.copy(identifier = value)) }
    fun setCurrency(currency: String) = _uiState.update {
        if (it.currencyLocked) it else it.copy(values = it.values.copy(currency = currency))
    }
    fun setInitialBalance(value: String) = _uiState.update { it.copy(values = it.values.copy(initialBalance = value)) }
    fun setColor(color: String?) = _uiState.update { it.copy(values = it.values.copy(color = color)) }
    fun setIsPrimary(isPrimary: Boolean) = _uiState.update { it.copy(values = it.values.copy(isPrimary = isPrimary)) }

    fun save(onSaved: () -> Unit) {
        val values = _uiState.value.values
        val parsedAmount = parseAmount(values.initialBalance)
        val errors = AccountFormErrors(
            name = if (values.name.isBlank()) "El nombre es obligatorio." else null,
            initialBalance = when {
                values.initialBalance.isNotBlank() && parsedAmount == null -> "Introduce un importe válido."
                parsedAmount != null && parsedAmount < 0.0 -> "El importe inicial no puede ser negativo."
                else -> null
            },
        )
        _uiState.update { it.copy(errors = errors) }
        if (errors.name != null || errors.initialBalance != null) return

        val input = AccountInput(
            name = values.name.trim(),
            identifier = values.identifier.trim().ifEmpty { null },
            currency = values.currency,
            initialBalance = parsedAmount ?: 0.0,
            color = values.color,
            isPrimary = values.isPrimary,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            try {
                withContext(Dispatchers.IO) {
                    if (accountId == null) {
                        accountsRepository.insert(input)
                    } else {
                        accountsRepository.update(accountId, input)
                    }
                }
                onSaved()
            } finally {
                _uiState.update { it.copy(saving = false) }
            }
        }
    }

    fun checkDelete(onResult: (DeleteCheckResult) -> Unit) {
        if (accountId == null) {
            onResult(DeleteCheckResult.Confirm(0L))
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val activeRules = accountsRepository.countActiveRecurringRules(accountId)
                if (activeRules > 0L) {
                    DeleteCheckResult.Blocked(activeRules)
                } else {
                    DeleteCheckResult.Confirm(accountsRepository.countTransactions(accountId))
                }
            }
            onResult(result)
        }
    }

    fun performDelete(onDeleted: () -> Unit) {
        if (accountId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true) }
            try {
                withContext(Dispatchers.IO) { accountsRepository.delete(accountId) }
                onDeleted()
            } finally {
                _uiState.update { it.copy(deleting = false) }
            }
        }
    }

    companion object {
        fun factory(accountId: Long?, accountsRepository: AccountsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AccountFormViewModel(accountId, accountsRepository) as T
            }
    }
}
