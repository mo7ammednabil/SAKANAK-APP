package com.example.sakanak.feature.student.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            studentRepository.getNotifications().collect { list ->
                val unread = list.count { !it.isRead }
                _uiState.update { it.copy(notifications = list, unreadCount = unread) }
            }
        }
    }

    fun selectFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            studentRepository.markAllNotificationsAsRead()
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            studentRepository.markNotificationAsRead(id)
        }
    }
}
