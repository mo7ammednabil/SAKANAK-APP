package com.example.sakanak.feature.owner.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OwnerChatsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerChatsUiState(isLoading = true))
    val uiState: StateFlow<OwnerChatsUiState> = _uiState.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            repository.getOwnerChats().collect { list ->
                _uiState.value = OwnerChatsUiState(
                    chats = list,
                    isLoading = false
                )
            }
        }
    }
}
