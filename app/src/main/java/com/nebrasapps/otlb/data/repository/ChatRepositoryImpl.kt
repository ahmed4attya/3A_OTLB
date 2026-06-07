package com.nebrasapps.otlb.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.nebrasapps.otlb.domain.model.ChatMessage
import com.nebrasapps.otlb.domain.repository.ChatRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val db: FirebaseDatabase
) : ChatRepository {

    override fun getMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val ref = db.getReference("Chats").child(chatId).child("messages")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children.mapNotNull { it.getValue(ChatMessage::class.java) }
                trySend(messages)
            }
            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("ChatRepository", "Chat Error: ${error.message}")
                trySend(emptyList()) // Avoid crash
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun sendMessage(chatId: String, message: ChatMessage) {
        try {
            val ref = db.getReference("Chats").child(chatId).child("messages").push()
            val finalMessage = message.copy(id = ref.key ?: "")
            ref.setValue(finalMessage).await()
        } catch (e: Exception) {
            android.util.Log.e("ChatRepository", "Send failed: ${e.message}")
        }
    }
}
