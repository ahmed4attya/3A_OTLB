package com.nebrasapps.otlb.domain.repository

import com.nebrasapps.otlb.domain.model.Bid
import com.nebrasapps.otlb.domain.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getPendingOrders(): Flow<List<Order>>
    fun getMyOrders(userId: String, isDriver: Boolean): Flow<List<Order>>
    suspend fun createOrder(order: Order): Result<String>
    suspend fun submitBid(orderId: String, bid: Bid): Result<Unit>
    suspend fun acceptBid(orderId: String, driverId: String): Result<Unit>
    suspend fun acceptOrder(orderId: String, driverId: String): Result<Unit>
    suspend fun updateOrderStatus(orderId: String, status: String, photoUrl: String? = null): Result<Unit>
    fun observeOrder(orderId: String): Flow<Order?>
}
