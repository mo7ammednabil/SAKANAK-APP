package com.example.sakanak.feature.student.notifications

import com.example.sakanak.domain.model.NotificationItem

data class NotificationsUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val selectedFilter: String = "All",
    val unreadCount: Int = 2,
    val isLoading: Boolean = false
)
