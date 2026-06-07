package com.nebrasapps.otlb.ui.screens.orders.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.nebrasapps.otlb.domain.model.Order
import com.nebrasapps.otlb.domain.repository.LocationRepository
import com.nebrasapps.otlb.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _order = MutableStateFlow<Order?>(null)
    val order: StateFlow<Order?> = _order

    private val _driverLocation = MutableStateFlow<LatLng?>(null)
    val driverLocation: StateFlow<LatLng?> = _driverLocation

    fun startTracking(orderId: String) {
        viewModelScope.launch {
            orderRepository.observeOrder(orderId).collectLatest { updatedOrder ->
                _order.value = updatedOrder
                updatedOrder?.driverId?.let { driverId ->
                    observeDriverLocation(driverId)
                }
            }
        }
    }

    private fun observeDriverLocation(driverId: String) {
        viewModelScope.launch {
            locationRepository.observeDriverLocation(driverId).collectLatest { location ->
                location?.let {
                    _driverLocation.value = LatLng(it.latitude, it.longitude)
                }
            }
        }
    }
}
