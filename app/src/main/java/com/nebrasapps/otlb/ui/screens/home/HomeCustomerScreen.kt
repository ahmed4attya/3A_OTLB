package com.nebrasapps.otlb.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.components.AppDrawer
import com.nebrasapps.otlb.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeCustomerScreen(
    onCategoryClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    userName: String = "مستخدم جديد",
    profileImageUrl: String = ""
) {
    val categories = listOf(
        ServiceCategory("مطاعم", Icons.Default.Restaurant, Color(0xFFFF7675)),
        ServiceCategory("صيدلية", Icons.Default.MedicalServices, Color(0xFF55EFC4)),
        ServiceCategory("غاز", Icons.Default.LocalGasStation, Color(0xFFFAB1A0)),
        ServiceCategory("بقالة", Icons.Default.LocalGroceryStore, Color(0xFF74B9FF)),
        ServiceCategory("طرود", Icons.Default.Inventory, Color(0xFF81ECEC)),
        ServiceCategory("أخرى", Icons.Default.MoreHoriz, Color(0xFFA29BFE))
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                userName = userName,
                profileImageUrl = profileImageUrl,
                successRate = "N/A",
                totalDeliveries = 0,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onLogout = { onNavigate("logout") }
            )
        }
    ) {
        Scaffold(
            containerColor = BrandBackground,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.background(Color.White, CircleShape)) {
                        Icon(Icons.Default.Menu, contentDescription = null, tint = TechDark)
                    }
                    Text(text = "3A", fontSize = 28.sp, fontWeight = FontWeight.Black, color = BrandPrimary, letterSpacing = 2.sp)
                    Row {
                        IconButton(onClick = { onNavigate("notifications") }, modifier = Modifier.background(Color.White, CircleShape)) {
                            Icon(Icons.Outlined.Notifications, contentDescription = null, tint = TechDark)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { onNavigate("chat") }, modifier = Modifier.background(Color.White, CircleShape)) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = TechDark)
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "ماذا تريد أن تطلب اليوم؟",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = TechDark
                )
                Text(
                    text = "تطبيق 3A يوصلك بكل ما تحتاجه",
                    fontSize = 14.sp,
                    color = TechGrey
                )

                Spacer(modifier = Modifier.height(32.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TechGrey)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "ابحث عن متجر أو خدمة...", color = TechGrey.copy(0.6f), fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(text = "التصنيفات الرئيسية", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TechDark)
                
                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(categories) { category ->
                        CategoryCard(category = category, onClick = { onCategoryClick(category.name) })
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(category: ServiceCategory, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() },
        color = Color.White,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, TechLightGrey.copy(0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(category.color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(category.icon, contentDescription = null, tint = category.color, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = category.name, fontWeight = FontWeight.Bold, color = TechDark, fontSize = 15.sp)
        }
    }
}

data class ServiceCategory(val name: String, val icon: ImageVector, val color: Color)
