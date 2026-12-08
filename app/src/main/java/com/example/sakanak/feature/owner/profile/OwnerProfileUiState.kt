package com.example.sakanak.feature.owner.profile

import com.example.sakanak.domain.model.OwnerDashboardStats

data class OwnerProfileUiState(
    val ownerName: String = "Tarek Mansour",
    val email: String = "tarek.mansour@sakanak.com",
    val phone: String = "01012345678",
    val isVerified: Boolean = true,
    val avatarUrl: String? = null,
    val stats: OwnerDashboardStats = OwnerDashboardStats(),
    val isLoading: Boolean = false
)
