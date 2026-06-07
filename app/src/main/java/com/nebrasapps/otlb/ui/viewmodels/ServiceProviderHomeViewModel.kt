package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nebrasapps.otlb.data.repositories.RideRepository
import kotlinx.coroutines.launch

sealed class ServiceProviderStatus {
    object Idle : ServiceProviderStatus()
    object Available : ServiceProviderStatus()
    data class RequestReceived(val customerId: String, val customerInfo: Map<String, Any>?, val requestDetails: Map<String, Any>?) : ServiceProviderStatus()
    data class RideAccepted(val customerId: String, val rideDetails: Map<String, Any>?) : ServiceProviderStatus()
    data class RideInProgress(val customerId: String, val rideDetails: Map<String, Any>?) : ServiceProviderStatus()
    data class Error(val message: String) : ServiceProviderStatus()
}

class ServiceProviderHomeViewModel(
    private val rideRepository: RideRepository = RideRepository()
) : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid ?: ""

    private val _status = MutableLiveData<ServiceProviderStatus>(ServiceProviderStatus.Idle)
    val status: LiveData<ServiceProviderStatus> = _status

    fun setAvailability(available: Boolean, location: android.location.Location? = null) {
        viewModelScope.launch {
            rideRepository.setDriverAvailability(userId, available, location)
            _status.value = if (available) ServiceProviderStatus.Available else ServiceProviderStatus.Idle
        }
    }

    fun checkOnlineStatus() {
        rideRepository.getDriverAvailability(userId) { available ->
            _status.postValue(if (available) ServiceProviderStatus.Available else ServiceProviderStatus.Idle)
        }
    }

    fun observeRequests() {
        rideRepository.observeDriverRequest(userId) { info ->
            if (info == null) {
                _status.postValue(ServiceProviderStatus.Idle)
                return@observeDriverRequest
            }

            val customerId = info["customerRideId"]?.toString() ?: ""
            if (customerId.isEmpty()) return@observeDriverRequest

            val rideStatus = info["status"]?.toString() ?: ""
            when (rideStatus) {
                "Pending" -> _status.postValue(ServiceProviderStatus.RequestReceived(customerId, null, info))
                "accepted" -> _status.postValue(ServiceProviderStatus.RideAccepted(customerId, info))
                "PickUp Done" -> _status.postValue(ServiceProviderStatus.RideInProgress(customerId, info))
                "rejected" -> _status.postValue(ServiceProviderStatus.Idle)
                "Completed" -> _status.postValue(ServiceProviderStatus.Idle)
            }
        }
    }

    fun acceptRide(customerId: String, rideDetails: Map<String, Any>) {
        viewModelScope.launch {
            rideRepository.acceptRide(userId, customerId, rideDetails)
            _status.value = ServiceProviderStatus.RideAccepted(customerId, rideDetails)
        }
    }

    fun rejectRide(customerId: String) {
        viewModelScope.launch {
            rideRepository.rejectRide(userId, customerId)
            _status.value = ServiceProviderStatus.Idle
        }
    }

    fun updateRideStatus(status: String, distance: String, duration: String) {
        viewModelScope.launch {
            rideRepository.updateRideStatus(userId, status, distance, duration)
        }
    }

    fun completeRide(customerId: String) {
        viewModelScope.launch {
            rideRepository.completeRide(userId, customerId)
            _status.value = ServiceProviderStatus.Idle
        }
    }
}
