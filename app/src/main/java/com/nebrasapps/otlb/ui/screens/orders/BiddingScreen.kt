package com.nebrasapps.otlb.ui.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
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
import com.nebrasapps.otlb.domain.model.Bid
import com.nebrasapps.otlb.ui.screens.home.viewmodel.HomeViewModel
import com.nebrasapps.otlb.ui.theme.*
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiddingScreen(
    orderId: String,
    isCustomer: Boolean,
    onBackClick: () -> Unit,
    onAcceptBid: (driverId: String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val order by viewModel.currentOrder.collectAsState()
    
    // Use an effect to observe the order
    LaunchedEffect(orderId) {
        viewModel.observeOrder(orderId)
    }

    // Auto-navigate if order is accepted (for customer)
    LaunchedEffect(order?.status) {
        if (isCustomer && order?.status == "accepted") {
            onAcceptBid(order?.driverId ?: "")
        }
    }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isCustomer) "عروض المناديب" else "تقديم عرض", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(20.dp)
        ) {
            if (isCustomer) {
                Text(
                    text = "بانتظار عروض المناديب...",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TechDark
                )
                    Text(
                        text = "سيظهر هنا المناديب المستعدون لتوصيل طلبك",
                        fontSize = 13.sp,
                        color = TechGrey
                    )
                    
                    if (order?.status == "price_proposed") {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandPrimary.copy(0.1f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("تلقيت عرضاً جديداً من المندوب", fontWeight = FontWeight.Bold, color = BrandPrimary)
                                Text("السعر المقترح: ${order?.price} ريال", fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.acceptBid(orderId, order?.driverId ?: "") }) {
                                        Text("قبول السعر")
                                    }
                                    OutlinedButton(onClick = { /* negotiation logic */ }) {
                                        Text("تعديل")
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                
                val bidsList = order?.bids?.values?.toList() ?: emptyList()
                
                if (bidsList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bidsList) { bid ->
                            BidCard(bid = bid, onAccept = { 
                                viewModel.acceptBid(orderId, bid.driverId)
                                onAcceptBid(bid.driverId)
                            })
                        }
                    }
                }
            } else {
                var myOffer by remember { mutableStateOf("20") }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "تقديم عرض سعر المندوب", fontSize = 22.sp, fontWeight = FontWeight.Black, color = TechDark)
                    Text(text = "ادخل السعر الذي تراه مناسباً للتوصيل", fontSize = 14.sp, color = TechGrey)
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { myOffer = (myOffer.toInt() + 2).toString() }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimary)
                        }
                        Text(text = myOffer, fontSize = 48.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 24.dp))
                        IconButton(onClick = { if (myOffer.toInt() > 5) myOffer = (myOffer.toInt() - 2).toString() }) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = BrandError)
                        }
                    }
                    Text("ريال سعودي")
                    
                    Spacer(modifier = Modifier.height(60.dp))
                    
                    Button(
                        onClick = { 
                            viewModel.submitBid(orderId, myOffer.toDouble())
                            onBackClick() 
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                    ) {
                        Text("إرسال العرض للعميل", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BidCard(bid: Bid, onAccept: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, TechLightGrey.copy(0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(60.dp).clip(CircleShape).background(TechLightGrey)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = bid.driverName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TechDark)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD32B), modifier = Modifier.size(14.dp))
                    Text(text = " ${bid.driverRating}", fontSize = 12.sp, color = TechGrey)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = bid.eta, fontSize = 12.sp, color = BrandPrimary, fontWeight = FontWeight.Bold)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "${bid.price} ريال", fontWeight = FontWeight.Black, fontSize = 20.sp, color = BrandPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onAccept,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("قبول", fontSize = 12.sp)
                }
            }
        }
    }
}
