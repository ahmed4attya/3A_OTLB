package com.nebrasapps.otlb.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController
import com.nebrasapps.otlb.ui.screens.*

@Composable
fun RiderHomeNavGraph(navController: androidx.navigation.NavHostController) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            RiderHomeScreen()
        }
        composable("history") {
            HistoryScreen()
        }
        composable("profile") {
            CustomerProfileScreen()
        }
        composable("about") {
            AboutScreen()
        }
    }
}
