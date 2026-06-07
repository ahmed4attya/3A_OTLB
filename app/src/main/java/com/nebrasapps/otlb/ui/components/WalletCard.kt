package com.nebrasapps.otlb.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.theme.BrandPrimary

@Composable
fun WalletBalanceCard(
    balance: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1))
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "3A",
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                color = BrandPrimary.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.TopStart)
            )
            
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "رصيد محفظتك",
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "%.2f".format(balance),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ريال",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WalletActionButtons(
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onDepositClick,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
        ) {
            Text(text = "شحن الرصيد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Button(
            onClick = onWithdrawClick,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300))
        ) {
            Text(text = "سحب الرصيد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
