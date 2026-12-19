package com.example.capstone.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.capstone.ui.screens.*

@Composable
fun MainNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController)
        }
        composable("log") {
            LogMoodScreen(navController)
        }
        composable("garden") {
            GardenScreen(navController)
        }
        composable("history") {
            HistoryScreen(navController)
        }
    }
}
