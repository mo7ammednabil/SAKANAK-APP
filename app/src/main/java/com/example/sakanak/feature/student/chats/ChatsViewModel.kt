package com.example.sakanak.feature.student.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatsUiState())
    val uiState: StateFlow<ChatsUiState> = _uiState.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            studentRepository.getChats().collect { list ->
                _uiState.update { it.copy(chats = list) }
            }
        }
    }

    fun loadChatDetail(chatId: String) {
        viewModelScope.launch {
            studentRepository.getChats().collect { list ->
                val chat = list.find { it.id == chatId }
                _uiState.update { it.copy(activeChat = chat) }
            }
        }
        viewModelScope.launch {
            studentRepository.getChatMessages(chatId).collect { msgs ->
                _uiState.update { it.copy(activeChatMessages = msgs) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onMessageInputChange(input: String) {
        _uiState.update { it.copy(currentMessageInput = input, backendNotice = null) }
    }

    fun sendMessage() {
        // Backend requirement: "Do not pretend that messages were sent successfully without a real backend."
        if (_uiState.value.currentMessageInput.isNotBlank()) {
            _uiState.update {
                it.copy(
                    backendNotice = "Real-time messaging server is not connected yet. Backend integration pending."
                )
            }
        }
    }
}
