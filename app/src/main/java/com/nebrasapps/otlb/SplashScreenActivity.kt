package com.nebrasapps.otlb

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.MainActivity
import com.nebrasapps.otlb.ui.theme.BrandPrimary
import com.nebrasapps.otlb.ui.theme.OTLBTheme

class SplashScreenActivity : ComponentActivity() {
    private val SPLASH_DISPLAY_LENGTH = 1500L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OTLBTheme {
                SplashScreen()
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    @Composable
    fun SplashScreen() {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(SPLASH_DISPLAY_LENGTH)
            navigateToMain()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 3A Branding Logo
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "3A Logo",
                    modifier = Modifier.size(180.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "تطبيق التوصيل الاحترافي",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandPrimary,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
