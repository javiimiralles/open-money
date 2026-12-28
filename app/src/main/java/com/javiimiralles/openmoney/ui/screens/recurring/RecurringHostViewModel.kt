package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.domain.RecurringEngine
import com.javiimiralles.openmoney.domain.RecurringLastBatch
import com.javiimiralles.openmoney.domain.todayIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class RecurringHostViewModel(
    private val recurringEngine: RecurringEngine,
) : ViewModel() {
    private val _notice = MutableStateFlow<RecurringLastBatch?>(null)
    val notice: StateFlow<RecurringLastBatch?> = _notice.asStateFlow()

    private val mutex = Mutex()

    init {
        viewModelScope.launch {
            refreshNotice()
            runNow()
        }
    }

    fun runNow() {
        viewModelScope.launch {
            if (!mutex.tryLock()) return@launch
            try {
                val result = withContext(Dispatchers.IO) {
                    runCatching { recurringEngine.processRecurringOnOpen(todayIso()) }.getOrNull()
                }
                if (result != null) {
                    refreshNotice()
                }
            } finally {
                mutex.unlock()
            }
        }
    }

    fun dismiss() {
        viewModelScope.launch {
            mutex.withLock {
                withContext(Dispatchers.IO) {
                    recurringEngine.clearLastRecurringBatch()
                }
                _notice.value = null
            }
        }
    }

    fun undo() {
        viewModelScope.launch {
            mutex.withLock {
                withContext(Dispatchers.IO) {
                    recurringEngine.undoLastRecurringBatch()
                }
                _notice.value = null
            }
        }
    }

    private suspend fun refreshNotice() {
        val active = withContext(Dispatchers.IO) {
            runCatching { recurringEngine.loadActiveRecurringBatch() }.getOrNull()
        }
        _notice.value = active
    }

    companion object {
        fun factory(recurringEngine: RecurringEngine): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    RecurringHostViewModel(recurringEngine) as T
            }
    }
}
