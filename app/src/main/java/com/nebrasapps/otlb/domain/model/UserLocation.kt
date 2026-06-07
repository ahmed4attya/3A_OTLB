package com.nebrasapps.otlb.domain.model

data class UserLocation(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val bearing: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)
