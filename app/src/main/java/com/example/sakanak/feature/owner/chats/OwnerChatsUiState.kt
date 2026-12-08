package com.example.sakanak.feature.owner.chats

import com.example.sakanak.domain.model.ChatItem

data class OwnerChatsUiState(
    val chats: List<ChatItem> = emptyList(),
    val isLoading: Boolean = false
)
