package com.softwarica.emojasoos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.GameState
import com.softwarica.emojasoos.repository.HardcodedPuzzleRepository
import com.softwarica.emojasoos.repository.PuzzleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: PuzzleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameState())
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    init {
        loadPuzzles()
    }

    fun loadPuzzles(category: Category? = null) {
        viewModelScope.launch {
            val puzzles = repository.getPuzzles(category)
            _uiState.value = GameState(
                puzzles = puzzles,
                currentIndex = 0,
                guessInput = "",
                triesRemaining = GameState.MAX_TRIES
            )
        }
    }

    fun onGuessChanged(input: String) {
        _uiState.update { state ->
            state.copy(guessInput = input)
        }
    }

    fun nextPuzzle() {
        _uiState.update { state ->
            // Guard against advancing past the final puzzle or on an empty list.
            if (!state.hasNextPuzzle) {
                return@update state
            }
            state.copy(
                currentIndex = state.currentIndex + 1,
                guessInput = "",
                triesRemaining = GameState.MAX_TRIES
            )
        }
    }

    companion object {
        // Explicit factory avoids pulling in a DI framework in Sprint 1.
        fun provideFactory(
            repository: PuzzleRepository = HardcodedPuzzleRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                    return GameViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
