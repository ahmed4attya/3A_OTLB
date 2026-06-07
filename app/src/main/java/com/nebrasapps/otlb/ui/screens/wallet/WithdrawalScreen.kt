package com.nebrasapps.otlb.ui.screens.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.components.WalletBalanceCard
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawalScreen(
    onBackClick: () -> Unit
) {
    var amount by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("سحب الأرباح", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            WalletBalanceCard(balance = 0.0) // Fresh reset balance
            
            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "مبلغ السحب", fontSize = 16.sp, color = TechGrey)
            
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                placeholder = { Text("0.00") },
                suffix = { Text("ريال", color = BrandPrimary, fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(text = "الحساب البنكي المرتبط", fontSize = 16.sp, color = TechGrey)
            
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, TechLightGrey)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "لا يوجد حساب بنكي مرتبط", fontWeight = FontWeight.Bold, color = TechDark)
                    TextButton(onClick = { /* Navigate to Add Bank */ }, modifier = Modifier.align(Alignment.End)) {
                        Text("إضافة حساب الآن", color = BrandPrimary)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { /* Process Withdrawal */ },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                enabled = amount.isNotEmpty()
            ) {
                Text("طلب سحب الأرباح", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
