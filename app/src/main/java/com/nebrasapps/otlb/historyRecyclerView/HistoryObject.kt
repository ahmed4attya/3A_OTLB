package com.nebrasapps.otlb.historyRecyclerView

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

data class HistoryObject(
    var rideId: String,
    var time: String,
    var pickup: String,
    var drop: String,
    var status: String,
    var datetime: String,
    var service: String
)
