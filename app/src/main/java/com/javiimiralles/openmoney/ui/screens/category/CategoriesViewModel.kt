package com.javiimiralles.openmoney.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CategorySection(
    val title: String,
    val items: List<Category>,
)

data class CategoriesUiState(
    val sections: List<CategorySection> = emptyList(),
    val loading: Boolean = true,
)

class CategoriesViewModel(
    categoriesRepository: CategoriesRepository,
) : ViewModel() {
    val uiState: StateFlow<CategoriesUiState> = categoriesRepository.observeAll()
        .map { items ->
            CategoriesUiState(
                sections = listOf(
                    CategorySection("Gastos", items.filter { it.kind == CategoryKind.EXPENSE }),
                    CategorySection("Ingresos", items.filter { it.kind == CategoryKind.INCOME }),
                    CategorySection("Inversiones", items.filter { it.kind == CategoryKind.INVESTMENT }),
                ),
                loading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoriesUiState(),
        )

    companion object {
        fun factory(categoriesRepository: CategoriesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CategoriesViewModel(categoriesRepository) as T
            }
    }
}
