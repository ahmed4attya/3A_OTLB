package com.nebrasapps.otlb.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.ui.screens.auth.viewmodel.AuthState
import com.nebrasapps.otlb.ui.theme.*

@Composable
fun LoginScreen(
    state: AuthState,
    onLoginClick: (String, String) -> Unit,
    onSignUpClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Unique Modern Branding
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "3A Logo",
            modifier = Modifier.size(120.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(text = "مرحباً بك مجدداً", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = TechDark)
        Text(text = "سجل دخولك للمتابعة في منصة 3A", fontSize = 14.sp, color = TechGrey)
        
        Spacer(modifier = Modifier.height(48.dp))

        if (state is AuthState.Error) {
            Text(text = state.message, color = BrandError, fontSize = 13.sp, modifier = Modifier.padding(bottom = 16.dp))
        }
        
        ModernInput(value = email, onValueChange = { email = it }, label = "البريد الإلكتروني", placeholder = "email@example.com")
        ModernInput(value = password, onValueChange = { password = it }, label = "كلمة المرور", placeholder = "********", isPassword = true)
        
        TextButton(
            onClick = { /* Forgot Password */ },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(text = "هل نسيت كلمة المرور؟", color = BrandPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { onLoginClick(email, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
            enabled = state !is AuthState.Loading
        ) {
            if (state is AuthState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "دخول", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "ليس لديك حساب؟", color = TechGrey)
            TextButton(onClick = onSignUpClick) {
                Text(text = "انضم إلينا الآن", color = BrandPrimary, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
