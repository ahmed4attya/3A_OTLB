package com.nebrasapps.otlb.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nebrasapps.otlb.ui.screens.*

@Composable
fun ProviderHomeNavGraph(navController: androidx.navigation.NavHostController) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            ServiceProviderHomeScreen()
        }
        composable("history") {
            HistoryScreen()
        }
        composable("profile") {
            DriverProfileScreen()
        }
        composable("about") {
            AboutScreen()
        }
    }
}
