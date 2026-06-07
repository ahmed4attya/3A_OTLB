package com.nebrasapps.otlb.pojo

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

data class FCMResponse(
    var multicast_id: Long = 0,
    var success: Int = 0,
    var failure: Int = 0,
    var canonical_ids: Int = 0,
    var result: List<Result> = emptyList()
)
