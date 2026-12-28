package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountWithBalance
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.CurrencyAccountRef
import com.javiimiralles.openmoney.domain.TransferFormState
import com.javiimiralles.openmoney.domain.applyTransferAmount
import com.javiimiralles.openmoney.domain.applyTransferDestinationAmount
import com.javiimiralles.openmoney.domain.applyTransferFxRate
import com.javiimiralles.openmoney.domain.dayOfIso
import com.javiimiralles.openmoney.domain.destinationAmountFromRate
import com.javiimiralles.openmoney.domain.formatNumberForField
import com.javiimiralles.openmoney.domain.formatRate
import com.javiimiralles.openmoney.domain.nextOccurrence
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.domain.todayIso
import com.javiimiralles.openmoney.domain.transferDefaults
import com.javiimiralles.openmoney.ui.components.SelectOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RecurringFormValues(
    val type: RecurringRuleType = RecurringRuleType.EXPENSE,
    val amount: String = "",
    val accountId: Long? = null,
    val categoryId: Long = 0L,
    val destinationAccountId: Long? = null,
    val frequency: RecurrenceFrequency? = null,
    val intervalDays: String = "",
    val nextExecution: String? = todayIso(),
    val active: Boolean = true,
    val notes: String = "",
    val fxRate: String = "",
    val destinationAmount: String = "",
)

data class RecurringFormErrors(
    val amount: String? = null,
    val accountId: String? = null,
    val destinationAccountId: String? = null,
    val frequency: String? = null,
    val intervalDays: String? = null,
    val nextExecution: String? = null,
    val fxRate: String? = null,
    val destinationAmount: String? = null,
)

data class RecurringFormUiState(
    val values: RecurringFormValues = RecurringFormValues(),
    val errors: RecurringFormErrors = RecurringFormErrors(),
    val accountOptions: List<SelectOption<Long>> = emptyList(),
    val categoryOptions: List<SelectOption<Long>> = emptyList(),
    val isEditing: Boolean = false,
    val isCrossCurrency: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
    val toggling: Boolean = false,
)

class RecurringFormViewModel(
    private val ruleId: Long?,
    private val prefillFromTransactionId: Long?,
    private val accountsRepository: AccountsRepository,
    private val categoriesRepository: CategoriesRepository,
    private val exchangeRatesRepository: ExchangeRatesRepository,
    private val recurringRulesRepository: RecurringRulesRepository,
    private val transactionsRepository: TransactionsRepository,
) : ViewModel() {
    private var accounts: List<AccountWithBalance> = emptyList()
    private var categories: List<Category> = emptyList()
    private var rates: Map<String, Double> = emptyMap()

    private val _uiState = MutableStateFlow(
        RecurringFormUiState(isEditing = ruleId != null, loading = true),
    )
    val uiState: StateFlow<RecurringFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val accs = accountsRepository.listWithBalances()
                val cats = categoriesRepository.getAll()
                val latestRates = exchangeRatesRepository.getLatestRatesToEur()
                val rule = ruleId?.let { recurringRulesRepository.getById(it) }
                val prefillTx = if (ruleId == null) {
                    prefillFromTransactionId?.let { transactionsRepository.getById(it) }
                } else {
                    null
                }
                Triple(accs, cats, latestRates) to (rule to prefillTx)
            }
            accounts = loaded.first.first
            categories = loaded.first.second
            rates = loaded.first.third
            val rule = loaded.second.first
            val prefillTx = loaded.second.second

            val values = when {
                rule != null -> RecurringFormValues(
                    type = rule.type,
                    amount = formatNumberForField(rule.amount),
                    accountId = rule.accountId,
                    categoryId = rule.categoryId ?: 0L,
                    destinationAccountId = rule.destinationAccountId,
                    frequency = rule.frequency,
                    intervalDays = rule.intervalDays?.toString().orEmpty(),
                    nextExecution = rule.nextExecution,
                    active = rule.active,
                    notes = rule.notes.orEmpty(),
                    fxRate = rule.fxRate?.let(::formatRate).orEmpty(),
                    destinationAmount = if (rule.fxRate != null && rule.destinationAccountId != null) {
                        formatNumberForField(destinationAmountFromRate(rule.amount, rule.fxRate))
                    } else {
                        ""
                    },
                )
                prefillTx != null && prefillTx.type != TransactionType.INVESTMENT -> {
                    val mappedType = when (prefillTx.type) {
                        TransactionType.INCOME -> RecurringRuleType.INCOME
                        TransactionType.TRANSFER -> RecurringRuleType.TRANSFER
                        else -> RecurringRuleType.EXPENSE
                    }
                    RecurringFormValues(
                        type = mappedType,
                        amount = formatNumberForField(prefillTx.amount),
                        accountId = prefillTx.accountId,
                        categoryId = if (mappedType == RecurringRuleType.TRANSFER) 0L else prefillTx.categoryId ?: 0L,
                        destinationAccountId = prefillTx.destinationAccountId,
                        frequency = RecurrenceFrequency.MONTHLY,
                        nextExecution = nextOccurrence(
                            prefillTx.date,
                            RecurrenceFrequency.MONTHLY,
                            null,
                            dayOfIso(prefillTx.date),
                        ),
                        active = true,
                        notes = prefillTx.notes.orEmpty(),
                        fxRate = prefillTx.fxRate?.let(::formatRate).orEmpty(),
                        destinationAmount = prefillTx.destinationAmount?.let(::formatNumberForField).orEmpty(),
                    )
                }
                else -> _uiState.value.values
            }
            publish(values, loading = false)
        }
    }

    private fun accountRefs() = accounts.map { CurrencyAccountRef(it.id, it.currency) }

    private fun publish(values: RecurringFormValues, errors: RecurringFormErrors = _uiState.value.errors, loading: Boolean = false) {
        val origin = accounts.find { it.id == values.accountId }
        val destination = accounts.find { it.id == values.destinationAccountId }
        val isCrossCurrency = values.type == RecurringRuleType.TRANSFER &&
            origin != null && destination != null && origin.currency != destination.currency
        val accountOptions = accounts.map { SelectOption("${it.name} · ${it.currency}", it.id) }
        val categoryOptions = categories
            .filter { it.kind.dbValue == values.type.dbValue }
            .map { SelectOption(it.name, it.id, it.icon) }

        _uiState.update {
            it.copy(
                values = values,
                errors = errors,
                accountOptions = accountOptions,
                categoryOptions = categoryOptions,
                isCrossCurrency = isCrossCurrency,
                loading = loading,
            )
        }
    }

    private fun RecurringFormValues.toTransferState() = TransferFormState(
        amount = amount,
        accountId = accountId,
        destinationAccountId = destinationAccountId,
        destinationAmount = destinationAmount,
        fxRate = fxRate,
    )

    private fun RecurringFormValues.applyTransfer(state: TransferFormState) = copy(
        amount = state.amount,
        accountId = state.accountId,
        destinationAccountId = state.destinationAccountId,
        destinationAmount = state.destinationAmount,
        fxRate = state.fxRate,
    )

    fun setType(type: RecurringRuleType) {
        val next = _uiState.value.values.copy(type = type, categoryId = 0L)
        val updated = if (type == RecurringRuleType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setAmount(amount: String) {
        val current = _uiState.value.values
        val updated = if (current.type == RecurringRuleType.TRANSFER) {
            current.applyTransfer(applyTransferAmount(current.toTransferState(), amount, accountRefs(), rates))
        } else {
            current.copy(amount = amount)
        }
        publish(updated)
    }

    fun setAccountId(accountId: Long) {
        val next = _uiState.value.values.copy(accountId = accountId)
        val updated = if (next.type == RecurringRuleType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setDestinationAccountId(destinationAccountId: Long) {
        val next = _uiState.value.values.copy(destinationAccountId = destinationAccountId)
        val updated = if (next.type == RecurringRuleType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setCategoryId(categoryId: Long) = publish(_uiState.value.values.copy(categoryId = categoryId))
    fun setFrequency(frequency: RecurrenceFrequency) = publish(_uiState.value.values.copy(frequency = frequency))
    fun setIntervalDays(value: String) = publish(_uiState.value.values.copy(intervalDays = value))
    fun setNextExecution(iso: String?) = publish(_uiState.value.values.copy(nextExecution = iso))
    fun setActive(active: Boolean) = publish(_uiState.value.values.copy(active = active))
    fun setNotes(notes: String) = publish(_uiState.value.values.copy(notes = notes))

    fun setFxRate(fxRate: String) {
        val current = _uiState.value.values
        val updated = if (current.type == RecurringRuleType.TRANSFER) {
            current.applyTransfer(applyTransferFxRate(current.toTransferState(), fxRate))
        } else {
            current.copy(fxRate = fxRate)
        }
        publish(updated)
    }

    fun setDestinationAmount(destinationAmount: String) {
        val current = _uiState.value.values
        val updated = if (current.type == RecurringRuleType.TRANSFER) {
            current.applyTransfer(applyTransferDestinationAmount(current.toTransferState(), destinationAmount))
        } else {
            current.copy(destinationAmount = destinationAmount)
        }
        publish(updated)
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val values = state.values
        val parsedAmount = parseAmount(values.amount)
        val parsedInterval = values.intervalDays.trim().toLongOrNull()

        val errors = RecurringFormErrors(
            amount = when {
                values.amount.isBlank() || parsedAmount == null -> "Introduce un importe válido."
                parsedAmount <= 0.0 -> "El importe debe ser mayor que 0."
                else -> null
            },
            accountId = if (values.accountId == null) "Selecciona una cuenta." else null,
            frequency = if (values.frequency == null) "Selecciona una frecuencia." else null,
            intervalDays = if (values.frequency == RecurrenceFrequency.EVERY_N_DAYS && (parsedInterval == null || parsedInterval < 1L)) {
                "Introduce un número de días válido (≥ 1)."
            } else {
                null
            },
            nextExecution = if (values.nextExecution.isNullOrBlank()) "Selecciona la próxima ejecución." else null,
            destinationAccountId = if (values.type == RecurringRuleType.TRANSFER) {
                when {
                    values.destinationAccountId == null -> "Selecciona la cuenta de destino."
                    values.destinationAccountId == values.accountId -> "El destino debe ser distinto del origen."
                    else -> null
                }
            } else {
                null
            },
            fxRate = if (values.type == RecurringRuleType.TRANSFER && state.isCrossCurrency) {
                val r = parseAmount(values.fxRate)
                if (values.fxRate.isBlank() || r == null || r <= 0.0) "Introduce una tasa de cambio válida." else null
            } else {
                null
            },
            destinationAmount = if (values.type == RecurringRuleType.TRANSFER && state.isCrossCurrency) {
                val d = parseAmount(values.destinationAmount)
                if (values.destinationAmount.isBlank() || d == null || d <= 0.0) "Introduce un importe de destino válido." else null
            } else {
                null
            },
        )
        _uiState.update { it.copy(errors = errors) }
        if (errors.amount != null || errors.accountId != null || errors.frequency != null ||
            errors.intervalDays != null || errors.nextExecution != null ||
            errors.destinationAccountId != null || errors.fxRate != null || errors.destinationAmount != null
        ) {
            return
        }

        val accountId = values.accountId ?: return
        val frequency = values.frequency ?: return
        val nextExecution = values.nextExecution ?: return
        val amount = parsedAmount ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            try {
                withContext(Dispatchers.IO) {
                    val account = accountsRepository.getById(accountId) ?: return@withContext
                    val fxRate = if (values.type == RecurringRuleType.TRANSFER && state.isCrossCurrency) {
                        parseAmount(values.fxRate)
                    } else {
                        null
                    }
                    val input = RecurringRuleInput(
                        type = values.type,
                        amount = amount,
                        currency = account.currency,
                        accountId = accountId,
                        destinationAccountId = if (values.type == RecurringRuleType.TRANSFER) values.destinationAccountId else null,
                        categoryId = if (values.type == RecurringRuleType.TRANSFER || values.categoryId == 0L) null else values.categoryId,
                        notes = values.notes.trim().ifEmpty { null },
                        frequency = frequency,
                        intervalDays = if (frequency == RecurrenceFrequency.EVERY_N_DAYS) parsedInterval else null,
                        nextExecution = nextExecution,
                        active = values.active,
                        fxRate = fxRate,
                    )
                    if (ruleId == null) {
                        recurringRulesRepository.insert(input)
                    } else {
                        recurringRulesRepository.update(ruleId, input)
                    }
                }
                onSaved()
            } finally {
                _uiState.update { it.copy(saving = false) }
            }
        }
    }

    fun toggleActive() {
        if (ruleId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(toggling = true) }
            try {
                val next = !_uiState.value.values.active
                withContext(Dispatchers.IO) { recurringRulesRepository.setActive(ruleId, next) }
                publish(_uiState.value.values.copy(active = next))
            } finally {
                _uiState.update { it.copy(toggling = false) }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        if (ruleId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true) }
            try {
                withContext(Dispatchers.IO) { recurringRulesRepository.delete(ruleId) }
                onDeleted()
            } finally {
                _uiState.update { it.copy(deleting = false) }
            }
        }
    }

    companion object {
        fun factory(
            ruleId: Long?,
            prefillFromTransactionId: Long?,
            accountsRepository: AccountsRepository,
            categoriesRepository: CategoriesRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
            recurringRulesRepository: RecurringRulesRepository,
            transactionsRepository: TransactionsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RecurringFormViewModel(
                    ruleId,
                    prefillFromTransactionId,
                    accountsRepository,
                    categoriesRepository,
                    exchangeRatesRepository,
                    recurringRulesRepository,
                    transactionsRepository,
                ) as T
        }
    }
}
