package com.nebrasapps.otlb.domain.model

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isMine: Boolean = false // Helper for UI
)
