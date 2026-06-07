package com.nebrasapps.otlb.ui.screens.profile.viewmodel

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

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState

    init {
        observeUser()
    }

    private fun observeUser() {
        authRepository.getCurrentUser()?.let { current ->
            viewModelScope.launch {
                authRepository.observeUser(current.uid).collectLatest {
                    _userState.value = it
                }
            }
        }
    }
}
