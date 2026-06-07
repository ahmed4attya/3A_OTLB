package com.nebrasapps.otlb.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nebrasapps.otlb.ui.theme.*

@Composable
fun AppDrawer(
    userName: String,
    profileImageUrl: String,
    successRate: String,
    totalDeliveries: Int,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.fillMaxHeight().width(310.dp),
        drawerContainerColor = BrandBackground,
        drawerShape = RoundedCornerShape(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Dashboard Header (3A Unique)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Brush.verticalGradient(listOf(BrandPrimary, BrandSecondary)))
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    AsyncImage(
                        model = profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = userName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                    Text(
                        text = "الملف الشخصي >",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.clickable { onNavigate("profile") }
                    )
                }
            }

            // Performance Dashboard (Reset for New User)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PerformanceItem("النجاح", successRate)
                Divider(modifier = Modifier.height(40.dp).width(1.dp), color = TechLightGrey)
                PerformanceItem("الطلبات", totalDeliveries.toString())
            }

            // Interactive Navigation Menu
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                MenuDivider("العمليات")
                DrawerMenuItem("توصيلاتي", Icons.Default.LocalShipping) { onNavigate("history") }
                DrawerMenuItem("رصيد المحفظة", Icons.Default.AccountBalanceWallet) { onNavigate("wallet") }
                DrawerMenuItem("الحسابات البنكية", Icons.Default.AccountBalance) { onNavigate("bank") }
                
                MenuDivider("المساعدة")
                DrawerMenuItem("الإشعارات", Icons.Default.Notifications) { onNavigate("notifications") }
                DrawerMenuItem("الدعم الفني", Icons.Default.HeadsetMic) { onNavigate("support") }
                DrawerMenuItem("الإعدادات", Icons.Default.Settings) { onNavigate("settings") }
            }
            
            // Footer
            Column(modifier = Modifier.padding(24.dp)) {
                Divider(color = TechLightGrey)
                Spacer(modifier = Modifier.height(16.dp))
                DrawerMenuItem("تسجيل الخروج", Icons.Default.Logout, textColor = BrandError) { onLogout() }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "3A Premium Delivery v1.0",
                    fontSize = 11.sp,
                    color = TechGrey,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PerformanceItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 12.sp, color = TechGrey)
        Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TechDark)
    }
}

@Composable
fun MenuDivider(label: String) {
    Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TechGrey,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun DrawerMenuItem(
    label: String,
    icon: ImageVector,
    textColor: Color = TechDark,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TechGrey, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
