package com.nebrasapps.otlb.ui.screens.orders

import android.Manifest
import android.location.Location
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.nebrasapps.otlb.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun CreateOrderScreen(
    categoryName: String,
    currentLocation: LatLng?,
    onBackClick: () -> Unit,
    isPosting: Boolean = false,
    onCreateOrder: (pickup: LatLng, delivery: LatLng, price: Double, pickupName: String, deliveryDetails: String) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Pickup Map, 2: Delivery Map, 3: Details
    val scope = rememberCoroutineScope()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
    }
    
    var pickupLoc by remember { mutableStateOf(LatLng(24.7136, 46.6753)) }
    var deliveryLoc by remember { mutableStateOf(currentLocation ?: LatLng(24.7136, 46.6753)) }
    
    var hasSelectedPickup by remember { mutableStateOf(false) }
    var hasSelectedDelivery by remember { mutableStateOf(currentLocation != null) }
    
    var pickupName by remember { mutableStateOf("") }
    var deliveryDetails by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("15") }
    
    val distance = remember(pickupLoc, deliveryLoc) {
        val results = FloatArray(1)
        Location.distanceBetween(
            pickupLoc.latitude, pickupLoc.longitude,
            deliveryLoc.latitude, deliveryLoc.longitude,
            results
        )
        (results[0] / 1000.0) // Convert to Km
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(pickupLoc, 15f)
    }

    // Initial positioning
    LaunchedEffect(currentLocation) {
        if (currentLocation != null) {
            if (pickupLoc == LatLng(24.7136, 46.6753)) {
                pickupLoc = currentLocation
                deliveryLoc = currentLocation
            }
            try {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(currentLocation, 16f))
            } catch (e: Exception) {
                Log.e("CreateOrderScreen", "Camera animation failed", e)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (step) {
                            1 -> "حدد مكان المتجر (الاستلام)"
                            2 -> "حدد موقعك (التسليم)"
                            else -> "تفاصيل الطلب والسعر"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBackClick() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (step < 3) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    onMapClick = { 
                        if (step == 1) {
                            pickupLoc = it
                            hasSelectedPickup = true
                        } else {
                            deliveryLoc = it
                            hasSelectedDelivery = true
                        }
                    },
                    onMapLongClick = { 
                        if (step == 1) {
                            pickupLoc = it
                            hasSelectedPickup = true
                        } else {
                            deliveryLoc = it
                            hasSelectedDelivery = true
                        }
                    },
                    uiSettings = MapUiSettings(myLocationButtonEnabled = false),
                    properties = MapProperties(
                        isMyLocationEnabled = locationPermissionState.status.isGranted
                    )
                ) {
                    if (step == 1) {
                        if (hasSelectedPickup) {
                            Marker(
                                state = rememberMarkerState(position = pickupLoc),
                                title = "مكان المتجر",
                                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                            )
                        }
                        // Simulation of nearby stores for pharmacy
                        if (categoryName == "صيدلية") {
                            listOf(
                                LatLng(pickupLoc.latitude + 0.002, pickupLoc.longitude + 0.001) to "صيدلية النهدي",
                                LatLng(pickupLoc.latitude - 0.001, pickupLoc.longitude - 0.002) to "صيدلية الدواء"
                            ).forEach { (pos, name) ->
                                Marker(
                                    state = rememberMarkerState(position = pos),
                                    title = name,
                                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE),
                                    onClick = { 
                                        pickupLoc = pos
                                        pickupName = name
                                        hasSelectedPickup = true
                                        true 
                                    }
                                )
                            }
                        }
                    } else {
                        if (hasSelectedDelivery) {
                            Marker(
                                state = rememberMarkerState(position = deliveryLoc),
                                title = "موقع التوصيل",
                                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                            )
                        }
                    }
                }

                // My Location Button
                FloatingActionButton(
                    onClick = {
                        currentLocation?.let {
                            scope.launch {
                                try {
                                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it, 16f))
                                    if (step == 1) {
                                        pickupLoc = it
                                        hasSelectedPickup = true
                                    } else {
                                        deliveryLoc = it
                                        hasSelectedDelivery = true
                                    }
                                } catch (e: Exception) {
                                    Log.e("CreateOrderScreen", "Manual camera animation failed", e)
                                }
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 140.dp, end = 16.dp),
                    containerColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = BrandPrimary)
                }

                // Bottom Confirmation Card
                Card(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (step == 1) "موقع الشراء: $categoryName" else "موقع التوصيل",
                            fontWeight = FontWeight.Bold, color = BrandPrimary
                        )
                        Text(
                            text = if (step == 1) (if(pickupName.isEmpty()) "حدد المتجر على الخريطة" else pickupName) 
                                   else "سيصل المندوب لهذا الموقع بدقة",
                            fontSize = 14.sp, color = TechGrey
                        )
                        if (step == 2) {
                            Text(
                                text = "المسافة التقريبية: ${String.format("%.2f", distance)} كم",
                                fontSize = 12.sp,
                                color = BrandPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { 
                                if (step == 1) {
                                    step = 2
                                    // Keep camera at same place or move to current location
                                } else {
                                    step = 3
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = if (step == 1) hasSelectedPickup else hasSelectedDelivery,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                        ) {
                            Text(if (step == 1) "تأكيد موقع المتجر" else "تأكيد موقع التوصيل")
                        }
                    }
                }
            } else {
                // Final Step: Details and Price
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "تفاصيل إضافية للطلب", fontWeight = FontWeight.Bold, color = TechDark, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deliveryDetails,
                        onValueChange = { deliveryDetails = it },
                        placeholder = { Text("مثال: بنادول إكسترا، شقة 4، الطابق الثاني") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    Text(text = "سعر التوصيل المقترح", fontSize = 18.sp, fontWeight = FontWeight.Black, color = TechDark)
                    Text(text = "المسافة: ${String.format("%.2f", distance)} كم", fontSize = 14.sp, color = TechGrey)

                    Row(
                        modifier = Modifier.padding(vertical = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { price = (price.toInt() + 2).toString() },
                            modifier = Modifier.background(BrandPrimary.copy(0.1f), CircleShape)
                        ) { Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimary) }
                        
                        Text(text = price, fontSize = 54.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 32.dp))
                        
                        IconButton(
                            onClick = { if (price.toInt() > 5) price = (price.toInt() - 2).toString() },
                            modifier = Modifier.background(BrandError.copy(0.1f), CircleShape)
                        ) { Icon(Icons.Default.Remove, contentDescription = null, tint = BrandError) }
                    }
                    Text("ريال سعودي", color = TechGrey)

                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { 
                            onCreateOrder(pickupLoc, deliveryLoc, price.toDouble(), pickupName.ifEmpty { "متجر $categoryName" }, deliveryDetails) 
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        enabled = !isPosting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                    ) {
                        if (isPosting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("نشر الطلب الآن ✅", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
