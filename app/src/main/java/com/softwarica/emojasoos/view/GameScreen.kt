package com.softwarica.emojasoos.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.GameState
import com.softwarica.emojasoos.model.PuzzleResult
import com.softwarica.emojasoos.model.PuzzleStatus
import com.softwarica.emojasoos.ui.components.EmojiCard
import com.softwarica.emojasoos.ui.components.HintsCard
import com.softwarica.emojasoos.ui.components.TriesHearts
import com.softwarica.emojasoos.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    category: Category,
    onRoundFinished: (
        category: Category,
        score: Int,
        maxScore: Int,
        solved: Int,
        total: Int,
        results: List<PuzzleResult>
    ) -> Unit,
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
                uiState.totalPuzzles,
                uiState.puzzleResults
            )
        }
    }

    if (uiState.showRetryConfirmDialog) {
        AlertDialog(
            onDismissRequest = gameViewModel::dismissRetryDialog,
            title = { Text(text = "Restart round?") },
            text = {
                Text(text = "Retrying AI puzzles will reset your current progress and score.")
            },
            confirmButton = {
                TextButton(onClick = gameViewModel::confirmRetry) {
                    Text(text = "Retry")
                }
            },
            dismissButton = {
                TextButton(onClick = gameViewModel::dismissRetryDialog) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "${category.emoji} ${category.label}") }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Generating ${category.label.lowercase()} puzzles...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            puzzle == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage ?: "No puzzles available.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(onClick = gameViewModel::onRetryClicked) {
                            Text(text = "Retry")
                        }
                    }
                }
            }

            else -> {
                val animatedProgress by animateFloatAsState(
                    targetValue = uiState.progressFraction,
                    label = "roundProgress"
                )
                val cardScale by animateFloatAsState(
                    targetValue = if (uiState.puzzleStatus == PuzzleStatus.SOLVED) 1.03f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "solvedCardScale"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState.usedFallback && uiState.errorMessage != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = gameViewModel::onRetryClicked) {
                                    Text(text = "Retry")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Puzzle ${uiState.currentIndex + 1} of ${uiState.totalPuzzles}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Score: ${uiState.score}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tries",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TriesHearts(
                            triesRemaining = uiState.triesRemaining,
                            maxTries = GameState.MAX_TRIES
                        )
                    }

                    EmojiCard(
                        emojis = puzzle.emojis,
                        modifier = Modifier.graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                        }
                    )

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
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + scaleIn(initialScale = 0.94f)
                            ) {
                                FeedbackCard(
                                    title = "Correct!",
                                    body = "You earned ${uiState.lastPointsEarned} points. Answer: ${puzzle.answer}",
                                    isPositive = true
                                )
                            }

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
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn()
                            ) {
                                FeedbackCard(
                                    title = "Out of tries",
                                    body = "The answer was: ${puzzle.answer}. (0 points)",
                                    isPositive = false
                                )
                            }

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
