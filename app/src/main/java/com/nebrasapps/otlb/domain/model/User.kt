package com.nebrasapps.otlb.domain.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "", // "customer" or "driver"
    val profileImageUrl: String = "",
    val rating: Double = 5.0,
    val isActive: Boolean = true,
    val issuedDate: String = "",
    val walletBalance: Double = 0.0,
    val services: List<String> = emptyList(),
    // Extended Address Details
    val streetName: String = "",
    val buildingNumber: String = "",
    val apartmentNumber: String = "",
    val floorNumber: String = "",
    val city: String = "",
    val savedLatitude: Double = 0.0,
    val savedLongitude: Double = 0.0
)
