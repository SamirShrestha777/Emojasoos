package com.softwarica.emojasoos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softwarica.emojasoos.ui.components.EmojiCard
import com.softwarica.emojasoos.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel(factory = GameViewModel.provideFactory())
) {
    val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val puzzle = uiState.currentPuzzle

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Emojasoos") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        label = { Text(text = puzzle.category.label) }
                    )
                    Text(
                        text = "Puzzle ${uiState.currentIndex + 1} of ${uiState.totalPuzzles}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                EmojiCard(emojis = puzzle.emojis)

                OutlinedTextField(
                    value = uiState.guessInput,
                    onValueChange = gameViewModel::onGuessChanged,
                    label = { Text(text = "Your guess") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = gameViewModel::nextPuzzle,
                    enabled = uiState.hasNextPuzzle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.hasNextPuzzle) "Next Puzzle" else "Last Puzzle Reached"
                    )
                }
            }
        }
    }
}
