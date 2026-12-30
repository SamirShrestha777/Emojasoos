package com.softwarica.emojasoos.repository

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.softwarica.emojasoos.model.Category

interface RemotePuzzleSource {
    suspend fun generatePuzzlesJson(category: Category, count: Int): String
}

class FirebaseAiPuzzleSource : RemotePuzzleSource {

    override suspend fun generatePuzzlesJson(category: Category, count: Int): String {
        // Must run before Firebase.ai is invoked so enforced App Check accepts debug builds.
        AppCheckInstaller.install()

        // All Schema.obj properties are required unless listed in optionalProperties.
        val puzzleSchema = Schema.obj(
            properties = mapOf(
                "puzzles" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "emojis" to Schema.string("3 to 5 emojis representing the answer"),
                            "answer" to Schema.string("Short well-known answer in plain text"),
                            "hints" to Schema.array(
                                items = Schema.string("Short hint that does not reveal the answer"),
                                description = "Exactly 3 hints ordered from subtle to direct"
                            )
                        )
                    ),
                    description = "Generated emoji puzzles"
                )
            )
        )

        val config = generationConfig {
            temperature = 0.7f
            responseMimeType = "application/json"
            responseSchema = puzzleSchema
        }

        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = MODEL_NAME,
                generationConfig = config
            )

        val prompt = """
            Generate $count unique, well-known emoji guessing puzzles for the category "${category.label}".
            For each puzzle:
            - "emojis": 3 to 5 emojis only (no words or letters).
            - "answer": a concise, recognizable name.
            - "hints": exactly 3 short hints ordered from subtle to direct.
            Never include the answer anywhere in "emojis" or in any hint.
            Avoid duplicate answers or duplicate emoji clues.
        """.trimIndent()

        val response = model.generateContent(prompt)
        return response.text.orEmpty()
    }

    companion object {
        const val MODEL_NAME = "gemini-3.5-flash-lite"
    }
}
