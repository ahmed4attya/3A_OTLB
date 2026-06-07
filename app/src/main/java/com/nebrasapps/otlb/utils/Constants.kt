package com.nebrasapps.otlb.utils

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

object Constants {
    const val NEW_REQUEST = "new_request"
    const val fcmURL = "https://fcm.googleapis.com/"
    const val googleDirectionsUrl = "https://maps.googleapis.com/"

    fun getFCMService(): IFcmService {
        return FcmClient.getClient(fcmURL).create(IFcmService::class.java)
    }

    fun getGoogleDirectionsService(): IGoogleDirectionsService {
        return FcmClient.getClient(googleDirectionsUrl).create(IGoogleDirectionsService::class.java)
    }
}
