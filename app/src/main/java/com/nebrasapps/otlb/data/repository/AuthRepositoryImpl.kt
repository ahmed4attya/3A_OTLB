package com.nebrasapps.otlb.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.nebrasapps.otlb.domain.model.User
import com.nebrasapps.otlb.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseDatabase
) : AuthRepository {

    override fun login(email: String, password: String): Flow<Result<User>> = flow {
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("User not found")
            
            var user: User? = null
            
            // Catch permission denied here too
            try {
                val customerSnapshot = db.getReference("Users/Customers").child(uid).get().await()
                if (customerSnapshot.exists()) {
                    val map = customerSnapshot.value as? Map<String, Any>
                    user = User(
                        uid = uid,
                        name = map?.get("name")?.toString() ?: "",
                        email = email,
                        role = "customer",
                        phone = map?.get("phone")?.toString() ?: ""
                    )
                } else {
                    val driverSnapshot = db.getReference("Users/Drivers").child(uid).get().await()
                    if (driverSnapshot.exists()) {
                        val map = driverSnapshot.value as? Map<String, Any>
                        user = User(
                            uid = uid,
                            name = map?.get("name")?.toString() ?: "",
                            email = email,
                            role = "driver",
                            phone = map?.get("phone")?.toString() ?: "",
                            profileImageUrl = map?.get("profileImageUrl")?.toString() ?: "",
                            walletBalance = (map?.get("walletBalance") as? Number)?.toDouble() ?: 0.0
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "DB Fetch failed: ${e.message}")
            }

            if (user != null) {
                emit(Result.success(user))
            } else {
                emit(Result.failure(Exception("المستخدم موجود ولكن لم يتم العثور على بياناته. تأكد من إعدادات الحماية (Rules) في Firebase.")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun signUp(user: User, password: String): Flow<Result<User>> = flow {
        try {
            android.util.Log.d("AuthRepository", "Starting Sign Up for ${user.email}")
            val result = auth.createUserWithEmailAndPassword(user.email, password).await()
            val uid = result.user?.uid ?: throw Exception("Sign up failed: No UID returned")
            val finalUser = user.copy(uid = uid)
            
            android.util.Log.d("AuthRepository", "Firebase Auth Success, UID: $uid. Writing to DB...")
            
            // Separate nodes for better security rules management
            val path = if (user.role == "customer") "Users/Customers" else "Users/Drivers"
            
            try {
                db.getReference(path).child(uid).setValue(finalUser).await()
                android.util.Log.d("AuthRepository", "DB Write Success for $uid")
                emit(Result.success(finalUser))
            } catch (dbEx: Exception) {
                android.util.Log.e("AuthRepository", "DB Write Failed: ${dbEx.message}")
                // If DB write fails, we should probably delete the auth user to allow retrying
                // but for now let's just report the error clearly
                throw Exception("تم إنشاء الحساب ولكن فشل حفظ البيانات: ${dbEx.message}. تأكد من صلاحيات قاعدة البيانات.")
            }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Sign Up Error: ${e.message}")
            emit(Result.failure(e))
        }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun getCurrentUser(): User? {
        return auth.currentUser?.let { 
            User(uid = it.uid, email = it.email ?: "")
        }
    }

    override fun observeUser(uid: String): Flow<User?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    trySend(snapshot.getValue(User::class.java))
                }
            }
            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("AuthRepository", "Observe User Cancelled: ${error.message}")
            }
        }
        
        val customerRef = db.getReference("Users/Customers").child(uid)
        val driverRef = db.getReference("Users/Drivers").child(uid)
        
        customerRef.addValueEventListener(listener)
        driverRef.addValueEventListener(listener)
        
        awaitClose { 
            customerRef.removeEventListener(listener)
            driverRef.removeEventListener(listener)
        }
    }
}
