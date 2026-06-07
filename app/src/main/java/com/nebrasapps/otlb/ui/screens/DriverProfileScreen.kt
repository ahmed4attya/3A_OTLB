package com.nebrasapps.otlb.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.pojo.Services
import com.nebrasapps.otlb.ui.viewmodels.DriverProfileState
import com.nebrasapps.otlb.ui.viewmodels.DriverProfileViewModel

@Composable
fun DriverProfileScreen() {
    val context = LocalContext.current
    val viewModel: DriverProfileViewModel = viewModel()
    val profileState by viewModel.profileState.observeAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }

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
    var selectedServices by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(Unit) {
        viewModel.getUserInfo()
    }

    LaunchedEffect(profileState) {
        if (profileState is DriverProfileState.Success) {
            val state = profileState as DriverProfileState.Success
            name = state.name
            phone = state.phone
            selectedServices = state.selectedServices.toSet()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clickable {
                        // Image picker would go here
                    }
            ) {
                AsyncImage(
                    model = profileImageUri ?: (profileState as? DriverProfileState.Success)?.profileImageUrl,
                    contentDescription = "Profile Image",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Select Services", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(services) { service ->
                    val index = services.indexOf(service) + 1
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                if (selectedServices.contains(index)) Color.LightGray else Color.Transparent,
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                            .clickable {
                                selectedServices = if (selectedServices.contains(index)) {
                                    selectedServices - index
                                } else {
                                    selectedServices + index
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = if (selectedServices.contains(index)) service.selectedImg else service.image),
                            contentDescription = service.typeName,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val serviceString = selectedServices.sorted().joinToString(",")
                    viewModel.updateUserInfo(name, phone, serviceString, profileImageUri)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
        }

        if (profileState is DriverProfileState.Loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}
