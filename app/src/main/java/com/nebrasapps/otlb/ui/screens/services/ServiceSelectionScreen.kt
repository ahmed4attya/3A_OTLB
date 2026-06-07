package com.nebrasapps.otlb.ui.screens.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.theme.BrandPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceSelectionScreen(
    isDriver: Boolean = true,
    onNextClick: (List<String>) -> Unit
) {
    val services = if (isDriver) {
        listOf(
            ServiceItem("اطلب اي شئ", "delivery"),
            ServiceItem("سلّم واستلم", "courier"),
            ServiceItem("تعبئة غاز فورية", "gas"),
            ServiceItem("سيارة حوض", "truck")
        )
    } else {
        listOf(
            ServiceItem("توصيل مطاعم", "restaurants"),
            ServiceItem("أدوية وصيدلية", "pharmacy"),
            ServiceItem("مواد غذائية", "grocery"),
            ServiceItem("خدمات عامة", "general")
        )
    }
    
    val selectedServices = remember { mutableStateListOf<String>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isDriver) "انضم إلى فريق 3A" else "اهتماماتك في 3A",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        },
        bottomBar = {
            Button(
                onClick = { onNextClick(selectedServices.toList()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(if (isDriver) "بدء العمل" else "حفظ والمتابعة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            if (isDriver) {
                // Video Tutorial Card
                Card(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleOutline,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(40.dp)
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "فيديو تعليمي (كيف توصل طلب)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            TextButton(onClick = { /* Open YouTube */ }) {
                                Text("مشاهدة على يوتيوب >", color = BrandPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            
            Text(
                text = if (isDriver) "فضلاً قم بتحديد الخدمات التي تستطيع تقديمها" else "اختر الخدمات التي تهمك لتخصيص تجربتك",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(services) { service ->
                    ServiceRow(
                        service = service,
                        isSelected = selectedServices.contains(service.id),
                        onToggle = {
                            if (selectedServices.contains(service.id)) selectedServices.remove(service.id)
                            else selectedServices.add(service.id)
                        }
                    )
                }
            }
        }
    }
}

data class ServiceItem(val name: String, val id: String)

@Composable
fun ServiceRow(service: ServiceItem, isSelected: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Switch(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = BrandPrimary
                )
            )
            
            Text(text = service.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}
