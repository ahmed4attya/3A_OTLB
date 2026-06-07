package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nebrasapps.otlb.storage.SharedData

sealed class ProviderHomeState {
    data class UserData(val name: String, val profileImg: String) : ProviderHomeState()
    object Idle : ProviderHomeState()
}

class ProviderHomeViewModel : ViewModel() {
    private val _userState = MutableLiveData<ProviderHomeState>(ProviderHomeState.Idle)
    val userState: LiveData<ProviderHomeState> = _userState

    fun loadUserData() {
        val name = SharedData.getPref("name", "Provider")
        val img = SharedData.getPref("img", "")
        _userState.value = ProviderHomeState.UserData(name, img)
    }
}
