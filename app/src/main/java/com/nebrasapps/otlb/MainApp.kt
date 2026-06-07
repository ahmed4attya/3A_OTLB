package com.nebrasapps.otlb

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo
import androidx.multidex.MultiDexApplication
import com.nebrasapps.otlb.storage.SharedData
import dagger.hilt.android.HiltAndroidApp

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

@HiltAndroidApp
class MainApp : MultiDexApplication() {
    private var sharedData: SharedData? = null

    override fun onCreate() {
        super.onCreate()
        SharedData.init(this)
    }

    companion object {
        fun isNetworkAvailable(context: Context): Boolean {
            return try {
                val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val activeNetwork = connectivityManager.activeNetworkInfo
                activeNetwork?.isConnectedOrConnecting == true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}
