package com.softwarica.emojasoos

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.repository.PuzzleJsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleJsonParserTest {

    @Test
    fun parse_acceptsValidThreeHintPuzzles() {
        val json = """
            {
              "puzzles": [
                {
                  "emojis": "🦁👑🌅",
                  "answer": "The Lion King",
                  "hints": ["1994 animated film", "African savanna", "Features Simba"]
                },
                {
                  "emojis": "🚢❄️💔",
                  "answer": "Titanic",
                  "hints": ["1997 disaster film", "James Cameron", "Iceberg collision"]
                }
              ]
            }
        """.trimIndent()

        val outcome = PuzzleJsonParser.parse(json, Category.MOVIES)

        assertFalse(outcome.malformedJson)
        assertEquals(0, outcome.rejectedCount)
        assertEquals(2, outcome.puzzles.size)
        assertEquals("The Lion King", outcome.puzzles[0].answer)
        assertEquals(3, outcome.puzzles[0].hints.size)
        assertEquals(Category.MOVIES, outcome.puzzles[0].category)
    }

    @Test
    fun parse_malformedOrBlankJson_returnsEmptyWithMalformedFlag() {
        val malformed = PuzzleJsonParser.parse("{ not valid json", Category.MOVIES)
        val blank = PuzzleJsonParser.parse("   ", Category.MOVIES)

        assertTrue(malformed.malformedJson)
        assertTrue(malformed.puzzles.isEmpty())
        assertTrue(blank.malformedJson)
        assertTrue(blank.puzzles.isEmpty())
    }

    @Test
    fun parse_rejectsWrongHintCountBlankFieldsAndDuplicates() {
        val json = """
            {
              "puzzles": [
                {
                  "emojis": "🦁👑🌅",
                  "answer": "The Lion King",
                  "hints": ["1994 film", "Savanna", "Simba"]
                },
                {
                  "emojis": "🚢❄️💔",
                  "answer": "Titanic",
                  "hints": ["Only one", "Only two"]
                },
                {
                  "emojis": "🦖🏝️🧬",
                  "answer": "Jurassic Park",
                  "hints": ["One", "Two", "Three", "Four"]
                },
                {
                  "emojis": " ",
                  "answer": "Inception",
                  "hints": ["Dreams", "Layers", "Spinning top"]
                },
                {
                  "emojis": "🚀🌌⏳",
                  "answer": "Interstellar",
                  "hints": ["Space", " ", "Wormhole"]
                },
                {
                  "emojis": "🎭👑🌍",
                  "answer": "the lion-king!",
                  "hints": ["Duplicate answer", "Savanna", "Simba"]
                },
                {
                  "emojis": "🦁👑🌅",
                  "answer": "Mufasa",
                  "hints": ["Duplicate emojis", "Savanna", "Father figure"]
                }
              ]
            }
        """.trimIndent()

        val outcome = PuzzleJsonParser.parse(json, Category.MOVIES)

        assertFalse(outcome.malformedJson)
        assertEquals(1, outcome.puzzles.size)
        assertEquals(6, outcome.rejectedCount)
        assertEquals("The Lion King", outcome.puzzles.first().answer)
    }

    @Test
    fun parse_rejectsAnswerLeakedInEmojisIgnoringCaseSpacingAndPunctuation() {
        val json = """
            {
              "puzzles": [
                {
                  "emojis": "🕷️ S.p.i.d.e.r  MAN 🌆",
                  "answer": "Spider-Man",
                  "hints": ["Marvel hero", "New York City", "Peter Parker"]
                },
                {
                  "emojis": "🚢❄️💔",
                  "answer": "Titanic",
                  "hints": ["1997 film", "North Atlantic", "Hits an iceberg"]
                }
              ]
            }
        """.trimIndent()

        val outcome = PuzzleJsonParser.parse(json, Category.MOVIES)

        assertEquals(1, outcome.puzzles.size)
        assertEquals(1, outcome.rejectedCount)
        assertEquals("Titanic", outcome.puzzles.first().answer)
    }

    @Test
    fun parse_rejectsAnswerLeakedInAnyHintIgnoringCaseSpacingAndPunctuation() {
        val json = """
            {
              "puzzles": [
                {
                  "emojis": "🕷️🧑🌆",
                  "answer": "Spider-Man",
                  "hints": ["Marvel hero", "Peter becomes spider man!", "Swings on webs"]
                },
                {
                  "emojis": "🗽🍎🚕",
                  "answer": "New York",
                  "hints": ["US city", "Known for Broadway", "Often called NEW-YORK!"]
                },
                {
                  "emojis": "🗼🥐❤️",
                  "answer": "Paris",
                  "hints": ["European capital", "Seine River", "Home of the Eiffel Tower"]
                }
              ]
            }
        """.trimIndent()

        val outcome = PuzzleJsonParser.parse(json, Category.PLACES)

        assertEquals(1, outcome.puzzles.size)
        assertEquals(2, outcome.rejectedCount)
        assertEquals("Paris", outcome.puzzles.first().answer)
    }
}
