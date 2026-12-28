package com.javiimiralles.openmoney.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.CategoryInput
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.ui.screens.account.DeleteCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CategoryFormUiState(
    val name: String = "",
    val kind: CategoryKind = CategoryKind.EXPENSE,
    val icon: String? = null,
    val nameError: String? = null,
    val isEditing: Boolean = false,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
)

class CategoryFormViewModel(
    private val categoryId: Long?,
    private val categoriesRepository: CategoriesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CategoryFormUiState(isEditing = categoryId != null, loading = categoryId != null),
    )
    val uiState: StateFlow<CategoryFormUiState> = _uiState.asStateFlow()

    init {
        if (categoryId != null) {
            viewModelScope.launch {
                val category = withContext(Dispatchers.IO) { categoriesRepository.getById(categoryId) }
                if (category != null) {
                    _uiState.update {
                        it.copy(
                            name = category.name,
                            kind = category.kind,
                            icon = category.icon,
                            loading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(loading = false) }
                }
            }
        }
    }

    fun setName(name: String) = _uiState.update { it.copy(name = name) }
    fun setKind(kind: CategoryKind) = _uiState.update { it.copy(kind = kind) }
    fun setIcon(icon: String?) = _uiState.update { it.copy(icon = icon) }

    fun save(onSaved: () -> Unit) {
        val current = _uiState.value
        val trimmedName = current.name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(nameError = "El nombre es obligatorio.") }
            return
        }
        viewModelScope.launch {
            val duplicate = withContext(Dispatchers.IO) {
                categoriesRepository.nameExists(trimmedName, current.kind, excludeId = categoryId)
            }
            if (duplicate) {
                _uiState.update { it.copy(nameError = "Ya existe una categoría con ese nombre para este tipo.") }
                return@launch
            }
            _uiState.update { it.copy(nameError = null, saving = true) }
            try {
                val input = CategoryInput(name = trimmedName, kind = current.kind, icon = current.icon)
                withContext(Dispatchers.IO) {
                    if (categoryId == null) {
                        categoriesRepository.insert(input)
                    } else {
                        categoriesRepository.update(categoryId, input)
                    }
                }
                onSaved()
            } finally {
                _uiState.update { it.copy(saving = false) }
            }
        }
    }

    fun checkDelete(onResult: (DeleteCheckResult) -> Unit) {
        if (categoryId == null) {
            onResult(DeleteCheckResult.Confirm(0L))
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val activeRules = categoriesRepository.countActiveRecurringRules(categoryId)
                if (activeRules > 0L) {
                    DeleteCheckResult.Blocked(activeRules)
                } else {
                    DeleteCheckResult.Confirm(categoriesRepository.countTransactions(categoryId))
                }
            }
            onResult(result)
        }
    }

    fun performDelete(onDeleted: () -> Unit) {
        if (categoryId == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true) }
            try {
                withContext(Dispatchers.IO) { categoriesRepository.delete(categoryId) }
                onDeleted()
            } finally {
                _uiState.update { it.copy(deleting = false) }
            }
        }
    }

    companion object {
        fun factory(categoryId: Long?, categoriesRepository: CategoriesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CategoryFormViewModel(categoryId, categoriesRepository) as T
            }
    }
}
