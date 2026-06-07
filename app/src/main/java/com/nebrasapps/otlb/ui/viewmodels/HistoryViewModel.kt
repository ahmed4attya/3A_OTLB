package com.nebrasapps.otlb.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.nebrasapps.otlb.historyRecyclerView.HistoryObject
import com.nebrasapps.otlb.pojo.DateItem
import com.nebrasapps.otlb.pojo.GeneralItem
import com.nebrasapps.otlb.pojo.ListItem
import com.nebrasapps.otlb.storage.SharedData
import java.util.*

sealed class HistoryState {
    object Idle : HistoryState()
    object Loading : HistoryState()
    data class Success(val items: List<ListItem>) : HistoryState()
    data class Error(val message: String) : HistoryState()
    object Empty : HistoryState()
}

class HistoryViewModel : ViewModel() {
    private val _historyState = MutableLiveData<HistoryState>(HistoryState.Idle)
    val historyState: LiveData<HistoryState> = _historyState

    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid ?: ""

    fun fetchUserHistory() {
        _historyState.value = HistoryState.Loading

        val role = SharedData.getPref("role", "")
        val userRolePath = if (role.equals("customer", ignoreCase = true)) "Customers" else "Drivers"

        val userHistoryDb = FirebaseDatabase.getInstance().getReference("Users")
            .child(userRolePath)
            .child(userId)
            .child("history")

        userHistoryDb.limitToLast(50).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists() || snapshot.childrenCount == 0L) {
                    _historyState.value = HistoryState.Empty
                    return
                }

                val rideIds = snapshot.children.map { it.key ?: "" }
                fetchRideDetails(rideIds)
            }

            override fun onCancelled(error: DatabaseError) {
                _historyState.value = HistoryState.Error(error.message ?: "Failed to fetch history")
            }
        })
    }

    private fun fetchRideDetails(rideIds: List<String>) {
        val resultsHistory = mutableListOf<HistoryObject>()
        val totalCount = rideIds.size
        var fetchedCount = 0

        rideIds.forEach { rideKey ->
            val rideDb = FirebaseDatabase.getInstance().getReference("history").child(rideKey)
            rideDb.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val rideId = snapshot.key ?: ""
                        val timestamp = snapshot.child("timestamp").getValue()?.toString()?.toLong() ?: 0L
                        val pickup = snapshot.child("pickup").getValue()?.toString() ?: ""
                        val destination = snapshot.child("destination").getValue()?.toString() ?: ""
                        val status = snapshot.child("status").getValue()?.toString() ?: ""
                        val service = snapshot.child("service").getValue()?.toString() ?: ""

                        resultsHistory.add(HistoryObject(
                            rideId = rideId,
                            time = getDate(timestamp),
                            pickup = pickup,
                            drop = destination,
                            status = status,
                            datetime = getDateTime(timestamp),
                            service = service
                        ))
                    }
                    fetchedCount++
                    if (fetchedCount == totalCount) {
                        processAndPostHistory(resultsHistory)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    fetchedCount++
                    if (fetchedCount == totalCount) {
                        processAndPostHistory(resultsHistory)
                    }
                }
            })
        }
    }

    private fun processAndPostHistory(list: MutableList<HistoryObject>) {
        Collections.reverse(list)
        val groupedData = TreeMap<String, MutableList<HistoryObject>>(Collections.reverseOrder())

        for (ride in list) {
            val key = ride.time
            groupedData.getOrPut(key) { mutableListOf() }.add(ride)
        }

        val consolidatedList = mutableListOf<ListItem>()
        for (date in groupedData.keys) {
            consolidatedList.add(DateItem(date))
            groupedData[date]?.forEach { ride ->
                consolidatedList.add(GeneralItem(ride))
            }
        }

        if (consolidatedList.isEmpty()) {
            _historyState.value = HistoryState.Empty
        } else {
            _historyState.value = HistoryState.Success(consolidatedList)
        }
    }

    private fun getDate(time: Long): String {
        val cal = Calendar.getInstance(Locale.getDefault())
        cal.timeInMillis = time * 1000
        return android.text.format.DateFormat.format("yyyy-MM-dd", cal).toString()
    }

    private fun getDateTime(time: Long): String {
        val cal = Calendar.getInstance(Locale.getDefault())
        cal.timeInMillis = time * 1000
        return android.text.format.DateFormat.format("hh:mm a", cal).toString()
    }
}
