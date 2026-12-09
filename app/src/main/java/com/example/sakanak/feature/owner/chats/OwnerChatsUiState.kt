package com.example.sakanak.feature.owner.chats

import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage

data class OwnerChatsUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isAiTyping: Boolean = false,
    val currentMessageInput: String = "",
    val suggestedQuestions: List<String> = listOf(
        "كيف يمكنني إضافة عقار جديد وإدارته؟",
        "كيف أقبل طلبات الإيجار من الطلاب؟",
        "كيف أتابع مستحقات الإيجار والعقود؟",
        "ما هي سياسة حماية صاحب العقار في سكنك؟"
    ),
    val backendNotice: String? = null,
    val isLoading: Boolean = false,
    val chats: List<ChatItem> = emptyList(),
    val activeChat: ChatItem? = null,
    val activeChatMessages: List<ChatMessage> = emptyList()
)
