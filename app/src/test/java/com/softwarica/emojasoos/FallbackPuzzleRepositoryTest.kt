package com.softwarica.emojasoos

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle
import com.softwarica.emojasoos.repository.FallbackPuzzleRepository
import com.softwarica.emojasoos.repository.PuzzleRepository
import com.softwarica.emojasoos.repository.RemotePuzzleSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FallbackPuzzleRepositoryTest {

    private val localPuzzles = listOf(
        Puzzle(
            id = "local_1",
            category = Category.PLACES,
            emojis = "🗼🥐❤️",
            answer = "Paris",
            hints = listOf("Europe", "Seine", "Eiffel Tower")
        )
    )

    private val localRepo = object : PuzzleRepository {
        override suspend fun getPuzzles(category: Category?): List<Puzzle> = localPuzzles
    }

    @Test
    fun loadPuzzles_usesValidAiPuzzlesAndFiltersInvalidOnes() = runTest {
        val logs = mutableListOf<String>()
        val remote = object : RemotePuzzleSource {
            override suspend fun generatePuzzlesJson(category: Category, count: Int): String {
                return """
                    {
                      "puzzles": [
                        {
                          "emojis": "🏛️🍕🛵",
                          "answer": "Rome",
                          "hints": ["Italian capital", "Ancient empire", "Colosseum"]
                        },
                        {
                          "emojis": "🗻🍣🚄",
                          "answer": "Tokyo",
                          "hints": ["Japanese city", "Shibuya", "Visit tokyo!"]
                        }
                      ]
                    }
                """.trimIndent()
            }
        }

        val repo = FallbackPuzzleRepository(
            remoteSource = remote,
            fallbackRepository = localRepo,
            logger = logs::add
        )

        val result = repo.loadPuzzles(Category.PLACES)

        assertFalse(result.usedFallback)
        assertNull(result.errorMessage)
        assertEquals(1, result.puzzles.size)
        assertEquals("Rome", result.puzzles.first().answer)
        assertTrue(logs.any { it.contains("Source: AI") })
    }

    @Test
    fun loadPuzzles_fallsBackOnExceptionAndLogsReason() = runTest {
        val logs = mutableListOf<String>()
        val remote = object : RemotePuzzleSource {
            override suspend fun generatePuzzlesJson(category: Category, count: Int): String {
                throw IOException("No internet connection")
            }
        }

        val repo = FallbackPuzzleRepository(
            remoteSource = remote,
            fallbackRepository = localRepo,
            logger = logs::add
        )

        val result = repo.loadPuzzles(Category.PLACES)

        assertTrue(result.usedFallback)
        assertEquals(localPuzzles, result.puzzles)
        assertTrue(result.errorMessage != null)
        assertTrue(logs.any { it.contains("hardcoded fallback") && it.contains("No internet") })
    }

    @Test
    fun loadPuzzles_fallsBackOnTimeout() = runTest {
        val logs = mutableListOf<String>()
        val remote = object : RemotePuzzleSource {
            override suspend fun generatePuzzlesJson(category: Category, count: Int): String {
                delay(5_000L)
                return "{}"
            }
        }

        val repo = FallbackPuzzleRepository(
            remoteSource = remote,
            fallbackRepository = localRepo,
            timeoutMs = 100L,
            logger = logs::add
        )

        val result = repo.loadPuzzles(Category.PLACES)

        assertTrue(result.usedFallback)
        assertEquals(localPuzzles, result.puzzles)
        assertTrue(result.errorMessage?.contains("timed out", ignoreCase = true) == true)
        assertTrue(logs.any { it.contains("timed out") })
    }

    @Test
    fun loadPuzzles_fallsBackWhenAllAiPuzzlesAreInvalid() = runTest {
        val logs = mutableListOf<String>()
        val remote = object : RemotePuzzleSource {
            override suspend fun generatePuzzlesJson(category: Category, count: Int): String {
                return """
                    {
                      "puzzles": [
                        {
                          "emojis": "🗼🥐",
                          "answer": "Paris",
                          "hints": ["Only two hints", "In Europe"]
                        }
                      ]
                    }
                """.trimIndent()
            }
        }

        val repo = FallbackPuzzleRepository(
            remoteSource = remote,
            fallbackRepository = localRepo,
            logger = logs::add
        )

        val result = repo.loadPuzzles(Category.PLACES)

        assertTrue(result.usedFallback)
        assertEquals(localPuzzles, result.puzzles)
        assertTrue(logs.any { it.contains("invalid or duplicates") })
    }
}
