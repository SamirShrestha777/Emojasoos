package com.softwarica.emojasoos.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.softwarica.emojasoos.model.Category
import com.softwarica.emojasoos.model.PuzzleResult
import com.softwarica.emojasoos.view.GameScreen
import com.softwarica.emojasoos.view.HomeScreen
import com.softwarica.emojasoos.view.ResultScreen
import com.softwarica.emojasoos.viewmodel.ResultViewModel

object Routes {
    const val HOME = "home"
    const val ARG_CATEGORY = "category"
    const val GAME = "game/{$ARG_CATEGORY}"
    const val RESULT =
        "result/{${ResultViewModel.ARG_CATEGORY}}" +
            "/{${ResultViewModel.ARG_SCORE}}" +
            "/{${ResultViewModel.ARG_MAX_SCORE}}" +
            "/{${ResultViewModel.ARG_SOLVED}}" +
            "/{${ResultViewModel.ARG_TOTAL}}" +
            "?${ResultViewModel.ARG_RESULTS}={${ResultViewModel.ARG_RESULTS}}"

    fun game(category: Category): String = "game/${category.name}"

    fun result(
        category: Category,
        score: Int,
        maxScore: Int,
        solved: Int,
        total: Int,
        results: List<PuzzleResult>
    ): String {
        val encodedResults = ResultViewModel.encodeResults(results)
        return "result/${category.name}/$score/$maxScore/$solved/$total" +
            "?${ResultViewModel.ARG_RESULTS}=$encodedResults"
    }
}

@Composable
fun EmojasoosNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onCategorySelected = { category ->
                    navController.navigate(Routes.game(category))
                }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(
                navArgument(Routes.ARG_CATEGORY) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString(Routes.ARG_CATEGORY)
            val category = Category.entries.firstOrNull { it.name == categoryName }
                ?: Category.MOVIES

            GameScreen(
                category = category,
                onRoundFinished = { finishedCategory, score, maxScore, solved, total, results ->
                    navController.navigate(
                        Routes.result(
                            category = finishedCategory,
                            score = score,
                            maxScore = maxScore,
                            solved = solved,
                            total = total,
                            results = results
                        )
                    ) {
                        // Drop the finished game so Back from Result returns to Home.
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Routes.RESULT,
            arguments = listOf(
                navArgument(ResultViewModel.ARG_CATEGORY) { type = NavType.StringType },
                navArgument(ResultViewModel.ARG_SCORE) { type = NavType.IntType },
                navArgument(ResultViewModel.ARG_MAX_SCORE) { type = NavType.IntType },
                navArgument(ResultViewModel.ARG_SOLVED) { type = NavType.IntType },
                navArgument(ResultViewModel.ARG_TOTAL) { type = NavType.IntType },
                navArgument(ResultViewModel.ARG_RESULTS) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            ResultScreen(
                onPlayAgain = { category ->
                    navController.navigate(Routes.game(category)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onBackToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
    }
}
