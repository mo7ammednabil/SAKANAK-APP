package com.example.sakanak.feature.student.chats

import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage

data class ChatsUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isAiTyping: Boolean = false,
    val currentMessageInput: String = "",
    val suggestedQuestions: List<String> = listOf(
        "كيف يمكنني حجز غرفة عبر تطبيق سكنك؟",
        "كيف أبحث عن سكن قريب من جامعتي؟",
        "كيف أنضم لمجموعة شركاء سكن؟",
        "كيف أتواصل مع صاحب العقار بعد الحجز؟",
        "ما هي وسائل وتفاصيل الدعم الفني؟"
    ),
    val backendNotice: String? = null,
    val isLoading: Boolean = false,
    val chats: List<ChatItem> = emptyList(),
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val activeChat: ChatItem? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "All Chats"
)
