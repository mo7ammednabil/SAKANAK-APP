package com.example.sakanak.feature.owner.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.ArrayDeque

class OwnerNotificationsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerNotificationsUiState(isLoading = true))
    val uiState: StateFlow<OwnerNotificationsUiState> = _uiState.asStateFlow()

    private val deletedStack = ArrayDeque<Pair<Int, NotificationItem>>()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            repository.getOwnerNotifications().collect { list ->
                _uiState.value = OwnerNotificationsUiState(
                    notifications = list,
                    isLoading = false
                )
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(notificationId)
        }
    }

    fun deleteNotification(notification: NotificationItem) {
        val currentList = _uiState.value.notifications
        val index = currentList.indexOfFirst { it.id == notification.id }
        deletedStack.push(Pair(if (index >= 0) index else 0, notification))
        viewModelScope.launch {
            repository.deleteNotification(notification.id)
        }
    }

    fun undoDeleteNotification() {
        if (deletedStack.isNotEmpty()) {
            val (index, item) = deletedStack.pop()
            viewModelScope.launch {
                repository.restoreNotification(item, index)
            }
        }
    }
}
