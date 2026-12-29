package com.softwarica.emojasoos.model

data class GameState(
    val puzzles: List<Puzzle> = emptyList(),
    val currentIndex: Int = 0,
    val guessInput: String = "",
    val triesRemaining: Int = MAX_TRIES
) {
    // getOrNull prevents index errors when the puzzle list is empty or loading.
    val currentPuzzle: Puzzle?
        get() = puzzles.getOrNull(currentIndex)

    val totalPuzzles: Int
        get() = puzzles.size

    val hasNextPuzzle: Boolean
        get() = currentIndex < puzzles.lastIndex

    companion object {
        const val MAX_TRIES = 3
    }
}
