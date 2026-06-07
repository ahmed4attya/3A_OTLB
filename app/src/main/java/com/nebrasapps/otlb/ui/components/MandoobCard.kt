package com.nebrasapps.otlb.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nebrasapps.otlb.ui.theme.*

@Composable
fun MandoobIDCard(
    name: String,
    rating: Double,
    isActive: Boolean,
    profileImageUrl: String,
    issuedDate: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rating.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TechDark
                    )
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD32B),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TechDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isActive) "نشط حالياً" else "غير متاح",
                            fontSize = 12.sp,
                            color = TechGrey
                        )
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isActive) BrandPrimary else BrandError)
                        )
                    }
                }
                
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(TechLightGrey),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = TechLightGrey)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "تاريخ الانضمام", fontSize = 11.sp, color = TechGrey)
                Text(text = issuedDate, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // 3A Unique Branding Element
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandPrimary.copy(0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(text = "3A", fontSize = 24.sp, color = BrandPrimary, fontWeight = FontWeight.Black)
                        Text(text = "PREMIUM DELIVERY", fontSize = 10.sp, color = BrandPrimary, letterSpacing = 1.sp)
                    }
                    Text(text = "OFFICIAL PARTNER", fontSize = 10.sp, color = TechGrey, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
