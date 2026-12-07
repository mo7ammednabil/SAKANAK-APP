package com.example.sakanak.feature.onboarding

enum class UserRole {
    STUDENT,
    PROPERTY_OWNER
}

data class OnboardingUiState(
    val currentPage: Int = 0,
    val totalPages: Int = 4,
    val selectedRole: UserRole = UserRole.STUDENT,
    val isCompleted: Boolean = false
)
