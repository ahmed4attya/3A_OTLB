package com.nebrasapps.otlb.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.nebrasapps.otlb.ui.navigation.AppNavGraph
import com.nebrasapps.otlb.ui.navigation.Screen
import com.nebrasapps.otlb.ui.theme.OTLBTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
            // Determine role from shared pref if possible or default to login to re-fetch
            val role = com.nebrasapps.otlb.storage.SharedData.getPref("role", "")
            if (role == "driver") Screen.HomeDriver.route else if (role == "customer") Screen.HomeCustomer.route else Screen.Login.route
        } else {
            Screen.Login.route
        }

        setContent {
            OTLBTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavGraph(navController = navController, startDestination = startDestination)
                }
            }
        }
    }
}
