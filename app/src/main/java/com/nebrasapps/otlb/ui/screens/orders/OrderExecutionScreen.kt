package com.nebrasapps.otlb.ui.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nebrasapps.otlb.ui.screens.home.viewmodel.HomeViewModel
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderExecutionScreen(
    orderId: String,
    onOrderCompleted: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    var executionStatus by remember { mutableStateOf("pickup") } // pickup, delivering, arrived
    var photoCaptured by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("تنفيذ الطلب الجاري", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress tracker
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StepIndicator(label = "استلام", isActive = executionStatus == "pickup", isCompleted = executionStatus != "pickup")
                StepIndicator(label = "توصيل", isActive = executionStatus == "delivering", isCompleted = executionStatus == "arrived")
                StepIndicator(label = "تسليم", isActive = executionStatus == "arrived", isCompleted = false)
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            if (executionStatus == "pickup") {
                Text(text = "يرجى تصوير الطلب عند الاستلام", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TechDark)
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(TechLightGrey.copy(0.3f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoCaptured) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(64.dp))
                    } else {
                        IconButton(onClick = { photoCaptured = true }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Capture", modifier = Modifier.size(48.dp), tint = TechGrey)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = { 
                        executionStatus = "delivering" 
                        viewModel.updateOrderStatus(orderId, "picked_up", "mock_photo_url")
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = photoCaptured,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("تم الاستلام، بدء التوصيل", fontWeight = FontWeight.Bold)
                }
            } else if (executionStatus == "delivering") {
                Text(text = "أنت الآن في طريقك للعميل", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TechDark)
                Spacer(modifier = Modifier.height(16.dp))
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(80.dp))
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = { executionStatus = "arrived" },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("وصلت لموقع العميل", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(text = "تم الوصول!", fontSize = 22.sp, fontWeight = FontWeight.Black, color = BrandPrimary)
                Text(text = "يرجى تسليم الطلب للعميل وإنهاء المهمة", color = TechGrey)
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = {
                        viewModel.updateOrderStatus(orderId, "delivered")
                        onOrderCompleted()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("إنهاء الطلب وتأكيد التسليم", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StepIndicator(label: String, isActive: Boolean, isCompleted: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    if (isCompleted) BrandPrimary else if (isActive) BrandPrimary.copy(0.2f) else TechLightGrey,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            } else {
                // Placeholder
            }
        }
        Text(text = label, fontSize = 10.sp, color = if (isActive || isCompleted) BrandPrimary else TechGrey, modifier = Modifier.padding(top = 4.dp))
    }
}
