package com.example.sakanak.data.remote.dto

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val phone: String,
    val city: String,
    val role: String,
    val gender: String,
    val university: String? = null,
    val faculty: String? = null,
    val district: String? = null,
    val password: String
)

data class RegisterResponse(
    val userId: String,
    val email: String,
    val requiresVerification: Boolean = true
)

data class LoginRequest(
    val emailOrPhone: String,
    val password: String
)

data class LoginResponse(
    val userId: String,
    val token: String? = null,
    val role: String,
    val email: String,
    val isEmailVerified: Boolean
)

data class CheckVerificationRequest(
    val email: String
)

data class EmailVerificationStatusResponse(
    val isVerified: Boolean
)

data class ResendVerificationRequest(
    val email: String
)
