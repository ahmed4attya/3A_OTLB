package com.nebrasapps.otlb.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.pojo.Services
import com.nebrasapps.otlb.ui.viewmodels.SignUpState
import com.nebrasapps.otlb.ui.viewmodels.SignUpViewModel

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: SignUpViewModel = viewModel()

    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("customer") }
    var selectedService by remember { mutableStateOf("1") }

    val signUpState by viewModel.signUpState.observeAsState()

    // Load services for providers
    val services = remember {
        val serviceTypesArray = context.resources.getStringArray(R.array.service_types)
        val icons = listOf(
            R.drawable.taxi, R.drawable.delivery, R.drawable.two_trucks,
            R.drawable.power, R.drawable.plumbing, R.drawable.housekeeper,
            R.drawable.petrol, R.drawable.wheel, R.drawable.oil_change,
            R.drawable.car_cleaning, R.drawable.car_battery, R.drawable.car_unlock,
            R.drawable.car_repair, R.drawable.water_trucks
        )
        serviceTypesArray.mapIndexed { index, type ->
            Services(type, icons[index], icons[index])
        }
    }

    LaunchedEffect(signUpState) {
        if (signUpState is SignUpState.Success) {
            onSignUpSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(Color(0xFF3F51B5)) // colorPrimary
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Create Account",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { onNavigateBack() }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (signUpState is SignUpState.Error) {
                    Text(
                        text = (signUpState as SignUpState.Error).message,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(26.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("رقم الجوال") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.prompt_user)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = signUpState is SignUpState.Error && (signUpState as SignUpState.Error).message.contains("email", ignoreCase = true)
                )

                if (signUpState is SignUpState.Error && (signUpState as SignUpState.Error).message.contains("email", ignoreCase = true)) {
                    Text(
                        text = (signUpState as SignUpState.Error).message,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.Start).padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.prompt_password)) },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    isError = signUpState is SignUpState.Error && (signUpState as SignUpState.Error).message.contains("password", ignoreCase = true)
                )

                if (signUpState is SignUpState.Error && (signUpState as SignUpState.Error).message.contains("password", ignoreCase = true)) {
                    Text(
                        text = (signUpState as SignUpState.Error).message,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.Start).padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedRole == "customer",
                            onClick = { selectedRole = "customer" }
                        )
                        Text("عميل", modifier = Modifier.padding(end = 8.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedRole == "driver",
                            onClick = { selectedRole = "driver" }
                        )
                        Text("مقدم خدمة", modifier = Modifier.padding(start = 8.dp))
                    }
                }

                if (selectedRole == "driver") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("الخدمات", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(services) { service ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(
                                        if (selectedService == (services.indexOf(service) + 1).toString())
                                            Color.LightGray else Color.Transparent,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                                    .clickable { selectedService = (services.indexOf(service) + 1).toString() },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = if (selectedService == (services.indexOf(service) + 1).toString()) service.selectedImg else service.image),
                                    contentDescription = service.typeName,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = {
                        viewModel.signUp(name, mobile, email, password, selectedRole, selectedService)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = stringResource(R.string.sign_up), fontSize = 18.sp)
                }
            }
        }

        if (signUpState is SignUpState.Loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
