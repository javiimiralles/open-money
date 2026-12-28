package com.javiimiralles.openmoney.ui.screens.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.domain.parseAmount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val COMMON_CURRENCIES = listOf("USD", "GBP", "CHF", "JPY", "SEK", "MXN", "COP", "ARS")

data class ExchangeRateItem(
    val currency: String,
    val rateToEur: Double?,
    val fetchedAt: String?,
    val usedByAccount: Boolean,
)

data class ExchangeRatesUiState(
    val items: List<ExchangeRateItem> = emptyList(),
    val availableToAdd: List<String> = emptyList(),
    val error: String? = null,
    val saving: Boolean = false,
    val loading: Boolean = true,
)

class ExchangeRatesViewModel(
    accountsRepository: AccountsRepository,
    private val exchangeRatesRepository: ExchangeRatesRepository,
) : ViewModel() {
    private val error = MutableStateFlow<String?>(null)
    private val saving = MutableStateFlow(false)

    val uiState: StateFlow<ExchangeRatesUiState> = combine(
        accountsRepository.observeWithBalances(),
        exchangeRatesRepository.observeLatestRatesDetailed(),
        error,
        saving,
    ) { accounts, details, err, busy ->
        val usedCurrencies = accounts.map { it.currency }.filter { it != "EUR" }.toSet()
        val detailMap = details.associateBy { it.currency }
        val allDisplayed = (usedCurrencies + detailMap.keys).sorted()
        val items = allDisplayed.map { code ->
            val detail = detailMap[code]
            ExchangeRateItem(
                currency = code,
                rateToEur = detail?.rateToEur,
                fetchedAt = detail?.fetchedAt,
                usedByAccount = code in usedCurrencies,
            )
        }
        val available = COMMON_CURRENCIES.filter { it !in allDisplayed }
        ExchangeRatesUiState(
            items = items,
            availableToAdd = available,
            error = err,
            saving = busy,
            loading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExchangeRatesUiState(),
    )

    fun clearError() {
        error.value = null
    }

    fun saveRate(currency: String, rawRate: String, onDone: () -> Unit) {
        val rate = parseAmount(rawRate)
        if (rawRate.isBlank() || rate == null || rate <= 0.0) {
            error.value = "Introduce una tasa de cambio mayor que 0."
            return
        }
        error.value = null
        viewModelScope.launch {
            saving.value = true
            try {
                withContext(Dispatchers.IO) {
                    exchangeRatesRepository.insertRate(currency, rate, isManual = true)
                }
                onDone()
            } finally {
                saving.value = false
            }
        }
    }

    companion object {
        fun factory(
            accountsRepository: AccountsRepository,
            exchangeRatesRepository: ExchangeRatesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ExchangeRatesViewModel(accountsRepository, exchangeRatesRepository) as T
        }
    }
}
