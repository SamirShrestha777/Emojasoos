package com.softwarica.emojasoos.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.softwarica.emojasoos.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ResultUiState(
    val category: Category,
    val score: Int,
    val maxScore: Int,
    val solvedCount: Int,
    val totalPuzzles: Int
)

class ResultViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Reading route args from SavedStateHandle survives rotation and process recreation.
    private val categoryName: String = savedStateHandle[ARG_CATEGORY] ?: Category.MOVIES.name
    private val category: Category = Category.entries.firstOrNull { it.name == categoryName }
        ?: Category.MOVIES

    private val _uiState = MutableStateFlow(
        ResultUiState(
            category = category,
            score = savedStateHandle[ARG_SCORE] ?: 0,
            maxScore = savedStateHandle[ARG_MAX_SCORE] ?: 0,
            solvedCount = savedStateHandle[ARG_SOLVED] ?: 0,
            totalPuzzles = savedStateHandle[ARG_TOTAL] ?: 0
        )
    )
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    companion object {
        const val ARG_CATEGORY = "category"
        const val ARG_SCORE = "score"
        const val ARG_MAX_SCORE = "maxScore"
        const val ARG_SOLVED = "solved"
        const val ARG_TOTAL = "total"
    }
}
