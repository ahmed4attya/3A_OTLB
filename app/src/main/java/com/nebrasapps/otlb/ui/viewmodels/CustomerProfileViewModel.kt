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

sealed class CustomerProfileState {
    object Idle : CustomerProfileState()
    object Loading : CustomerProfileState()
    data class Success(val name: String, val email: String, val profileImg: String) : CustomerProfileState()
    data class Error(val message: String) : CustomerProfileState()
}

class CustomerProfileViewModel : ViewModel() {
    private val mAuth = FirebaseAuth.getInstance()
    private val _profileState = MutableLiveData<CustomerProfileState>(CustomerProfileState.Idle)
    val profileState: LiveData<CustomerProfileState> = _profileState

    private val userId = mAuth.currentUser?.uid ?: ""
    private val userEmail = mAuth.currentUser?.email ?: ""
    private val customerDb = FirebaseDatabase.getInstance().getReference("Users/Customers").child(userId)

    init {
        getUserInfo()
    }

    fun getUserInfo() {
        _profileState.value = CustomerProfileState.Loading
        customerDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val map = snapshot.value as? Map<String, Any>
                    val name = map?.get("name")?.toString() ?: ""
                    val profileImageUrl = map?.get("profileImageUrl")?.toString() ?: ""

                    SharedData.savePref("name", name)
                    SharedData.savePref("img", profileImageUrl)

                    _profileState.value = CustomerProfileState.Success(name, userEmail, profileImageUrl)
                } else {
                    _profileState.value = CustomerProfileState.Success("", userEmail, "")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _profileState.value = CustomerProfileState.Error(error.message)
            }
        })
    }

    fun updateUserInfo(name: String, phone: String, profileUri: Uri?) {
        viewModelScope.launch {
            _profileState.value = CustomerProfileState.Loading
            try {
                var downloadUrl: String? = null
                if (profileUri != null) {
                    val storageRef = FirebaseStorage.getInstance().getReference("profile_images").child(userId)
                    val uploadTask = storageRef.putFile(profileUri)
                    uploadTask.await()
                    downloadUrl = storageRef.downloadUrl.await().toString()
                }
                
                val userInfo = mutableMapOf<String, Any>(
                    "name" to name,
                    "phone" to phone
                )
                if (downloadUrl != null) {
                    userInfo["profileImageUrl"] = downloadUrl
                }
                customerDb.updateChildren(userInfo).await()
                // Update will be picked up by the listener
            } catch (e: Exception) {
                _profileState.value = CustomerProfileState.Error(e.localizedMessage ?: "Update failed")
            }
        }
    }
}
