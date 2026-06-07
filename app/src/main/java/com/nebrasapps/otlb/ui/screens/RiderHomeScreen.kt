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
import com.nebrasapps.otlb.ui.viewmodels.RideStatus
import com.nebrasapps.otlb.ui.viewmodels.RiderHomeViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RiderHomeScreen(
    viewModel: RiderHomeViewModel = viewModel()
) {
    var pickupLatLng by remember { mutableStateOf<LatLng?>(null) }
    var destinationLatLng by remember { mutableStateOf<LatLng?>(null) }
    var serviceType by remember { mutableStateOf("1") }
    var pickupAddr by remember { mutableStateOf("") }
    var dropAddr by remember { mutableStateOf("") }

    val rideStatus by viewModel.rideStatus.observeAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    
    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(LatLng(24.7136, 46.6753), 10f)
        }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted),
            uiSettings = MapUiSettings(myLocationButtonEnabled = locationPermissionState.status.isGranted),
            onMapClick = { latLng ->
                if (pickupLatLng == null) {
                    pickupLatLng = latLng
                } else if (destinationLatLng == null) {
                    destinationLatLng = latLng
                } else {
                    pickupLatLng = latLng
                    destinationLatLng = null
                }
            }
        ) {
            pickupLatLng?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = "Pickup Location"
                )
            }
            destinationLatLng?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = "Destination"
                )
            }
        }

        // Ride Request UI
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(Color.White, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            if (rideStatus is RideStatus.Idle) {
                Text("Select Pickup Location", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = pickupAddr,
                    onValueChange = { pickupAddr = it },
                    label = { Text("Pickup Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Select Destination", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = dropAddr,
                    onValueChange = { dropAddr = it },
                    label = { Text("Drop Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (pickupLatLng != null) {
                            viewModel.requestRide(pickupLatLng!!, destinationLatLng, serviceType, pickupAddr, dropAddr)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request Ride")
                }
            } else if (rideStatus is RideStatus.Searching) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                Text("Searching for drivers...", modifier = Modifier.align(Alignment.CenterHorizontally))
                Button(
                    onClick = { viewModel.cancelRide() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Cancel Request", color = Color.White)
                }
            } else if (rideStatus is RideStatus.DriverAssigned) {
                val info = (rideStatus as RideStatus.DriverAssigned).driverInfo
                Text("Driver Assigned!", style = MaterialTheme.typography.headlineSmall)
                Text("Driver: ${info?.get("name") ?: "Unknown"}")
                Text("Phone: ${info?.get("phone") ?: "Unknown"}")

                Button(
                    onClick = { viewModel.cancelRide() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel Ride")
                }
            } else if (rideStatus is RideStatus.OnBoard) {
                Text("You are on board!", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}
