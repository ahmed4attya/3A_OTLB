package com.nebrasapps.otlb.domain.repository

import com.nebrasapps.otlb.domain.model.UserLocation
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getLocationUpdates(): Flow<UserLocation>
    suspend fun updateLocationInFirebase(userId: String, location: UserLocation)
    fun observeDriverLocation(driverId: String): Flow<UserLocation?>
}
