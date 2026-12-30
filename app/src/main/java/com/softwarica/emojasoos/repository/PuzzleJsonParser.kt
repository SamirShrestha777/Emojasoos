package com.softwarica.emojasoos.repository

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.Puzzle
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class GeneratedPuzzlePayload(
    val puzzles: List<GeneratedPuzzleDto> = emptyList()
)

@Serializable
internal data class GeneratedPuzzleDto(
    val emojis: String = "",
    val answer: String = "",
    val hints: List<String> = emptyList()
)

data class PuzzleParseOutcome(
    val puzzles: List<Puzzle>,
    val rejectedCount: Int = 0,
    val malformedJson: Boolean = false
)

object PuzzleJsonParser {
    const val REQUIRED_HINT_COUNT = 3

    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun parse(rawJson: String, category: Category): PuzzleParseOutcome {
        if (rawJson.isBlank()) {
            return PuzzleParseOutcome(emptyList(), malformedJson = true)
        }

        val payload = try {
            json.decodeFromString<GeneratedPuzzlePayload>(rawJson)
        } catch (_: Exception) {
            return PuzzleParseOutcome(emptyList(), malformedJson = true)
        }

        val validPuzzles = mutableListOf<Puzzle>()
        val seenAnswers = mutableSetOf<String>()
        val seenEmojis = mutableSetOf<String>()
        var rejectedCount = 0

        for (dto in payload.puzzles) {
            val emojis = dto.emojis.trim()
            val answer = dto.answer.trim()
            val hints = dto.hints.map { it.trim() }
            val normalizedAnswer = normalizeForComparison(answer)

            val isValidShape = emojis.isNotEmpty() &&
                normalizedAnswer.isNotEmpty() &&
                hints.size == REQUIRED_HINT_COUNT &&
                hints.all { it.isNotEmpty() }

            if (!isValidShape) {
                rejectedCount++
                continue
            }

            // Reject clues that leak the answer ignoring case, spacing, and punctuation.
            val answerLeakedInEmojis = normalizeForComparison(emojis).contains(normalizedAnswer)
            val answerLeakedInHint = hints.any { hint ->
                normalizeForComparison(hint).contains(normalizedAnswer)
            }
            if (answerLeakedInEmojis || answerLeakedInHint) {
                rejectedCount++
                continue
            }

            val isDuplicate = !seenAnswers.add(normalizedAnswer) || !seenEmojis.add(emojis)
            if (isDuplicate) {
                rejectedCount++
                continue
            }

            validPuzzles += Puzzle(
                id = "ai_${category.name.lowercase()}_${validPuzzles.size + 1}",
                category = category,
                emojis = emojis,
                answer = answer,
                hints = hints
            )
        }

        return PuzzleParseOutcome(
            puzzles = validPuzzles,
            rejectedCount = rejectedCount
        )
    }

    // Strips case, whitespace, and punctuation so spoiler and duplicate checks stay strict.
    internal fun normalizeForComparison(value: String): String {
        return value.lowercase().filter { it.isLetterOrDigit() }
    }
}
