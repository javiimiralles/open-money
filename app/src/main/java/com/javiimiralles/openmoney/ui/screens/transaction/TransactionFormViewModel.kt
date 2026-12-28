package com.javiimiralles.openmoney.ui.screens.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.AccountWithBalance
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.CurrencyAccountRef
import com.javiimiralles.openmoney.domain.TransferFormState
import com.javiimiralles.openmoney.domain.applyTransferAmount
import com.javiimiralles.openmoney.domain.applyTransferDestinationAmount
import com.javiimiralles.openmoney.domain.applyTransferFxRate
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatNumberForField
import com.javiimiralles.openmoney.domain.formatRate
import com.javiimiralles.openmoney.domain.hasExpressionOperator
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.domain.resolveAmountInput
import com.javiimiralles.openmoney.domain.toAccountListItems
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

data class TransactionFormValues(
    val type: TransactionType = TransactionType.EXPENSE,
    val date: String = todayIso(),
    val amount: String = "",
    val accountId: Long? = null,
    val categoryId: Long = 0L,
    val notes: String = "",
    val destinationAccountId: Long? = null,
    val destinationAmount: String = "",
    val fxRate: String = "",
)

data class TransactionFormErrors(
    val amount: String? = null,
    val accountId: String? = null,
    val destinationAccountId: String? = null,
    val destinationAmount: String? = null,
    val fxRate: String? = null,
)

data class TransactionFormUiState(
    val values: TransactionFormValues = TransactionFormValues(),
    val errors: TransactionFormErrors = TransactionFormErrors(),
    val accountCards: List<AccountListItem> = emptyList(),
    val categoryOptions: List<SelectOption<Long>> = emptyList(),
    val expressionPreview: String? = null,
    val isEditing: Boolean = false,
    val editingTransactionId: Long? = null,
    val isCrossCurrency: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
)

class TransactionFormViewModel(
    private val transactionId: Long?,
    initialType: TransactionType,
    private val initialAccountId: Long?,
    private val duplicateFromId: Long?,
    private val accountsRepository: AccountsRepository,
    private val categoriesRepository: CategoriesRepository,
    private val exchangeRatesRepository: ExchangeRatesRepository,
    private val transactionsRepository: TransactionsRepository,
) : ViewModel() {
    private var accounts: List<AccountWithBalance> = emptyList()
    private var categories: List<Category> = emptyList()
    private var rates: Map<String, Double> = emptyMap()

    private val _uiState = MutableStateFlow(
        TransactionFormUiState(
            values = TransactionFormValues(type = if (transactionId == null) initialType else TransactionType.EXPENSE),
            isEditing = transactionId != null,
            editingTransactionId = transactionId,
            loading = true,
        ),
    )
    val uiState: StateFlow<TransactionFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val accs = accountsRepository.listWithBalances()
                val cats = categoriesRepository.getAll()
                val latestRates = exchangeRatesRepository.getLatestRatesToEur()
                val sourceId = transactionId ?: duplicateFromId
                val tx = sourceId?.let { transactionsRepository.getById(it) }
                Triple(accs, cats, latestRates) to tx
            }
            accounts = loaded.first.first
            categories = loaded.first.second
            rates = loaded.first.third
            val tx = loaded.second

            val values = when {
                tx != null && transactionId != null -> TransactionFormValues(
                    type = tx.type,
                    date = tx.date,
                    amount = formatNumberForField(tx.amount),
                    accountId = tx.accountId,
                    categoryId = tx.categoryId ?: 0L,
                    notes = tx.notes.orEmpty(),
                    destinationAccountId = tx.destinationAccountId,
                    destinationAmount = tx.destinationAmount?.let(::formatNumberForField).orEmpty(),
                    fxRate = tx.fxRate?.let(::formatRate).orEmpty(),
                )
                tx != null && duplicateFromId != null -> TransactionFormValues(
                    type = tx.type,
                    date = todayIso(),
                    amount = formatNumberForField(tx.amount),
                    accountId = tx.accountId,
                    categoryId = tx.categoryId ?: 0L,
                    notes = tx.notes.orEmpty(),
                    destinationAccountId = tx.destinationAccountId,
                    destinationAmount = tx.destinationAmount?.let(::formatNumberForField).orEmpty(),
                    fxRate = tx.fxRate?.let(::formatRate).orEmpty(),
                )
                else -> {
                    val chosenAccountId = initialAccountId?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull { it.isPrimary }?.id
                    _uiState.value.values.copy(accountId = chosenAccountId)
                }
            }
            publish(values, loading = false)
        }
    }

    private fun accountRefs(): List<CurrencyAccountRef> =
        accounts.map { CurrencyAccountRef(it.id, it.currency) }

    private fun publish(values: TransactionFormValues, errors: TransactionFormErrors = _uiState.value.errors, loading: Boolean = false) {
        val origin = accounts.find { it.id == values.accountId }
        val destination = accounts.find { it.id == values.destinationAccountId }
        val isCrossCurrency = values.type == TransactionType.TRANSFER &&
            origin != null && destination != null && origin.currency != destination.currency
        val categoryOptions = categories
            .filter { it.kind.dbValue == values.type.dbValue }
            .map { SelectOption(it.name, it.id, it.icon) }
        val currency = origin?.currency ?: "EUR"
        val expressionPreview = if (hasExpressionOperator(values.amount)) {
            resolveAmountInput(values.amount)?.let { "= ${formatMoney(it, currency)}" }
        } else {
            null
        }

        _uiState.update {
            it.copy(
                values = values,
                errors = errors,
                accountCards = toAccountListItems(accounts, rates),
                categoryOptions = categoryOptions,
                expressionPreview = expressionPreview,
                isCrossCurrency = isCrossCurrency,
                loading = loading,
            )
        }
    }

    private fun TransactionFormValues.toTransferState() = TransferFormState(
        amount = amount,
        accountId = accountId,
        destinationAccountId = destinationAccountId,
        destinationAmount = destinationAmount,
        fxRate = fxRate,
    )

    private fun TransactionFormValues.applyTransfer(state: TransferFormState) = copy(
        amount = state.amount,
        accountId = state.accountId,
        destinationAccountId = state.destinationAccountId,
        destinationAmount = state.destinationAmount,
        fxRate = state.fxRate,
    )

    fun setType(type: TransactionType) {
        val next = _uiState.value.values.copy(type = type, categoryId = 0L)
        val updated = if (type == TransactionType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setDate(date: String) = publish(_uiState.value.values.copy(date = date))

    fun setAmount(amount: String) {
        val current = _uiState.value.values
        val updated = if (current.type == TransactionType.TRANSFER) {
            if (hasExpressionOperator(amount)) {
                current.copy(amount = amount)
            } else {
                current.applyTransfer(applyTransferAmount(current.toTransferState(), amount, accountRefs(), rates))
            }
        } else {
            current.copy(amount = amount)
        }
        publish(updated)
    }

    fun appendOperator(op: String) {
        val current = _uiState.value.values.amount
        if (op == "=") {
            val evaluated = resolveAmountInput(current) ?: return
            setAmount(formatNumberForField(evaluated))
            return
        }
        setAmount(current + op)
    }

    fun setAccountId(accountId: Long) {
        val next = _uiState.value.values.copy(accountId = accountId)
        val updated = if (next.type == TransactionType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setCategoryId(categoryId: Long) = publish(_uiState.value.values.copy(categoryId = categoryId))
    fun setNotes(notes: String) = publish(_uiState.value.values.copy(notes = notes))

    fun setDestinationAccountId(destinationAccountId: Long) {
        val next = _uiState.value.values.copy(destinationAccountId = destinationAccountId)
        val updated = if (next.type == TransactionType.TRANSFER) {
            val defaults = transferDefaults(next.toTransferState(), accountRefs(), rates)
            next.copy(destinationAmount = defaults.destinationAmount, fxRate = defaults.fxRate)
        } else {
            next
        }
        publish(updated)
    }

    fun setFxRate(fxRate: String) {
        val current = _uiState.value.values
        val updated = if (current.type == TransactionType.TRANSFER) {
            current.applyTransfer(applyTransferFxRate(current.toTransferState(), fxRate))
        } else {
            current.copy(fxRate = fxRate)
        }
        publish(updated)
    }

    fun setDestinationAmount(destinationAmount: String) {
        val current = _uiState.value.values
        val updated = if (current.type == TransactionType.TRANSFER) {
            current.applyTransfer(applyTransferDestinationAmount(current.toTransferState(), destinationAmount))
        } else {
            current.copy(destinationAmount = destinationAmount)
        }
        publish(updated)
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val values = state.values
        val parsedAmount = resolveAmountInput(values.amount)
        val errors = TransactionFormErrors(
            amount = when {
                values.amount.isBlank() || parsedAmount == null -> "Introduce un importe válido."
                parsedAmount <= 0.0 -> "El importe debe ser mayor que 0."
                else -> null
            },
            accountId = if (values.accountId == null) "Selecciona una cuenta." else null,
            destinationAccountId = if (values.type == TransactionType.TRANSFER) {
                when {
                    values.destinationAccountId == null -> "Selecciona la cuenta de destino."
                    values.destinationAccountId == values.accountId -> "El destino debe ser distinto del origen."
                    else -> null
                }
            } else {
                null
            },
            fxRate = if (values.type == TransactionType.TRANSFER && state.isCrossCurrency) {
                val r = parseAmount(values.fxRate)
                if (values.fxRate.isBlank() || r == null || r <= 0.0) "Introduce una tasa de cambio válida." else null
            } else {
                null
            },
            destinationAmount = if (values.type == TransactionType.TRANSFER && state.isCrossCurrency) {
                val d = parseAmount(values.destinationAmount)
                if (values.destinationAmount.isBlank() || d == null || d <= 0.0) "Introduce un importe de destino válido." else null
            } else {
                null
            },
        )
        _uiState.update { it.copy(errors = errors) }
        if (errors.amount != null || errors.accountId != null || errors.destinationAccountId != null ||
            errors.fxRate != null || errors.destinationAmount != null
        ) {
            return
        }

        val accountId = values.accountId ?: return
        val amount = parsedAmount ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            try {
                withContext(Dispatchers.IO) {
                    val account = accountsRepository.getById(accountId) ?: return@withContext
                    val notes = values.notes.trim().ifEmpty { null }
                    val input = if (values.type == TransactionType.TRANSFER) {
                        val destId = values.destinationAccountId ?: return@withContext
                        val destAmount = if (state.isCrossCurrency) {
                            parseAmount(values.destinationAmount) ?: 0.0
                        } else {
                            amount
                        }
                        val fxRate = if (state.isCrossCurrency && amount > 0.0) destAmount / amount else null
                        TransactionInput.Transfer(
                            date = values.date,
                            amount = amount,
                            currency = account.currency,
                            accountId = accountId,
                            destinationAccountId = destId,
                            destinationAmount = destAmount,
                            fxRate = fxRate,
                            notes = notes,
                        )
                    } else {
                        TransactionInput.Standard(
                            type = values.type,
                            date = values.date,
                            amount = amount,
                            currency = account.currency,
                            accountId = accountId,
                            categoryId = if (values.categoryId == 0L) null else values.categoryId,
                            notes = notes,
                        )
                    }
                    if (transactionId == null) {
                        transactionsRepository.insert(input)
                    } else {
                        transactionsRepository.update(transactionId, input)
                    }
                }
                onSaved()
            } finally {
                _uiState.update { it.copy(saving = false) }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        if (transactionId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true) }
            try {
                withContext(Dispatchers.IO) { transactionsRepository.delete(transactionId) }
                onDeleted()
            } finally {
                _uiState.update { it.copy(deleting = false) }
            }
        }
    }

    companion object {
        fun factory(
            transactionId: Long?,
            initialType: TransactionType,
            initialAccountId: Long?,
            duplicateFromId: Long?,
            accountsRepository: AccountsRepository,
            categoriesRepository: CategoriesRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
            transactionsRepository: TransactionsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TransactionFormViewModel(
                    transactionId,
                    initialType,
                    initialAccountId,
                    duplicateFromId,
                    accountsRepository,
                    categoriesRepository,
                    exchangeRatesRepository,
                    transactionsRepository,
                ) as T
        }
    }
}
