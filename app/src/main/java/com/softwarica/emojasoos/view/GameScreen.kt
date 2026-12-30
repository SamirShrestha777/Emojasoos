package com.softwarica.emojasoos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.GameState
import com.softwarica.emojasoos.model.PuzzleStatus
import com.softwarica.emojasoos.ui.components.EmojiCard
import com.softwarica.emojasoos.ui.components.HintsCard
import com.softwarica.emojasoos.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    category: Category,
    onRoundFinished: (category: Category, score: Int, maxScore: Int, solved: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel(factory = GameViewModel.provideFactory(category))
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val puzzle = uiState.currentPuzzle

    LaunchedEffect(uiState.isRoundFinished) {
        if (uiState.isRoundFinished) {
            onRoundFinished(
                uiState.category ?: category,
                uiState.score,
                uiState.maxScore,
                uiState.solvedCount,
                uiState.totalPuzzles
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = category.label) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (puzzle == null) {
                Text(
                    text = "No puzzles available.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = {
                            Text(text = "Puzzle ${uiState.currentIndex + 1} / ${uiState.totalPuzzles}")
                        }
                    )
                    Text(
                        text = "Score: ${uiState.score}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "Tries left: ${uiState.triesRemaining} / ${GameState.MAX_TRIES}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.align(Alignment.Start)
                )

                EmojiCard(emojis = puzzle.emojis)

                HintsCard(hints = uiState.revealedHints)

                when (uiState.puzzleStatus) {
                    PuzzleStatus.PLAYING -> {
                        OutlinedTextField(
                            value = uiState.guessInput,
                            onValueChange = gameViewModel::onGuessChanged,
                            label = { Text(text = "Your guess") },
                            isError = uiState.showEmptyGuessError,
                            supportingText = {
                                if (uiState.showEmptyGuessError) {
                                    Text(text = "Enter a guess first.")
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { gameViewModel.submitGuess() }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = gameViewModel::submitGuess,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Submit Guess")
                        }
                    }

                    PuzzleStatus.SOLVED -> {
                        FeedbackCard(
                            title = "Correct!",
                            body = "You earned ${uiState.lastPointsEarned} points. Answer: ${puzzle.answer}",
                            isPositive = true
                        )

                        Button(
                            onClick = gameViewModel::nextPuzzle,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (uiState.isLastPuzzle) "See Results" else "Next Puzzle"
                            )
                        }
                    }

                    PuzzleStatus.FAILED -> {
                        FeedbackCard(
                            title = "Out of tries",
                            body = "The answer was: ${puzzle.answer}. (0 points)",
                            isPositive = false
                        )

                        Button(
                            onClick = gameViewModel::nextPuzzle,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (uiState.isLastPuzzle) "See Results" else "Next Puzzle"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    title: String,
    body: String,
    isPositive: Boolean
) {
    val containerColor = if (isPositive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (isPositive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}
