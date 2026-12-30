package com.softwarica.emojasoos.model

data class Puzzle(
    val id: String,
    val category: Category,
    val emojis: String,
    val answer: String,
    // Ordered from subtle to direct so each wrong guess reveals the next clue.
    val hints: List<String>
)

data class PuzzleLoadResult(
    val puzzles: List<Puzzle>,
    val usedFallback: Boolean = false,
    val errorMessage: String? = null
)
