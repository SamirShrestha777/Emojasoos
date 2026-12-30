package com.softwarica.emojasoos

import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.GameState
import com.softwarica.emojasoos.model.Puzzle
import com.softwarica.emojasoos.model.PuzzleStatus
import com.softwarica.emojasoos.repository.PuzzleRepository
import com.softwarica.emojasoos.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val samplePuzzles = listOf(
        Puzzle(
            id = "p1",
            category = Category.MOVIES,
            emojis = "🦁👑🌅",
            answer = "The Lion King",
            hints = listOf("Hint 1", "Hint 2", "Hint 3")
        ),
        Puzzle(
            id = "p2",
            category = Category.MOVIES,
            emojis = "🚢❄️💔",
            answer = "Titanic",
            hints = listOf("Ship hint")
        )
    )

    private class FakePuzzleRepository(
        private val puzzles: List<Puzzle>
    ) : PuzzleRepository {
        override suspend fun getPuzzles(category: Category?): List<Puzzle> {
            return if (category == null) puzzles else puzzles.filter { it.category == category }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(puzzles: List<Puzzle> = samplePuzzles): GameViewModel {
        val viewModel = GameViewModel(FakePuzzleRepository(puzzles), Category.MOVIES)
        testDispatcher.scheduler.advanceUntilIdle()
        return viewModel
    }

    @Test
    fun initialState_showsFirstHintAndThreeTries() = runTest {
        val vm = createViewModel()
        val state = vm.uiState.value

        assertEquals(GameState.MAX_TRIES, state.triesRemaining)
        assertEquals(listOf("Hint 1"), state.revealedHints)
        assertEquals(PuzzleStatus.PLAYING, state.puzzleStatus)
        assertEquals(0, state.score)
    }

    @Test
    fun guessCheck_ignoresCaseAndExtraSpaces() = runTest {
        val vm = createViewModel()

        vm.onGuessChanged("   tHe   lIoN   KING  ")
        vm.submitGuess()

        val state = vm.uiState.value
        assertEquals(PuzzleStatus.SOLVED, state.puzzleStatus)
        assertEquals(30, state.score)
        assertEquals(1, state.solvedCount)
        assertEquals(30, state.lastPointsEarned)
    }

    @Test
    fun emptyOrBlankGuess_doesNotUseTryOrRevealHint() = runTest {
        val vm = createViewModel()

        vm.onGuessChanged("")
        vm.submitGuess()
        assertTrue(vm.uiState.value.showEmptyGuessError)
        assertEquals(3, vm.uiState.value.triesRemaining)
        assertEquals(listOf("Hint 1"), vm.uiState.value.revealedHints)

        vm.onGuessChanged("   \t  ")
        vm.submitGuess()
        assertTrue(vm.uiState.value.showEmptyGuessError)
        assertEquals(3, vm.uiState.value.triesRemaining)
        assertEquals(listOf("Hint 1"), vm.uiState.value.revealedHints)

        vm.onGuessChanged("t")
        assertFalse(vm.uiState.value.showEmptyGuessError)
    }

    @Test
    fun wrongGuesses_revealHintsThenFailWithZeroPoints() = runTest {
        val vm = createViewModel()

        vm.onGuessChanged("Wrong 1")
        vm.submitGuess()
        assertEquals(2, vm.uiState.value.triesRemaining)
        assertEquals(listOf("Hint 1", "Hint 2"), vm.uiState.value.revealedHints)
        assertEquals(PuzzleStatus.PLAYING, vm.uiState.value.puzzleStatus)

        vm.onGuessChanged("Wrong 2")
        vm.submitGuess()
        assertEquals(1, vm.uiState.value.triesRemaining)
        assertEquals(listOf("Hint 1", "Hint 2", "Hint 3"), vm.uiState.value.revealedHints)
        assertEquals(PuzzleStatus.PLAYING, vm.uiState.value.puzzleStatus)

        vm.onGuessChanged("Wrong 3")
        vm.submitGuess()
        assertEquals(0, vm.uiState.value.triesRemaining)
        assertEquals(listOf("Hint 1", "Hint 2", "Hint 3"), vm.uiState.value.revealedHints)
        assertEquals(PuzzleStatus.FAILED, vm.uiState.value.puzzleStatus)
        assertEquals(0, vm.uiState.value.score)
        assertEquals(0, vm.uiState.value.solvedCount)
        assertEquals("The Lion King", vm.uiState.value.currentPuzzle?.answer)
    }

    @Test
    fun scoring_awardsPointsBasedOnTryNumber() = runTest {
        val secondTryVm = createViewModel()
        secondTryVm.onGuessChanged("wrong")
        secondTryVm.submitGuess()
        secondTryVm.onGuessChanged("the lion king")
        secondTryVm.submitGuess()
        assertEquals(20, secondTryVm.uiState.value.score)
        assertEquals(20, secondTryVm.uiState.value.lastPointsEarned)

        val thirdTryVm = createViewModel()
        thirdTryVm.onGuessChanged("wrong 1")
        thirdTryVm.submitGuess()
        thirdTryVm.onGuessChanged("wrong 2")
        thirdTryVm.submitGuess()
        thirdTryVm.onGuessChanged("the lion king")
        thirdTryVm.submitGuess()
        assertEquals(10, thirdTryVm.uiState.value.score)
        assertEquals(10, thirdTryVm.uiState.value.lastPointsEarned)
    }

    @Test
    fun submitAfterSolvedOrFailed_isIgnored() = runTest {
        val vm = createViewModel()

        vm.onGuessChanged("The Lion King")
        vm.submitGuess()
        vm.onGuessChanged("The Lion King")
        vm.submitGuess()

        assertEquals(30, vm.uiState.value.score)
        assertEquals(1, vm.uiState.value.solvedCount)
    }

    @Test
    fun nextPuzzle_resetsStateCapsShortHintsAndFinishesRound() = runTest {
        val vm = createViewModel()

        vm.onGuessChanged("The Lion King")
        vm.submitGuess()
        vm.nextPuzzle()

        val second = vm.uiState.value
        assertEquals(1, second.currentIndex)
        assertEquals(3, second.triesRemaining)
        assertEquals(PuzzleStatus.PLAYING, second.puzzleStatus)
        assertEquals(listOf("Ship hint"), second.revealedHints)

        // Ensure wrong guess does not overflow when puzzle only has one hint.
        vm.onGuessChanged("Wrong")
        vm.submitGuess()
        assertEquals(listOf("Ship hint"), vm.uiState.value.revealedHints)

        vm.onGuessChanged("Titanic")
        vm.submitGuess()
        assertEquals(50, vm.uiState.value.score)
        assertEquals(2, vm.uiState.value.solvedCount)

        vm.nextPuzzle()
        assertTrue(vm.uiState.value.isRoundFinished)
    }

    @Test
    fun emptyPuzzleList_doesNotCrash() = runTest {
        val vm = createViewModel(puzzles = emptyList())

        vm.onGuessChanged("Anything")
        vm.submitGuess()
        vm.nextPuzzle()

        assertEquals(0, vm.uiState.value.totalPuzzles)
        assertEquals(0, vm.uiState.value.score)
        assertFalse(vm.uiState.value.isRoundFinished)
    }
}
