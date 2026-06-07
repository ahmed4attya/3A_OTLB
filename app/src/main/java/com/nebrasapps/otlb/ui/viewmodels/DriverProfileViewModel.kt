package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.nebrasapps.otlb.storage.SharedData
import android.net.Uri
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class DriverProfileState {
    object Idle : DriverProfileState()
    object Loading : DriverProfileState()
    data class Success(
        val name: String,
        val phone: String,
        val profileImageUrl: String,
        val selectedServices: List<Int>
    ) : DriverProfileState()
    data class Error(val message: String) : DriverProfileState()
    data class UpdateSuccess(val message: String) : DriverProfileState()
}

class DriverProfileViewModel : ViewModel() {
    private val mAuth = FirebaseAuth.getInstance()
    private val _profileState = MutableLiveData<DriverProfileState>(DriverProfileState.Idle)
    val profileState: LiveData<DriverProfileState> = _profileState

    private val userId = mAuth.currentUser?.uid ?: ""
    private val driverDb = FirebaseDatabase.getInstance().getReference("Users/Drivers").child(userId)

    fun getUserInfo() {
        _profileState.value = DriverProfileState.Loading
        driverDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val map = snapshot.value as? Map<String, Any>
                    val name = map?.get("name")?.toString() ?: ""
                    val phone = map?.get("phone")?.toString() ?: ""
                    val profileImageUrl = map?.get("profileImageUrl")?.toString() ?: ""
                    val servicesString = map?.get("service")?.toString() ?: ""

                    val selectedServices = if (servicesString.isNotEmpty()) {
                        servicesString.split(",").mapNotNull { it.trim().toIntOrNull() }
                    } else emptyList()

                    SharedData.savePref("name", name)
                    SharedData.savePref("img", profileImageUrl)

                    _profileState.value = DriverProfileState.Success(name, phone, profileImageUrl, selectedServices)
                } else {
                    _profileState.value = DriverProfileState.Idle
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _profileState.value = DriverProfileState.Error(error.message)
            }
        })
    }

    fun updateUserInfo(name: String, phone: String, services: String, profileUri: Uri?) {
        viewModelScope.launch {
            _profileState.value = DriverProfileState.Loading
            try {
                var downloadUrl: String? = null
                if (profileUri != null) {
                    val storageRef = FirebaseStorage.getInstance().getReference("profile_images").child(userId)
                    storageRef.putFile(profileUri).await()
                    downloadUrl = storageRef.downloadUrl.await().toString()
                }

                val userInfo = mutableMapOf<String, Any>(
                    "name" to name,
                    "phone" to phone,
                    "service" to services
                )
                if (downloadUrl != null) {
                    userInfo["profileImageUrl"] = downloadUrl
                }
                driverDb.updateChildren(userInfo).await()
                _profileState.value = DriverProfileState.UpdateSuccess("Updated successfully")
            } catch (e: Exception) {
                _profileState.value = DriverProfileState.Error(e.localizedMessage ?: "Update failed")
            }
        }
    }
}
