package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.nebrasapps.otlb.data.repositories.AuthRepository
import com.nebrasapps.otlb.data.repositories.UserRepository
import com.nebrasapps.otlb.storage.SharedData
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val role: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {
    private val _loginState = MutableLiveData<LoginState>(LoginState.Idle)
    val loginState: LiveData<LoginState> = _loginState

    fun login(email: String, password: String) {
        android.util.Log.d("LoginViewModel", "Login attempt for $email")
        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val authResult = authRepository.signIn(email, password)
                val user = authResult.user
                if (user != null) {
                    android.util.Log.d("LoginViewModel", "Auth success for ${user.uid}")
                    
                    val isCustomer = userRepository.verifyCustomerRole(user.uid)
                    if (isCustomer) {
                        SharedData.savePref("role", "customer")
                        _loginState.value = LoginState.Success("customer")
                        return@launch
                    }

                    val isDriver = userRepository.verifyDriverRole(user.uid)
                    if (isDriver) {
                        SharedData.savePref("role", "driver")
                        _loginState.value = LoginState.Success("driver")
                        return@launch
                    }

                    // If neither
                    authRepository.signOut()
                    _loginState.value = LoginState.Error("المستخدم موجود ولكن لم يتم العثور على بياناته في قاعدة البيانات. تأكد من إعدادات الحماية (Rules) في Firebase.")
                } else {
                    android.util.Log.e("LoginViewModel", "User null after auth")
                    _loginState.value = LoginState.Error("User not found")
                }
            } catch (e: Exception) {
                android.util.Log.e("LoginViewModel", "Auth failed: ${e.message}")
                _loginState.value = LoginState.Error("Invalid credentials: ${e.localizedMessage}")
            }
        }
    }
}
