package com.softwarica.emojasoos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.GameState
import com.softwarica.emojasoos.model.PuzzleResult
import com.softwarica.emojasoos.model.PuzzleStatus
import com.softwarica.emojasoos.repository.FallbackPuzzleRepository
import com.softwarica.emojasoos.repository.PuzzleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: PuzzleRepository,
    private val initialCategory: Category? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameState(
            category = initialCategory,
            isLoading = true
        )
    )
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    init {
        // Loading here instead of from a Composable effect preserves state across rotation.
        loadPuzzles(initialCategory)
    }

    fun loadPuzzles(category: Category? = initialCategory) {
        _uiState.value = GameState(
            category = category,
            isLoading = true
        )
        viewModelScope.launch {
            val result = repository.loadPuzzles(category)
            _uiState.value = GameState(
                category = category,
                puzzles = result.puzzles,
                isLoading = false,
                errorMessage = result.errorMessage,
                usedFallback = result.usedFallback
            )
        }
    }

    fun onRetryClicked() {
        val current = _uiState.value
        if (current.isLoading) {
            return
        }
        if (current.isRoundInProgress) {
            _uiState.update { it.copy(showRetryConfirmDialog = true) }
        } else {
            retryAiPuzzles()
        }
    }

    fun dismissRetryDialog() {
        _uiState.update { it.copy(showRetryConfirmDialog = false) }
    }

    fun confirmRetry() {
        _uiState.update { it.copy(showRetryConfirmDialog = false) }
        retryAiPuzzles()
    }

    fun retryAiPuzzles() {
        loadPuzzles(initialCategory)
    }

    fun onGuessChanged(input: String) {
        _uiState.update { state ->
            if (!state.isPuzzleActive) {
                return@update state
            }
            state.copy(
                guessInput = input,
                showEmptyGuessError = false
            )
        }
    }

    fun submitGuess() {
        _uiState.update { state ->
            val puzzle = state.currentPuzzle ?: return@update state
            if (!state.isPuzzleActive) {
                return@update state
            }

            val normalizedGuess = normalizeAnswer(state.guessInput)
            if (normalizedGuess.isEmpty()) {
                return@update state.copy(showEmptyGuessError = true)
            }

            val normalizedAnswer = normalizeAnswer(puzzle.answer)
            if (normalizedGuess.equals(normalizedAnswer, ignoreCase = true)) {
                val pointsEarned = state.triesRemaining * GameState.POINTS_PER_TRY_STEP
                val entry = PuzzleResult(
                    emojis = puzzle.emojis,
                    answer = puzzle.answer,
                    pointsEarned = pointsEarned,
                    solved = true
                )
                return@update state.copy(
                    puzzleStatus = PuzzleStatus.SOLVED,
                    score = state.score + pointsEarned,
                    solvedCount = state.solvedCount + 1,
                    lastPointsEarned = pointsEarned,
                    showEmptyGuessError = false,
                    puzzleResults = state.puzzleResults + entry
                )
            }

            val remainingTries = state.triesRemaining - 1
            if (remainingTries <= 0) {
                val entry = PuzzleResult(
                    emojis = puzzle.emojis,
                    answer = puzzle.answer,
                    pointsEarned = 0,
                    solved = false
                )
                return@update state.copy(
                    triesRemaining = 0,
                    puzzleStatus = PuzzleStatus.FAILED,
                    lastPointsEarned = 0,
                    showEmptyGuessError = false,
                    puzzleResults = state.puzzleResults + entry
                )
            }

            // Cap hint count so puzzles with fewer than 3 hints cannot overflow.
            val nextHintCount = (state.revealedHintCount + 1).coerceAtMost(puzzle.hints.size)
            state.copy(
                triesRemaining = remainingTries,
                revealedHintCount = nextHintCount,
                guessInput = "",
                showEmptyGuessError = false
            )
        }
    }

    fun nextPuzzle() {
        _uiState.update { state ->
            if (state.puzzles.isEmpty() || state.puzzleStatus == PuzzleStatus.PLAYING) {
                return@update state
            }

            if (!state.hasNextPuzzle) {
                return@update state.copy(isRoundFinished = true)
            }

            state.copy(
                currentIndex = state.currentIndex + 1,
                guessInput = "",
                triesRemaining = GameState.MAX_TRIES,
                revealedHintCount = GameState.INITIAL_HINT_COUNT,
                puzzleStatus = PuzzleStatus.PLAYING,
                lastPointsEarned = 0,
                showEmptyGuessError = false
            )
        }
    }

    companion object {
        private val WHITESPACE_REGEX = Regex("\\s+")

        // Collapses repeated spaces and trims edges before comparing guesses.
        internal fun normalizeAnswer(value: String): String {
            return value.trim().replace(WHITESPACE_REGEX, " ")
        }

        // Explicit factory keeps ViewModel creation simple without a DI framework.
        fun provideFactory(
            category: Category?,
            repository: PuzzleRepository = FallbackPuzzleRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                    return GameViewModel(repository, category) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
