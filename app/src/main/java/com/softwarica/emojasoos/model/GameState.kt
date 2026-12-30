package com.softwarica.emojasoos.model

import kotlinx.serialization.Serializable

enum class PuzzleStatus {
    PLAYING,
    SOLVED,
    FAILED
}

@Serializable
data class PuzzleResult(
    val emojis: String,
    val answer: String,
    val pointsEarned: Int,
    val solved: Boolean
)

data class GameState(
    val category: Category? = null,
    val puzzles: List<Puzzle> = emptyList(),
    val currentIndex: Int = 0,
    val guessInput: String = "",
    val triesRemaining: Int = MAX_TRIES,
    val revealedHintCount: Int = INITIAL_HINT_COUNT,
    val puzzleStatus: PuzzleStatus = PuzzleStatus.PLAYING,
    val score: Int = 0,
    val solvedCount: Int = 0,
    val lastPointsEarned: Int = 0,
    val showEmptyGuessError: Boolean = false,
    val isRoundFinished: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val usedFallback: Boolean = false,
    val puzzleResults: List<PuzzleResult> = emptyList(),
    val showRetryConfirmDialog: Boolean = false
) {
    // getOrNull prevents index errors when the puzzle list is empty or loading.
    val currentPuzzle: Puzzle?
        get() = puzzles.getOrNull(currentIndex)

    val totalPuzzles: Int
        get() = puzzles.size

    val maxScore: Int
        get() = totalPuzzles * POINTS_PER_TRY_STEP * MAX_TRIES

    val hasNextPuzzle: Boolean
        get() = currentIndex < puzzles.lastIndex

    val isLastPuzzle: Boolean
        get() = puzzles.isNotEmpty() && currentIndex == puzzles.lastIndex

    val progressFraction: Float
        get() = if (totalPuzzles == 0) 0f else (currentIndex + 1).toFloat() / totalPuzzles.toFloat()

    // take handles puzzles that have fewer hints than revealedHintCount without throwing.
    val revealedHints: List<String>
        get() = currentPuzzle?.hints?.take(revealedHintCount).orEmpty()

    val isPuzzleActive: Boolean
        get() = !isLoading && currentPuzzle != null && puzzleStatus == PuzzleStatus.PLAYING

    // True once the player has interacted with the current round so retry can ask first.
    val isRoundInProgress: Boolean
        get() = currentIndex > 0 ||
            puzzleStatus != PuzzleStatus.PLAYING ||
            triesRemaining < MAX_TRIES ||
            score > 0 ||
            guessInput.isNotBlank()

    companion object {
        const val MAX_TRIES = 3
        const val INITIAL_HINT_COUNT = 1
        const val POINTS_PER_TRY_STEP = 10
    }
}
