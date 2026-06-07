package com.nebrasapps.otlb.pojo

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

abstract class ListItem {
    companion object {
        const val TYPE_DATE = 0
        const val TYPE_GENERAL = 1
    }

    abstract fun getType(): Int
}
