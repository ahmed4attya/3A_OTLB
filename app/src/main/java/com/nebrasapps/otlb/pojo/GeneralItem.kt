package com.nebrasapps.otlb.pojo

import com.nebrasapps.otlb.historyRecyclerView.HistoryObject

/**
 * ============================================================================
 *                                       🤓
 *              Copyright (c) 12/01/2018 - NebrasApps All Rights Reserved
 *                    www.nebrasapps.com - Hi@nebrasapps.com
 * ============================================================================
 */

class GeneralItem(var pojoOfJsonArray: HistoryObject) : ListItem() {
    override fun getType(): Int = TYPE_GENERAL
}
