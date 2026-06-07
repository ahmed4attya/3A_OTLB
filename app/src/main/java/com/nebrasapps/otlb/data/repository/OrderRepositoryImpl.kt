package com.nebrasapps.otlb.data.repository

import com.google.firebase.database.*
import com.nebrasapps.otlb.domain.model.Bid
import com.nebrasapps.otlb.domain.model.Order
import com.nebrasapps.otlb.domain.repository.OrderRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val db: FirebaseDatabase
) : OrderRepository {

    override fun getPendingOrders(): Flow<List<Order>> = callbackFlow {
        val ref = db.getReference("Orders").orderByChild("status").equalTo("pending")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val orders = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                trySend(orders)
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override fun getMyOrders(userId: String, isDriver: Boolean): Flow<List<Order>> = callbackFlow {
        val ref = db.getReference("Orders")
        val query = if (isDriver) ref.orderByChild("driverId").equalTo(userId)
                    else ref.orderByChild("customerId").equalTo(userId)
                    
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val orders = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                trySend(orders)
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override suspend fun createOrder(order: Order): Result<String> {
        return try {
            val ref = db.getReference("Orders").push()
            val orderWithId = order.copy(id = ref.key ?: "")
            ref.setValue(orderWithId).await()
            Result.success(orderWithId.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitBid(orderId: String, bid: Bid): Result<Unit> {
        return try {
            db.getReference("Orders").child(orderId).child("bids").child(bid.driverId).setValue(bid).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptBid(orderId: String, driverId: String): Result<Unit> {
        return try {
            val orderRef = db.getReference("Orders").child(orderId)
            val snapshot = orderRef.get().await()
            val order = snapshot.getValue(Order::class.java) ?: return Result.failure(Exception("Order not found"))
            
            val selectedBid = order.bids[driverId] ?: return Result.failure(Exception("Bid not found"))
            
            val updates = mapOf(
                "status" to "accepted",
                "driverId" to driverId,
                "price" to selectedBid.price
            )
            orderRef.updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptOrder(orderId: String, driverId: String): Result<Unit> {
        return try {
            val updates = mapOf(
                "status" to "accepted",
                "driverId" to driverId
            )
            db.getReference("Orders").child(orderId).updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String, photoUrl: String?): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>("status" to status)
            photoUrl?.let { updates["pickupPhotoUrl"] = it }
            db.getReference("Orders").child(orderId).updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeOrder(orderId: String): Flow<Order?> = callbackFlow {
        val ref = db.getReference("Orders").child(orderId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(Order::class.java))
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(null)
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}
