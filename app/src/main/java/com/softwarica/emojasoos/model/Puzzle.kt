package com.softwarica.emojasoos.model

data class Puzzle(
    val id: String,
    val category: Category,
    val emojis: String,
    val answer: String,
    // Ordered from subtle to direct so Sprint 2 can reveal one per wrong guess.
    val hints: List<String>
)
