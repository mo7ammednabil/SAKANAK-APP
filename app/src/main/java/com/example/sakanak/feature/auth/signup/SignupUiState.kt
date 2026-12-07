package com.example.sakanak.feature.auth.signup

enum class Gender {
    MALE,
    FEMALE
}

data class SignupUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: Gender = Gender.MALE,
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
