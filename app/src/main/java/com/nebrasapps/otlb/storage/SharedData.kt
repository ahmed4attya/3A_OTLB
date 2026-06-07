package com.nebrasapps.otlb.storage

import android.content.Context
import android.content.SharedPreferences

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

object SharedData {
    private var sharedPreferences: SharedPreferences? = null
    private var editor: SharedPreferences.Editor? = null

    fun init(context: Context) {
        val prefsFile = context.packageName
        sharedPreferences = context.getSharedPreferences(prefsFile, Context.MODE_PRIVATE)
        editor = sharedPreferences?.edit()
    }

    fun delete(key: String) {
        if (sharedPreferences?.contains(key) == true) {
            editor?.remove(key)?.commit()
        }
    }

    fun savePref(key: String, value: Any?) {
        delete(key)
        when (value) {
            is Boolean -> editor?.putBoolean(key, value)
            is Int -> editor?.putInt(key, value)
            is Float -> editor?.putFloat(key, value)
            is Long -> editor?.putLong(key, value)
            is String -> editor?.putString(key, value)
            is Enum<*> -> editor?.putString(key, value.toString())
            null -> { /* do nothing */ }
            else -> throw RuntimeException("Attempting to save non-primitive preference")
        }
        editor?.commit()
    }

    fun saveSetPref(key: String, value: Set<String>) {
        delete(key)
        editor?.putStringSet(key, value)
        editor?.commit()
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getPref(key: String): T? {
        return sharedPreferences?.all?.get(key) as? T
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getPref(key: String, defValue: T): T {
        return (sharedPreferences?.all?.get(key) as? T) ?: defValue
    }

    fun isPrefExists(key: String): Boolean {
        return sharedPreferences?.contains(key) == true
    }

    fun reset() {
        editor?.clear()?.commit()
    }
}
