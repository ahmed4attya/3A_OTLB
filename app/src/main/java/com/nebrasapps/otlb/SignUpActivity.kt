package com.nebrasapps.otlb

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nebrasapps.otlb.storage.SharedData
import com.nebrasapps.otlb.ui.screens.SignUpScreen
import com.nebrasapps.otlb.ui.theme.OTLBTheme

class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SharedData.init(this)

        setContent {
            OTLBTheme {
                SignUpScreen(
                    onSignUpSuccess = {
                        // Navigation is handled inside the screen via ViewModel observer
                    },
                    onNavigateBack = {
                        finish()
                    }
                )
            }
        }
    }
}
