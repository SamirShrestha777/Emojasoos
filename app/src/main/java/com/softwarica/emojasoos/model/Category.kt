package com.softwarica.emojasoos.model

enum class Category(
    val label: String,
    val emoji: String,
    val description: String
) {
    MOVIES(
        label = "Movies",
        emoji = "\uD83C\uDFAC",
        description = "Guess hit films and classics from emoji clues."
    ),
    PLACES(
        label = "Places",
        emoji = "\uD83C\uDF0D",
        description = "Spot famous cities, peaks, and landmarks."
    ),
    FESTIVALS(
        label = "Festivals",
        emoji = "\uD83C\uDF89",
        description = "Identify celebrations from around the world."
    )
}
