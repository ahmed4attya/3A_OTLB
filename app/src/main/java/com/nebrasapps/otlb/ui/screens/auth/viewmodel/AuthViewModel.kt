package com.nebrasapps.otlb.ui.screens.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebrasapps.otlb.domain.model.User
import com.nebrasapps.otlb.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repository.login(email, password).collectLatest { result ->
                result.fold(
                    onSuccess = { _authState.value = AuthState.Success(it) },
                    onFailure = { _authState.value = AuthState.Error(it.message ?: "Login failed") }
                )
            }
        }
    }

    fun signUp(name: String, email: String, phone: String, password: String, role: String, address: Map<String, String>) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = User(
                name = name,
                email = email,
                phone = phone,
                role = role,
                city = address["city"] ?: "",
                streetName = address["street"] ?: "",
                buildingNumber = address["building"] ?: ""
            )
            repository.signUp(user, password).collectLatest { result ->
                result.fold(
                    onSuccess = { _authState.value = AuthState.Success(it) },
                    onFailure = { _authState.value = AuthState.Error(it.message ?: "Sign up failed") }
                )
            }
        }
    }
}
