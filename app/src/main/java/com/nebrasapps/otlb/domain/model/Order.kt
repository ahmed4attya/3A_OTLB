package com.nebrasapps.otlb.domain.model

data class Order(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val category: String = "",
    // Pickup Location
    val pickupLatitude: Double = 0.0,
    val pickupLongitude: Double = 0.0,
    val pickupAddress: String = "", // Place name or descriptive address
    // Delivery Location
    val deliveryLatitude: Double = 0.0,
    val deliveryLongitude: Double = 0.0,
    val deliveryAddress: String = "", // Descriptive details (flat, house no)
    // Pricing & Status
    val price: Double = 0.0,
    val distanceKm: Double = 0.0,
    val status: String = "pending", // pending, price_proposed, accepted, picked_up, delivered, cancelled
    val driverId: String? = null,
    val bids: Map<String, Bid> = emptyMap(),
    // Evidence & Meta
    val pickupPhotoUrl: String? = null,
    val deliveryPhotoUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class Bid(
    val driverId: String = "",
    val driverName: String = "",
    val driverRating: Double = 5.0,
    val driverImage: String = "",
    val price: Double = 0.0,
    val eta: String = ""
)
