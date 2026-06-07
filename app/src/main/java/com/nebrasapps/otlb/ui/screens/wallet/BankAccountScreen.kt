package com.nebrasapps.otlb.ui.screens.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankAccountScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("الحسابات البنكية", fontWeight = FontWeight.Bold) },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Empty State (New User Ready)
            Icon(
                Icons.Default.AccountBalance,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = TechLightGrey
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "لم يتم إضافة حسابات بنكية",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TechDark
            )
            Text(
                text = "قم بإضافة حسابك البنكي لتتمكن من سحب أرباحك بسهولة",
                fontSize = 14.sp,
                color = TechGrey,
                modifier = Modifier.padding(top = 8.dp, bottom = 40.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Button(
                onClick = { /* Navigate to Add Form */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إضافة حساب بنكي جديد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
