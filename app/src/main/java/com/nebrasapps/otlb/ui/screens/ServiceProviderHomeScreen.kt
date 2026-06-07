package com.nebrasapps.otlb.ui.screens

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.nebrasapps.otlb.ui.viewmodels.ServiceProviderStatus
import com.nebrasapps.otlb.ui.viewmodels.ServiceProviderHomeViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ServiceProviderHomeScreen(
    viewModel: ServiceProviderHomeViewModel = viewModel()
) {
    var isWorking by remember { mutableStateOf(false) }
    val status by viewModel.status.observeAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    
    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
        viewModel.checkOnlineStatus()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(LatLng(24.7136, 46.6753), 10f)
        }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted),
            uiSettings = MapUiSettings(myLocationButtonEnabled = locationPermissionState.status.isGranted)
        ) {
            // Markers for requests can be added here based on the status
        }

        // Working Switch at Top
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .background(Color.White, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Online Status")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isWorking,
                onCheckedChange = {
                    isWorking = it
                    viewModel.setAvailability(it)
                }
            )
        }

        // Ride Request UI
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(Color.White, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            when (status) {
                is ServiceProviderStatus.RequestReceived -> {
                    val state = status as ServiceProviderStatus.RequestReceived
                    Text("New Request Received!", style = MaterialTheme.typography.titleMedium)
                    Text("Customer ID: ${state.customerId}")

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Button(
                            onClick = {
                                state.requestDetails?.let { viewModel.acceptRide(state.customerId, it) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                        ) {
                            Text("Accept")
                        }
                        Button(
                            onClick = { viewModel.rejectRide(state.customerId) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Reject")
                        }
                    }
                }
                is ServiceProviderStatus.RideAccepted -> {
                    val state = status as ServiceProviderStatus.RideAccepted
                    Text("Ride Accepted!", style = MaterialTheme.typography.titleMedium)
                    Text("Customer ID: ${state.customerId}")
                    Button(
                        onClick = { viewModel.updateRideStatus("PickUp Done", "...", "...") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Picked Up Customer")
                    }
                }
                is ServiceProviderStatus.RideInProgress -> {
                    val state = status as ServiceProviderStatus.RideInProgress
                    Text("Ride In Progress", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { viewModel.completeRide(state.customerId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Complete Ride")
                    }
                }
                else -> {
                    Text("Waiting for requests...", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
