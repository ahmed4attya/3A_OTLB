package com.nebrasapps.otlb.ui.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.android.gms.maps.model.LatLng
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RiderHomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val rideRepository = mockk<com.nebrasapps.otlb.data.repositories.RideRepository>()
    private lateinit var viewModel: RiderHomeViewModel

    @Test
    fun `requestRide should set status to Searching`() {
        // Given
        val pickup = LatLng(1.0, 1.0)
        val destination = LatLng(2.0, 2.0)

        // Mock getClosestDriver to not find anyone initially
        every { rideRepository.getClosestDriver(any(), any(), any()) } answers {
            val callback = thirdArg<(String?) -> Unit>()
            callback(null)
        }

        // When
        viewModel = RiderHomeViewModel(rideRepository)
        viewModel.requestRide(pickup, destination, "1", "Pickup Addr", "Drop Addr")

        // Then
        assertEquals(RideStatus.Searching, viewModel.rideStatus.value)
    }
}
