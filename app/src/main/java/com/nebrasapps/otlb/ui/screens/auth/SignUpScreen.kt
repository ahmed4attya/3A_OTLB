package com.nebrasapps.otlb.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.ui.screens.auth.viewmodel.AuthState
import com.nebrasapps.otlb.ui.theme.*

@Composable
fun SignUpScreen(
    authState: AuthState = AuthState.Idle,
    onSignUpClick: (String, String, String, String, String, Map<String, String>) -> Unit,
    onBackToLogin: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var selectedRole by remember { mutableStateOf("customer") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var streetName by remember { mutableStateOf("") }
    var buildingNo by remember { mutableStateOf("") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(authState) {
        if (authState is AuthState.Error) {
            snackbarHostState.showSnackbar(authState.message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BrandBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "3A Logo",
                modifier = Modifier.size(100.dp)
            )
            Text(text = if (step == 1) "إنشاء حساب جديد" else "أين يقع منزلك؟", fontSize = 16.sp, color = TechGrey, fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(40.dp))
            
            if (step == 1) {
                // ... role selection ...
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RoleCard(
                        title = "أرغب في الطلب",
                        subtitle = "عميل",
                        isSelected = selectedRole == "customer",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedRole = "customer" }
                    )
                    RoleCard(
                        title = "أرغب في التوصيل",
                        subtitle = "مندوب",
                        isSelected = selectedRole == "driver",
                        modifier = Modifier.weight(1f),
                        onClick = { selectedRole = "driver" }
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                ModernInput(value = name, onValueChange = { name = it }, label = "الاسم الكامل", placeholder = "ادخل اسمك الثلاثي")
                ModernInput(value = email, onValueChange = { email = it }, label = "البريد الإلكتروني", placeholder = "example@mail.com")
                ModernInput(value = phone, onValueChange = { phone = it }, label = "رقم الجوال", placeholder = "05xxxxxxxx")
                ModernInput(value = password, onValueChange = { password = it }, label = "كلمة المرور", placeholder = "********", isPassword = true)
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Button(
                    onClick = { step = 2 },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = name.isNotEmpty() && email.isNotEmpty() && phone.isNotEmpty() && password.length >= 6 && authState !is AuthState.Loading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text(text = "المتابعة لإضافة العنوان", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                ModernInput(value = city, onValueChange = { city = it }, label = "المدينة", placeholder = "الرياض")
                ModernInput(value = streetName, onValueChange = { streetName = it }, label = "اسم الشارع", placeholder = "شارع الملك فهد")
                ModernInput(value = buildingNo, onValueChange = { buildingNo = it }, label = "رقم المبنى / المنزل", placeholder = "1234")
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Button(
                    onClick = { 
                        val addressMap = mapOf(
                            "city" to city,
                            "street" to streetName,
                            "building" to buildingNo
                        )
                        onSignUpClick(name, email, phone, password, selectedRole, addressMap) 
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = streetName.isNotEmpty() && buildingNo.isNotEmpty() && authState !is AuthState.Loading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = "إكمال التسجيل", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(onClick = { step = 1 }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = "العودة للبيانات الأساسية", color = BrandPrimary)
                }
            }
            // ... footer ...
        }
        
        TextButton(onClick = onBackToLogin, modifier = Modifier.padding(top = 16.dp)) {
            Text(text = "لديك حساب بالفعل؟ سجل دخول الآن", color = TechGrey, fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ModernInput(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String, isPassword: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TechDark, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TechGrey.copy(0.5f)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = TechLightGrey,
                focusedBorderColor = BrandPrimary,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White
            )
        )
    }
}

@Composable
fun RoleCard(title: String, subtitle: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(90.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = if (isSelected) BrandPrimary else Color.White,
        border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, TechLightGrey) else null,
        shadowElevation = if (isSelected) 8.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 12.sp, color = if (isSelected) Color.White.copy(0.8f) else TechGrey)
            Text(text = subtitle, fontSize = 18.sp, fontWeight = FontWeight.Black, color = if (isSelected) Color.White else TechDark)
        }
    }
}
