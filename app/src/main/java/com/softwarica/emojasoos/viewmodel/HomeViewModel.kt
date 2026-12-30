package com.softwarica.emojasoos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.repository.HardcodedPuzzleRepository
import com.softwarica.emojasoos.repository.PuzzleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryOption(
    val category: Category,
    val puzzleCount: Int
)

data class HomeUiState(
    val options: List<CategoryOption> = emptyList()
)

class HomeViewModel(
    private val repository: PuzzleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val allPuzzles = repository.getPuzzles()
            val counts = allPuzzles.groupingBy { it.category }.eachCount()
            val options = Category.entries.map { category ->
                CategoryOption(
                    category = category,
                    puzzleCount = counts[category] ?: 0
                )
            }
            _uiState.value = HomeUiState(options = options)
        }
    }

    companion object {
        fun provideFactory(
            repository: PuzzleRepository = HardcodedPuzzleRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    return HomeViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
