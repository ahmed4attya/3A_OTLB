package com.nebrasapps.otlb.pojo

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

class DateItem(var date: String) : ListItem() {
    override fun getType(): Int = TYPE_DATE
}
