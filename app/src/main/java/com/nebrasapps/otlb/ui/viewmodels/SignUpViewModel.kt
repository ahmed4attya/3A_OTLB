package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import androidx.lifecycle.viewModelScope
import com.nebrasapps.otlb.pojo.Services
import com.nebrasapps.otlb.storage.SharedData
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class SignUpState {
    object Idle : SignUpState()
    object Loading : SignUpState()
    data class Success(val role: String) : SignUpState()
    data class Error(val message: String) : SignUpState()
}

class SignUpViewModel : ViewModel() {
    private val mAuth = FirebaseAuth.getInstance()
    private val _signUpState = MutableLiveData<SignUpState>(SignUpState.Idle)
    val signUpState: LiveData<SignUpState> = _signUpState

    fun signUp(name: String, mobile: String, email: String, password: String, role: String, serviceId: String) {
        android.util.Log.d("SignUpViewModel", "SignUp attempt for $email")
        _signUpState.value = SignUpState.Loading

        if (email.isEmpty() || password.isEmpty() || name.isEmpty() || mobile.isEmpty()) {
            _signUpState.value = SignUpState.Error("Please fill all fields")
            return
        }

        viewModelScope.launch {
            try {
                val authResult = mAuth.createUserWithEmailAndPassword(email, password).await()
                val userId = authResult.user?.uid
                if (userId != null) {
                    saveUserToDatabase(userId, name, mobile, role, serviceId)
                } else {
                    _signUpState.value = SignUpState.Error("User creation failed")
                }
            } catch (e: Exception) {
                _signUpState.value = SignUpState.Error(e.localizedMessage ?: "Sign up failed")
            }
        }
    }

    private suspend fun saveUserToDatabase(userId: String, name: String, mobile: String, role: String, serviceId: String) {
        try {
            val path = if (role == "customer") "Users/Customers" else "Users/Drivers"
            val userDb = FirebaseDatabase.getInstance().getReference(path).child(userId)

            val userInfo = mutableMapOf<String, Any>(
                "name" to name,
                "phone" to mobile
            )
            if (role == "driver") {
                userInfo["service"] = serviceId
            }

            userDb.setValue(userInfo).await()
            
            SharedData.savePref("name", name)
            SharedData.savePref("role", role)
            _signUpState.value = SignUpState.Success(role)
        } catch (e: Exception) {
            _signUpState.value = SignUpState.Error("Failed to save user data: ${e.message}")
        }
    }
}
