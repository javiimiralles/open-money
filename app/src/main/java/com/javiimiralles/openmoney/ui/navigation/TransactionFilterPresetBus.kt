package com.javiimiralles.openmoney.ui.navigation

import com.javiimiralles.openmoney.data.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TransactionFilterPreset(
    val type: TransactionType? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
    val search: String? = null,
)

class TransactionFilterPresetBus {
    private val _preset = MutableStateFlow<TransactionFilterPreset?>(null)
    val preset: StateFlow<TransactionFilterPreset?> = _preset.asStateFlow()

    fun emit(preset: TransactionFilterPreset) {
        _preset.value = preset
    }

    fun consume(): TransactionFilterPreset? {
        val current = _preset.value
        _preset.value = null
        return current
    }
}
