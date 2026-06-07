package com.nebrasapps.otlb.data.repositories

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db = FirebaseDatabase.getInstance().reference

    suspend fun verifyCustomerRole(userId: String): Boolean {
        return try {
            val task = db.child("Users/Customers").child(userId).get()
            val snapshot = task.await()
            val exists = snapshot.exists()
            android.util.Log.d("UserRepository", "Customer check for $userId: exists=$exists")
            exists
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error verifying customer role: ${e.message}")
            false
        }
    }

    suspend fun verifyDriverRole(userId: String): Boolean {
        return try {
            val task = db.child("Users/Drivers").child(userId).get()
            val snapshot = task.await()
            val exists = snapshot.exists()
            android.util.Log.d("UserRepository", "Driver check for $userId: exists=$exists")
            exists
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error verifying driver role: ${e.message}")
            false
        }
    }
}
