package com.softwarica.emojasoos.repository

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle
import com.softwarica.emojasoos.model.PuzzleLoadResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

class FallbackPuzzleRepository(
    private val remoteSource: RemotePuzzleSource = FirebaseAiPuzzleSource(),
    private val fallbackRepository: PuzzleRepository = HardcodedPuzzleRepository(),
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    private val requestedCount: Int = DEFAULT_PUZZLE_COUNT,
    private val logger: (String) -> Unit = PuzzleLogger::d
) : PuzzleRepository {

    override suspend fun getPuzzles(category: Category?): List<Puzzle> {
        return loadPuzzles(category).puzzles
    }

    override suspend fun loadPuzzles(category: Category?): PuzzleLoadResult {
        if (category == null) {
            val puzzles = fallbackRepository.getPuzzles(null)
            logger("Source: hardcoded list (all categories) - loaded ${puzzles.size} puzzles")
            return PuzzleLoadResult(puzzles = puzzles)
        }

        return try {
            val rawJson = withTimeout(timeoutMs) {
                remoteSource.generatePuzzlesJson(category, requestedCount)
            }
            val parsed = PuzzleJsonParser.parse(rawJson, category)
            if (parsed.puzzles.isNotEmpty()) {
                logger(
                    "Source: AI (${category.label}) - loaded ${parsed.puzzles.size} puzzles " +
                        "(rejected ${parsed.rejectedCount})"
                )
                PuzzleLoadResult(
                    puzzles = parsed.puzzles,
                    usedFallback = false,
                    errorMessage = null
                )
            } else {
                val reason = if (parsed.malformedJson) {
                    "malformed or empty JSON"
                } else {
                    "all ${parsed.rejectedCount} puzzles were invalid or duplicates"
                }
                fallback(
                    category = category,
                    reason = reason,
                    userMessage = "AI returned unusable puzzles. Playing offline puzzles instead."
                )
            }
        } catch (_: TimeoutCancellationException) {
            fallback(
                category = category,
                reason = "request timed out after ${timeoutMs}ms",
                userMessage = "AI puzzle request timed out. Playing offline puzzles instead."
            )
        } catch (e: CancellationException) {
            // Propagate structured concurrency cancellations instead of falling back.
            throw e
        } catch (e: Exception) {
            val detail = e.message ?: e::class.simpleName ?: "unknown error"
            fallback(
                category = category,
                reason = "${e::class.simpleName}: $detail",
                userMessage = "Couldn't load AI puzzles. Playing offline puzzles instead."
            )
        }
    }

    private suspend fun fallback(
        category: Category,
        reason: String,
        userMessage: String
    ): PuzzleLoadResult {
        logger("Source: hardcoded fallback (${category.label}) - reason: $reason")
        return PuzzleLoadResult(
            puzzles = fallbackRepository.getPuzzles(category),
            usedFallback = true,
            errorMessage = userMessage
        )
    }

    companion object {
        const val DEFAULT_TIMEOUT_MS = 15_000L
        const val DEFAULT_PUZZLE_COUNT = 5
    }
}
