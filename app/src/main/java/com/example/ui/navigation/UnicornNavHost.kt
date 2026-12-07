package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.di.AppContainer
import com.example.ui.game.GameScreen
import com.example.ui.game.GameViewModel
import com.example.ui.garage.GarageScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel

const val ROUTE_HOME = "home"
const val ROUTE_GARAGE = "garage"
const val ROUTE_GAME = "game"

@Composable
fun UnicornNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    preferencesRepository = appContainer.preferencesRepository,
                    audioEngine = appContainer.audioEngine
                ) as T
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                viewModel = homeViewModel,
                onStartRide = {
                    navController.navigate(ROUTE_GAME) {
                        launchSingleTop = true
                    }
                },
                onOpenGarage = {
                    navController.navigate(ROUTE_GARAGE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ROUTE_GARAGE) {
            GarageScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onStartRide = {
                    navController.navigate(ROUTE_GAME) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ROUTE_GAME) {
            val gameViewModel: GameViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return GameViewModel(
                            preferencesRepository = appContainer.preferencesRepository,
                            roadGenerator = appContainer.roadGenerator,
                            physicsEngine = appContainer.physicsEngine,
                            audioEngine = appContainer.audioEngine
                        ) as T
                    }
                }
            )
            GameScreen(
                viewModel = gameViewModel,
                onExitToHome = {
                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                }
            )
        }
    }
}
