package com.nebrasapps.otlb.data.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.firebase.geofire.GeoQuery
import com.nebrasapps.otlb.pojo.FCMResponse
import com.nebrasapps.otlb.pojo.Data
import com.nebrasapps.otlb.pojo.Sender
import com.nebrasapps.otlb.utils.IFcmService
import com.nebrasapps.otlb.utils.Constants
import kotlinx.coroutines.tasks.await

class RideRepository {
    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid ?: ""
    private val db = FirebaseDatabase.getInstance().reference

    suspend fun requestRide(pickupLatLng: com.google.android.gms.maps.model.LatLng, serviceType: String) {
        val ref = db.child("customerRequest")
        val geoFire = GeoFire(ref)
        geoFire.setLocation(userId, GeoLocation(pickupLatLng.latitude, pickupLatLng.longitude))
    }

    fun getClosestDriver(pickupLatLng: com.google.android.gms.maps.model.LatLng, radius: Int, callback: (String?) -> Unit) {
        val ref = db.child("driversAvailable")
        val geoFire = GeoFire(ref)
        val query = geoFire.queryAtLocation(GeoLocation(pickupLatLng.latitude, pickupLatLng.longitude), radius.toDouble())

        query.addGeoQueryEventListener(object : com.firebase.geofire.GeoQueryEventListener {
            override fun onKeyEntered(key: String, location: GeoLocation) {
                callback(key)
                query.removeAllListeners()
            }
            override fun onKeyExited(key: String) {}
            override fun onKeyMoved(key: String, location: GeoLocation) {}
            override fun onGeoQueryReady() {}
            override fun onGeoQueryError(error: com.google.firebase.database.DatabaseError) {}
        })
    }

    suspend fun sendPushToDriver(driverId: String, pickup: String, destination: String, service: String) {
        val tokensRef = db.child("Tokens")
        val tokenSnapshot = tokensRef.child(driverId).get().await()

        val token = tokenSnapshot.getValue(com.nebrasapps.otlb.pojo.Token::class.java)
        if (token != null) {
            val fcmService = Constants.getFCMService()
            val data = Data("ServeMe", "New Request available")
            val sender = Sender(token.token, data)
            try {
                fcmService.sendMessage(sender).execute()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        val map = mutableMapOf<String, Any>(
            "customerRideId" to userId,
            "pickup" to pickup,
            "destination" to destination,
            "status" to "Pending",
            "service" to service
        )
        driverRef.updateChildren(map).await()
    }

    fun observeDriverRequest(driverId: String, callback: (Map<String, Any>?) -> Unit) {
        val ref = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                callback(snapshot.value as? Map<String, Any>)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    suspend fun cancelRide(driverId: String) {
        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        driverRef.removeValue().await()

        val ref = db.child("customerRequest")
        val geoFire = GeoFire(ref)
        geoFire.removeLocation(userId)
    }

    suspend fun setDriverAvailability(userId: String, available: Boolean, location: android.location.Location?) {
        val ref = db.child("driversAvailable")
        val geoFire = GeoFire(ref)
        if (available) {
            location?.let {
                geoFire.setLocation(userId, GeoLocation(it.latitude, it.longitude))
            }
        } else {
            geoFire.removeLocation(userId)
        }
    }

    fun getDriverAvailability(userId: String, callback: (Boolean) -> Unit) {
        db.child("driversAvailable").child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                callback(snapshot.exists())
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    suspend fun acceptRide(driverId: String, customerId: String, rideData: Map<String, Any>) {
        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")

        val statusMap = mutableMapOf<String, Any>(
            "status" to "accepted"
        )
        statusMap.putAll(rideData)
        driverRef.updateChildren(statusMap).await()

        setDriverAvailability(driverId, false, null)
    }

    suspend fun rejectRide(driverId: String, customerId: String) {
        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        val map = mapOf("status" to "rejected")
        driverRef.updateChildren(map).await()
    }

    suspend fun updateRideStatus(driverId: String, status: String, distance: String, duration: String) {
        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        val map = mapOf(
            "status" to status,
            "distance" to distance,
            "duration" to duration
        )
        driverRef.updateChildren(map).await()
    }

    suspend fun completeRide(driverId: String, customerId: String) {
        val driverRef = db.child("Users").child("Drivers").child(driverId).child("customerRequest")
        driverRef.removeValue().await()

        val ref = db.child("customerRequest")
        val geoFire = GeoFire(ref)
        geoFire.removeLocation(customerId)
    }

    suspend fun recordRide(status: String, pickup: String, destination: String, service: String, pickupLatLng: com.google.android.gms.maps.model.LatLng?, destinationLatLng: com.google.android.gms.maps.model.LatLng?) {
        val historyRef = db.child("history")
        val requestId = historyRef.push().key ?: return
        
        val customerRef = db.child("Users").child("Customers").child(userId).child("history")
        customerRef.child(requestId).setValue(true).await()

        val map = mutableMapOf<String, Any>(
            "driver" to "",
            "customer" to userId,
            "rating" to 0,
            "status" to status,
            "timestamp" to (System.currentTimeMillis() / 1000),
            "pickup" to pickup,
            "service" to service
        )
        if (pickupLatLng != null) {
            map["location/from/lat"] = pickupLatLng.latitude
            map["location/from/lng"] = pickupLatLng.longitude
        }
        if (destinationLatLng != null) {
            map["location/to/lat"] = destinationLatLng.latitude
            map["location/to/lng"] = destinationLatLng.longitude
            map["destination"] = destination
        }
        historyRef.child(requestId).updateChildren(map).await()
    }
}
