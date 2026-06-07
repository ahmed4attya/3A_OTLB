package com.nebrasapps.otlb.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nebrasapps.otlb.pojo.DateItem
import com.nebrasapps.otlb.pojo.GeneralItem
import com.nebrasapps.otlb.ui.viewmodels.HistoryState
import com.nebrasapps.otlb.ui.viewmodels.HistoryViewModel

@Composable
fun HistoryScreen() {
    val viewModel: HistoryViewModel = viewModel()
    val historyState by viewModel.historyState.observeAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchUserHistory()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = historyState) {
            is HistoryState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is HistoryState.Empty -> {
                Text("No history available", modifier = Modifier.align(Alignment.Center))
            }
            is HistoryState.Error -> {
                Text("Error: ${state.message}", modifier = Modifier.align(Alignment.Center), color = Color.Red)
            }
            is HistoryState.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.items) { item ->
                        if (item is DateItem) {
                            DateHeader(item)
                        } else if (item is GeneralItem) {
                            RideItem(item)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun DateHeader(item: DateItem) {
    Text(
        text = item.date,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.LightGray)
            .padding(8.dp),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun RideItem(item: GeneralItem) {
    val ride = item.pojoOfJsonArray
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = ride.pickup, fontWeight = FontWeight.Medium)
                Text(text = ride.datetime, style = MaterialTheme.typography.bodySmall)
            }
            Text(text = "Drop: ${ride.drop}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = ride.status,
                color = if (ride.status.equals("Rejected", ignoreCase = true)) Color.Red else Color.Green,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
