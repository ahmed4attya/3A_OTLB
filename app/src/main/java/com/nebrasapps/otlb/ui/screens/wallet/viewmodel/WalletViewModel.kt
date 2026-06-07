package com.nebrasapps.otlb.ui.screens.wallet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebrasapps.otlb.domain.model.User
import com.nebrasapps.otlb.domain.repository.AuthRepository
import com.nebrasapps.otlb.ui.screens.wallet.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState

    // RESET: Transactions list is now empty for a fresh experience
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    init {
        observeUser()
    }

    private fun observeUser() {
        authRepository.getCurrentUser()?.let { current ->
            viewModelScope.launch {
                authRepository.observeUser(current.uid).collectLatest {
                    // RESET: Default balance is 0.00
                    _userState.value = it?.copy(walletBalance = it.walletBalance ?: 0.0) ?: User(walletBalance = 0.0)
                }
            }
        }
    }
}
