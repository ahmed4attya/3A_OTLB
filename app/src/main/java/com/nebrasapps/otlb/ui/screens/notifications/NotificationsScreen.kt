package com.nebrasapps.otlb.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebrasapps.otlb.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit
) {
    // RESET: Empty notifications for new users
    val notifications = emptyList<NotificationItem>()

    Scaffold(
        containerColor = BrandBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("التنبيهات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (notifications.isEmpty()) {
                EmptyNotifications()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(notifications) { notification ->
                        NotificationRow(notification)
                        HorizontalDivider(color = TechLightGrey.copy(alpha = 0.5f), modifier = Modifier.padding(top = 16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyNotifications() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(100.dp).background(BrandPrimary.copy(alpha = 0.05f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.NotificationsNone, contentDescription = null, modifier = Modifier.size(48.dp), tint = TechLightGrey)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "لا توجد تنبيهات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TechDark)
        Text(
            text = "سيتم إرسال تنبيهات لك عند وجود عروض جديدة أو تحديثات على طلباتك",
            fontSize = 14.sp,
            color = TechGrey,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 40.dp, end = 40.dp, top = 8.dp)
        )
    }
}

data class NotificationItem(val title: String, val body: String, val time: String)

@Composable
fun NotificationRow(notification: NotificationItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.End
    ) {
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(text = notification.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TechDark, textAlign = TextAlign.End)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = notification.body, fontSize = 13.sp, color = TechGrey, lineHeight = 18.sp, textAlign = TextAlign.End)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = notification.time, fontSize = 11.sp, color = TechGrey.copy(0.6f), textAlign = TextAlign.End)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).border(1.dp, TechLightGrey, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.NotificationsNone, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
        }
    }
}
