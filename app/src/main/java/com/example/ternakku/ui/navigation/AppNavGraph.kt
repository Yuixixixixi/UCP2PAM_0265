package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.*
import com.example.ternakku.ui.viewmodel.TernakViewModel

@Composable
fun AppNavGraph(viewModel: TernakViewModel) {
    val navController = rememberNavController()
    val startDest = if (viewModel.isLoggedIn()) "home" else "auth"

    NavHost(navController = navController, startDestination = startDest) {
        composable("auth") {
            AuthScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            KatalogScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("form/-1") },
                onItemClick = { id -> navController.navigate("detail/$id") },
                onLogout = {
                    navController.navigate("auth") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

    }
}