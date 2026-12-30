package com.softwarica.emojasoos.repository

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle

// Abstracted behind an interface so an AI-backed repository can replace or wrap this later.
interface PuzzleRepository {
    suspend fun getPuzzles(category: Category? = null): List<Puzzle>
}
