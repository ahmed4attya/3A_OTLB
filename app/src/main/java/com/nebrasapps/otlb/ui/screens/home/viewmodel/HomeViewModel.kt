package com.nebrasapps.otlb.ui.screens.home.viewmodel

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebrasapps.otlb.domain.model.Bid
import com.nebrasapps.otlb.domain.model.Order
import com.nebrasapps.otlb.domain.model.User
import com.nebrasapps.otlb.domain.model.UserLocation
import com.nebrasapps.otlb.domain.repository.AuthRepository
import com.nebrasapps.otlb.domain.repository.LocationRepository
import com.nebrasapps.otlb.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val locationRepository: LocationRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState

    private val _isOnline = MutableStateFlow(com.nebrasapps.otlb.storage.SharedData.getPref("is_online", false))
    val isOnline: StateFlow<Boolean> = _isOnline

    private val _currentLocation = MutableStateFlow<UserLocation?>(null)
    val currentLocation: StateFlow<UserLocation?> = _currentLocation

    private val _pendingOrders = MutableStateFlow<List<Order>>(emptyList())
    val pendingOrders: StateFlow<List<Order>> = _pendingOrders

    private val _orderCreationState = MutableStateFlow<Boolean>(false) // isPosting
    val orderCreationState: StateFlow<Boolean> = _orderCreationState

    private val _currentOrder = MutableStateFlow<Order?>(null)
    val currentOrder: StateFlow<Order?> = _currentOrder

    init {
        observeCurrentUser()
        observePendingOrders()
        startLocationUpdates()
    }

    private fun observeCurrentUser() {
        val current = authRepository.getCurrentUser()
        if (current != null) {
            viewModelScope.launch {
                authRepository.observeUser(current.uid).collectLatest { user ->
                    _userState.value = user
                }
            }
        }
    }

    private fun observePendingOrders() {
        viewModelScope.launch {
            orderRepository.getPendingOrders().collectLatest { orders ->
                _pendingOrders.value = orders
            }
        }
    }

    private fun startLocationUpdates() {
        viewModelScope.launch {
            locationRepository.getLocationUpdates().collectLatest { location ->
                _currentLocation.value = location
                _userState.value?.uid?.let { uid ->
                    if (_isOnline.value) {
                        locationRepository.updateLocationInFirebase(uid, location)
                    }
                }
            }
        }
    }

    fun createOrder(order: Order, onSuccess: (String) -> Unit) {
        if (order.customerId.isEmpty()) {
            Log.e("HomeViewModel", "Cannot create order: Customer ID is empty! User state: ${_userState.value}")
            return
        }
        Log.d("HomeViewModel", "Creating Order in Repository: $order")
        _orderCreationState.value = true
        viewModelScope.launch {
            val result = orderRepository.createOrder(order)
            _orderCreationState.value = false
            result.onSuccess { 
                Log.d("HomeViewModel", "Order Created Successfully in Firebase: $it")
                onSuccess(it) 
            }.onFailure {
                Log.e("HomeViewModel", "Order Creation Failed in Repository: ${it.message}")
                it.printStackTrace()
            }
        }
    }

    fun submitBid(orderId: String, price: Double) {
        val user = _userState.value ?: return
        val bid = Bid(
            driverId = user.uid,
            driverName = user.name,
            driverRating = user.rating,
            driverImage = user.profileImageUrl,
            price = price,
            eta = "10 mins" // Mock ETA
        )
        viewModelScope.launch {
            orderRepository.submitBid(orderId, bid)
        }
    }

    fun acceptBid(orderId: String, driverId: String) {
        viewModelScope.launch {
            orderRepository.acceptBid(orderId, driverId)
        }
    }

    fun acceptOrder(orderId: String) {
        val driverId = _userState.value?.uid ?: return
        viewModelScope.launch {
            orderRepository.acceptOrder(orderId, driverId)
        }
    }

    fun updateOrderStatus(orderId: String, status: String, photoUrl: String? = null) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, status, photoUrl)
        }
    }

    fun toggleOnlineStatus(online: Boolean) {
        _isOnline.value = online
        com.nebrasapps.otlb.storage.SharedData.savePref("is_online", online)
        
        // Update firebase immediately
        _currentLocation.value?.let { location ->
            _userState.value?.uid?.let { uid ->
                viewModelScope.launch {
                    if (online) {
                        locationRepository.updateLocationInFirebase(uid, location)
                    }
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun observeOrder(orderId: String) {
        viewModelScope.launch {
            orderRepository.observeOrder(orderId).collectLatest { order ->
                _currentOrder.value = order
            }
        }
    }
}
