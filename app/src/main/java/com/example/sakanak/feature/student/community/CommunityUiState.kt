package com.example.sakanak.feature.student.community

import com.example.sakanak.domain.model.RoommateGroup

data class CommunityUiState(
    val groups: List<RoommateGroup> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All Groups",
    val isLoading: Boolean = false
)
