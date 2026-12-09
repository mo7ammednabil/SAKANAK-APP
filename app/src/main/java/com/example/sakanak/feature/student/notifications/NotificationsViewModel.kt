package com.example.sakanak.feature.student.notifications

import com.example.sakanak.domain.model.NotificationItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.ArrayDeque

class NotificationsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("All")
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private val deletedStack = ArrayDeque<Pair<Int, NotificationItem>>()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            combine(
                studentRepository.getNotifications(),
                _selectedFilter
            ) { list, filter ->
                val unread = list.count { !it.isRead }
                val filtered = when (filter) {
                    "Unread" -> list.filter { !it.isRead }
                    "Bookings" -> list.filter { it.iconType == "booking_approved" || it.title.contains("Booking", ignoreCase = true) }
                    "Roommates" -> list.filter { it.iconType == "group_invite" || it.title.contains("Roommate", ignoreCase = true) }
                    else -> list
                }
                Triple(filtered, unread, filter)
            }.collect { (filtered, unread, filter) ->
                _uiState.update {
                    it.copy(
                        notifications = filtered,
                        unreadCount = unread,
                        selectedFilter = filter
                    )
                }
            }
        }
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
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

    fun deleteNotification(notification: NotificationItem) {
        val currentList = _uiState.value.notifications
        val index = currentList.indexOfFirst { it.id == notification.id }
        deletedStack.push(Pair(if (index >= 0) index else 0, notification))
        viewModelScope.launch {
            studentRepository.deleteNotification(notification.id)
        }
    }

    fun undoDeleteNotification() {
        if (deletedStack.isNotEmpty()) {
            val (index, item) = deletedStack.pop()
            viewModelScope.launch {
                studentRepository.restoreNotification(item, index)
            }
        }
    }
}
