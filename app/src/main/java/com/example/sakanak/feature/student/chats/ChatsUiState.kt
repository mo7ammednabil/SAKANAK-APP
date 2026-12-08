package com.example.sakanak.feature.student.chats

import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage

data class ChatsUiState(
    val chats: List<ChatItem> = emptyList(),
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val activeChat: ChatItem? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "All Chats",
    val currentMessageInput: String = "",
    val backendNotice: String? = null,
    val isLoading: Boolean = false
)
