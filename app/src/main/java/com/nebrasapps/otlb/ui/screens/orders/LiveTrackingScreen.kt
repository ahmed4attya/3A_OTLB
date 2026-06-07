package com.nebrasapps.otlb.ui.screens.orders

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.nebrasapps.otlb.ui.screens.orders.viewmodel.TrackingViewModel
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun LiveTrackingScreen(
    orderId: String,
    onBackClick: () -> Unit,
    onChatClick: () -> Unit,
    viewModel: TrackingViewModel = hiltViewModel()
) {
    val order by viewModel.order.collectAsState()
    val driverLatLng by viewModel.driverLocation.collectAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
    }

    LaunchedEffect(orderId) {
        viewModel.startTracking(orderId)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(24.7136, 46.6753), 15f)
    }

    // Update camera when driver moves
    LaunchedEffect(driverLatLng) {
        driverLatLng?.let {
            cameraPositionState.animate(CameraUpdateFactory.newLatLng(it))
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("تتبع المندوب اللحظي", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(myLocationButtonEnabled = locationPermissionState.status.isGranted),
                properties = MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted)
            ) {
                driverLatLng?.let {
                    Marker(
                        state = rememberMarkerState(position = it),
                        title = "موقع المندوب",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }
                
                order?.let {
                    Marker(
                        state = rememberMarkerState(position = LatLng(it.pickupLatitude, it.pickupLongitude)),
                        title = "موقع الاستلام: ${it.pickupAddress}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                    Marker(
                        state = rememberMarkerState(position = LatLng(it.deliveryLatitude, it.deliveryLongitude)),
                        title = "موقع التسليم",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )
                }
            }
            
            // Driver Overlay Card
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).padding(20.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(TechLightGrey))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = order?.driverId ?: "المندوب", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            val statusText = when(order?.status) {
                                "accepted" -> "في الطريق للمتجر"
                                "picked_up" -> "تم الاستلام • في الطريق إليك"
                                else -> "تحديث لحظي"
                            }
                            Text(text = statusText, color = BrandPrimary, fontSize = 12.sp)
                        }
                        Row {
                            IconButton(onClick = { /* Phone Call */ }, modifier = Modifier.background(BrandPrimary.copy(0.1f), CircleShape)) {
                                Icon(Icons.Default.Call, contentDescription = null, tint = BrandPrimary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = onChatClick, modifier = Modifier.background(BrandSecondary.copy(0.1f), CircleShape)) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = BrandSecondary)
                            }
                        }
                    }
                    
                    if (order?.status == "picked_up") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "✅ المندوب استلم طلبك من: ${order?.pickupAddress}", color = BrandPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
