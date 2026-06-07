package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.nebrasapps.otlb.data.repositories.RideRepository
import kotlinx.coroutines.launch

sealed class RideStatus {
    object Idle : RideStatus()
    object Searching : RideStatus()
    data class DriverAssigned(val driverId: String, val driverInfo: Map<String, Any>?) : RideStatus()
    data class OnBoard(val driverId: String) : RideStatus()
    data class Completed(val rideId: String) : RideStatus()
    data class Error(val message: String) : RideStatus()
}

class RiderHomeViewModel(
    private val rideRepository: RideRepository = RideRepository()
) : ViewModel() {
    private val _rideStatus = MutableLiveData<RideStatus>(RideStatus.Idle)
    val rideStatus: LiveData<RideStatus> = _rideStatus

    private var currentDriverId: String? = null

    fun requestRide(pickupLatLng: LatLng, destinationLatLng: LatLng?, serviceType: String, pickupAddr: String, dropAddr: String) {
        viewModelScope.launch {
            _rideStatus.value = RideStatus.Searching

            // Implement radius expansion logic (1km, 2km... up to 10km)
            var radius = 1
            var driverFound = false

            while (radius <= 10 && !driverFound) {
                // This is a simplified version of the original logic
                // In a real app, we'd use a callback or Flow for the GeoQuery
                rideRepository.getClosestDriver(pickupLatLng, radius) { driverId ->
                    if (driverId != null) {
                        currentDriverId = driverId
                        driverFound = true
                        viewModelScope.launch {
                            rideRepository.sendPushToDriver(driverId, pickupAddr, dropAddr, serviceType)
                            observeDriverResponse(driverId)
                        }
                    }
                }
                if (!driverFound) radius++
            }

            if (!driverFound) {
                _rideStatus.value = RideStatus.Error("No drivers found in your area")
            }
        }
    }

    private fun observeDriverResponse(driverId: String) {
        rideRepository.observeDriverRequest(driverId) { info ->
            val status = info?.get("status")?.toString() ?: ""
            when (status) {
                "accepted" -> _rideStatus.value = RideStatus.DriverAssigned(driverId, info)
                "PickUp Done" -> _rideStatus.value = RideStatus.OnBoard(driverId)
                "rejected" -> {
                    _rideStatus.value = RideStatus.Error("Driver rejected the request")
                    currentDriverId = null
                }
            }
        }
    }

    fun cancelRide() {
        viewModelScope.launch {
            currentDriverId?.let {
                rideRepository.cancelRide(it)
            }
            _rideStatus.value = RideStatus.Idle
            currentDriverId = null
        }
    }

    fun endRide(pickup: String, destination: String, service: String, pickupLatLng: LatLng?, destinationLatLng: LatLng?) {
        viewModelScope.launch {
            rideRepository.recordRide("Completed", pickup, destination, service, pickupLatLng, destinationLatLng)
            _rideStatus.value = RideStatus.Idle
            currentDriverId = null
        }
    }
}
