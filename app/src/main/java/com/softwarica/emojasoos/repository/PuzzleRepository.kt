package com.softwarica.emojasoos.repository

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle
import com.softwarica.emojasoos.model.PuzzleLoadResult

// Abstracted behind an interface so ViewModels never depend on AI or local implementations.
interface PuzzleRepository {
    suspend fun getPuzzles(category: Category? = null): List<Puzzle>

    suspend fun loadPuzzles(category: Category? = null): PuzzleLoadResult {
        return PuzzleLoadResult(puzzles = getPuzzles(category))
    }
}
