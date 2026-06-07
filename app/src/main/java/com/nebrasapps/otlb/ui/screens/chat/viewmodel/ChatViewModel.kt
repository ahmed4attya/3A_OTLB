package com.nebrasapps.otlb.ui.screens.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nebrasapps.otlb.domain.model.ChatMessage
import com.nebrasapps.otlb.domain.repository.AuthRepository
import com.nebrasapps.otlb.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val currentUser = authRepository.getCurrentUser()

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            chatRepository.getMessages(chatId).collectLatest { list ->
                _messages.value = list.map { it.copy(isMine = it.senderId == currentUser?.uid) }
            }
        }
    }

    fun sendMessage(chatId: String, text: String) {
        val senderId = currentUser?.uid ?: return
        val message = ChatMessage(text = text, senderId = senderId)
        viewModelScope.launch {
            chatRepository.sendMessage(chatId, message)
        }
    }
}
