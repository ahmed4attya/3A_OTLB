package com.nebrasapps.otlb.data.repositories

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val mAuth = FirebaseAuth.getInstance()

    suspend fun signIn(email: String, password: String): AuthResult {
        return mAuth.signInWithEmailAndPassword(email, password).await()
    }

    fun signOut() {
        mAuth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? = mAuth.currentUser
}
