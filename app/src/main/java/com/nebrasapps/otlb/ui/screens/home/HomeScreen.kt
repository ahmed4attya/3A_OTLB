package com.nebrasapps.otlb.ui.screens.home

import android.Manifest
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.nebrasapps.otlb.domain.model.Order
import com.nebrasapps.otlb.ui.components.AppDrawer
import com.nebrasapps.otlb.ui.navigation.Screen
import com.nebrasapps.otlb.ui.screens.home.viewmodel.HomeViewModel
import com.nebrasapps.otlb.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val user by viewModel.userState.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val pendingOrders by viewModel.pendingOrders.collectAsState()
    val isReadyForDelivery by viewModel.isOnline.collectAsState()
    var selectedOrder by remember { mutableStateOf<Order?>(null) }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    
    LaunchedEffect(Unit) { locationPermissionState.launchPermissionRequest() }

    val cameraPositionState = rememberCameraPositionState {
        val startLoc = currentLocation?.let { LatLng(it.latitude, it.longitude) } ?: LatLng(24.7136, 46.6753)
        position = CameraPosition.fromLatLngZoom(startLoc, 11f)
    }

    LaunchedEffect(currentLocation) {
        currentLocation?.let {
            if (cameraPositionState.isMoving.not()) {
                try {
                    cameraPositionState.animate(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(it.latitude, it.longitude), 16f
                        )
                    )
                } catch (e: Exception) {
                    Log.e("HomeScreen", "Camera animation failed", e)
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                userName = user?.name ?: "مستخدم جديد",
                profileImageUrl = user?.profileImageUrl ?: "",
                successRate = "0.00%",
                totalDeliveries = 0,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onLogout = { 
                    viewModel.logout()
                    onNavigate("logout") 
                }
            )
        }
    ) {
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = 220.dp,
            sheetContainerColor = BrandSurface,
            sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            sheetContent = {
                OrdersDashboard(
                    pendingOrders = pendingOrders,
                    onOrderClick = { selectedOrder = it }
                )
            },
            topBar = {
                DashboardHeader(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onChatClick = { onNavigate("chat") },
                    onNotifyClick = { onNavigate("notifications") }
                )
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = false, 
                        myLocationButtonEnabled = false
                    ),
                    properties = MapProperties(
                        isMyLocationEnabled = locationPermissionState.status.isGranted,
                        mapType = MapType.NORMAL
                    )
                ) {
                    pendingOrders.forEach { order ->
                        Marker(
                            state = rememberMarkerState(position = LatLng(order.pickupLatitude, order.pickupLongitude)),
                            title = order.customerName,
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN),
                            onClick = { selectedOrder = order; true }
                        )
                    }
                }

                // Driver My Location Button
                FloatingActionButton(
                    onClick = {
                        currentLocation?.let {
                            scope.launch {
                                try {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(
                                            LatLng(it.latitude, it.longitude), 16f
                                        )
                                    )
                                } catch (e: Exception) {
                                    Log.e("HomeScreen", "Manual camera animation failed", e)
                                }
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 240.dp, end = 16.dp),
                    containerColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = BrandPrimary)
                }

                StatusFloatingCard(
                    isActive = isReadyForDelivery,
                    onToggle = { viewModel.toggleOnlineStatus(it) },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)
                )

                selectedOrder?.let { order ->
                    OrderAcceptanceDialog(
                        order = order,
                        onAccept = { 
                            viewModel.acceptOrder(order.id)
                            selectedOrder = null
                            onNavigate(Screen.OrderExecution.createRoute(order.id))
                        },
                        onCounterOffer = {
                            val orderId = order.id // Capture ID before nulling
                            selectedOrder = null
                            onNavigate(Screen.Bidding.createRoute(orderId, false))
                        },
                        onDismiss = { selectedOrder = null }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(onMenuClick: () -> Unit, onChatClick: () -> Unit, onNotifyClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMenuClick, modifier = Modifier.background(Color.White, CircleShape)) {
            Icon(Icons.Default.Menu, contentDescription = null, tint = TechDark)
        }
        Text(text = "3A", fontSize = 28.sp, fontWeight = FontWeight.Black, color = BrandPrimary, letterSpacing = 2.sp)
        Row {
            IconButton(onClick = onNotifyClick, modifier = Modifier.background(Color.White, CircleShape)) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, tint = TechDark)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onChatClick, modifier = Modifier.background(Color.White, CircleShape)) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = TechDark)
            }
        }
    }
}

@Composable
fun StatusFloatingCard(isActive: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(56.dp).width(240.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = if (isActive) BrandPrimary else TechDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = if (isActive) "أنت متصل الآن" else "أنت غير متصل", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp), fontSize = 14.sp)
            Switch(checked = isActive, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedThumbColor = BrandPrimary, checkedTrackColor = Color.White))
        }
    }
}

@Composable
fun OrdersDashboard(pendingOrders: List<Order>, onOrderClick: (Order) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.width(40.dp).height(4.dp).background(TechLightGrey, CircleShape))
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(text = "الطلبات المتاحة", fontSize = 20.sp, fontWeight = FontWeight.Black, color = TechDark)
                Text(text = "مرر لليسار لمشاهدة جميع العروض", fontSize = 12.sp, color = TechGrey)
            }
            Badge(containerColor = BrandPrimary.copy(0.1f), contentColor = BrandPrimary) {
                Text(text = "${pendingOrders.size} طلب", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        if (pendingOrders.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 40.dp)) {
                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(48.dp), tint = TechLightGrey)
                Text(text = "لا توجد طلبات قريبة حالياً", color = TechGrey, fontSize = 14.sp)
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(pendingOrders) { order ->
                    DashboardOrderCard(order = order, onClick = { onOrderClick(order) })
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DashboardOrderCard(order: Order, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.width(280.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, TechLightGrey),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BrandPrimary.copy(0.1f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = order.customerName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TechDark)
                    Text(text = "فرصة توصيل جديدة", fontSize = 11.sp, color = BrandPrimary)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "${order.price}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = TechDark)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = TechLightGrey.copy(0.5f))
            Spacer(modifier = Modifier.height(12.dp))
            OrderPathItem(icon = Icons.Default.RadioButtonChecked, label = "من", value = order.pickupAddress, color = BrandPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "المسافة: ${String.format("%.1f", order.distanceKm)} كم",
                fontSize = 11.sp,
                color = BrandPrimary,
                modifier = Modifier.padding(start = 24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OrderPathItem(icon = Icons.Default.LocationOn, label = "إلى", value = order.deliveryAddress, color = BrandError)
        }
    }
}

@Composable
fun OrderPathItem(icon: ImageVector, label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp).padding(top = 2.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = TechGrey)
            Text(text = value, fontSize = 13.sp, color = TechDark, maxLines = 1)
        }
    }
}

@Composable
fun OrderAcceptanceDialog(order: Order, onAccept: () -> Unit, onCounterOffer: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "تفاصيل الطلب", textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Black) },
        text = {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                Text(text = "العميل: ${order.customerName}", color = TechDark, fontWeight = FontWeight.Bold)
                Text(text = "أرباح التوصيل: ${order.price} ريال", color = BrandPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text(text = "المسافة الإجمالية: ${String.format("%.2f", order.distanceKm)} كم", color = TechGrey, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = TechLightGrey)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "موقع الاستلام:", fontSize = 11.sp, color = TechGrey)
                Text(text = order.pickupAddress, textAlign = TextAlign.Right, color = TechDark)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "وجهة التوصيل:", fontSize = 11.sp, color = TechGrey)
                Text(text = order.deliveryAddress, textAlign = TextAlign.Right, color = TechDark)
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAccept, colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("قبول والبدء")
                }
                OutlinedButton(onClick = onCounterOffer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("تقديم عرض سعر مختلف", color = BrandPrimary)
                }
            }
        },
        dismissButton = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("تجاهل", color = BrandError)
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp)
    )
}
