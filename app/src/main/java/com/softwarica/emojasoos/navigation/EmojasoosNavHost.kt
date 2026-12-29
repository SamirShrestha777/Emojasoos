package com.softwarica.emojasoos.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.softwarica.emojasoos.view.GameScreen

object Routes {
    const val GAME = "game"
}

@Composable
fun EmojasoosNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    // Sprint 1 launches straight into the Game screen; Home and Result follow in Sprint 2.
    NavHost(
        navController = navController,
        startDestination = Routes.GAME,
        modifier = modifier
    ) {
        composable(Routes.GAME) {
            GameScreen()
        }
    }
}
