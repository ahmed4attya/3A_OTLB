package com.nebrasapps.otlb.ui.screens.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nebrasapps.otlb.ui.screens.wallet.viewmodel.WalletViewModel
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    onBackClick: () -> Unit,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    viewModel: WalletViewModel = hiltViewModel()
) {
    val user by viewModel.userState.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("المحفظة الرقمية", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Premium Balance Card (3A Unique)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(PrimaryGradient))
                        .padding(24.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(text = "الرصيد المتاح", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "%.2f".format(user?.walletBalance ?: 0.0),
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = " ريال",
                                fontSize = 18.sp,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                    }
                    Text(
                        text = "3A Pay",
                        modifier = Modifier.align(Alignment.TopEnd),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }

            // Quick Finance Actions
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FinanceActionBtn(
                    label = "شحن",
                    icon = Icons.Default.Add,
                    color = BrandPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onDepositClick
                )
                FinanceActionBtn(
                    label = "سحب",
                    icon = Icons.Default.VerticalAlignBottom,
                    color = BrandAccent,
                    modifier = Modifier.weight(1f),
                    onClick = onWithdrawClick
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(text = "آخر المعاملات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TechDark)

            if (transactions.isEmpty()) {
                EmptyTransactions()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(transactions) { tx ->
                        TransactionRow(tx)
                    }
                }
            }
        }
    }
}

@Composable
fun FinanceActionBtn(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = TechDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction) {
    val isIn = tx.amount > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(if (isIn) BrandPrimary.copy(0.1f) else BrandError.copy(0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                contentDescription = null,
                tint = if (isIn) BrandPrimary else BrandError,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tx.title, fontWeight = FontWeight.Bold, color = TechDark, fontSize = 14.sp)
            Text(text = tx.date, color = TechGrey, fontSize = 12.sp)
        }
        Text(
            text = "${if (isIn) "+" else ""}${tx.amount} ريال",
            fontWeight = FontWeight.ExtraBold,
            color = if (isIn) BrandPrimary else BrandError
        )
    }
}

@Composable
fun EmptyTransactions() {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = TechLightGrey)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "لا توجد معاملات مالية حتى الآن", color = TechGrey, fontSize = 14.sp)
    }
}

data class Transaction(val id: String, val title: String, val amount: Double, val date: String, val type: TransactionType)
enum class TransactionType { DEPOSIT, WITHDRAWAL, FEE, REFUND }
