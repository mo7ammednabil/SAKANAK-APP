package com.example.sakanak.domain.repository

import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.remote.dto.LoginResponse
import com.example.sakanak.data.remote.dto.RegisterResponse
import com.example.sakanak.domain.model.User

interface UserRepository {
    suspend fun getCurrentUser(): User?

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        city: String,
        role: String,
        gender: String = "MALE",
        university: String? = null,
        faculty: String? = null,
        district: String? = null,
        password: String
    ): NetworkResult<RegisterResponse>

    suspend fun checkEmailVerification(email: String): NetworkResult<Boolean>

    suspend fun resendVerificationEmail(email: String): NetworkResult<Unit>

    suspend fun loginUser(emailOrPhone: String, password: String): NetworkResult<LoginResponse>

    suspend fun forgotPassword(email: String): NetworkResult<Unit>
}
