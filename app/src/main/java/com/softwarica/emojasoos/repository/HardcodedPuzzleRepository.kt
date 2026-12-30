package com.softwarica.emojasoos.repository

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle

class HardcodedPuzzleRepository : PuzzleRepository {

    private val allPuzzles = listOf(
        Puzzle(
            id = "movie_1",
            category = Category.MOVIES,
            emojis = "\uD83E\uDD81\uD83D\uDC51\uD83C\uDF05",
            answer = "The Lion King",
            hints = listOf(
                "Animated Disney classic from 1994",
                "Set in the African savanna",
                "Features Simba and Mufasa"
            )
        ),
        Puzzle(
            id = "movie_2",
            category = Category.MOVIES,
            emojis = "\uD83D\uDEA2\u2744\uFE0F\uD83D\uDC94",
            answer = "Titanic",
            hints = listOf(
                "1997 romance and disaster film",
                "Directed by James Cameron",
                "An unsinkable ship hits an iceberg"
            )
        ),
        Puzzle(
            id = "movie_3",
            category = Category.MOVIES,
            emojis = "\uD83D\uDD77\uFE0F\uD83E\uDDD1\uD83C\uDF06",
            answer = "Spider-Man",
            hints = listOf(
                "Marvel superhero story",
                "Set mostly in New York City",
                "Peter Parker gets bitten by a radioactive spider"
            )
        ),
        Puzzle(
            id = "movie_4",
            category = Category.MOVIES,
            emojis = "\uD83E\uDD96\uD83C\uDFDD\uFE0F\uD83E\uDDEC",
            answer = "Jurassic Park",
            hints = listOf(
                "1993 sci-fi adventure film",
                "Takes place on a remote island theme park",
                "Scientists clone extinct dinosaurs"
            )
        ),
        Puzzle(
            id = "place_1",
            category = Category.PLACES,
            emojis = "\uD83D\uDDFC\uD83E\uDD50\u2764\uFE0F",
            answer = "Paris",
            hints = listOf(
                "European capital city",
                "Known for cafes and the Seine River",
                "Home to the Eiffel Tower"
            )
        ),
        Puzzle(
            id = "place_2",
            category = Category.PLACES,
            emojis = "\uD83C\uDFD4\uFE0F\uD83C\uDDF3\uD83C\uDDF5\uD83E\uDD7E",
            answer = "Mount Everest",
            hints = listOf(
                "Famous natural landmark in Asia",
                "Located in the Himalayas on Nepal's border",
                "The highest mountain on Earth"
            )
        ),
        Puzzle(
            id = "place_3",
            category = Category.PLACES,
            emojis = "\uD83D\uDDFD\uD83C\uDF4E\uD83D\uDE95",
            answer = "New York",
            hints = listOf(
                "Major coastal city in the United States",
                "Nicknamed the Big Apple",
                "Famous for yellow cabs and the Statue of Liberty"
            )
        ),
        Puzzle(
            id = "festival_1",
            category = Category.FESTIVALS,
            emojis = "\uD83E\uDE94\uD83C\uDF86\u2728",
            answer = "Diwali",
            hints = listOf(
                "Major autumn celebration in South Asia",
                "Homes are decorated with clay oil lamps",
                "Known as the Festival of Lights"
            )
        ),
        Puzzle(
            id = "festival_2",
            category = Category.FESTIVALS,
            emojis = "\uD83C\uDFA8\uD83D\uDCA6\uD83C\uDF08",
            answer = "Holi",
            hints = listOf(
                "Spring festival celebrated with music and sweets",
                "People playfully splash water on each other",
                "Known as the Festival of Colors"
            )
        ),
        Puzzle(
            id = "festival_3",
            category = Category.FESTIVALS,
            emojis = "\uD83C\uDF84\uD83C\uDF81\uD83E\uDD8C",
            answer = "Christmas",
            hints = listOf(
                "Celebrated every December 25",
                "Trees are decorated and gifts are exchanged",
                "Associated with Santa Claus and reindeer"
            )
        )
    )

    override suspend fun getPuzzles(category: Category?): List<Puzzle> {
        return if (category == null) {
            allPuzzles
        } else {
            allPuzzles.filter { it.category == category }
        }
    }
}
