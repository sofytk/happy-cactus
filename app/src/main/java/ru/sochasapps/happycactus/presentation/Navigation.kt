package ru.sochasapps.happycactus.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ru.sochasapps.happycactus.presentation.screens.DanceScreen
import ru.sochasapps.happycactus.presentation.screens.MainScreen
import ru.sochasapps.happycactus.presentation.screens.MeditationScreen

@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main"
    ) {

        composable("main") {
            MainScreen(
                onNavigateToMeditation = {
                    navController.navigate("meditation")
                },
                onNavigateToDance = {
                    navController.navigate("dance")
                }
            )
        }

        composable("meditation") {
            MeditationScreen(
                onBack = { navController.navigateUp() }
            )
        }

        composable("dance") {
            DanceScreen(
                onBack = { navController.navigateUp() }
            )
        }
    }
}
