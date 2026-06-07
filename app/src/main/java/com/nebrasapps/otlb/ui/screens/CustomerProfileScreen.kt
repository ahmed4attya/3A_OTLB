package com.nebrasapps.otlb.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nebrasapps.otlb.ui.viewmodels.CustomerProfileViewModel
import com.nebrasapps.otlb.ui.viewmodels.CustomerProfileState

@Composable
fun CustomerProfileScreen() {
    val viewModel: CustomerProfileViewModel = viewModel()
    val profileState by viewModel.profileState.observeAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (val state = profileState) {
            is CustomerProfileState.Success -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = if (state.profileImg.isEmpty()) com.nebrasapps.otlb.R.mipmap.ic_launcher else state.profileImg,
                        contentDescription = "Profile Image",
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = state.name, style = MaterialTheme.typography.headlineMedium)
                    Text(text = state.email, style = MaterialTheme.typography.bodyLarge)
                }
            }
            is CustomerProfileState.Loading -> {
                CircularProgressIndicator()
            }
            else -> {
                Text("Profile not available")
            }
        }
    }
}
